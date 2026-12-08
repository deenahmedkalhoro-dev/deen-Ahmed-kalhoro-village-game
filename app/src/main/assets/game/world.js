// Builds the 3D rural Sindhi village HAJI JAWAN KALHORO: 6 iconic landmarks, streets, canal, fields, palms, vehicles, goats & characters
window.VillageWorld = {
  create: function (THREE, scene, tex, quality) {
    var colliders = []; // { minX, maxX, minZ, maxZ }
    var animPalms = [];
    var lanterns = []; // glowing lights/bulbs toggled at dusk/night
    var windowMats = [];
    var celebrationProps = new THREE.Group();
    celebrationProps.visible = false;
    scene.add(celebrationProps);

    var castShadows = quality !== 'low' && !THREE.__isFallback;

    function addCollider(cx, cz, w, d) {
      colliders.push({
        minX: cx - w * 0.5, maxX: cx + w * 0.5,
        minZ: cz - d * 0.5, maxZ: cz + d * 0.5
      });
    }

    function box(w, h, d, mat, x, y, z, shadow, parent) {
      var m = new THREE.Mesh(new THREE.BoxGeometry(w, h, d), mat);
      m.position.set(x || 0, y || 0, z || 0);
      if (shadow && castShadows) { m.castShadow = true; m.receiveShadow = true; }
      (parent || scene).add(m);
      return m;
    }

    // Shared materials
    var mudMat = new THREE.MeshLambertMaterial({ map: tex.mud, color: 0xdfb17b });
    var mudDarkMat = new THREE.MeshLambertMaterial({ color: 0xb9854c });
    var brickMat = new THREE.MeshLambertMaterial({ map: tex.brick, color: 0xd99272 });
    var whiteWallMat = new THREE.MeshLambertMaterial({ color: 0xf4f2eb });
    var libWallMat = new THREE.MeshLambertMaterial({ color: 0xe9e1ce });
    var indigoTrimMat = new THREE.MeshLambertMaterial({ color: 0x163056 });
    var goldMat = new THREE.MeshLambertMaterial({ color: 0xf2b84b });
    var crimsonMat = new THREE.MeshLambertMaterial({ color: 0xa82430 });
    var woodMat = new THREE.MeshLambertMaterial({ color: 0x6b4423 });
    var woodLightMat = new THREE.MeshLambertMaterial({ color: 0x9b6b3a });
    var ajrakMat = new THREE.MeshLambertMaterial({ map: tex.ajrak });
    var thatchMat = new THREE.MeshLambertMaterial({ color: 0xc29e53 });
    var redCrossMat = new THREE.MeshLambertMaterial({ color: 0xd62839 });
    var tealMat = new THREE.MeshLambertMaterial({ color: 0x2a9d8f });

    function makeWinMat() {
      var m = new THREE.MeshLambertMaterial({ color: 0x3b4d63, emissive: 0xffc66d, emissiveIntensity: 0.0 });
      windowMats.push(m);
      return m;
    }
    var winMat = makeWinMat();

    // 1. TERRAIN & ROADS
    var groundMesh = new THREE.Mesh(
      new THREE.PlaneGeometry(240, 240),
      new THREE.MeshLambertMaterial({ map: tex.ground, color: 0xb2a168 })
    );
    groundMesh.rotation.x = -Math.PI / 2;
    groundMesh.receiveShadow = true;
    groundMesh.userData.isGround = true;
    groundMesh.userData.skipFallback = true; // fallback draws smooth horizon ground gradient
    scene.add(groundMesh);

    // Subtle colored ground patches visible in both WebGL and offline 3D
    var roadMat = new THREE.MeshLambertMaterial({ map: tex.road, color: 0xcba877 });
    function roadStrip(w, d, x, z, y) {
      var m = new THREE.Mesh(new THREE.PlaneGeometry(w, d), roadMat);
      m.rotation.x = -Math.PI / 2;
      m.position.set(x, y || 0.03, z);
      m.receiveShadow = true;
      m.userData.isGround = true;
      scene.add(m);
    }
    // Village square plaza
    roadStrip(20, 20, 0, 0, 0.04);
    // Main N-S road
    roadStrip(7, 118, 0, 2, 0.03);
    // Main E-W road
    roadStrip(132, 7, 4, 0, 0.03);
    // Western alley to goat farm & Umar's house
    roadStrip(5, 84, -26, -6, 0.03);
    roadStrip(30, 5, -36, -34, 0.03);
    // Southern farm loop
    roadStrip(66, 5, 6, 31, 0.03);
    // Eastern countryside path across canal
    roadStrip(5, 88, 66, 8, 0.03);

    // Decorative green grass plains under fields/groves
    var grassMat = new THREE.MeshLambertMaterial({ color: 0x5c8b43 });
    function grassPatch(w, d, x, z) {
      var p = new THREE.Mesh(new THREE.PlaneGeometry(w, d), grassMat);
      p.rotation.x = -Math.PI / 2;
      p.position.set(x, 0.015, z);
      p.receiveShadow = true;
      p.userData.isGround = true;
      scene.add(p);
    }
    grassPatch(48, 34, 22, 46);
    grassPatch(26, 98, 70, 8);
    grassPatch(36, 30, -36, 52);

    // 2. IRRIGATION CANAL + BRIDGES
    var waterMat = new THREE.MeshLambertMaterial({
      map: tex.water,
      color: 0x268996,
      transparent: true,
      opacity: 0.92
    });
    var canal = new THREE.Mesh(new THREE.PlaneGeometry(9.5, 190), waterMat);
    canal.rotation.x = -Math.PI / 2;
    canal.position.set(54, 0.06, 0);
    canal.userData.isGround = true;
    scene.add(canal);

    // Canal embankments (gaps at z=0 and z=44 bridges)
    var bankMat = new THREE.MeshLambertMaterial({ color: 0x8d6c45 });
    box(1.4, 0.6, 80, bankMat, 49, 0.25, -45, false);
    box(1.4, 0.6, 34, bankMat, 49, 0.25, 22, false);
    box(1.4, 0.6, 40, bankMat, 49, 0.25, 69, false);
    box(1.4, 0.6, 80, bankMat, 59, 0.25, -45, false);
    box(1.4, 0.6, 34, bankMat, 59, 0.25, 22, false);
    box(1.4, 0.6, 40, bankMat, 59, 0.25, 69, false);

    // Canal water colliders so player uses bridges (gap at z: [-4.5, 4.5] and [40, 48])
    addCollider(54, -46, 8, 82);
    addCollider(54, 22, 8, 35);
    addCollider(54, 68, 8, 40);

    function buildBridge(zPos, width) {
      box(12.5, 0.45, width, woodLightMat, 54, 0.22, zPos, true);
      box(12.5, 0.18, 0.28, woodMat, 54, 1.05, zPos - width * 0.46, true);
      box(12.5, 0.18, 0.28, woodMat, 54, 1.05, zPos + width * 0.46, true);
      for (var bx = 49; bx <= 59; bx += 5) {
        box(0.32, 1.1, 0.32, woodMat, bx, 0.6, zPos - width * 0.46, true);
        box(0.32, 1.1, 0.32, woodMat, bx, 0.6, zPos + width * 0.46, true);
      }
    }
    buildBridge(0, 8.2);
    buildBridge(44, 6.2);

    // Helper: Bilingual building signboard
    function addSign(enTitle, sdTitle, x, y, z, rotY, bg, border, w) {
      var st = tex.makeSign(enTitle, sdTitle, bg, border);
      var sm = new THREE.MeshBasicMaterial({ map: st });
      var sign = new THREE.Mesh(new THREE.BoxGeometry(w || 5.4, 1.5, 0.16), sm);
      sign.position.set(x, y, z);
      sign.rotation.y = rotY || 0;
      scene.add(sign);
    }

    // Helper: Charpoy (traditional Sindhi woven cot)
    function addCharpoy(x, z, rotY) {
      var g = new THREE.Group();
      g.position.set(x, 0, z);
      g.rotation.y = rotY || 0;
      box(2.1, 0.14, 1.05, woodLightMat, 0, 0.46, 0, true, g);
      box(1.9, 0.06, 0.88, ajrakMat, 0, 0.55, 0, false, g);
      var legs = [[-0.95,-0.45],[0.95,-0.45],[-0.95,0.45],[0.95,0.45]];
      for (var i = 0; i < 4; i++) {
        box(0.11, 0.48, 0.11, woodMat, legs[i][0], 0.24, legs[i][1], false, g);
      }
      scene.add(g);
    }

    // Helper: Lantern post (glows warmly at sunset & night)
    function addLantern(x, z, height) {
      var h = height || 3.8;
      box(0.16, h, 0.16, woodMat, x, h * 0.5, z, true);
      box(0.6, 0.12, 0.14, woodMat, x + 0.22, h - 0.1, z, false);
      var bulbMat = new THREE.MeshBasicMaterial({ color: 0xffd175 });
      var bulb = new THREE.Mesh(new THREE.BoxGeometry(0.28, 0.36, 0.28), bulbMat);
      bulb.position.set(x + 0.44, h - 0.34, z);
      scene.add(bulb);
      var light = null;
      if (quality === 'high' && !THREE.__isFallback && lanterns.length < 4) {
        light = new THREE.PointLight(0xffb84d, 0, 14);
        light.position.set(x + 0.44, h - 0.4, z);
        scene.add(light);
      }
      lanterns.push({ mat: bulbMat, light: light });
    }

    // 3. CENTRAL VILLAGE SQUARE / OTAQ
    // Shaded Otaq canopy on NW corner of square
    box(6.2, 0.2, 4.6, ajrakMat, -7.8, 3.1, -6.5, true);
    box(0.22, 3.1, 0.22, woodMat, -10.6, 1.55, -8.5, true);
    box(0.22, 3.1, 0.22, woodMat, -5.0, 1.55, -8.5, true);
    box(0.22, 3.1, 0.22, woodMat, -10.6, 1.55, -4.5, true);
    box(0.22, 3.1, 0.22, woodMat, -5.0, 1.55, -4.5, true);
    addCharpoy(-8.6, -6.5, 0);
    addCharpoy(-6.2, -6.5, Math.PI / 2);

    // Village welcome arch at (0, -11)
    box(0.65, 4.8, 0.65, indigoTrimMat, -4.2, 2.4, -10.5, true);
    box(0.65, 4.8, 0.65, indigoTrimMat, 4.2, 2.4, -10.5, true);
    box(9.6, 0.7, 0.8, crimsonMat, 0, 4.8, -10.5, true);
    addSign('HAJI JAWAN KALHORO', 'حاجي جوان ڪلهوڙو', 0, 5.1, -10.05, 0, '#142642', '#f2b84b', 7.4);

    // Drinking water clay pot stand (Matka)
    box(1.6, 0.65, 0.8, woodMat, 7.6, 0.32, -6.5, true);
    var clayMat = new THREE.MeshLambertMaterial({ color: 0xb55a36 });
    var pot1 = new THREE.Mesh(new THREE.SphereGeometry(0.32, 7, 5), clayMat);
    pot1.position.set(7.25, 0.9, -6.5); scene.add(pot1);
    var pot2 = new THREE.Mesh(new THREE.SphereGeometry(0.32, 7, 5), clayMat);
    pot2.position.set(7.95, 0.9, -6.5); scene.add(pot2);

    addLantern(-9.5, 9.5);
    addLantern(9.5, 9.5);
    addLantern(-9.5, -9.5);
    addLantern(9.5, -9.5);
    addLantern(-22, 16);
    addLantern(24, 16);

    // 4. LOCATION A: NAZEER'S HOUSE (-28, -18) — Traditional courtyard mud house
    box(11, 4.2, 7, mudMat, -28, 2.1, -22, true);
    box(11.4, 0.55, 7.4, mudDarkMat, -28, 4.45, -22, true);
    box(1.8, 2.6, 0.25, woodMat, -28, 1.3, -18.4, false); // main door
    box(1.5, 1.1, 0.2, winMat, -31.2, 2.5, -18.4, false);
    box(1.5, 1.1, 0.2, winMat, -24.8, 2.5, -18.4, false);
    // Low courtyard perimeter wall with open south gate
    box(0.5, 1.8, 10, mudMat, -34.2, 0.9, -15, true);
    box(0.5, 1.8, 10, mudMat, -21.8, 0.9, -15, true);
    box(4.2, 1.8, 0.5, mudMat, -32.2, 0.9, -10, true);
    box(4.2, 1.8, 0.5, mudMat, -23.8, 0.9, -10, true);
    box(0.7, 2.3, 0.7, mudDarkMat, -30.0, 1.15, -10, true);
    box(0.7, 2.3, 0.7, mudDarkMat, -26.0, 1.15, -10, true);
    addCharpoy(-31.2, -14.5, 0.2);
    addCharpoy(-24.8, -15.2, -0.1);
    addSign("NAZEER'S HOUSE", 'نذير جو گهر', -28, 3.6, -18.3, 0, '#5a3921', '#f2b84b', 5.0);
    addCollider(-28, -22, 11.2, 7.2);
    addCollider(-34.2, -15, 0.8, 10);
    addCollider(-21.8, -15, 0.8, 10);

    // 5. LOCATION B: AZEEZ'S HOUSE (28, -20) — Detailed 2-story baked-brick residence
    box(12, 4.4, 8, brickMat, 28, 2.2, -21, true);
    box(9.4, 3.4, 6.2, brickMat, 28, 6.1, -21.8, true);
    box(9.8, 0.45, 6.6, indigoTrimMat, 28, 7.95, -21.8, true);
    // Carved balcony & veranda pillars
    box(12.2, 0.32, 3.2, woodLightMat, 28, 4.35, -15.8, true);
    box(12.2, 0.9, 0.22, woodMat, 28, 4.95, -14.3, true);
    for (var px = 22.8; px <= 33.2; px += 3.46) {
      box(0.38, 4.3, 0.38, whiteWallMat, px, 2.15, -14.5, true);
    }
    box(2.0, 2.8, 0.25, woodMat, 28, 1.4, -16.9, false);
    box(1.6, 1.2, 0.2, winMat, 24.4, 2.6, -16.9, false);
    box(1.6, 1.2, 0.2, winMat, 31.6, 2.6, -16.9, false);
    box(1.6, 1.2, 0.2, winMat, 25.5, 6.2, -18.6, false);
    box(1.6, 1.2, 0.2, winMat, 30.5, 6.2, -18.6, false);
    addSign("AZEEZ'S HOUSE", 'عزيز جو گهر', 28, 3.5, -14.1, 0, '#7b2c20', '#f2b84b', 5.2);
    addCollider(28, -21, 12.2, 8.2);

    // 6. LOCATION C: UMAR'S HOUSE (-34, 18) — Cozy village home by western lane
    box(10, 4.0, 8, mudMat, -35, 2.0, 18, true);
    box(10.5, 0.45, 8.5, terracottaOrCrimson(), -35, 4.2, 18, true);
    box(0.25, 2.5, 1.8, woodMat, -29.9, 1.25, 18, false);
    box(0.2, 1.1, 1.4, winMat, -29.9, 2.4, 15.2, false);
    box(0.2, 1.1, 1.4, winMat, -29.9, 2.4, 20.8, false);
    addCharpoy(-28.3, 15.0, Math.PI / 2);
    addSign("UMAR'S HOUSE", 'عمر جو گهر', -29.8, 3.4, 18, Math.PI / 2, '#6b4423', '#f2b84b', 4.8);
    addCollider(-35, 18, 10.2, 8.2);

    function terracottaOrCrimson() {
      return new THREE.MeshLambertMaterial({ color: 0xb85a3a });
    }

    // Extra ambient village mud/brick houses so the town feels rich & lived-in
    function smallHouse(x, z, w, d, h, isBrick) {
      var m = isBrick ? brickMat : mudMat;
      box(w, h, d, m, x, h * 0.5, z, true);
      box(w + 0.4, 0.35, d + 0.4, mudDarkMat, x, h + 0.17, z, false);
      box(1.3, 2.1, 0.2, woodMat, x, 1.05, z + d * 0.5 + 0.05, false);
      box(1.1, 0.9, 0.2, winMat, x + w * 0.26, h * 0.55, z + d * 0.5 + 0.05, false);
      addCollider(x, z, w + 0.3, d + 0.3);
    }
    smallHouse(-48, -10, 7.5, 6.2, 3.6, false);
    smallHouse(-48, 8, 8.0, 6.5, 3.8, true);
    smallHouse(-18, -36, 7.2, 6.2, 3.7, false);
    smallHouse(18, -38, 7.8, 6.2, 3.8, true);
    smallHouse(41, -36, 7.0, 6.0, 3.5, false);

    // 7. LOCATION D: AHMED KALHORO LIBRARY (0, -36) — Walk-in open-front building with bookshelves, tables & interactive books!
    var libFloor = new THREE.Mesh(
      new THREE.BoxGeometry(14, 0.22, 11),
      new THREE.MeshLambertMaterial({ color: 0xd8cdb8 })
    );
    libFloor.position.set(0, 0.11, -36);
    libFloor.receiveShadow = true;
    scene.add(libFloor);
    // Ajrak runner carpet inside library
    box(3.4, 0.05, 9.2, ajrakMat, 0, 0.24, -36, false);
    // Back, left, right walls (front open so players walk straight in!)
    box(14, 4.8, 0.5, libWallMat, 0, 2.4, -41.3, true);
    box(0.5, 4.8, 11, libWallMat, -6.8, 2.4, -36, true);
    box(0.5, 4.8, 11, libWallMat, 6.8, 2.4, -36, true);
    // Front colonnade pillars & grand roof dome/parapet
    box(2.6, 4.8, 0.5, libWallMat, -5.5, 2.4, -30.7, true);
    box(2.6, 4.8, 0.5, libWallMat, 5.5, 2.4, -30.7, true);
    box(0.55, 4.8, 0.55, indigoTrimMat, -2.5, 2.4, -30.7, true);
    box(0.55, 4.8, 0.55, indigoTrimMat, 2.5, 2.4, -30.7, true);
    box(14.8, 0.65, 11.8, indigoTrimMat, 0, 5.1, -36, true);
    var libDome = new THREE.Mesh(new THREE.SphereGeometry(2.4, 8, 6), goldMat);
    libDome.position.set(0, 5.5, -36);
    libDome.scale.set(1.1, 0.72, 1.1);
    scene.add(libDome);
    addSign('AHMED KALHORO LIBRARY', 'احمد ڪلهوڙو لائبريري', 0, 4.2, -30.3, 0, '#142642', '#f2b84b', 7.8);

    // Interior bookshelves, reading tables, chairs & glowing book pedestal
    var shelfMat = new THREE.MeshLambertMaterial({ map: tex.bookshelf });
    box(3.2, 3.0, 0.6, shelfMat, -3.6, 1.7, -40.7, false);
    box(3.2, 3.0, 0.6, shelfMat, 0, 1.7, -40.7, false);
    box(3.2, 3.0, 0.6, shelfMat, 3.6, 1.7, -40.7, false);
    box(0.6, 3.0, 3.2, shelfMat, -6.2, 1.7, -36.5, false);
    box(0.6, 3.0, 3.2, shelfMat, 6.2, 1.7, -36.5, false);
    // Reading tables & chairs
    box(2.4, 0.14, 1.3, woodLightMat, -3.8, 0.95, -34.8, false);
    box(0.14, 0.85, 0.14, woodMat, -4.8, 0.5, -34.8, false);
    box(0.14, 0.85, 0.14, woodMat, -2.8, 0.5, -34.8, false);
    box(0.6, 0.55, 0.6, woodMat, -3.8, 0.45, -33.6, false);
    box(2.4, 0.14, 1.3, woodLightMat, 3.8, 0.95, -34.8, false);
    box(0.6, 0.55, 0.6, woodMat, 3.8, 0.45, -33.6, false);
    // Interactive glowing book pedestal in center
    box(1.1, 1.0, 0.9, woodMat, 0, 0.7, -35.8, false);
    var heroBook = box(0.75, 0.18, 0.55, crimsonMat, 0, 1.28, -35.8, false);
    heroBook.rotation.x = 0.25;
    box(0.62, 0.06, 0.46, goldMat, 0, 1.38, -35.8, false);

    addCollider(0, -41.3, 14, 0.9);
    addCollider(-6.8, -36, 0.9, 11);
    addCollider(6.8, -36, 0.9, 11);

    // 8. LOCATION E: VILLAGE HOSPITAL (34, 20) — Walk-in clinic with beds, medical equipment & sign
    box(12, 0.22, 11, new THREE.MeshLambertMaterial({ color: 0xdfe7ea }), 34, 0.11, 20, false);
    box(0.5, 4.6, 11, whiteWallMat, 39.8, 2.3, 20, true); // back (east)
    box(12, 4.6, 0.5, whiteWallMat, 34, 2.3, 14.7, true); // north
    box(12, 4.6, 0.5, whiteWallMat, 34, 2.3, 25.3, true); // south
    // Wide open west doorway so Ahmed can walk right inside!
    box(0.5, 4.6, 2.6, whiteWallMat, 28.2, 2.3, 16.0, true);
    box(0.5, 4.6, 2.6, whiteWallMat, 28.2, 2.3, 24.0, true);
    box(12.6, 0.6, 11.6, tealMat, 34, 4.9, 20, true);
    // Red medical cross emblem above roof
    box(0.3, 1.8, 0.55, redCrossMat, 28.1, 6.0, 20, false);
    box(0.3, 0.55, 1.8, redCrossMat, 28.1, 6.0, 20, false);
    addSign('VILLAGE HOSPITAL', 'ڳوٺ جي اسپتال', 27.9, 3.8, 20, -Math.PI / 2, '#0f4c5c', '#ffffff', 6.4);

    // Interior hospital beds, patients & medical cabinets
    var bedSheetMat = new THREE.MeshLambertMaterial({ color: 0xe6f4f1 });
    var blanketMat = new THREE.MeshLambertMaterial({ color: 0x52b788 });
    var skinMat = new THREE.MeshLambertMaterial({ color: 0xc99268 });
    var hospitalBeds = [];
    [17.4, 22.6].forEach(function (bz, idx) {
      box(2.5, 0.55, 1.25, whiteWallMat, 36.6, 0.45, bz, false);
      box(2.3, 0.18, 1.12, bedSheetMat, 36.6, 0.82, bz, false);
      box(1.4, 0.22, 1.04, blanketMat, 36.2, 0.96, bz, false);
      var pHead = new THREE.Mesh(new THREE.SphereGeometry(0.24, 6, 5), skinMat);
      pHead.position.set(37.45, 1.05, bz);
      scene.add(pHead);
      // IV stand / medical unit
      box(0.08, 1.9, 0.08, new THREE.MeshLambertMaterial({ color: 0xb0bec5 }), 37.8, 1.05, bz + 0.85, false);
      box(0.22, 0.34, 0.14, new THREE.MeshLambertMaterial({ color: 0x90e0ef }), 37.8, 1.8, bz + 0.85, false);
      hospitalBeds.push({ id: 'bed_' + idx, x: 35.2, z: bz, treated: false });
    });
    // Medical cabinet
    box(0.7, 2.2, 2.2, whiteWallMat, 39.2, 1.2, 20, false);
    box(0.1, 0.5, 0.15, redCrossMat, 38.8, 1.7, 20, false);
    box(0.1, 0.15, 0.5, redCrossMat, 38.8, 1.7, 20, false);

    addCollider(39.8, 20, 0.9, 11);
    addCollider(34, 14.7, 12, 0.9);
    addCollider(34, 25.3, 12, 0.9);

    // 9. LOCATION F: BAAG WAPARI'S GOAT FARM (-46, -42)
    var penGround = new THREE.Mesh(
      new THREE.PlaneGeometry(18, 14),
      new THREE.MeshLambertMaterial({ color: 0xa98556 })
    );
    penGround.rotation.x = -Math.PI / 2;
    penGround.position.set(-46, 0.03, -42);
    penGround.userData.isGround = true;
    scene.add(penGround);

    function fenceRun(x1, z1, x2, z2) {
      var dx = x2 - x1, dz = z2 - z1;
      var len = Math.sqrt(dx*dx + dz*dz);
      var ang = Math.atan2(dx, dz);
      var rail = new THREE.Mesh(new THREE.BoxGeometry(0.14, 0.14, len), woodLightMat);
      rail.position.set((x1+x2)/2, 0.95, (z1+z2)/2);
      rail.rotation.y = ang;
      scene.add(rail);
      var rail2 = new THREE.Mesh(new THREE.BoxGeometry(0.14, 0.14, len), woodLightMat);
      rail2.position.set((x1+x2)/2, 0.45, (z1+z2)/2);
      rail2.rotation.y = ang;
      scene.add(rail2);
      var steps = Math.max(2, Math.round(len / 3));
      for (var i = 0; i <= steps; i++) {
        var t = i / steps;
        box(0.22, 1.3, 0.22, woodMat, x1 + dx*t, 0.65, z1 + dz*t, true);
      }
    }
    fenceRun(-55, -49, -37, -49); // north
    fenceRun(-55, -49, -55, -35); // west
    fenceRun(-37, -49, -37, -35); // east
    fenceRun(-55, -35, -49, -35); // south-left (wide gate between -49 and -43)
    fenceRun(-43, -35, -37, -35); // south-right

    // Thatched shade shelter
    box(7.2, 0.28, 4.2, thatchMat, -46, 2.7, -46.4, true);
    box(0.24, 2.7, 0.24, woodMat, -49.2, 1.35, -48.1, true);
    box(0.24, 2.7, 0.24, woodMat, -42.8, 1.35, -48.1, true);
    box(0.24, 2.7, 0.24, woodMat, -49.2, 1.35, -44.6, true);
    box(0.24, 2.7, 0.24, woodMat, -42.8, 1.35, -44.6, true);
    // Sign above goat farm entrance
    box(0.25, 3.5, 0.25, woodMat, -49, 1.75, -35, true);
    box(0.25, 3.5, 0.25, woodMat, -43, 1.75, -35, true);
    addSign("BAAG WAPARI GOAT FARM", 'باغ واپاريءَ جو واڙو', -46, 3.3, -35, 0, '#5a3921', '#f2b84b', 6.4);

    // Feed trough, water trough & milk buckets
    box(2.4, 0.55, 0.9, woodMat, -50.2, 0.28, -40, true);
    var hayVisual = box(2.1, 0.35, 0.72, new THREE.MeshLambertMaterial({ color: 0xd9b44a }), -50.2, 0.62, -40, false);
    box(2.2, 0.55, 0.9, new THREE.MeshLambertMaterial({ color: 0x7d858c }), -41.8, 0.28, -40, true);
    var troughWater = box(1.9, 0.14, 0.7, new THREE.MeshLambertMaterial({ color: 0x3ec1d3 }), -41.8, 0.56, -40, false);
    var milkBucket = new THREE.Mesh(new THREE.CylinderGeometry(0.32, 0.24, 0.55, 8), new THREE.MeshLambertMaterial({ color: 0xdce1e5 }));
    milkBucket.position.set(-46, 0.28, -45.5);
    scene.add(milkBucket);

    addCollider(-46, -49, 18, 0.6);
    addCollider(-55, -42, 0.6, 14);
    addCollider(-37, -42, 0.6, 14);

    // 10. VILLAGE SHOPS / BAZAAR & GRAIN DROP-OFF
    function shopStall(x, z, awningColor, titleEn, titleSd) {
      box(6.4, 3.2, 4.4, mudMat, x, 1.6, z, true);
      var awn = box(6.8, 0.22, 2.8, new THREE.MeshLambertMaterial({ color: awningColor }), x, 2.9, z - 2.6, true);
      awn.rotation.x = 0.2;
      box(0.18, 2.6, 0.18, woodMat, x - 3.0, 1.3, z - 3.6, false);
      box(0.18, 2.6, 0.18, woodMat, x + 3.0, 1.3, z - 3.6, false);
      box(5.6, 0.85, 0.9, woodLightMat, x, 0.42, z - 2.6, true);
      addSign(titleEn, titleSd, x, 3.6, z - 2.1, 0, '#2a1e17', '#f2b84b', 5.0);
      addCollider(x, z, 6.6, 4.6);
    }
    shopStall(-13, 21, 0xa82430, 'CHAI & AJRAK SHOP', 'چانهه ۽ اجرڪ دڪان');
    shopStall(13, 22, 0x28969c, 'GRAIN BAZAAR', 'اناج جو دڪان');
    // Stacked grain sacks beside bazaar
    var sackMat = new THREE.MeshLambertMaterial({ color: 0xd4be92 });
    box(0.9, 0.6, 0.6, sackMat, 10.6, 0.3, 18.8, true);
    box(0.9, 0.6, 0.6, sackMat, 11.7, 0.3, 18.8, true);
    box(0.9, 0.6, 0.6, sackMat, 11.1, 0.85, 18.8, true);

    // Medicine pickup crate (for Level 8 & 9)
    var medCrate = new THREE.Group();
    box(1.0, 0.65, 0.75, whiteWallMat, 0, 0.33, 0, true, medCrate);
    box(0.45, 0.12, 0.14, redCrossMat, 0, 0.68, 0, false, medCrate);
    box(0.14, 0.12, 0.45, redCrossMat, 0, 0.68, 0, false, medCrate);
    medCrate.position.set(12, 0, 17.5);
    medCrate.visible = false;
    scene.add(medCrate);

    // 11. AGRICULTURAL WHEAT PLOTS (6 interactive!) & RICE PADDIES
    var farmPlots = [];
    var soilDryMat = new THREE.MeshLambertMaterial({ color: 0x7d5a34 });
    var soilWetMat = new THREE.MeshLambertMaterial({ color: 0x4b331b });
    var sproutMat = new THREE.MeshLambertMaterial({ color: 0x56ab48 });
    var ripeWheatMat = new THREE.MeshLambertMaterial({ map: tex.wheat, color: 0xe6b83f });

    var plotCoords = [
      { x: 10, z: 38, init: 'bare' },
      { x: 18, z: 38, init: 'bare' },
      { x: 26, z: 38, init: 'ripe' },
      { x: 10, z: 48, init: 'seeded' },
      { x: 18, z: 48, init: 'ripe' },
      { x: 26, z: 48, init: 'ripe' }
    ];
    plotCoords.forEach(function (pc, idx) {
      var pg = new THREE.Group();
      pg.position.set(pc.x, 0, pc.z);
      var soil = new THREE.Mesh(new THREE.BoxGeometry(6.4, 0.16, 6.2), soilDryMat.clone());
      soil.position.y = 0.08;
      soil.receiveShadow = true;
      pg.add(soil);
      // Earthen bund border
      box(6.7, 0.26, 0.28, mudDarkMat, 0, 0.13, -3.15, false, pg);
      box(6.7, 0.26, 0.28, mudDarkMat, 0, 0.13, 3.15, false, pg);

      var cropGroup = new THREE.Group();
      for (var rx = -2.1; rx <= 2.1; rx += 1.4) {
        var row = new THREE.Mesh(new THREE.BoxGeometry(0.95, 1.15, 5.2), ripeWheatMat);
        row.position.set(rx, 0.65, 0);
        cropGroup.add(row);
      }
      pg.add(cropGroup);
      scene.add(pg);

      var plotObj = {
        id: 'plot_' + idx,
        x: pc.x, z: pc.z,
        state: pc.init, // bare | seeded | watered | ripe | harvested
        soil: soil,
        cropGroup: cropGroup,
        growTimer: 0,
        refresh: function () {
          if (this.state === 'bare' || this.state === 'harvested') {
            this.soil.material.color.setHex(0x805d38);
            this.cropGroup.visible = false;
          } else if (this.state === 'seeded') {
            this.soil.material.color.setHex(0x735230);
            this.cropGroup.visible = true;
            this.cropGroup.scale.set(1, 0.22, 1);
            this.cropGroup.children.forEach(function (c) { c.material = sproutMat; });
          } else if (this.state === 'watered') {
            this.soil.material.color.setHex(0x473019);
            this.cropGroup.visible = true;
            this.cropGroup.scale.set(1, 0.55, 1);
            this.cropGroup.children.forEach(function (c) { c.material = sproutMat; });
          } else if (this.state === 'ripe') {
            this.soil.material.color.setHex(0x6b4e2d);
            this.cropGroup.visible = true;
            this.cropGroup.scale.set(1, 1.08, 1);
            this.cropGroup.children.forEach(function (c) { c.material = ripeWheatMat; });
          }
        }
      };
      plotObj.refresh();
      farmPlots.push(plotObj);
    });

    // Rice paddy terraces (SW corner)
    var riceWaterMat = new THREE.MeshLambertMaterial({ color: 0x3b8ea5 });
    var riceShootMat = new THREE.MeshLambertMaterial({ color: 0x62b846 });
    for (var rz = 43; rz <= 56; rz += 6.5) {
      box(12, 0.14, 5.4, riceWaterMat, -28, 0.07, rz, false);
      box(11, 0.35, 0.8, riceShootMat, -28, 0.28, rz - 1.4, false);
      box(11, 0.35, 0.8, riceShootMat, -28, 0.28, rz + 1.4, false);
      box(12, 0.14, 5.4, riceWaterMat, -43, 0.07, rz, false);
      box(11, 0.35, 0.8, riceShootMat, -43, 0.28, rz, false);
    }

    // 12. DATE PALM TREES, NEEM TREES & DISTANT HILLS
    var trunkMat = new THREE.MeshLambertMaterial({ color: 0x7c5534 });
    var frondMat = new THREE.MeshLambertMaterial({ color: 0x3b7a38 });
    var frondLightMat = new THREE.MeshLambertMaterial({ color: 0x4e9643 });
    var dateMat = new THREE.MeshLambertMaterial({ color: 0xc26d1f });

    function addDatePalm(x, z, h, lean) {
      var g = new THREE.Group();
      g.position.set(x, 0, z);
      var segs = 3;
      var curX = 0, curY = 0;
      for (var s = 0; s < segs; s++) {
        var sh = h / segs;
        var rad = 0.36 - s * 0.06;
        var seg = new THREE.Mesh(new THREE.CylinderGeometry(rad * 0.88, rad, sh, 6), trunkMat);
        seg.position.set(curX + lean * 0.18, curY + sh * 0.5, 0);
        seg.rotation.z = -lean * 0.08;
        if (castShadows) seg.castShadow = true;
        g.add(seg);
        curX += lean * 0.35;
        curY += sh * 0.96;
      }
      var crown = new THREE.Group();
      crown.position.set(curX, curY, 0);
      var fCount = quality === 'low' ? 6 : 8;
      for (var f = 0; f < fCount; f++) {
        var a = (f / fCount) * Math.PI * 2;
        var frond = new THREE.Mesh(new THREE.BoxGeometry(0.55, 0.12, 3.1), f % 2 === 0 ? frondMat : frondLightMat);
        frond.position.set(Math.sin(a) * 1.4, 0.1, Math.cos(a) * 1.4);
        frond.rotation.y = a;
        frond.rotation.x = 0.42;
        crown.add(frond);
      }
      var dates = new THREE.Mesh(new THREE.SphereGeometry(0.32, 5, 4), dateMat);
      dates.position.set(0.3, -0.28, 0.2);
      crown.add(dates);
      g.add(crown);
      scene.add(g);
      animPalms.push({ crown: crown, phase: x * 0.3 + z * 0.2 });
    }

    var palmList = [
      [45, -14, 9.5, 0.4], [45, -26, 10.5, -0.3], [45, -40, 8.8, 0.35],
      [45, 10, 9.6, 0.25], [45, 24, 10.2, -0.3], [45, 36, 9.0, 0.3],
      [62, -32, 11, 0.4], [62, -16, 9.2, -0.2], [62, 12, 10.0, 0.35],
      [62, 28, 9.4, -0.35], [62, 50, 10.6, 0.2], [74, -8, 10.4, -0.3],
      [74, 22, 9.8, 0.3], [74, -36, 11.2, 0.25],
      [-14, -14, 8.8, -0.25], [14, -14, 9.4, 0.25],
      [-38, -28, 9.0, 0.3], [-58, -32, 10.2, -0.25], [-58, -50, 9.6, 0.3],
      [-16, -50, 10.0, 0.2], [16, -50, 9.5, -0.2], [0, -52, 11.0, 0.15],
      [-40, 32, 9.2, -0.3], [-16, 36, 9.8, 0.25], [38, 52, 9.6, -0.2],
      [-58, 22, 10.4, 0.3], [-58, 42, 9.4, -0.2]
    ];
    palmList.forEach(function (p) { addDatePalm(p[0], p[1], p[2], p[3]); });

    function addNeemTree(x, z, scale) {
      var g = new THREE.Group();
      g.position.set(x, 0, z);
      var t = new THREE.Mesh(new THREE.CylinderGeometry(0.32 * scale, 0.46 * scale, 2.9 * scale, 6), trunkMat);
      t.position.y = 1.45 * scale;
      if (castShadows) t.castShadow = true;
      g.add(t);
      var c1 = new THREE.Mesh(new THREE.SphereGeometry(2.0 * scale, 7, 5), frondMat);
      c1.position.set(0, 3.6 * scale, 0);
      if (castShadows) c1.castShadow = true;
      g.add(c1);
      var c2 = new THREE.Mesh(new THREE.SphereGeometry(1.4 * scale, 6, 5), frondLightMat);
      c2.position.set(1.0 * scale, 3.2 * scale, 0.6 * scale);
      g.add(c2);
      scene.add(g);
    }
    addNeemTree(-24.2, -13.2, 0.9); // Nazeer's courtyard shade tree!
    addNeemTree(16, -8, 1.05);
    addNeemTree(-18, 10, 1.0);
    addNeemTree(36, -6, 1.1);
    addNeemTree(-20, 40, 1.15);

    // Distant golden-ochre Sindh hills on horizon
    var hillMat = new THREE.MeshLambertMaterial({ color: 0xb08b5a });
    var hillCoords = [
      [-80, -96, 26, 12], [-25, -104, 34, 15], [40, -100, 30, 13], [92, -88, 28, 12],
      [105, -20, 26, 11], [108, 45, 32, 14], [-104, 10, 28, 12], [-96, 75, 30, 13],
      [15, 104, 36, 14]
    ];
    hillCoords.forEach(function (hc) {
      var h = new THREE.Mesh(new THREE.ConeGeometry(hc[2], hc[3], 7), hillMat);
      h.position.set(hc[0], hc[3] * 0.45, hc[1]);
      scene.add(h);
    });

    // Celebration props for Level 9 finale (golden glowing lanterns & Ajrak poles around Village Square)
    for (var ci = 0; ci < 8; ci++) {
      var ca = (ci / 8) * Math.PI * 2;
      var cx = Math.cos(ca) * 9.5, cz = Math.sin(ca) * 9.5;
      box(0.18, 4.2, 0.18, goldMat, cx, 2.1, cz, false, celebrationProps);
      var orb = new THREE.Mesh(
        new THREE.SphereGeometry(0.36, 6, 5),
        new THREE.MeshBasicMaterial({ color: ci % 2 === 0 ? 0xffd166 : 0xef476f })
      );
      orb.position.set(cx, 4.35, cz);
      celebrationProps.add(orb);
    }

    // 13. ARTICULATED HUMANOID CHARACTER BUILDER
    function createCharacter(opts) {
      var g = new THREE.Group();
      var shirtMat = new THREE.MeshLambertMaterial({ color: opts.shirt || 0xf4f1ea });
      var pantsMat = new THREE.MeshLambertMaterial({ color: opts.pants || 0xe7e2d5 });
      var skin = new THREE.MeshLambertMaterial({ color: opts.skin || 0xc68e63 });
      var hairMat = new THREE.MeshLambertMaterial({ color: opts.hair || 0x1e1815 });
      var shoeMat = new THREE.MeshLambertMaterial({ color: 0x3b281c });

      // Legs with hip pivots
      var leftLeg = new THREE.Group(); leftLeg.position.set(-0.18, 0.88, 0);
      box(0.24, 0.78, 0.24, pantsMat, 0, -0.39, 0, true, leftLeg);
      box(0.25, 0.14, 0.34, shoeMat, 0, -0.81, 0.05, false, leftLeg);
      g.add(leftLeg);

      var rightLeg = new THREE.Group(); rightLeg.position.set(0.18, 0.88, 0);
      box(0.24, 0.78, 0.24, pantsMat, 0, -0.39, 0, true, rightLeg);
      box(0.25, 0.14, 0.34, shoeMat, 0, -0.81, 0.05, false, rightLeg);
      g.add(rightLeg);

      // Torso (traditional Sindhi shalwar kameez tunic)
      var torso = new THREE.Group(); torso.position.set(0, 1.25, 0);
      box(0.62, 0.88, 0.36, shirtMat, 0, 0, 0, true, torso);
      // Lower kameez flap
      box(0.64, 0.34, 0.38, shirtMat, 0, -0.45, 0, false, torso);
      // Optional vest / Ajrak shawl
      if (opts.hasAjrak) {
        box(0.68, 0.22, 0.42, ajrakMat, 0, 0.35, 0, false, torso);
        box(0.22, 0.82, 0.42, ajrakMat, -0.22, -0.02, 0, false, torso);
        box(0.22, 0.82, 0.42, ajrakMat, 0.22, -0.02, 0, false, torso);
      } else if (opts.vest) {
        box(0.66, 0.64, 0.39, new THREE.MeshLambertMaterial({ color: opts.vest }), 0, 0.08, 0, false, torso);
      }
      g.add(torso);

      // Arms with shoulder pivots
      var leftArm = new THREE.Group(); leftArm.position.set(-0.42, 1.58, 0);
      box(0.19, 0.66, 0.19, shirtMat, 0, -0.3, 0, true, leftArm);
      box(0.16, 0.16, 0.16, skin, 0, -0.66, 0, false, leftArm);
      g.add(leftArm);

      var rightArm = new THREE.Group(); rightArm.position.set(0.42, 1.58, 0);
      box(0.19, 0.66, 0.19, shirtMat, 0, -0.3, 0, true, rightArm);
      box(0.16, 0.16, 0.16, skin, 0, -0.66, 0, false, rightArm);
      g.add(rightArm);

      // Head + hair / Sindhi topi
      var head = new THREE.Group(); head.position.set(0, 1.96, 0);
      box(0.44, 0.46, 0.44, skin, 0, 0, 0, true, head);
      box(0.46, 0.14, 0.46, hairMat, 0, 0.22, -0.02, false, head);
      // Eyes
      box(0.06, 0.05, 0.04, hairMat, -0.1, 0.04, 0.22, false, head);
      box(0.06, 0.05, 0.04, hairMat, 0.1, 0.04, 0.22, false, head);
      if (opts.topi) {
        box(0.48, 0.2, 0.48, new THREE.MeshLambertMaterial({ color: opts.topi }), 0, 0.3, 0, false, head);
        box(0.49, 0.06, 0.49, goldMat, 0, 0.24, 0, false, head);
      }
      g.add(head);

      // Soft ground contact shadow disc
      var shDisc = new THREE.Mesh(
        new THREE.RingGeometry(0.01, 0.48, 8),
        new THREE.MeshBasicMaterial({ color: 0x1a140d, transparent: true, opacity: 0.28, side: THREE.DoubleSide })
      );
      shDisc.rotation.x = -Math.PI / 2;
      shDisc.position.y = 0.05;
      g.add(shDisc);

      if (opts.scale) g.scale.set(opts.scale, opts.scale, opts.scale);

      return {
        group: g,
        leftLeg: leftLeg, rightLeg: rightLeg,
        leftArm: leftArm, rightArm: rightArm,
        torso: torso, head: head,
        shirtMat: shirtMat,
        origShirt: opts.shirt || 0xf4f1ea
      };
    }

    // 14. ANIMATED KAMORI GOAT BUILDER
    function createGoat(colorHex, scale) {
      var g = new THREE.Group();
      var fur = new THREE.MeshLambertMaterial({ color: colorHex });
      var dark = new THREE.MeshLambertMaterial({ color: 0x3b2a1e });
      box(0.42, 0.42, 0.86, fur, 0, 0.56, 0, true, g);
      var neck = new THREE.Group(); neck.position.set(0, 0.72, 0.36);
      box(0.22, 0.32, 0.22, fur, 0, 0.12, 0.05, false, neck);
      box(0.24, 0.22, 0.36, fur, 0, 0.26, 0.2, false, neck);
      // Long signature Sindhi Kamori drooping ears!
      box(0.07, 0.28, 0.1, dark, -0.15, 0.14, 0.14, false, neck);
      box(0.07, 0.28, 0.1, dark, 0.15, 0.14, 0.14, false, neck);
      // Small horns
      box(0.05, 0.16, 0.05, dark, -0.08, 0.4, 0.12, false, neck);
      box(0.05, 0.16, 0.05, dark, 0.08, 0.4, 0.12, false, neck);
      g.add(neck);

      var legs = [];
      [[-0.14,0.28],[0.14,0.28],[-0.14,-0.28],[0.14,-0.28]].forEach(function (lp) {
        var l = new THREE.Mesh(new THREE.BoxGeometry(0.1, 0.42, 0.1), dark);
        l.position.set(lp[0], 0.21, lp[1]);
        g.add(l);
        legs.push(l);
      });
      var tail = box(0.08, 0.16, 0.08, dark, 0, 0.76, -0.44, false, g);
      tail.rotation.x = -0.6;
      if (scale) g.scale.set(scale, scale, scale);
      scene.add(g);
      return { group: g, neck: neck, legs: legs, tail: tail };
    }

    var goats = [];
    var goatColors = [0xf2ece1, 0x8b4d2b, 0x6b3a1e, 0xe8d9c0, 0x423832, 0xa8643a];
    for (var gi = 0; gi < 6; gi++) {
      var gm = createGoat(goatColors[gi], 0.95 + (gi % 2) * 0.12);
      var gx = -51 + (gi % 3) * 4.8;
      var gz = -43 + Math.floor(gi / 3) * 4.6;
      gm.group.position.set(gx, 0, gz);
      goats.push({
        model: gm,
        homeX: gx, homeZ: gz,
        angle: gi * 1.1,
        timer: Math.random() * 3,
        moving: true,
        isMissing: false
      });
    }
    // Missing baby goat near the canal for Level 3
    var missingGoatModel = createGoat(0xffffff, 0.76);
    missingGoatModel.group.position.set(43, 0, -26);
    missingGoatModel.group.visible = false;

    // 15. VEHICLES & MOUNTS
    // A) Red Classic Motorcycle
    var bikeGroup = new THREE.Group();
    bikeGroup.position.set(8, 0, 6);
    var wheelMat = new THREE.MeshLambertMaterial({ color: 0x1e2024 });
    var chromeMat = new THREE.MeshLambertMaterial({ color: 0xd0d7de });
    var bikeRedMat = new THREE.MeshLambertMaterial({ color: 0xc92a35 });
    var fWheel = new THREE.Mesh(new THREE.CylinderGeometry(0.42, 0.42, 0.18, 10), wheelMat);
    fWheel.rotation.z = Math.PI / 2; fWheel.position.set(0, 0.42, 0.88);
    bikeGroup.add(fWheel);
    var rWheel = new THREE.Mesh(new THREE.CylinderGeometry(0.42, 0.42, 0.2, 10), wheelMat);
    rWheel.rotation.z = Math.PI / 2; rWheel.position.set(0, 0.42, -0.82);
    bikeGroup.add(rWheel);
    box(0.32, 0.36, 1.35, wheelMat, 0, 0.62, 0, true, bikeGroup); // engine block
    box(0.42, 0.32, 0.78, bikeRedMat, 0, 0.98, 0.26, true, bikeGroup); // tank
    box(0.38, 0.16, 0.85, new THREE.MeshLambertMaterial({ color: 0x261c15 }), 0, 0.92, -0.45, true, bikeGroup); // seat
    box(0.12, 0.75, 0.12, chromeMat, 0, 0.88, 0.76, false, bikeGroup); // fork
    box(0.95, 0.08, 0.08, chromeMat, 0, 1.24, 0.68, false, bikeGroup); // handlebars
    var bikeLight = box(0.24, 0.2, 0.18, new THREE.MeshBasicMaterial({ color: 0xfff3b0 }), 0, 1.08, 0.92, false, bikeGroup);
    box(0.1, 0.12, 1.1, chromeMat, 0.24, 0.45, -0.42, false, bikeGroup); // exhaust
    scene.add(bikeGroup);

    // B) Detailed Sindhi Chestnut Horse
    var horseGroup = new THREE.Group();
    horseGroup.position.set(42, 0, -6);
    var horseFur = new THREE.MeshLambertMaterial({ color: 0x7b3f1d });
    var maneMat = new THREE.MeshLambertMaterial({ color: 0x24160d });
    box(0.74, 0.78, 1.95, horseFur, 0, 1.38, 0, true, horseGroup);
    box(0.80, 0.16, 0.82, ajrakMat, 0, 1.78, -0.05, false, horseGroup); // Ajrak saddle blanket!
    var hNeck = new THREE.Group(); hNeck.position.set(0, 1.68, 0.78);
    var nBox = box(0.38, 0.95, 0.44, horseFur, 0, 0.36, 0.22, true, hNeck); nBox.rotation.x = 0.45;
    box(0.12, 0.85, 0.14, maneMat, 0, 0.42, 0.02, false, hNeck);
    var hHead = box(0.34, 0.34, 0.74, horseFur, 0, 0.78, 0.56, true, hNeck); hHead.rotation.x = 0.32;
    box(0.08, 0.18, 0.08, horseFur, -0.11, 1.02, 0.34, false, hNeck);
    box(0.08, 0.18, 0.08, horseFur, 0.11, 1.02, 0.34, false, hNeck);
    horseGroup.add(hNeck);
    var hTail = box(0.14, 0.88, 0.14, maneMat, 0, 1.2, -1.06, false, horseGroup);
    hTail.rotation.x = -0.25;
    var hLegs = [];
    [[-0.24,0.68],[0.24,0.68],[-0.24,-0.68],[0.24,-0.68]].forEach(function (hp) {
      var piv = new THREE.Group(); piv.position.set(hp[0], 1.05, hp[1]);
      box(0.18, 0.96, 0.18, horseFur, 0, -0.48, 0, true, piv);
      box(0.2, 0.14, 0.22, maneMat, 0, -0.98, 0, false, piv);
      horseGroup.add(piv);
      hLegs.push(piv);
    });
    scene.add(horseGroup);

    // C) Green Village Tractor + Grain Trailer
    var tractorGroup = new THREE.Group();
    tractorGroup.position.set(4, 0, 32);
    var tracGreen = new THREE.MeshLambertMaterial({ color: 0x2e7d32 });
    var tracYellow = new THREE.MeshLambertMaterial({ color: 0xf4c430 });
    box(1.5, 1.15, 2.5, tracGreen, 0, 1.25, 0.25, true, tractorGroup); // hood
    box(0.16, 1.1, 0.16, wheelMat, 0.45, 2.2, 0.9, false, tractorGroup); // exhaust pipe
    box(1.6, 0.18, 1.4, tracGreen, 0, 2.75, -0.75, true, tractorGroup); // sun canopy
    box(0.1, 1.4, 0.1, wheelMat, -0.72, 2.0, -0.2, false, tractorGroup);
    box(0.1, 1.4, 0.1, wheelMat, 0.72, 2.0, -0.2, false, tractorGroup);
    box(0.1, 1.4, 0.1, wheelMat, -0.72, 2.0, -1.3, false, tractorGroup);
    box(0.1, 1.4, 0.1, wheelMat, 0.72, 2.0, -1.3, false, tractorGroup);
    var tRearL = new THREE.Mesh(new THREE.CylinderGeometry(0.85, 0.85, 0.42, 10), wheelMat);
    tRearL.rotation.z = Math.PI / 2; tRearL.position.set(-0.98, 0.85, -0.65); tractorGroup.add(tRearL);
    var tRearR = new THREE.Mesh(new THREE.CylinderGeometry(0.85, 0.85, 0.42, 10), wheelMat);
    tRearR.rotation.z = Math.PI / 2; tRearR.position.set(0.98, 0.85, -0.65); tractorGroup.add(tRearR);
    var tFrontL = new THREE.Mesh(new THREE.CylinderGeometry(0.48, 0.48, 0.28, 8), wheelMat);
    tFrontL.rotation.z = Math.PI / 2; tFrontL.position.set(-0.82, 0.48, 1.15); tractorGroup.add(tFrontL);
    var tFrontR = new THREE.Mesh(new THREE.CylinderGeometry(0.48, 0.48, 0.28, 8), wheelMat);
    tFrontR.rotation.z = Math.PI / 2; tFrontR.position.set(0.82, 0.48, 1.15); tractorGroup.add(tFrontR);
    // Hitch & Grain Trailer
    box(0.24, 0.16, 1.0, wheelMat, 0, 0.65, -1.75, false, tractorGroup);
    box(2.0, 0.72, 2.4, new THREE.MeshLambertMaterial({ color: 0x8c4a27 }), 0, 0.95, -3.35, true, tractorGroup);
    var trailerGrain = box(1.75, 0.55, 2.1, ripeWheatMat, 0, 1.4, -3.35, false, tractorGroup);
    trailerGrain.visible = false;
    var twL = new THREE.Mesh(new THREE.CylinderGeometry(0.48, 0.48, 0.26, 8), wheelMat);
    twL.rotation.z = Math.PI / 2; twL.position.set(-1.12, 0.48, -3.35); tractorGroup.add(twL);
    var twR = new THREE.Mesh(new THREE.CylinderGeometry(0.48, 0.48, 0.26, 8), wheelMat);
    twR.rotation.z = Math.PI / 2; twR.position.set(1.12, 0.48, -3.35); tractorGroup.add(twR);
    box(0.4, 0.3, 0.12, tracYellow, 0, 1.45, 1.52, false, tractorGroup); // grill badge
    scene.add(tractorGroup);

    // 16. GLOWING OBJECTIVE WAYPOINT BEACON
    var beaconGroup = new THREE.Group();
    var beaconRing = new THREE.Mesh(
      new THREE.RingGeometry(0.9, 1.45, 14),
      new THREE.MeshBasicMaterial({ color: 0xf2b84b, side: THREE.DoubleSide, transparent: true, opacity: 0.85 })
    );
    beaconRing.rotation.x = -Math.PI / 2;
    beaconRing.position.y = 0.12;
    beaconGroup.add(beaconRing);
    var beaconCol = new THREE.Mesh(
      new THREE.CylinderGeometry(0.25, 0.65, 11, 8),
      new THREE.MeshBasicMaterial({ color: 0xffd166, transparent: true, opacity: 0.22 })
    );
    beaconCol.position.y = 5.6;
    beaconGroup.add(beaconCol);
    scene.add(beaconGroup);

    return {
      colliders: colliders,
      animPalms: animPalms,
      lanterns: lanterns,
      windowMats: windowMats,
      waterMat: waterMat,
      farmPlots: farmPlots,
      hospitalBeds: hospitalBeds,
      goats: goats,
      missingGoatModel: missingGoatModel,
      hayVisual: hayVisual,
      troughWater: troughWater,
      medCrate: medCrate,
      celebrationProps: celebrationProps,
      beaconGroup: beaconGroup,
      beaconRing: beaconRing,
      vehicles: {
        bike: { group: bikeGroup, fWheel: fWheel, rWheel: rWheel, headlight: bikeLight, x: 8, z: 6, yaw: -0.6, speed: 0 },
        horse: { group: horseGroup, legs: hLegs, neck: hNeck, tail: hTail, x: 42, z: -6, yaw: -Math.PI * 0.5, speed: 0 },
        tractor: { group: tractorGroup, wheels: [tRearL, tRearR, tFrontL, tFrontR, twL, twR], grain: trailerGrain, x: 4, z: 32, yaw: Math.PI * 0.5, speed: 0 }
      },
      createCharacter: createCharacter
    };
  }
};
