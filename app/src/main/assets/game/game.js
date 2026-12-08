// Core 3D adventure simulation loop, third-person camera, physics, farming, vehicles, combat & Android/Desktop bridge
(function () {
  var THREE = window.THREE;
  var root = document.getElementById('game-root');

  var settings = {
    masterSound: true,
    musicVolume: 0.55,
    sfxVolume: 0.85,
    voiceVolume: 0.95,
    graphicsQuality: 'medium',
    dayNightCycle: true,
    weatherMode: 'clear',
    fallbackVoiceChime: true
  };

  var savedHighestLevel = 1;
  try {
    var rawSave = localStorage.getItem('hjk_save_v1');
    if (rawSave) {
      var parsed = JSON.parse(rawSave);
      if (parsed && parsed.highestUnlockedLevel) savedHighestLevel = parsed.highestUnlockedLevel;
    }
  } catch (e) {}

  // Scene & Renderer
  var scene = new THREE.Scene();
  scene.background = new THREE.Color(0x7ec0ee);
  scene.fog = new THREE.Fog(0xd8e8f2, 55, 165);

  var camera = new THREE.PerspectiveCamera(56, window.innerWidth / Math.max(1, window.innerHeight), 0.25, 280);
  var renderer;
  try {
    renderer = new THREE.WebGLRenderer({ antialias: true, powerPreference: 'high-performance' });
  } catch (e) {
    THREE = window.FallbackTHREE;
    window.THREE = THREE;
    window.__RENDERER_MODE__ = 'Offline 3D';
    renderer = new THREE.WebGLRenderer({});
  }
  renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 1.5));
  renderer.setSize(window.innerWidth, window.innerHeight);
  if (renderer.shadowMap && !THREE.__isFallback) {
    renderer.shadowMap.enabled = true;
    renderer.shadowMap.type = THREE.PCFSoftShadowMap;
  }
  root.appendChild(renderer.domElement);

  // Lighting for dynamic day/sunset/night cycle
  var hemiLight = new THREE.HemisphereLight(0xd9f0ff, 0x9c7c4e, 0.85);
  scene.add(hemiLight);
  var dirLight = new THREE.DirectionalLight(0xfff4d9, 1.25);
  dirLight.position.set(45, 70, 35);
  if (!THREE.__isFallback) {
    dirLight.castShadow = true;
    dirLight.shadow.mapSize.width = 1024;
    dirLight.shadow.mapSize.height = 1024;
    dirLight.shadow.camera.near = 10;
    dirLight.shadow.camera.far = 190;
    var d = 72;
    dirLight.shadow.camera.left = -d;
    dirLight.shadow.camera.right = d;
    dirLight.shadow.camera.top = d;
    dirLight.shadow.camera.bottom = -d;
    dirLight.shadow.bias = -0.001;
  }
  scene.add(dirLight);

  // Sun / Moon sphere in the sky
  var sunSphere = new THREE.Mesh(
    new THREE.SphereGeometry(5.5, 8, 6),
    new THREE.MeshBasicMaterial({ color: 0xffe48f })
  );
  scene.add(sunSphere);

  // Build world & procedural textures
  var textures = window.VillageTextures.createAll(THREE);
  var world = window.VillageWorld.create(THREE, scene, textures, settings.graphicsQuality);

  // Particle systems: road dust + weather (rain / blowing sand) + celebration/combat sparks
  function makeParticlePool(count, colorHex, size, opacity) {
    var pos = new Float32Array(count * 3);
    for (var i = 0; i < count * 3; i++) pos[i] = -999;
    var geom = new THREE.BufferGeometry();
    geom.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3));
    var mat = new THREE.PointsMaterial({ color: colorHex, size: size, transparent: true, opacity: opacity });
    var pts = new THREE.Points(geom, mat);
    scene.add(pts);
    return { pts: pts, pos: pos, attr: geom.attributes.position, count: count, vel: [], life: new Float32Array(count), idx: 0 };
  }
  var dustPool = makeParticlePool(48, 0xd9be93, 0.55, 0.55);
  var sparkPool = makeParticlePool(42, 0xffd166, 0.48, 0.9);
  var weatherPool = makeParticlePool(120, 0xcbe8ff, 0.34, 0.65);

  function spawnParticle(pool, x, y, z, vx, vy, vz, life) {
    var i = pool.idx % pool.count;
    pool.idx++;
    pool.pos[i*3] = x; pool.pos[i*3+1] = y; pool.pos[i*3+2] = z;
    pool.vel[i] = [vx, vy, vz];
    pool.life[i] = life;
    pool.attr.needsUpdate = true;
  }

  // Player: AHMED KALHORO (white shalwar kameez + iconic crimson-indigo Ajrak shawl!)
  var ahmedModel = world.createCharacter({
    shirt: 0xf7f3ea, pants: 0xebe4d4, hasAjrak: true, topi: 0x142642, skin: 0xc68e63
  });
  scene.add(ahmedModel.group);

  var player = {
    x: 0, y: 0, z: 8, vy: 0,
    yaw: Math.PI,
    health: 100, maxHealth: 100,
    stamina: 100, maxStamina: 100,
    vehicle: 'foot', // foot | bike | horse | tractor
    carryingGoat: false,
    carryingPassenger: false,
    passengerType: '', // villager | farmer
    hasMeds: false,
    walkCycle: 0,
    stepTimer: 0,
    attackTimer: 0,
    attackType: '', // punch | kick
    attackHitDone: false,
    blocking: false,
    hurtTimer: 0,
    sprintDist: 0,
    down: false
  };

  // Passenger mesh mounted behind Ahmed during rescue missions
  var passengerMesh = world.createCharacter({
    shirt: 0xd9c2a3, pants: 0xc4ab8a, vest: 0x5c4033, skin: 0xc2895f, scale: 0.88
  });
  passengerMesh.group.visible = false;
  scene.add(passengerMesh.group);

  // NPCs
  var npcs = [
    { id: 'ali', nameEn: 'Ali', nameSd: 'علي', x: -4, z: 1, yaw: 0.4, model: world.createCharacter({ shirt: 0x457b9d, pants: 0x2b4c63, topi: 0xa82430 }), homeX: -4, homeZ: 1 },
    { id: 'aamir', nameEn: 'Aamir', nameSd: 'عامر', x: 7, z: 16, yaw: -0.5, model: world.createCharacter({ shirt: 0x52796f, pants: 0x354f52, vest: 0x8d5b32 }), homeX: 7, homeZ: 16 },
    { id: 'ashan', nameEn: 'Ashan', nameSd: 'احسان', x: 10, z: 4, yaw: -1.1, model: world.createCharacter({ shirt: 0xc44536, pants: 0x2a2d34 }), homeX: 10, homeZ: 4 },
    { id: 'nazeer', nameEn: 'Nazeer', nameSd: 'نذير', x: -28, z: -12, yaw: 0, model: world.createCharacter({ shirt: 0xe9d8a6, pants: 0xd8c690, vest: 0x5a3921, hair: 0x888888, topi: 0x163056 }), homeX: -28, homeZ: -12 },
    { id: 'azeez', nameEn: 'Azeez', nameSd: 'عزيز', x: 28, z: -12, yaw: 0, model: world.createCharacter({ shirt: 0xdfe7fd, pants: 0xc4d0f0, vest: 0x7b2c20 }), homeX: 28, homeZ: -12 },
    { id: 'umar', nameEn: 'Umar', nameSd: 'عمر', x: -25, z: 18, yaw: 1.5, model: world.createCharacter({ shirt: 0xdcb47a, pants: 0xbfa06c }), homeX: -25, homeZ: 18 },
    { id: 'baag', nameEn: 'Baag Wapari', nameSd: 'باغ واپاري', x: -40, z: -34, yaw: 0.3, model: world.createCharacter({ shirt: 0xb08968, pants: 0x7f5539, topi: 0xa82430, hair: 0x6c6c6c }), homeX: -40, homeZ: -34 },
    { id: 'doctor', nameEn: 'Dr. Saleem', nameSd: 'ڊاڪٽر سليم', x: 30, z: 18, yaw: -1.5, model: world.createCharacter({ shirt: 0xffffff, pants: 0x264653 }), homeX: 30, homeZ: 18 },
    { id: 'villager', nameEn: 'Villager', nameSd: 'ڳوٺاڻو', x: -16, z: 4, yaw: 1.2, model: world.createCharacter({ shirt: 0xc9ada7, pants: 0x9a8c98 }), homeX: -16, homeZ: 4 }
  ];
  npcs.forEach(function (n) {
    n.model.group.position.set(n.x, 0, n.z);
    n.model.group.rotation.y = n.yaw;
    scene.add(n.model.group);
  });

  // Dynamic level entities
  var activeLevel = null;
  var dynamicGroup = new THREE.Group();
  scene.add(dynamicGroup);
  var checkpointMeshes = [];
  var obstacleMeshes = [];
  var activeEnemies = [];
  var injuredNpc = null;

  var inventory = { wheat: 0, seeds: 6, waterCans: 4, goatFeed: 5, milk: 0, medkits: 2 };
  var score = 0;
  var timeHour = 9.0;
  var paused = false;
  var dialogueOpen = false;
  var levelCompletedFlag = false;
  var currentInteract = null;
  var toast = { en: '', sd: '', timer: 0 };
  var cameraMode = 1; // 0 close, 1 normal, 2 wide
  var camYaw = 0; // behind Ahmed looking north initially
  var camPitch = 0.34;
  var camSmoothPos = new THREE.Vector3(0, 6, 16);
  var camLookPos = new THREE.Vector3(0, 1.8, 8);
  var currentLang = 'en';

  // Input state (merged from Compose touch joystick + keyboard)
  var touchInput = { x: 0, y: 0, run: false, block: false };
  var keys = {};

  function showToast(en, sd) {
    toast.en = en; toast.sd = sd; toast.timer = 2.8;
  }

  function sendDialogue(list) {
    if (!list || !list.length) return;
    dialogueOpen = true;
    if (window.AndroidBridge && window.AndroidBridge.onDialogue) {
      window.AndroidBridge.onDialogue(JSON.stringify(list));
    }
  }

  function getNpc(id) {
    for (var i = 0; i < npcs.length; i++) if (npcs[i].id === id) return npcs[i];
    return null;
  }

  function clearDynamic() {
    while (dynamicGroup.children.length > 0) dynamicGroup.remove(dynamicGroup.children[0]);
    checkpointMeshes = [];
    obstacleMeshes = [];
    activeEnemies = [];
    injuredNpc = null;
  }

  function loadLevel(num) {
    num = Math.max(1, Math.min(9, num | 0));
    clearDynamic();
    activeLevel = window.VillageMissions.createLevelState(num);
    levelCompletedFlag = false;
    paused = false;
    dialogueOpen = false;
    world.celebrationProps.visible = (num === 9);
    window.VillageAudio.setCelebration(num === 9);

    // Reset player & vehicles
    player.vehicle = 'foot';
    player.carryingGoat = false;
    player.carryingPassenger = false;
    player.hasMeds = false;
    player.health = 100;
    player.stamina = 100;
    player.down = false;
    player.sprintDist = 0;
    player.y = 0; player.vy = 0;
    passengerMesh.group.visible = false;

    // Position Ahmed smartly per level so player jumps straight into action!
    var starts = {
      1: [0, 8, Math.PI],
      2: [0, 4, Math.PI],
      3: [-32, -28, Math.PI * 0.75],
      4: [4, 26, 0],
      5: [4, 6, Math.PI * 0.5],
      6: [36, -6, Math.PI * 0.5],
      7: [0, 4, 0],
      8: [22, 18, Math.PI * 0.5],
      9: [0, 8, Math.PI]
    };
    var sp = starts[num] || [0, 8, Math.PI];
    player.x = sp[0]; player.z = sp[1]; player.yaw = sp[2];
    camYaw = player.yaw + Math.PI;
    camPitch = 0.34;
    camSmoothPos.set(player.x + Math.sin(camYaw) * 8, 5, player.z + Math.cos(camYaw) * 8);

    // Reset vehicles to iconic home positions
    world.vehicles.bike.x = 8; world.vehicles.bike.z = 6; world.vehicles.bike.yaw = -0.4; world.vehicles.bike.speed = 0;
    world.vehicles.horse.x = 42; world.vehicles.horse.z = -6; world.vehicles.horse.yaw = Math.PI * 0.5; world.vehicles.horse.speed = 0;
    world.vehicles.tractor.x = 4; world.vehicles.tractor.z = 32; world.vehicles.tractor.yaw = Math.PI * 0.5; world.vehicles.tractor.speed = 0;
    world.vehicles.tractor.grain.visible = false;
    syncVehicleMeshes();

    // Reset NPC positions
    npcs.forEach(function (n) {
      n.x = n.homeX; n.z = n.homeZ;
      n.model.group.position.set(n.x, 0, n.z);
    });
    if (num === 7) {
      // Ali & Aamir stand beside Ahmed to protect the bazaar
      var ali = getNpc('ali'), aam = getNpc('aamir');
      if (ali) { ali.x = -3; ali.z = 7; }
      if (aam) { aam.x = 3; aam.z = 7; }
    }
    if (num === 9) {
      var ali9 = getNpc('ali'), aam9 = getNpc('aamir'), ash9 = getNpc('ashan');
      if (ali9) { ali9.x = -3.2; ali9.z = -5; }
      if (aam9) { aam9.x = 0; aam9.z = -6.5; }
      if (ash9) { ash9.x = 3.2; ash9.z = -5; }
    }

    // Missing goat for Level 3
    world.missingGoatModel.group.visible = (num === 3);
    world.missingGoatModel.group.position.set(43, 0, -26);

    // Medicine crate for Level 8 & 9
    world.medCrate.visible = (num === 8);

    // Reset farm plots
    var states = ['bare', 'bare', 'ripe', 'seeded', 'ripe', 'ripe'];
    world.farmPlots.forEach(function (p, i) { p.state = states[i]; p.refresh(); });

    // Reset hospital beds
    world.hospitalBeds.forEach(function (b) { b.treated = false; });

    // Spawn checkpoints (Level 5 bike / Level 6 horse)
    activeLevel.checkpoints.forEach(function (cp, i) {
      var ring = new THREE.Mesh(
        new THREE.TorusGeometry(2.4, 0.24, 6, 14),
        new THREE.MeshBasicMaterial({ color: i === 0 ? 0xffd166 : 0x5bc5cb, transparent: true, opacity: 0.85 })
      );
      ring.position.set(cp.x, 2.2, cp.z);
      dynamicGroup.add(ring);
      checkpointMeshes.push(ring);
    });

    // Spawn bike road obstacles (Level 5)
    var coneMat = new THREE.MeshLambertMaterial({ color: 0xe63946 });
    activeLevel.obstacles.forEach(function (ob) {
      var cone = new THREE.Mesh(new THREE.ConeGeometry(0.55, 1.25, 6), coneMat);
      cone.position.set(ob.x, 0.62, ob.z);
      dynamicGroup.add(cone);
      obstacleMeshes.push({ mesh: cone, x: ob.x, z: ob.z, hitCd: 0 });
    });

    // Spawn injured villager (Level 6) or collapsed farmer (Level 8)
    if (num === 6 || num === 8) {
      var ix = num === 6 ? 68 : 24;
      var iz = num === 6 ? 32 : 48;
      var im = world.createCharacter({ shirt: 0xd9c2a3, pants: 0x8d7b68, vest: 0x5c4033 });
      im.group.position.set(ix, 0.3, iz);
      im.group.rotation.x = -0.6;
      dynamicGroup.add(im.group);
      injuredNpc = { x: ix, z: iz, picked: false, model: im };
    }

    // Spawn enemies (Level 7 & 9)
    activeLevel.enemies.forEach(function (ed) {
      var em = world.createCharacter({
        shirt: ed.shirt, pants: 0x1c1d21, topi: ed.isBoss ? 0xa82430 : 0x222222,
        scale: ed.isBoss ? 1.22 : 1.04
      });
      em.group.position.set(ed.x, 0, ed.z);
      dynamicGroup.add(em.group);
      // Floating HP bar above enemy
      var hpBg = new THREE.Mesh(new THREE.BoxGeometry(1.1, 0.14, 0.06), new THREE.MeshBasicMaterial({ color: 0x220000 }));
      hpBg.position.set(0, 2.55, 0);
      em.group.add(hpBg);
      var hpFill = new THREE.Mesh(new THREE.BoxGeometry(1.06, 0.1, 0.08), new THREE.MeshBasicMaterial({ color: 0xe63946 }));
      hpFill.position.set(0, 2.55, 0);
      em.group.add(hpFill);
      activeEnemies.push({
        id: ed.id, x: ed.x, z: ed.z, yaw: 0,
        hp: ed.hp, maxHp: ed.maxHp, isBoss: ed.isBoss,
        alive: true, atkCd: 1.0, hurtTimer: 0, walkCycle: 0,
        model: em, hpFill: hpFill
      });
    });

    // Refresh supplies generously so player is never stuck
    inventory.seeds = Math.max(inventory.seeds, 6);
    inventory.waterCans = Math.max(inventory.waterCans, 5);
    inventory.goatFeed = Math.max(inventory.goatFeed, 6);
    inventory.medkits = Math.max(inventory.medkits, 3);

    timeHour = activeLevel.startTimeHour;
    settings.weatherMode = activeLevel.startWeather;

    // Trigger intro conversation
    var introKey = 'lvl' + num + '_intro';
    if (window.VillageMissions.dialogues[introKey]) {
      setTimeout(function () { sendDialogue(window.VillageMissions.dialogues[introKey]); }, 350);
    }
    pushHud(true);
  }

  function advanceObjective(id, amount) {
    if (!activeLevel || levelCompletedFlag) return false;
    var inc = amount === undefined ? 1 : amount;
    for (var i = 0; i < activeLevel.objectives.length; i++) {
      var o = activeLevel.objectives[i];
      if (o.id === id && o.current < o.target) {
        o.current = Math.min(o.target, o.current + inc);
        if (o.current >= o.target) {
          score += 50;
          window.VillageAudio.playObjective();
          for (var s = 0; s < 10; s++) {
            spawnParticle(sparkPool, player.x, player.y + 1.8, player.z, (Math.random()-0.5)*3, 2 + Math.random()*3, (Math.random()-0.5)*3, 0.9);
          }
          checkLevelComplete();
        }
        return true;
      }
    }
    return false;
  }

  function isObjDone(id) {
    if (!activeLevel) return false;
    for (var i = 0; i < activeLevel.objectives.length; i++) {
      if (activeLevel.objectives[i].id === id) return activeLevel.objectives[i].current >= activeLevel.objectives[i].target;
    }
    return false;
  }

  function checkLevelComplete() {
    if (!activeLevel || levelCompletedFlag) return;
    var allDone = true;
    for (var i = 0; i < activeLevel.objectives.length; i++) {
      if (activeLevel.objectives[i].current < activeLevel.objectives[i].target) {
        allDone = false; break;
      }
    }
    if (!allDone) return;
    levelCompletedFlag = true;
    var earned = 150 + activeLevel.levelNum * 40;
    score += earned;
    window.VillageAudio.playLevelComplete();

    if (activeLevel.levelNum >= savedHighestLevel && activeLevel.levelNum < 9) {
      savedHighestLevel = activeLevel.levelNum + 1;
    }
    saveLocalMirror();

    if (activeLevel.levelNum === 9) {
      window.VillageAudio.setCelebration(true);
      sendDialogue(window.VillageMissions.dialogues.lvl9_victory);
      setTimeout(function () {
        if (window.AndroidBridge && window.AndroidBridge.onFinalCelebration) {
          window.AndroidBridge.onFinalCelebration(earned);
        }
      }, 1200);
    } else if (window.AndroidBridge && window.AndroidBridge.onLevelComplete) {
      window.AndroidBridge.onLevelComplete(JSON.stringify({
        levelNumber: activeLevel.levelNum,
        scoreEarned: earned,
        wheat: inventory.wheat
      }));
    }
  }

  function saveLocalMirror() {
    try {
      localStorage.setItem('hjk_save_v1', JSON.stringify({
        highestUnlockedLevel: savedHighestLevel,
        score: score,
        level: activeLevel ? activeLevel.levelNum : 1
      }));
    } catch (e) {}
  }

  function collides(nx, nz, radius) {
    if (nx < -77 || nx > 77 || nz < -75 || nz > 75) return true;
    for (var i = 0; i < world.colliders.length; i++) {
      var c = world.colliders[i];
      if (nx + radius > c.minX && nx - radius < c.maxX && nz + radius > c.minZ && nz - radius < c.maxZ) {
        return true;
      }
    }
    return false;
  }

  function syncVehicleMeshes() {
    var b = world.vehicles.bike;
    b.group.position.set(b.x, 0, b.z); b.group.rotation.y = b.yaw;
    var h = world.vehicles.horse;
    h.group.position.set(h.x, 0, h.z); h.group.rotation.y = h.yaw;
    var t = world.vehicles.tractor;
    t.group.position.set(t.x, 0, t.z); t.group.rotation.y = t.yaw;
  }

  function dist2D(ax, az, bx, bz) {
    var dx = ax - bx, dz = az - bz;
    return Math.sqrt(dx * dx + dz * dz);
  }

  // Context-sensitive interaction detector
  function computeInteraction() {
    if (player.down) return null;
    var px = player.x, pz = player.z;
    var lv = activeLevel ? activeLevel.levelNum : 1;

    // While riding a vehicle, check delivery / rescue actions first!
    if (player.vehicle !== 'foot') {
      if (player.vehicle === 'tractor' && lv === 4 && dist2D(px, pz, 13, 15) < 6.5) {
        if (isObjDone('harvest_wheat') || inventory.wheat >= 1) {
          return { type: 'deliver_grain', en: 'Deliver Wheat Sacks', sd: 'ڪڻڪ جو اناج لاهيو' };
        }
      }
      if ((lv === 6 || lv === 8) && injuredNpc && !injuredNpc.picked && dist2D(px, pz, injuredNpc.x, injuredNpc.z) < 5.0) {
        return { type: 'pickup_injured', en: 'Pick Up Injured Villager', sd: 'زخمي کي سواريءَ تي کڻو' };
      }
      if (player.carryingPassenger && dist2D(px, pz, 28, 20) < 6.5) {
        return { type: 'deliver_injured', en: 'Drop Off at Hospital', sd: 'اسپتال ۾ پهچايو' };
      }
      return { type: 'dismount', en: 'Dismount', sd: 'هيٺ لهو' };
    }

    // Return missing goat to farm pen
    if (player.carryingGoat && dist2D(px, pz, -46, -38) < 7.0) {
      return { type: 'drop_goat', en: 'Place Goat in Pen', sd: 'ٻڪري واڙي ۾ ڇڏيو' };
    }
    // Pick up missing goat
    if (lv === 3 && !player.carryingGoat && world.missingGoatModel.group.visible &&
      dist2D(px, pz, world.missingGoatModel.group.position.x, world.missingGoatModel.group.position.z) < 3.6) {
      return { type: 'catch_goat', en: 'Rescue Baby Goat', sd: 'ننڍڙي ٻڪري کڻو' };
    }

    // Level 8 medicine crate
    if (world.medCrate.visible && dist2D(px, pz, 12, 17.5) < 3.2) {
      return { type: 'grab_meds', en: 'Take Medicine Crate', sd: 'دوائن جو دٻو کڻو' };
    }

    // Pick up / deliver injured villager on foot too
    if ((lv === 6 || lv === 8) && injuredNpc && !injuredNpc.picked && dist2D(px, pz, injuredNpc.x, injuredNpc.z) < 3.6) {
      return { type: 'pickup_injured', en: 'Help & Carry Villager', sd: 'زخمي کي کڻو' };
    }
    if (player.carryingPassenger && dist2D(px, pz, 28, 20) < 5.5) {
      return { type: 'deliver_injured', en: 'Admit to Hospital', sd: 'اسپتال ۾ داخل ڪريو' };
    }

    // Hospital beds (treat patients in Level 8)
    for (var bi = 0; bi < world.hospitalBeds.length; bi++) {
      var bed = world.hospitalBeds[bi];
      if (!bed.treated && dist2D(px, pz, bed.x, bed.z) < 3.0) {
        return { type: 'treat_bed', target: bed, en: 'Treat Patient', sd: 'مريض جو علاج ڪريو' };
      }
    }

    // Ahmed Kalhoro Library interactive book pedestal
    if (dist2D(px, pz, 0, -35.8) < 3.2) {
      return { type: 'open_library', en: 'Read Library Books', sd: 'لائبريري جا ڪتاب پڙهو' };
    }

    // Goat farm interactive stations
    if (dist2D(px, pz, -50.2, -40) < 3.5) {
      return { type: 'feed_goat', en: 'Feed Goats', sd: 'ٻڪرين کي چارو ڏيو' };
    }
    if (dist2D(px, pz, -41.8, -40) < 3.5) {
      return { type: 'water_goat', en: 'Give Goats Water', sd: 'ٻڪرين کي پاڻي ڏيو' };
    }
    if (dist2D(px, pz, -46, -45.5) < 3.2) {
      return { type: 'milk_goat', en: 'Collect Fresh Milk', sd: 'تازو کير گڏ ڪريو' };
    }

    // Nearby NPCs
    for (var ni = 0; ni < npcs.length; ni++) {
      var n = npcs[ni];
      if (dist2D(px, pz, n.x, n.z) < 3.1) {
        return { type: 'talk', target: n, en: 'Talk to ' + n.nameEn, sd: n.nameSd + ' سان ڳالهايو' };
      }
    }

    // Vehicles
    if (dist2D(px, pz, world.vehicles.bike.x, world.vehicles.bike.z) < 3.0) {
      return { type: 'mount_bike', en: 'Ride Motorcycle', sd: 'موٽر سائيڪل هلايو' };
    }
    if (dist2D(px, pz, world.vehicles.horse.x, world.vehicles.horse.z) < 3.3) {
      return { type: 'mount_horse', en: 'Ride Sindhi Horse', sd: 'گهوڙي تي چڙهو' };
    }
    if (dist2D(px, pz, world.vehicles.tractor.x, world.vehicles.tractor.z) < 4.0) {
      return { type: 'mount_tractor', en: 'Drive Tractor', sd: 'ٽريڪٽر هلايو' };
    }

    // Interactive Wheat Farming Plots
    for (var pi = 0; pi < world.farmPlots.length; pi++) {
      var fp = world.farmPlots[pi];
      if (dist2D(px, pz, fp.x, fp.z) < 3.8) {
        if (fp.state === 'bare' || fp.state === 'harvested') {
          return { type: 'plant', target: fp, en: 'Plant Wheat Seeds', sd: 'ڪڻڪ جو ٻج پوکيو' };
        }
        if (fp.state === 'seeded') {
          return { type: 'water_plot', target: fp, en: 'Water Crop Plot', sd: 'فصل کي پاڻي ڏيو' };
        }
        if (fp.state === 'ripe') {
          return { type: 'harvest', target: fp, en: 'Harvest Golden Wheat', sd: 'سونهري ڪڻڪ لڻو' };
        }
        if (fp.state === 'watered') {
          return { type: 'water_plot', target: fp, en: 'Growing... (Water)', sd: 'فصل وڌي رهيو آهي' };
        }
      }
    }

    // Pet nearby goat
    for (var gi = 0; gi < world.goats.length; gi++) {
      var gt = world.goats[gi].model.group.position;
      if (dist2D(px, pz, gt.x, gt.z) < 2.2) {
        return { type: 'feed_goat', en: 'Feed Goat', sd: 'ٻڪريءَ کي کارايو' };
      }
    }

    // Grain drop-off on foot
    if (lv === 4 && inventory.wheat > 0 && dist2D(px, pz, 13, 15) < 4.5) {
      return { type: 'deliver_grain', en: 'Deliver Wheat', sd: 'ڪڻڪ جمع ڪرايو' };
    }

    return null;
  }

  function performInteract() {
    window.VillageAudio.unlock();
    if (paused || dialogueOpen || player.down) return;
    var act = currentInteract || computeInteraction();
    if (!act) return;
    var lv = activeLevel ? activeLevel.levelNum : 1;

    if (act.type === 'dismount') {
      player.vehicle = 'foot';
      player.x += Math.cos(player.yaw) * 1.8;
      player.z -= Math.sin(player.yaw) * 1.8;
      window.VillageAudio.updateEngine('foot', 0);
      showToast('Dismounted', 'توهان هيٺ لهي آيا');
      return;
    }

    if (act.type === 'mount_bike') {
      if (lv < 5 && savedHighestLevel < 5) {
        showToast('Unlocks in Level 5: Bike Adventure!', 'مرحلو 5 ۾ موٽر سائيڪل کلندي!');
        return;
      }
      player.vehicle = 'bike';
      player.x = world.vehicles.bike.x; player.z = world.vehicles.bike.z;
      player.yaw = world.vehicles.bike.yaw;
      window.VillageAudio.playHorn();
      advanceObjective('mount_bike', 1);
      showToast('Riding Motorcycle!', 'موٽر سائيڪل سواري شروع!');
      return;
    }

    if (act.type === 'mount_horse') {
      if (lv < 6 && savedHighestLevel < 6) {
        showToast('Unlocks in Level 6: Horse Riding!', 'مرحلو 6 ۾ گهوڙو کلندو!');
        return;
      }
      player.vehicle = 'horse';
      player.x = world.vehicles.horse.x; player.z = world.vehicles.horse.z;
      player.yaw = world.vehicles.horse.yaw;
      window.VillageAudio.playHorse();
      advanceObjective('mount_horse', 1);
      showToast('Riding Sindhi Horse!', 'سنڌي گهوڙي تي سواري شروع!');
      return;
    }

    if (act.type === 'mount_tractor') {
      if (lv < 4 && savedHighestLevel < 4) {
        showToast('Unlocks in Level 4: Agriculture Adventure!', 'مرحلو 4 ۾ ٽريڪٽر کلندو!');
        return;
      }
      player.vehicle = 'tractor';
      player.x = world.vehicles.tractor.x; player.z = world.vehicles.tractor.z;
      player.yaw = world.vehicles.tractor.yaw;
      world.vehicles.tractor.grain.visible = inventory.wheat > 0;
      window.VillageAudio.playHorn();
      showToast('Driving Village Tractor!', 'ٽريڪٽر هلائڻ شروع!');
      return;
    }

    if (act.type === 'open_library') {
      window.VillageAudio.playPickup();
      advanceObjective('read_book', 1);
      if (window.AndroidBridge && window.AndroidBridge.onOpenLibrary) {
        window.AndroidBridge.onOpenLibrary();
      }
      return;
    }

    if (act.type === 'feed_goat') {
      window.VillageAudio.playGoat();
      inventory.goatFeed = Math.max(0, inventory.goatFeed - 1);
      score += 15;
      showToast('Fed the Kamori goats!', 'ٻڪرين کي چارو ڏنو ويو!');
      advanceObjective('feed_goats', 1);
      advanceObjective('final_goat', 1);
      return;
    }

    if (act.type === 'water_goat') {
      window.VillageAudio.playWater();
      world.troughWater.scale.y = 1.6;
      score += 20;
      showToast('Filled water trough!', 'پاڻيءَ جو حوض ڀرجي ويو!');
      advanceObjective('water_goats', 1);
      return;
    }

    if (act.type === 'milk_goat') {
      window.VillageAudio.playPickup();
      inventory.milk += 1;
      score += 25;
      showToast('Collected fresh milk (+1)!', 'تازو کير گڏ ڪيو ويو (+1)!');
      advanceObjective('collect_milk', 1);
      return;
    }

    if (act.type === 'catch_goat') {
      window.VillageAudio.playGoat();
      player.carryingGoat = true;
      world.missingGoatModel.group.visible = false;
      sendDialogue(window.VillageMissions.dialogues.lvl3_found_goat);
      showToast('Bring the baby goat back to the farm!', 'ننڍڙي ٻڪري واپس واڙي تي کڻي وڃو!');
      return;
    }

    if (act.type === 'drop_goat') {
      window.VillageAudio.playGoat();
      player.carryingGoat = false;
      world.missingGoatModel.group.position.set(-46, 0, -41);
      world.missingGoatModel.group.visible = true;
      advanceObjective('rescue_goat', 1);
      showToast('Baby goat safely returned!', 'ننڍڙي ٻڪري سلامت واپس پهتي!');
      return;
    }

    if (act.type === 'plant') {
      var fp = act.target;
      fp.state = 'seeded';
      fp.refresh();
      window.VillageAudio.playHarvest();
      score += 15;
      advanceObjective('plant_wheat', 1);
      showToast('Planted wheat seeds!', 'ڪڻڪ جو ٻج پوکيو ويو!');
      return;
    }

    if (act.type === 'water_plot') {
      var wp = act.target;
      if (wp.state === 'seeded') {
        wp.state = 'watered';
        wp.growTimer = 5.0;
        wp.refresh();
        window.VillageAudio.playWater();
        score += 15;
        advanceObjective('water_wheat', 1);
        showToast('Irrigated plot — ripening soon!', 'ٻنيءَ کي پاڻي ڏنو ويو — جلد فصل پچندو!');
      } else {
        wp.state = 'ripe';
        wp.refresh();
        window.VillageAudio.playPickup();
        showToast('Wheat is golden and ripe!', 'ڪڻڪ پچي تيار ٿي وئي!');
      }
      return;
    }

    if (act.type === 'harvest') {
      var hp = act.target;
      hp.state = 'harvested';
      hp.refresh();
      inventory.wheat += 2;
      world.vehicles.tractor.grain.visible = true;
      window.VillageAudio.playHarvest();
      score += 25;
      advanceObjective('harvest_wheat', 1);
      advanceObjective('final_harvest', 1);
      showToast('Harvested golden wheat (+2)!', 'سونهري ڪڻڪ لڻي ورتي (+2)!');
      return;
    }

    if (act.type === 'deliver_grain') {
      window.VillageAudio.playPickup();
      world.vehicles.tractor.grain.visible = false;
      score += 60;
      advanceObjective('deliver_grain', 1);
      showToast('Grain delivered to the Bazaar!', 'اناج بازار پهچايو ويو!');
      return;
    }

    if (act.type === 'grab_meds') {
      world.medCrate.visible = false;
      player.hasMeds = true;
      inventory.medkits += 2;
      window.VillageAudio.playPickup();
      advanceObjective('grab_meds', 1);
      showToast('Picked up emergency medicine!', 'هنگامي دوائون کڻي ورتيون!');
      return;
    }

    if (act.type === 'pickup_injured') {
      injuredNpc.picked = true;
      injuredNpc.model.group.visible = false;
      player.carryingPassenger = true;
      passengerMesh.group.visible = true;
      window.VillageAudio.playPickup();
      if (lv === 6) {
        sendDialogue(window.VillageMissions.dialogues.lvl6_rescued);
        advanceObjective('pickup_injured', 1);
      } else {
        advanceObjective('pickup_patient', 1);
      }
      showToast('Take them to the Village Hospital!', 'انهن کي اسپتال پهچايو!');
      return;
    }

    if (act.type === 'deliver_injured') {
      player.carryingPassenger = false;
      passengerMesh.group.visible = false;
      window.VillageAudio.playObjective();
      advanceObjective('deliver_injured', 1);
      advanceObjective('deliver_patient', 1);
      showToast('Patient arrived safely at Hospital!', 'مريض سلامت اسپتال پهچي ويو!');
      return;
    }

    if (act.type === 'treat_bed') {
      act.target.treated = true;
      window.VillageAudio.playPickup();
      score += 30;
      advanceObjective('treat_patients', 1);
      showToast('Patient treated & resting!', 'مريض جو علاج مڪمل ٿيو!');
      return;
    }

    if (act.type === 'talk') {
      var npc = act.target;
      // Face Ahmed
      npc.yaw = Math.atan2(player.x - npc.x, player.z - npc.z);
      npc.model.group.rotation.y = npc.yaw;

      if (lv === 1 && npc.id === 'ali') {
        sendDialogue(window.VillageMissions.dialogues.lvl1_ali);
        advanceObjective('talk_ali', 1);
      } else if (lv === 1 && npc.id === 'aamir') {
        sendDialogue(window.VillageMissions.dialogues.lvl1_aamir);
        advanceObjective('talk_aamir', 1);
      } else if (lv === 1 && npc.id === 'ashan') {
        sendDialogue(window.VillageMissions.dialogues.lvl1_ashan);
        advanceObjective('talk_ashan', 1);
      } else if (lv === 1 && npc.id === 'villager') {
        sendDialogue(window.VillageMissions.dialogues.lvl1_help);
        advanceObjective('help_villager', 1);
      } else if (lv === 2 && npc.id === 'nazeer') {
        sendDialogue(window.VillageMissions.dialogues.lvl2_nazeer);
        advanceObjective('visit_nazeer', 1);
      } else if (lv === 2 && npc.id === 'azeez') {
        sendDialogue(window.VillageMissions.dialogues.lvl2_azeez);
        advanceObjective('visit_azeez', 1);
      } else if (lv === 2 && npc.id === 'umar') {
        sendDialogue(window.VillageMissions.dialogues.lvl2_umar);
        advanceObjective('visit_umar', 1);
      } else if (lv === 3 && npc.id === 'baag') {
        sendDialogue(window.VillageMissions.dialogues.lvl3_intro);
        advanceObjective('talk_baag', 1);
      } else if (lv === 7 && (npc.id === 'ali' || npc.id === 'aamir')) {
        if (isObjDone('defeat_raiders')) {
          sendDialogue([{
            clipId: 'l7_win', speakerId: 'ali', speakerEn: 'Ali', speakerSd: 'علي',
            textEn: 'Well fought, Ahmed! The village bazaar is safe thanks to you!',
            textSd: 'شاباش احمد! تنهنجي همت سان اسان جو بازار ۽ ڳوٺ محفوظ رهيو!'
          }]);
          advanceObjective('check_ali', 1);
        } else {
          sendDialogue(window.VillageMissions.dialogues.lvl7_intro);
        }
      } else if (lv === 8 && npc.id === 'doctor') {
        sendDialogue(window.VillageMissions.dialogues.lvl8_intro);
        advanceObjective('talk_doctor', 1);
      } else if (lv === 9 && npc.id === 'doctor') {
        sendDialogue([{
          clipId: 'l9_doc', speakerId: 'doctor', speakerEn: 'Dr. Saleem', speakerSd: 'ڊاڪٽر سليم',
          textEn: 'Thank you for bringing the festival first-aid kit, Ahmed!',
          textSd: 'جشن لاءِ دوائون آڻڻ جي وڏي مهرباني احمد!'
        }]);
        advanceObjective('final_meds', 1);
      } else if (lv === 9 && (npc.id === 'ali' || npc.id === 'aamir' || npc.id === 'ashan')) {
        if (isObjDone('final_harvest') && isObjDone('final_goat') && isObjDone('final_meds') && isObjDone('final_boss')) {
          advanceObjective('final_gather', 1);
        } else {
          sendDialogue([{
            clipId: 'l9_wait', speakerId: npc.id, speakerEn: npc.nameEn, speakerSd: npc.nameSd,
            textEn: 'Finish helping the whole village first — then the grand celebration begins!',
            textSd: 'پهرين سڄي ڳوٺ جا ڪم مڪمل ڪر، پوءِ وڏو جشن ملهائينداسين!'
          }]);
        }
      } else {
        // Authentic casual village greeting anytime!
        var greetings = {
          ali: ['Yes Ahmed, let us go!', 'ها احمد، هلون ٿا.'],
          aamir: ['Ahmed, the crop in the field is ready.', 'احمد، ٻنيءَ ۾ فصل تيار ٿي ويو آهي.'],
          ashan: ['Today we are going for a motorcycle ride!', 'اڄ موٽر سائيڪل تي گهمڻ هلون ٿا!'],
          nazeer: ['Peace be upon you, Ahmed. My courtyard is always open.', 'سلام احمد! منهنجو گهر هميشه کليل آهي.'],
          azeez: ['Our village is proud of you, Ahmed Kalhoro!', 'اسان جي ڳوٺ کي تو تي فخر آهي، احمد!'],
          umar: ['Good to see you on the street, brother!', 'توهان کي ڏسي خوشي ٿي، ادا!'],
          baag: ['The goats love fresh water and fodder!', 'ٻڪرين کي تازو پاڻي ۽ چارو ڏاڍو پسند آهي!'],
          doctor: ['Stay healthy, Ahmed! Visit anytime if you need rest.', 'صحت جو خيال رک احمد! مان توهان جي صحت بحال ڪري ڇڏي.'],
          villager: ['Brother, thank you for watching over our village!', 'ادا، ڳوٺ جو خيال رکڻ جي مهرباني!']
        };
        if (npc.id === 'doctor') player.health = player.maxHealth;
        var g = greetings[npc.id] || ['Salam Ahmed!', 'سلام احمد!'];
        sendDialogue([{
          clipId: 'greet_' + npc.id, speakerId: npc.id,
          speakerEn: npc.nameEn, speakerSd: npc.nameSd,
          textEn: g[0], textSd: g[1]
        }]);
      }
    }
  }

  function performAttack(kind) {
    window.VillageAudio.unlock();
    if (paused || dialogueOpen || player.down || player.vehicle !== 'foot') return;
    if (player.attackTimer > 0.05) return;
    var cost = kind === 'kick' ? 16 : 10;
    if (player.stamina < cost) {
      showToast('Low stamina!', 'طاقت گهٽ آهي!');
      return;
    }
    player.stamina = Math.max(0, player.stamina - cost);
    player.attackType = kind;
    player.attackTimer = kind === 'kick' ? 0.42 : 0.30;
    player.attackHitDone = false;
    player.blocking = false;
  }

  function performJump() {
    window.VillageAudio.unlock();
    if (paused || dialogueOpen || player.down) return;
    if (player.vehicle === 'foot' && player.y <= 0.02) {
      player.vy = 6.8;
      window.VillageAudio.playJump();
    } else if (player.vehicle === 'bike' || player.vehicle === 'tractor') {
      window.VillageAudio.playHorn();
    } else if (player.vehicle === 'horse' && player.y <= 0.02) {
      player.vy = 6.2;
      window.VillageAudio.playHorse();
    }
  }

  // Day/Night atmosphere color interpolation
  var cDay = new THREE.Color(0x6fbbe8), cSunset = new THREE.Color(0xe67e4d), cNight = new THREE.Color(0x0b1526);
  var cFogDay = new THREE.Color(0xcde2ee), cFogSun = new THREE.Color(0xdf9467), cFogNight = new THREE.Color(0x121e33);
  var cRain = new THREE.Color(0x526575);

  function updateAtmosphere(dt) {
    if (settings.dayNightCycle && !paused) {
      timeHour = (timeHour + dt * 0.09) % 24;
    }
    var angle = ((timeHour - 6) / 24) * Math.PI * 2;
    var sy = Math.sin(angle);
    var sx = Math.cos(angle);
    dirLight.position.set(sx * 75, Math.max(12, sy * 85), 36);
    sunSphere.position.set(sx * 115, sy * 95, -55);
    sunSphere.visible = sy > -0.15;

    var isNight = sy < 0.08;
    var sky = new THREE.Color();
    var fog = new THREE.Color();
    if (sy >= 0.38) {
      sky.copy(cDay); fog.copy(cFogDay);
      dirLight.intensity = 1.25; hemiLight.intensity = 0.85;
      dirLight.color.setHex(0xfff5db);
    } else if (sy >= -0.05) {
      var t = (sy + 0.05) / 0.43;
      sky.lerpColors(cSunset, cDay, t);
      fog.lerpColors(cFogSun, cFogDay, t);
      dirLight.intensity = 0.55 + t * 0.7;
      hemiLight.intensity = 0.45 + t * 0.4;
      dirLight.color.setHex(0xffb570);
      sunSphere.material.color.setHex(0xff9b42);
    } else {
      var nt = Math.min(1, (-sy - 0.05) / 0.35);
      sky.lerpColors(cSunset, cNight, nt);
      fog.lerpColors(cFogSun, cFogNight, nt);
      dirLight.intensity = 0.32;
      hemiLight.intensity = 0.28;
      dirLight.color.setHex(0x9bb7e8);
    }
    if (settings.weatherMode === 'rain') {
      sky.lerpColors(sky, cRain, 0.55);
      fog.lerpColors(fog, cRain, 0.65);
    }
    scene.background.copy(sky);
    if (scene.fog) scene.fog.color.copy(fog);

    // Glow windows & lanterns at dusk/night
    var glow = (isNight || (activeLevel && activeLevel.levelNum === 9)) ? 0.9 : 0.0;
    for (var wi = 0; wi < world.windowMats.length; wi++) {
      world.windowMats[wi].emissiveIntensity = glow;
    }
    for (var li = 0; li < world.lanterns.length; li++) {
      world.lanterns[li].mat.color.setHex(glow > 0 ? 0xffd166 : 0xb8a580);
      if (world.lanterns[li].light) world.lanterns[li].light.intensity = glow * 1.4;
    }

    // Weather particles around player
    var wm = settings.weatherMode;
    weatherPool.pts.visible = wm !== 'clear';
    if (wm !== 'clear') {
      weatherPool.pts.material.color.setHex(wm === 'rain' ? 0xd2ecff : 0xdbb782);
      weatherPool.pts.material.size = wm === 'rain' ? 0.32 : 0.44;
      var arr = weatherPool.pos;
      for (var i = 0; i < weatherPool.count; i++) {
        var ix = i * 3;
        if (arr[ix + 1] < 0 || Math.abs(arr[ix] - player.x) > 28 || Math.abs(arr[ix + 2] - player.z) > 28) {
          arr[ix] = player.x + (Math.random() - 0.5) * 46;
          arr[ix + 1] = 2 + Math.random() * 18;
          arr[ix + 2] = player.z + (Math.random() - 0.5) * 46;
        }
        if (wm === 'rain') {
          arr[ix + 1] -= 22 * dt;
          arr[ix] += 1.5 * dt;
        } else {
          arr[ix] += 7.5 * dt;
          arr[ix + 1] += Math.sin(timeHour * 40 + i) * 0.4 * dt;
          arr[ix + 2] += 2.2 * dt;
        }
      }
      weatherPool.attr.needsUpdate = true;
    }
  }

  function updateZone() {
    var x = player.x, z = player.z;
    if (dist2D(x, z, 0, -36) < 9.5) return ['Ahmed Kalhoro Library', 'احمد ڪلهوڙو لائبريري'];
    if (dist2D(x, z, 34, 20) < 9.5) return ['Village Hospital', 'ڳوٺ جي اسپتال'];
    if (dist2D(x, z, -46, -42) < 12) return ["Baag Wapari's Goat Farm", 'باغ واپاريءَ جو واڙو'];
    if (dist2D(x, z, -28, -18) < 10) return ["Nazeer's House", 'نذير جو گهر'];
    if (dist2D(x, z, 28, -19) < 10) return ["Azeez's House", 'عزيز جو گهر'];
    if (dist2D(x, z, -33, 18) < 10) return ["Umar's House", 'عمر جو گهر'];
    if (x > 58) return ['Sindh Countryside', 'سنڌ جي ٻهراڙي'];
    if (x > 4 && z > 32) return ['Wheat Fields', 'ڪڻڪ جون ٻنيون'];
    if (x < -16 && z > 38) return ['Rice Paddies', 'چانورن جون ٻنيون'];
    if (dist2D(x, z, 0, 20) < 16) return ['Village Bazaar', 'ڳوٺ جو بازار'];
    if (dist2D(x, z, 0, 0) < 13) return ['Village Square (Otaq)', 'ڳوٺ جو چوڪ (اوطاق)'];
    return ['Haji Jawan Kalhoro', 'حاجي جوان ڪلهوڙو'];
  }

  function getActiveTargetPoint() {
    if (!activeLevel) return null;
    var lv = activeLevel.levelNum;
    if (player.carryingGoat) return { x: -46, z: -38 };
    if (player.carryingPassenger) return { x: 28, z: 20 };
    if ((lv === 5 || lv === 6) && activeLevel.checkpoints.length > 0) {
      for (var c = 0; c < activeLevel.checkpoints.length; c++) {
        if (!activeLevel.checkpoints[c].done) {
          if (lv === 5 && player.vehicle !== 'bike') return { x: world.vehicles.bike.x, z: world.vehicles.bike.z };
          if (lv === 6 && player.vehicle !== 'horse') return { x: world.vehicles.horse.x, z: world.vehicles.horse.z };
          return { x: activeLevel.checkpoints[c].x, z: activeLevel.checkpoints[c].z };
        }
      }
    }
    if (lv === 7 || (lv === 9 && isObjDone('final_harvest') && isObjDone('final_goat') && isObjDone('final_meds') && !isObjDone('final_boss'))) {
      for (var e = 0; e < activeEnemies.length; e++) {
        if (activeEnemies[e].alive) return { x: activeEnemies[e].x, z: activeEnemies[e].z };
      }
    }
    for (var i = 0; i < activeLevel.objectives.length; i++) {
      var o = activeLevel.objectives[i];
      if (o.current < o.target) {
        if (o.id === 'deliver_grain' && player.vehicle !== 'tractor') {
          return { x: world.vehicles.tractor.x, z: world.vehicles.tractor.z };
        }
        return { x: o.x, z: o.z };
      }
    }
    return null;
  }

  // Main animation tick
  var lastTime = performance.now();
  var hudTimer = 0;
  var elapsed = 0;
  var goatBleatTimer = 4.5;

  function tick(now) {
    requestAnimationFrame(tick);
    var dt = Math.min(0.05, (now - lastTime) / 1000);
    lastTime = now;
    elapsed += dt;

    updateAtmosphere(dt);

    // Subtle palm sway & canal ripple
    for (var pi = 0; pi < world.animPalms.length; pi++) {
      var ap = world.animPalms[pi];
      var sway = settings.weatherMode === 'breeze' ? 0.14 : 0.045;
      ap.crown.rotation.z = Math.sin(elapsed * 1.4 + ap.phase) * sway;
      ap.crown.rotation.x = Math.cos(elapsed * 1.1 + ap.phase) * sway * 0.6;
    }
    if (textures.water && textures.water.offset) {
      textures.water.offset.y = (elapsed * 0.18) % 1;
    }

    // Rotate checkpoint rings
    for (var ri = 0; ri < checkpointMeshes.length; ri++) {
      if (checkpointMeshes[ri].visible) {
        checkpointMeshes[ri].rotation.y += dt * 1.8;
      }
    }

    // Update growing crops
    for (var fi = 0; fi < world.farmPlots.length; fi++) {
      var fp = world.farmPlots[fi];
      if (fp.state === 'watered') {
        fp.growTimer -= dt;
        if (fp.growTimer <= 0) {
          fp.state = 'ripe';
          fp.refresh();
        }
      }
    }

    // Animate Kamori goats
    goatBleatTimer -= dt;
    for (var gi = 0; gi < world.goats.length; gi++) {
      var gt = world.goats[gi];
      gt.timer -= dt;
      if (gt.timer <= 0) {
        gt.moving = !gt.moving;
        gt.timer = 1.6 + Math.random() * 2.8;
        gt.angle = Math.random() * Math.PI * 2;
      }
      if (gt.moving) {
        var ngx = gt.model.group.position.x + Math.sin(gt.angle) * 0.85 * dt;
        var ngz = gt.model.group.position.z + Math.cos(gt.angle) * 0.85 * dt;
        if (ngx > -53.5 && ngx < -38.5 && ngz > -47.5 && ngz < -36.5) {
          gt.model.group.position.x = ngx;
          gt.model.group.position.z = ngz;
        } else {
          gt.angle += Math.PI * 0.7;
        }
        gt.model.group.rotation.y = gt.angle;
        var gSwing = Math.sin(elapsed * 7 + gi) * 0.35;
        gt.model.legs[0].rotation.x = gSwing;
        gt.model.legs[3].rotation.x = gSwing;
        gt.model.legs[1].rotation.x = -gSwing;
        gt.model.legs[2].rotation.x = -gSwing;
      } else {
        gt.model.neck.rotation.x = 0.25 + Math.sin(elapsed * 3.5 + gi) * 0.22;
      }
    }
    if (goatBleatTimer <= 0) {
      goatBleatTimer = 5.5 + Math.random() * 5;
      if (!paused && dist2D(player.x, player.z, -46, -42) < 22) {
        window.VillageAudio.playGoat();
      }
    }

    // Ambient NPC idle breathing
    for (var ni = 0; ni < npcs.length; ni++) {
      var n = npcs[ni];
      n.model.head.rotation.y = Math.sin(elapsed * 0.8 + ni * 1.7) * 0.22;
      n.model.group.position.set(n.x, Math.abs(Math.sin(elapsed * 2 + ni)) * 0.03, n.z);
    }

    // Festive fireworks sparks in Level 9
    if (activeLevel && activeLevel.levelNum === 9 && Math.random() < 0.08) {
      var fx = (Math.random() - 0.5) * 16, fz = (Math.random() - 0.5) * 16;
      for (var k = 0; k < 4; k++) {
        spawnParticle(sparkPool, fx, 5 + Math.random() * 4, fz, (Math.random()-0.5)*4, 2 + Math.random()*3, (Math.random()-0.5)*4, 1.1);
      }
    }

    // Movement & gameplay physics when active
    if (!paused && !dialogueOpen && !player.down) {
      // Combine touch joystick + keyboard
      var ix = touchInput.x;
      var iy = touchInput.y;
      if (keys['KeyW'] || keys['ArrowUp']) iy += 1;
      if (keys['KeyS'] || keys['ArrowDown']) iy -= 1;
      if (keys['KeyA'] || keys['ArrowLeft']) ix -= 1;
      if (keys['KeyD'] || keys['ArrowRight']) ix += 1;
      var mag = Math.sqrt(ix * ix + iy * iy);
      if (mag > 1) { ix /= mag; iy /= mag; mag = 1; }
      var wantsRun = touchInput.run || keys['ShiftLeft'] || keys['ShiftRight'];
      player.blocking = (touchInput.block || keys['KeyB']) && player.vehicle === 'foot' && player.attackTimer <= 0;

      if (player.vehicle === 'foot') {
        var running = wantsRun && mag > 0.15 && player.stamina > 3 && !player.blocking;
        var spd = player.blocking ? 2.2 : (running ? 9.6 : 5.4);
        if (running) {
          player.stamina = Math.max(0, player.stamina - 14 * dt);
        } else {
          player.stamina = Math.min(player.maxStamina, player.stamina + 18 * dt);
        }

        if (mag > 0.08 && player.attackTimer <= 0.12) {
          // Camera-relative movement direction
          var fwdX = -Math.sin(camYaw), fwdZ = -Math.cos(camYaw);
          var rightX = Math.cos(camYaw), rightZ = -Math.sin(camYaw);
          var mx = fwdX * iy + rightX * ix;
          var mz = fwdZ * iy + rightZ * ix;
          var ml = Math.sqrt(mx * mx + mz * mz) || 1;
          mx /= ml; mz /= ml;

          var nx = player.x + mx * spd * mag * dt;
          var nz = player.z + mz * spd * mag * dt;
          if (!collides(nx, player.z, 0.55)) player.x = nx;
          if (!collides(player.x, nz, 0.55)) player.z = nz;

          // Smooth turn Ahmed to face travel direction
          var targetYaw = Math.atan2(mx, mz);
          var diff = targetYaw - player.yaw;
          while (diff > Math.PI) diff -= Math.PI * 2;
          while (diff < -Math.PI) diff += Math.PI * 2;
          player.yaw += diff * Math.min(1, dt * 12);

          player.walkCycle += dt * (running ? 13 : 8.5) * mag;
          player.stepTimer -= dt;
          if (player.stepTimer <= 0 && player.y <= 0.05) {
            player.stepTimer = running ? 0.28 : 0.42;
            window.VillageAudio.playStep(running);
            if (running) {
              spawnParticle(dustPool, player.x, 0.15, player.z, (Math.random()-0.5)*0.8, 0.7, (Math.random()-0.5)*0.8, 0.55);
            }
          }
          if (running && activeLevel && activeLevel.levelNum === 1) {
            player.sprintDist += spd * mag * dt;
            if (player.sprintDist >= 1) {
              var whole = Math.floor(player.sprintDist);
              player.sprintDist -= whole;
              advanceObjective('sprint_test', whole);
            }
          }
        } else {
          player.walkCycle *= 0.85;
        }

        // Animate Ahmed's limbs
        var sw = Math.sin(player.walkCycle) * (mag > 0.1 ? (running ? 0.85 : 0.55) : 0);
        ahmedModel.leftLeg.rotation.x = sw;
        ahmedModel.rightLeg.rotation.x = -sw;
        ahmedModel.leftArm.rotation.x = -sw * 0.8;
        ahmedModel.rightArm.rotation.x = sw * 0.8;
        ahmedModel.torso.rotation.x = running ? 0.16 : 0;

        if (player.blocking) {
          ahmedModel.leftArm.rotation.x = -1.25;
          ahmedModel.rightArm.rotation.x = -1.25;
        }
        if (player.attackTimer > 0) {
          player.attackTimer -= dt;
          if (player.attackType === 'punch') {
            ahmedModel.rightArm.rotation.x = -1.75;
            ahmedModel.torso.rotation.y = -0.35;
          } else {
            ahmedModel.rightLeg.rotation.x = -1.45;
            ahmedModel.torso.rotation.x = -0.2;
          }
          if (!player.attackHitDone && player.attackTimer < 0.2) {
            player.attackHitDone = true;
            resolvePlayerHit(player.attackType);
          }
        } else {
          ahmedModel.torso.rotation.y = 0;
        }

        // Jump gravity
        if (player.y > 0 || player.vy > 0) {
          player.y += player.vy * dt;
          player.vy -= 18 * dt;
          if (player.y < 0) { player.y = 0; player.vy = 0; }
        }
        ahmedModel.group.position.set(player.x, player.y, player.z);
        ahmedModel.group.rotation.y = player.yaw;
        window.VillageAudio.updateEngine('foot', 0);
      } else {
        // Vehicle / Horse riding controls
        var veh = world.vehicles[player.vehicle];
        var maxSpd = player.vehicle === 'bike' ? (wantsRun ? 23 : 16.5) :
                     player.vehicle === 'horse' ? (wantsRun ? 18 : 12.5) : 10.5;
        var accel = player.vehicle === 'bike' ? 22 : (player.vehicle === 'horse' ? 18 : 12);
        var turnRate = player.vehicle === 'tractor' ? 1.85 : 2.55;

        if (Math.abs(iy) > 0.08) {
          veh.speed += iy * accel * dt;
        } else {
          veh.speed *= Math.max(0, 1 - 3.2 * dt);
        }
        veh.speed = Math.max(-maxSpd * 0.45, Math.min(maxSpd, veh.speed));

        if (Math.abs(ix) > 0.08 && Math.abs(veh.speed) > 0.4) {
          var dirSign = veh.speed >= 0 ? 1 : -1;
          veh.yaw -= ix * turnRate * dt * dirSign;
        } else if (Math.abs(ix) > 0.25 && player.vehicle === 'horse') {
          veh.yaw -= ix * 1.6 * dt;
        }

        var vnx = veh.x + Math.sin(veh.yaw) * veh.speed * dt;
        var vnz = veh.z + Math.cos(veh.yaw) * veh.speed * dt;
        var rad = player.vehicle === 'tractor' ? 1.55 : 0.9;
        if (!collides(vnx, veh.z, rad)) veh.x = vnx; else veh.speed *= -0.25;
        if (!collides(veh.x, vnz, rad)) veh.z = vnz; else veh.speed *= -0.25;

        player.x = veh.x; player.z = veh.z; player.yaw = veh.yaw;
        if (player.vehicle === 'horse' && (player.y > 0 || player.vy > 0)) {
          player.y += player.vy * dt;
          player.vy -= 17 * dt;
          if (player.y < 0) { player.y = 0; player.vy = 0; }
        } else {
          player.y = 0;
        }
        syncVehicleMeshes();
        if (player.vehicle === 'horse') veh.group.position.y = player.y;

        // Seat Ahmed on vehicle/horse
        var seatY = player.vehicle === 'horse' ? 1.52 + player.y : (player.vehicle === 'tractor' ? 1.48 : 0.78);
        var seatBack = player.vehicle === 'tractor' ? -0.65 : -0.22;
        ahmedModel.group.position.set(
          veh.x + Math.sin(veh.yaw) * seatBack,
          seatY - 0.52,
          veh.z + Math.cos(veh.yaw) * seatBack
        );
        ahmedModel.group.rotation.y = veh.yaw;
        ahmedModel.leftLeg.rotation.x = -0.8;
        ahmedModel.rightLeg.rotation.x = -0.8;
        ahmedModel.leftArm.rotation.x = -0.85;
        ahmedModel.rightArm.rotation.x = -0.85;

        // Dust trail & engine / hoof audio
        var absSpd = Math.abs(veh.speed);
        if (absSpd > 3.5 && Math.random() < 0.45) {
          spawnParticle(dustPool, veh.x - Math.sin(veh.yaw)*1.1, 0.2, veh.z - Math.cos(veh.yaw)*1.1, (Math.random()-0.5)*1.2, 0.8, (Math.random()-0.5)*1.2, 0.55);
        }
        if (player.vehicle === 'bike') {
          veh.fWheel.rotation.x += veh.speed * dt * 2.2;
          veh.rWheel.rotation.x += veh.speed * dt * 2.2;
          window.VillageAudio.updateEngine('bike', absSpd / 23);
        } else if (player.vehicle === 'tractor') {
          veh.wheels.forEach(function (w) { w.rotation.x += veh.speed * dt * 1.4; });
          window.VillageAudio.updateEngine('tractor', absSpd / 11);
        } else if (player.vehicle === 'horse') {
          window.VillageAudio.updateEngine('foot', 0);
          var gSw = Math.sin(elapsed * (5 + absSpd * 0.7)) * Math.min(0.85, absSpd * 0.08);
          veh.legs[0].rotation.x = gSw; veh.legs[1].rotation.x = gSw * 0.85;
          veh.legs[2].rotation.x = -gSw; veh.legs[3].rotation.x = -gSw * 0.85;
          veh.neck.rotation.x = Math.sin(elapsed * 8) * Math.min(0.18, absSpd * 0.015);
          if (absSpd > 2.5) {
            player.stepTimer -= dt;
            if (player.stepTimer <= 0 && player.y <= 0.05) {
              player.stepTimer = Math.max(0.18, 0.45 - absSpd * 0.015);
              window.VillageAudio.playHoof();
            }
          }
        }

        // Gently follow behind vehicle
        var targetCamYaw = veh.yaw + Math.PI;
        var cdiff = targetCamYaw - camYaw;
        while (cdiff > Math.PI) cdiff -= Math.PI * 2;
        while (cdiff < -Math.PI) cdiff += Math.PI * 2;
        if (absSpd > 2.0) camYaw += cdiff * Math.min(1, dt * 2.2);

        // Check Level 5 road obstacles
        for (var oi = 0; oi < obstacleMeshes.length; oi++) {
          var ob = obstacleMeshes[oi];
          if (ob.hitCd > 0) { ob.hitCd -= dt; continue; }
          if (dist2D(veh.x, veh.z, ob.x, ob.z) < 1.35) {
            ob.hitCd = 1.5;
            veh.speed *= 0.35;
            window.VillageAudio.playBlock();
            showToast('Watch the road cone!', 'رڪاوٽ کان بچي هلايو!');
          }
        }
      }

      // Carried passenger follows behind Ahmed
      if (player.carryingPassenger) {
        var py = player.vehicle === 'horse' ? 1.1 : (player.vehicle === 'bike' ? 0.35 : 0.2);
        passengerMesh.group.position.set(
          player.x - Math.sin(player.yaw) * 0.9,
          py,
          player.z - Math.cos(player.yaw) * 0.9
        );
        passengerMesh.group.rotation.y = player.yaw;
      }

      // Checkpoints progression (Level 5 bike / Level 6 horse)
      if (activeLevel && activeLevel.checkpoints.length > 0) {
        var reqVeh = activeLevel.levelNum === 5 ? 'bike' : 'horse';
        for (var ci = 0; ci < activeLevel.checkpoints.length; ci++) {
          var cp = activeLevel.checkpoints[ci];
          if (!cp.done) {
            if (player.vehicle === reqVeh && dist2D(player.x, player.z, cp.x, cp.z) < 4.4) {
              cp.done = true;
              checkpointMeshes[ci].visible = false;
              if (ci + 1 < checkpointMeshes.length) {
                checkpointMeshes[ci + 1].material.color.setHex(0xffd166);
              }
              window.VillageAudio.playPickup();
              score += 35;
              advanceObjective(activeLevel.levelNum === 5 ? 'bike_rings' : 'horse_rings', 1);
              showToast('Checkpoint ' + (ci + 1) + ' cleared!', 'چيڪ پوائنٽ ' + (ci + 1) + ' پار ٿيو!');
            }
            break;
          }
        }
      }

      // Update enemy AI (Levels 7 & 9)
      updateEnemies(dt);
    }

    // Hurt flash recovery
    if (player.hurtTimer > 0) {
      player.hurtTimer -= dt;
      ahmedModel.shirtMat.color.setHex(player.hurtTimer > 0 ? 0xff6b6b : ahmedModel.origShirt);
    }

    // Update particles
    updatePool(dustPool, dt, 0.3);
    updatePool(sparkPool, dt, -5.5);

    // Update glowing objective waypoint beacon
    var tgt = getActiveTargetPoint();
    if (tgt && !levelCompletedFlag) {
      world.beaconGroup.visible = true;
      world.beaconGroup.position.set(tgt.x, 0, tgt.z);
      var pulse = 1 + Math.sin(elapsed * 4.5) * 0.16;
      world.beaconRing.scale.set(pulse, pulse, 1);
    } else {
      world.beaconGroup.visible = false;
    }

    // Smooth third-person camera behind Ahmed
    var camDist = cameraMode === 0 ? 5.6 : (cameraMode === 1 ? 8.6 : 12.2);
    if (player.vehicle !== 'foot') camDist += 2.2;
    var camHeight = Math.sin(camPitch) * camDist + 1.8;
    var horizDist = Math.cos(camPitch) * camDist;
    var desiredCam = new THREE.Vector3(
      player.x + Math.sin(camYaw) * horizDist,
      Math.max(1.5, player.y + camHeight),
      player.z + Math.cos(camYaw) * horizDist
    );
    camSmoothPos.lerp(desiredCam, Math.min(1, dt * 8));
    camera.position.copy(camSmoothPos);

    var desiredLook = new THREE.Vector3(player.x, player.y + 1.75, player.z);
    camLookPos.lerp(desiredLook, Math.min(1, dt * 11));
    camera.lookAt(camLookPos);

    // Toast timer
    if (toast.timer > 0) {
      toast.timer -= dt;
      if (toast.timer <= 0) { toast.en = ''; toast.sd = ''; }
    }

    currentInteract = computeInteraction();
    renderer.render(scene, camera);

    hudTimer += dt;
    if (hudTimer >= 0.08) {
      hudTimer = 0;
      pushHud(false);
    }
  }

  function resolvePlayerHit(kind) {
    var dmg = kind === 'kick' ? 28 : 18;
    var range = kind === 'kick' ? 3.2 : 2.6;
    var hitAny = false;
    for (var i = 0; i < activeEnemies.length; i++) {
      var e = activeEnemies[i];
      if (!e.alive) continue;
      if (dist2D(player.x, player.z, e.x, e.z) <= range) {
        hitAny = true;
        e.hp -= dmg;
        e.hurtTimer = 0.22;
        var ka = Math.atan2(e.x - player.x, e.z - player.z);
        e.x += Math.sin(ka) * (kind === 'kick' ? 1.6 : 0.9);
        e.z += Math.cos(ka) * (kind === 'kick' ? 1.6 : 0.9);
        for (var s = 0; s < 6; s++) {
          spawnParticle(sparkPool, e.x, 1.4, e.z, (Math.random()-0.5)*3, 1.5+Math.random()*2, (Math.random()-0.5)*3, 0.45);
        }
        if (e.hp <= 0) {
          e.alive = false;
          e.model.group.visible = false;
          score += e.isBoss ? 120 : 45;
          showToast(e.isBoss ? 'Bandit Chief defeated!' : 'Raider defeated!', e.isBoss ? 'ڌاڙيل سردار کي شڪست ملي!' : 'ڌاڙيل شڪست کائي ڀڳو!');
          advanceObjective('defeat_raiders', 1);
          advanceObjective('final_boss', 1);
        } else {
          var ratio = Math.max(0.05, e.hp / e.maxHp);
          e.hpFill.scale.x = ratio;
        }
      }
    }
    if (kind === 'kick') window.VillageAudio.playKick(hitAny);
    else window.VillageAudio.playPunch(hitAny);
  }

  function updateEnemies(dt) {
    for (var i = 0; i < activeEnemies.length; i++) {
      var e = activeEnemies[i];
      if (!e.alive) continue;
      if (e.hurtTimer > 0) {
        e.hurtTimer -= dt;
        e.model.shirtMat.color.setHex(e.hurtTimer > 0 ? 0xff8fa3 : e.model.origShirt);
      }
      var d = dist2D(e.x, e.z, player.x, player.z);
      var aggro = e.isBoss ? 22 : 18;
      if (d < aggro && d > 1.85) {
        var a = Math.atan2(player.x - e.x, player.z - e.z);
        var es = e.isBoss ? 3.8 : 3.3;
        var enx = e.x + Math.sin(a) * es * dt;
        var enz = e.z + Math.cos(a) * es * dt;
        if (!collides(enx, e.z, 0.55)) e.x = enx;
        if (!collides(e.x, enz, 0.55)) e.z = enz;
        e.yaw = a;
        e.walkCycle += dt * 7;
        var sw = Math.sin(e.walkCycle) * 0.55;
        e.model.leftLeg.rotation.x = sw; e.model.rightLeg.rotation.x = -sw;
        e.model.leftArm.rotation.x = -sw; e.model.rightArm.rotation.x = sw;
      } else if (d <= 2.15) {
        e.atkCd -= dt;
        e.yaw = Math.atan2(player.x - e.x, player.z - e.z);
        if (e.atkCd <= 0) {
          e.atkCd = e.isBoss ? 1.25 : 1.55;
          e.model.rightArm.rotation.x = -1.6;
          var raw = e.isBoss ? 14 : 9;
          var dmg = player.blocking ? Math.round(raw * 0.2) : raw;
          if (player.blocking) {
            window.VillageAudio.playBlock();
            showToast('Blocked!', 'حملو روڪيو ويو!');
          } else {
            window.VillageAudio.playPunch(true);
            player.hurtTimer = 0.2;
          }
          player.health = Math.max(0, player.health - dmg);
          if (player.health <= 0) {
            player.down = true;
            window.VillageAudio.updateEngine('foot', 0);
          }
        }
      }
      e.model.group.position.set(e.x, 0, e.z);
      e.model.group.rotation.y = e.yaw;
    }
  }

  function updatePool(pool, dt, gravity) {
    var dirty = false;
    for (var i = 0; i < pool.count; i++) {
      if (pool.life[i] > 0) {
        pool.life[i] -= dt;
        var v = pool.vel[i];
        pool.pos[i*3] += v[0] * dt;
        pool.pos[i*3+1] += v[1] * dt;
        pool.pos[i*3+2] += v[2] * dt;
        v[1] += gravity * dt;
        if (pool.life[i] <= 0) pool.pos[i*3+1] = -999;
        dirty = true;
      }
    }
    if (dirty) pool.attr.needsUpdate = true;
  }

  function pushHud(force) {
    if (!window.AndroidBridge || !window.AndroidBridge.onHudUpdate) return;
    var zone = updateZone();
    var tgt = getActiveTargetPoint();
    var tAngle = null, tDist = null;
    if (tgt) {
      tDist = Math.round(dist2D(player.x, player.z, tgt.x, tgt.z));
      var worldAngle = Math.atan2(tgt.x - player.x, -(tgt.z - player.z));
      tAngle = worldAngle + camYaw;
    }
    var spd = 0;
    if (player.vehicle !== 'foot') spd = Math.round(Math.abs(world.vehicles[player.vehicle].speed) * 3.1);

    var blips = [
      { x: -28, z: -18, t: 'landmark', l: 'N' },
      { x: 28, z: -20, t: 'landmark', l: 'A' },
      { x: -34, z: 18, t: 'landmark', l: 'U' },
      { x: 0, z: -36, t: 'landmark', l: 'L' },
      { x: 34, z: 20, t: 'landmark', l: 'H' },
      { x: -46, z: -42, t: 'landmark', l: 'G' },
      { x: world.vehicles.bike.x, z: world.vehicles.bike.z, t: 'vehicle', l: 'B' },
      { x: world.vehicles.horse.x, z: world.vehicles.horse.z, t: 'vehicle', l: 'R' },
      { x: world.vehicles.tractor.x, z: world.vehicles.tractor.z, t: 'vehicle', l: 'T' }
    ];
    for (var ei = 0; ei < activeEnemies.length; ei++) {
      if (activeEnemies[ei].alive) blips.push({ x: activeEnemies[ei].x, z: activeEnemies[ei].z, t: 'enemy', l: '!' });
    }
    if (tgt) blips.push({ x: tgt.x, z: tgt.z, t: 'target', l: '*' });

    var payload = {
      lv: activeLevel ? activeLevel.levelNum : 1,
      hp: Math.round(player.health),
      st: Math.round(player.stamina),
      px: +player.x.toFixed(1),
      pz: +player.z.toFixed(1),
      py: +player.yaw.toFixed(2),
      cy: +camYaw.toFixed(2),
      spd: spd,
      veh: player.vehicle,
      pass: player.carryingPassenger,
      goat: player.carryingGoat,
      hr: +timeHour.toFixed(1),
      w: settings.weatherMode,
      ze: zone[0], zs: zone[1],
      ie: currentInteract ? currentInteract.en : '',
      is: currentInteract ? currentInteract.sd : '',
      it: currentInteract ? currentInteract.type : '',
      blk: player.blocking,
      rm: window.__RENDERER_MODE__ || 'WebGL',
      objs: activeLevel ? activeLevel.objectives.map(function (o) {
        return { id: o.id, le: o.labelEn, ls: o.labelSd, c: o.current, t: o.target };
      }) : [],
      ta: tAngle !== null ? +tAngle.toFixed(2) : null,
      td: tDist,
      blips: blips,
      inv: inventory,
      sc: score,
      te: toast.en, ts: toast.sd,
      dn: player.down
    };
    window.AndroidBridge.onHudUpdate(JSON.stringify(payload));
  }

  // Desktop Keyboard + Mouse/Pointer camera drag
  window.addEventListener('keydown', function (e) {
    keys[e.code] = true;
    if (e.code === 'Space') performJump();
    if (e.code === 'KeyE') performInteract();
    if (e.code === 'KeyF') performAttack('punch');
    if (e.code === 'KeyK') performAttack('kick');
    if (e.code === 'KeyC') cameraMode = (cameraMode + 1) % 3;
  });
  window.addEventListener('keyup', function (e) { keys[e.code] = false; });

  var dragging = false, lastPX = 0, lastPY = 0;
  renderer.domElement.addEventListener('pointerdown', function (e) {
    window.VillageAudio.unlock();
    dragging = true; lastPX = e.clientX; lastPY = e.clientY;
  });
  window.addEventListener('pointermove', function (e) {
    if (!dragging) return;
    var dx = e.clientX - lastPX, dy = e.clientY - lastPY;
    lastPX = e.clientX; lastPY = e.clientY;
    camYaw -= dx * 0.0065;
    camPitch = Math.max(0.14, Math.min(0.82, camPitch + dy * 0.0045));
  });
  window.addEventListener('pointerup', function () { dragging = false; });
  window.addEventListener('resize', function () {
    var w = window.innerWidth, h = Math.max(1, window.innerHeight);
    camera.aspect = w / h;
    camera.updateProjectionMatrix();
    renderer.setSize(w, h);
  });

  // Public bridge invoked by Jetpack Compose UI
  window.GameBridge = {
    loadLevel: function (n) { loadLevel(n); },
    setInput: function (x, y, run) {
      touchInput.x = x; touchInput.y = y; touchInput.run = !!run;
    },
    setBlock: function (b) { touchInput.block = !!b; },
    rotateCamera: function (dx, dy) {
      camYaw -= dx * 0.0065;
      camPitch = Math.max(0.14, Math.min(0.82, camPitch + dy * 0.0045));
    },
    cycleCamera: function () { cameraMode = (cameraMode + 1) % 3; },
    cycleTimeOfDay: function () {
      timeHour = (timeHour + 4) % 24;
      pushHud(true);
    },
    cycleWeather: function () {
      var list = ['clear', 'breeze', 'rain'];
      var idx = (list.indexOf(settings.weatherMode) + 1) % list.length;
      settings.weatherMode = list[idx];
      pushHud(true);
    },
    jump: function () { performJump(); },
    interact: function () { performInteract(); },
    punch: function () { performAttack('punch'); },
    kick: function () { performAttack('kick'); },
    horn: function () { window.VillageAudio.playHorn(); },
    useMedkit: function () {
      if (inventory.medkits > 0 && player.health < player.maxHealth) {
        inventory.medkits--;
        player.health = Math.min(player.maxHealth, player.health + 45);
        window.VillageAudio.playPickup();
        showToast('Used First Aid (+45 HP)', 'دوا استعمال ڪئي (+45 صحت)');
      }
    },
    setPaused: function (p) {
      paused = !!p;
      if (paused) window.VillageAudio.updateEngine('foot', 0);
    },
    setDialogueOpen: function (d) { dialogueOpen = !!d; },
    setLanguage: function (code) { currentLang = code; },
    setHighestUnlocked: function (h) { savedHighestLevel = Math.max(savedHighestLevel, h | 0); saveLocalMirror(); },
    setCelebration: function (c) { window.VillageAudio.setCelebration(!!c); },
    playVoiceCadence: function (speakerId, syllables) {
      window.VillageAudio.playVoiceCadence(speakerId, syllables);
    },
    applySettings: function (jsonStr) {
      try {
        var s = typeof jsonStr === 'string' ? JSON.parse(jsonStr) : jsonStr;
        Object.assign(settings, s);
        window.VillageAudio.updateSettings(settings);
        var pr = settings.graphicsQuality === 'low' ? 0.85 : (settings.graphicsQuality === 'high' ? Math.min(window.devicePixelRatio || 1, 2) : 1.25);
        renderer.setPixelRatio(pr);
        renderer.setSize(window.innerWidth, window.innerHeight);
      } catch (e) {}
    },
    syncProgress: function (jsonStr) {
      try {
        localStorage.setItem('hjk_save_v1', jsonStr);
        var p = JSON.parse(jsonStr);
        if (p.highestUnlockedLevel) savedHighestLevel = p.highestUnlockedLevel;
        if (typeof p.heroScore === 'number') score = p.heroScore;
      } catch (e) {}
    }
  };

  // Notify Android host & start loop
  if (window.AndroidBridge && window.AndroidBridge.onGameReady) {
    window.AndroidBridge.onGameReady(window.__RENDERER_MODE__ || 'WebGL');
  } else {
    loadLevel(1);
  }
  requestAnimationFrame(tick);
})();
