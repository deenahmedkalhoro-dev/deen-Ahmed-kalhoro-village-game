// Lightweight built-in 3D perspective software renderer compatible with the Three.js API subset used by the village.
// Activates automatically if the device is offline or lacks WebGL so the 3D game is always playable.
(function () {
  function Color(v) {
    this.r = 1; this.g = 1; this.b = 1;
    if (v !== undefined) this.set(v);
  }
  Color.prototype.set = function (v) {
    if (v instanceof Color) {
      this.r = v.r; this.g = v.g; this.b = v.b;
      return this;
    }
    if (typeof v === 'number') {
      this.r = ((v >> 16) & 255) / 255;
      this.g = ((v >> 8) & 255) / 255;
      this.b = (v & 255) / 255;
      return this;
    }
    if (typeof v === 'string' && v[0] === '#') {
      var hex = v.slice(1);
      if (hex.length === 3) hex = hex[0]+hex[0]+hex[1]+hex[1]+hex[2]+hex[2];
      return this.set(parseInt(hex, 16));
    }
    return this;
  };
  Color.prototype.setHex = function (h) { return this.set(h); };
  Color.prototype.lerpColors = function (a, b, t) {
    this.r = a.r + (b.r - a.r) * t;
    this.g = a.g + (b.g - a.g) * t;
    this.b = a.b + (b.b - a.b) * t;
    return this;
  };
  Color.prototype.clone = function () { var c = new Color(); c.r = this.r; c.g = this.g; c.b = this.b; return c; };
  Color.prototype.copy = function (c) { if (c) { this.r = c.r; this.g = c.g; this.b = c.b; } return this; };
  Color.prototype.toCSS = function (shade, alpha) {
    var s = shade === undefined ? 1 : shade;
    var r = Math.max(0, Math.min(255, Math.round(this.r * 255 * s)));
    var g = Math.max(0, Math.min(255, Math.round(this.g * 255 * s)));
    var b = Math.max(0, Math.min(255, Math.round(this.b * 255 * s)));
    if (alpha !== undefined && alpha < 0.99) {
      return 'rgba(' + r + ',' + g + ',' + b + ',' + alpha.toFixed(2) + ')';
    }
    return 'rgb(' + r + ',' + g + ',' + b + ')';
  };

  function Vector3(x, y, z) {
    this.x = x || 0; this.y = y || 0; this.z = z || 0;
  }
  Vector3.prototype.set = function (x, y, z) { this.x = x; this.y = y; this.z = z; return this; };
  Vector3.prototype.copy = function (v) { this.x = v.x; this.y = v.y; this.z = v.z; return this; };
  Vector3.prototype.clone = function () { return new Vector3(this.x, this.y, this.z); };
  Vector3.prototype.add = function (v) { this.x += v.x; this.y += v.y; this.z += v.z; return this; };
  Vector3.prototype.sub = function (v) { this.x -= v.x; this.y -= v.y; this.z -= v.z; return this; };
  Vector3.prototype.multiplyScalar = function (s) { this.x *= s; this.y *= s; this.z *= s; return this; };
  Vector3.prototype.length = function () { return Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z); };
  Vector3.prototype.normalize = function () {
    var l = this.length() || 1;
    this.x /= l; this.y /= l; this.z /= l;
    return this;
  };
  Vector3.prototype.distanceTo = function (v) {
    var dx = this.x - v.x, dy = this.y - v.y, dz = this.z - v.z;
    return Math.sqrt(dx * dx + dy * dy + dz * dz);
  };
  Vector3.prototype.lerp = function (v, t) {
    this.x += (v.x - this.x) * t;
    this.y += (v.y - this.y) * t;
    this.z += (v.z - this.z) * t;
    return this;
  };

  function Euler(x, y, z) { this.x = x || 0; this.y = y || 0; this.z = z || 0; }
  Euler.prototype.set = function (x, y, z) { this.x = x; this.y = y; this.z = z; return this; };

  function Object3D() {
    this.position = new Vector3();
    this.rotation = new Euler();
    this.scale = new Vector3(1, 1, 1);
    this.children = [];
    this.parent = null;
    this.visible = true;
    this.castShadow = false;
    this.receiveShadow = false;
    this.userData = {};
    this.name = '';
  }
  Object3D.prototype.add = function () {
    for (var i = 0; i < arguments.length; i++) {
      var c = arguments[i];
      if (!c) continue;
      if (c.parent) c.parent.remove(c);
      c.parent = this;
      this.children.push(c);
    }
    return this;
  };
  Object3D.prototype.remove = function (c) {
    var idx = this.children.indexOf(c);
    if (idx !== -1) {
      this.children.splice(idx, 1);
      c.parent = null;
    }
  };
  Object3D.prototype.lookAt = function (x, y, z) {
    if (x instanceof Vector3) { this._target = x.clone(); }
    else { this._target = new Vector3(x, y, z); }
  };

  function Group() { Object3D.call(this); }
  Group.prototype = Object.create(Object3D.prototype);

  function Scene() {
    Object3D.call(this);
    this.background = new Color(0x87c4eb);
    this.fog = null;
  }
  Scene.prototype = Object.create(Object3D.prototype);

  function Fog(color, near, far) {
    this.color = new Color(color);
    this.near = near || 40;
    this.far = far || 180;
  }

  function PerspectiveCamera(fov, aspect, near, far) {
    Object3D.call(this);
    this.fov = fov || 55;
    this.aspect = aspect || 1.6;
    this.near = near || 0.2;
    this.far = far || 300;
    this._target = new Vector3(0, 0, -1);
  }
  PerspectiveCamera.prototype = Object.create(Object3D.prototype);
  PerspectiveCamera.prototype.updateProjectionMatrix = function () {};

  // Geometry builders returning vertices [[x,y,z],...] & faces [[i0,i1,i2,...],...]
  function BoxGeometry(w, h, d) {
    var hw = (w || 1) / 2, hh = (h || 1) / 2, hd = (d || 1) / 2;
    this.verts = [
      [-hw,-hh, hd],[ hw,-hh, hd],[ hw, hh, hd],[-hw, hh, hd],
      [-hw,-hh,-hd],[-hw, hh,-hd],[ hw, hh,-hd],[ hw,-hh,-hd]
    ];
    this.faces = [
      [0,1,2,3], [4,5,6,7], [3,2,6,5], [0,4,7,1], [1,7,6,2], [0,3,5,4]
    ];
    this.boundR = Math.sqrt(hw*hw + hh*hh + hd*hd);
  }

  function PlaneGeometry(w, h) {
    var hw = (w || 1) / 2, hh = (h || 1) / 2;
    this.verts = [[-hw, -hh, 0], [hw, -hh, 0], [hw, hh, 0], [-hw, hh, 0]];
    this.faces = [[0, 1, 2, 3]];
    this.isDouble = true;
    this.boundR = Math.sqrt(hw*hw + hh*hh);
  }

  function CylinderGeometry(rt, rb, h, segs) {
    var s = Math.min(segs || 7, 8);
    var hh = (h || 1) / 2;
    this.verts = [];
    this.faces = [];
    var topIdx = [], botIdx = [];
    for (var i = 0; i < s; i++) {
      var a = (i / s) * Math.PI * 2;
      var ca = Math.cos(a), sa = Math.sin(a);
      this.verts.push([ca * rt, hh, sa * rt]);
      topIdx.push(i);
      this.verts.push([ca * rb, -hh, sa * rb]);
      botIdx.push(i * 2 + 1);
    }
    for (var j = 0; j < s; j++) {
      var n = (j + 1) % s;
      var t0 = j * 2, b0 = j * 2 + 1, t1 = n * 2, b1 = n * 2 + 1;
      if (rt > 0.001) this.faces.push([t0, t1, b1, b0]);
      else this.faces.push([t0, b1, b0]);
    }
    if (rt > 0.01) {
      var topF = [];
      for (var k = s - 1; k >= 0; k--) topF.push(k * 2);
      this.faces.push(topF);
    }
    var mr = Math.max(rt, rb);
    this.boundR = Math.sqrt(mr * mr + hh * hh);
  }

  function ConeGeometry(r, h, segs) {
    CylinderGeometry.call(this, 0, r || 1, h || 1, segs || 6);
  }

  function SphereGeometry(r, ws, hs) {
    var rad = r || 1;
    var seg = Math.min(ws || 6, 7);
    var rings = 4;
    this.verts = [[0, rad, 0]];
    this.faces = [];
    for (var ry = 1; ry < rings; ry++) {
      var phi = (ry / rings) * Math.PI;
      var y = Math.cos(phi) * rad;
      var rr = Math.sin(phi) * rad;
      for (var rx = 0; rx < seg; rx++) {
        var th = (rx / seg) * Math.PI * 2;
        this.verts.push([Math.cos(th) * rr, y, Math.sin(th) * rr]);
      }
    }
    var bot = this.verts.length;
    this.verts.push([0, -rad, 0]);
    for (var i = 0; i < seg; i++) {
      var ni = (i + 1) % seg;
      this.faces.push([0, 1 + ni, 1 + i]);
      for (var r2 = 0; r2 < rings - 2; r2++) {
        var a0 = 1 + r2 * seg + i;
        var a1 = 1 + r2 * seg + ni;
        var b0 = a0 + seg;
        var b1 = a1 + seg;
        this.faces.push([a0, a1, b1, b0]);
      }
      var l0 = 1 + (rings - 2) * seg + i;
      var l1 = 1 + (rings - 2) * seg + ni;
      this.faces.push([l0, l1, bot]);
    }
    this.boundR = rad;
  }

  function TorusGeometry(r, tube) {
    CylinderGeometry.call(this, r || 0.5, r || 0.5, (tube || 0.15) * 2, 8);
  }

  function RingGeometry(inner, outer, segs) {
    var s = Math.min(segs || 10, 10);
    this.verts = [];
    this.faces = [];
    for (var i = 0; i < s; i++) {
      var a = (i / s) * Math.PI * 2;
      this.verts.push([Math.cos(a) * outer, Math.sin(a) * outer, 0]);
    }
    var f = [];
    for (var j = 0; j < s; j++) f.push(j);
    this.faces.push(f);
    this.isDouble = true;
    this.boundR = outer;
  }

  function BufferGeometry() { this.attributes = {}; }
  BufferGeometry.prototype.setAttribute = function (k, a) { this.attributes[k] = a; };
  function Float32BufferAttribute(arr, itemSize) {
    this.array = arr instanceof Float32Array ? arr : new Float32Array(arr);
    this.itemSize = itemSize;
    this.needsUpdate = false;
  }

  function CanvasTexture(canvas) {
    this.image = canvas;
    this.wrapS = 0; this.wrapT = 0;
    this.repeat = { set: function () {} };
    this._avgColor = 0xd2b48c;
    try {
      var c = canvas.getContext('2d');
      var px = c.getImageData(0, 0, canvas.width, canvas.height).data;
      var r = 0, g = 0, b = 0, n = 0;
      for (var i = 0; i < px.length; i += 64) {
        r += px[i]; g += px[i+1]; b += px[i+2]; n++;
      }
      if (n > 0) this._avgColor = ((Math.round(r/n) << 16) | (Math.round(g/n) << 8) | Math.round(b/n));
    } catch (e) {}
  }

  function makeMaterial(opts) {
    opts = opts || {};
    var col = opts.color !== undefined ? opts.color : (opts.map ? opts.map._avgColor : 0xcccccc);
    this.color = new Color(col);
    if (opts.map && opts.color === undefined) this.color.set(opts.map._avgColor);
    this.emissive = new Color(opts.emissive !== undefined ? opts.emissive : 0x000000);
    this.emissiveIntensity = opts.emissiveIntensity || 0;
    this.opacity = opts.opacity !== undefined ? opts.opacity : 1;
    this.transparent = !!opts.transparent;
    this.side = opts.side || 0;
    this.map = opts.map || null;
    this.size = opts.size || 0.25;
    this.isBasic = false;
  }
  function MeshLambertMaterial(o) { makeMaterial.call(this, o); }
  MeshLambertMaterial.prototype.clone = function () {
    return new MeshLambertMaterial({
      color: this.color.clone(), emissive: this.emissive.clone(),
      emissiveIntensity: this.emissiveIntensity, opacity: this.opacity,
      transparent: this.transparent, side: this.side, map: this.map
    });
  };
  function MeshStandardMaterial(o) { makeMaterial.call(this, o); }
  MeshStandardMaterial.prototype.clone = MeshLambertMaterial.prototype.clone;
  function MeshBasicMaterial(o) { makeMaterial.call(this, o); this.isBasic = true; }
  MeshBasicMaterial.prototype.clone = function () {
    return new MeshBasicMaterial({
      color: this.color.clone(), opacity: this.opacity,
      transparent: this.transparent, side: this.side, map: this.map
    });
  };
  function PointsMaterial(o) { makeMaterial.call(this, o); this.isBasic = true; }

  function Mesh(geom, mat) {
    Object3D.call(this);
    this.geometry = geom;
    this.material = mat;
    this.isMesh = true;
  }
  Mesh.prototype = Object.create(Object3D.prototype);

  function Points(geom, mat) {
    Object3D.call(this);
    this.geometry = geom;
    this.material = mat;
    this.isPoints = true;
  }
  Points.prototype = Object.create(Object3D.prototype);

  function Light(color, intensity) {
    Object3D.call(this);
    this.color = new Color(color !== undefined ? color : 0xffffff);
    this.intensity = intensity !== undefined ? intensity : 1;
    this.shadow = { mapSize: { width: 1024, height: 1024 }, camera: { near: 1, far: 200, left: -80, right: 80, top: 80, bottom: -80 }, bias: 0 };
  }
  Light.prototype = Object.create(Object3D.prototype);
  function AmbientLight(c, i) { Light.call(this, c, i); this.isAmbient = true; }
  function HemisphereLight(sky, gnd, i) { Light.call(this, sky, i); this.groundColor = new Color(gnd || 0x8c6d46); this.isHemi = true; }
  function DirectionalLight(c, i) { Light.call(this, c, i); this.isDir = true; }
  function PointLight(c, i, dist) { Light.call(this, c, i); this.distance = dist || 10; this.isPoint = true; }

  // 4x4 column-major matrix helpers
  function matMul(a, b) {
    var out = new Float32Array(16);
    for (var col = 0; col < 4; col++) {
      for (var row = 0; row < 4; row++) {
        out[col*4+row] = a[0*4+row]*b[col*4+0] + a[1*4+row]*b[col*4+1] + a[2*4+row]*b[col*4+2] + a[3*4+row]*b[col*4+3];
      }
    }
    return out;
  }
  function makeLocalMat(o) {
    var cx = Math.cos(o.rotation.x), sx = Math.sin(o.rotation.x);
    var cy = Math.cos(o.rotation.y), sy = Math.sin(o.rotation.y);
    var cz = Math.cos(o.rotation.z), sz = Math.sin(o.rotation.z);
    var sxv = o.scale.x, syv = o.scale.y, szv = o.scale.z;
    // XYZ Euler matching Three.js default
    var ae = cx, af = sx, ce = cy, cf = sy, ee = cz, ef = sz;
    var m = new Float32Array(16);
    m[0] = (ce * ee) * sxv;
    m[1] = (ae * ef + af * cf * ee) * sxv;
    m[2] = (af * ef - ae * cf * ee) * sxv;
    m[3] = 0;
    m[4] = (-ce * ef) * syv;
    m[5] = (ae * ee - af * cf * ef) * syv;
    m[6] = (af * ee + ae * cf * ef) * syv;
    m[7] = 0;
    m[8] = cf * szv;
    m[9] = (-af * ce) * szv;
    m[10] = (ae * ce) * szv;
    m[11] = 0;
    m[12] = o.position.x;
    m[13] = o.position.y;
    m[14] = o.position.z;
    m[15] = 1;
    return m;
  }

  var ID_MAT = new Float32Array([1,0,0,0, 0,1,0,0, 0,0,1,0, 0,0,0,1]);

  function WebGLRenderer(opts) {
    this.domElement = document.createElement('canvas');
    this.ctx = this.domElement.getContext('2d');
    this.shadowMap = { enabled: false, type: 0 };
    this._w = 800; this._h = 480; this._dpr = 1;
  }
  WebGLRenderer.prototype.setPixelRatio = function (r) { this._dpr = Math.min(r || 1, 1.5); };
  WebGLRenderer.prototype.setSize = function (w, h) {
    this._w = Math.max(1, w); this._h = Math.max(1, h);
    this.domElement.width = Math.round(this._w * this._dpr);
    this.domElement.height = Math.round(this._h * this._dpr);
  };
  WebGLRenderer.prototype.render = function (scene, camera) {
    var ctx = this.ctx;
    var W = this.domElement.width, H = this.domElement.height;
    var bg = scene.background || new Color(0x87c4eb);

    // Sky-to-horizon gradient
    var grad = ctx.createLinearGradient(0, 0, 0, H);
    grad.addColorStop(0, bg.toCSS(0.75));
    grad.addColorStop(0.52, bg.toCSS(1.08));
    grad.addColorStop(0.54, '#a68c5c');
    grad.addColorStop(1, '#7a623c');
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, W, H);

    // Build camera basis (right, up, forward)
    var cp = camera.position;
    var tgt = camera._target || new Vector3(0, 0, 0);
    var fx = tgt.x - cp.x, fy = tgt.y - cp.y, fz = tgt.z - cp.z;
    var fl = Math.sqrt(fx*fx + fy*fy + fz*fz) || 1;
    fx /= fl; fy /= fl; fz /= fl;
    var rx = -fz, ry = 0, rz = fx;
    var rl = Math.sqrt(rx*rx + rz*rz) || 1;
    rx /= rl; rz /= rl;
    var ux = fy * rz - fz * ry;
    var uy = fz * rx - fx * rz;
    var uz = fx * ry - fy * rx;

    var focal = (H * 0.5) / Math.tan((camera.fov * Math.PI / 180) * 0.5);
    var cxScreen = W * 0.5, cyScreen = H * 0.5;

    // Collect sun direction & light intensity
    var sunX = 0.45, sunY = 0.78, sunZ = 0.42;
    var ambientLevel = 0.45, sunLevel = 0.75;
    for (var li = 0; li < scene.children.length; li++) {
      var l = scene.children[li];
      if (l.isDir) {
        var ll = Math.sqrt(l.position.x*l.position.x + l.position.y*l.position.y + l.position.z*l.position.z) || 1;
        sunX = l.position.x / ll; sunY = l.position.y / ll; sunZ = l.position.z / ll;
        sunLevel = Math.min(1.1, l.intensity * 0.65);
      } else if (l.isHemi || l.isAmbient) {
        ambientLevel = Math.max(ambientLevel, Math.min(0.75, l.intensity * 0.55));
      }
    }

    var polys = [];
    var particles = [];
    var fogColor = scene.fog ? scene.fog.color : bg;
    var fogNear = scene.fog ? scene.fog.near : 65;
    var fogFar = scene.fog ? scene.fog.far : 170;
    var maxDrawDist = 115;

    function traverse(obj, parentMat) {
      if (!obj.visible) return;
      var mat = parentMat === ID_MAT ? makeLocalMat(obj) : matMul(parentMat, makeLocalMat(obj));
      if (obj.isMesh && obj.geometry && obj.material && !obj.userData.skipFallback) {
        var g = obj.geometry;
        var m = obj.material;
        var ox = mat[12] - cp.x, oy = mat[13] - cp.y, oz = mat[14] - cp.z;
        var distZ = ox*fx + oy*fy + oz*fz;
        var maxScale = Math.max(Math.abs(obj.scale.x), Math.abs(obj.scale.y), Math.abs(obj.scale.z), 1);
        var rad = (g.boundR || 2) * maxScale;
        if (distZ + rad > 0.4 && distZ - rad < maxDrawDist) {
          var vCount = g.verts.length;
          var wx = new Float32Array(vCount), wy = new Float32Array(vCount), wz = new Float32Array(vCount);
          var sx = new Float32Array(vCount), sy = new Float32Array(vCount), cz = new Float32Array(vCount);
          for (var vi = 0; vi < vCount; vi++) {
            var lv = g.verts[vi];
            var x = mat[0]*lv[0] + mat[4]*lv[1] + mat[8]*lv[2] + mat[12];
            var y = mat[1]*lv[0] + mat[5]*lv[1] + mat[9]*lv[2] + mat[13];
            var z = mat[2]*lv[0] + mat[6]*lv[1] + mat[10]*lv[2] + mat[14];
            wx[vi] = x; wy[vi] = y; wz[vi] = z;
            var dx = x - cp.x, dy = y - cp.y, dz = z - cp.z;
            var vz = dx*fx + dy*fy + dz*fz;
            cz[vi] = vz;
            if (vz > 0.25) {
              var vx = dx*rx + dy*ry + dz*rz;
              var vy = dx*ux + dy*uy + dz*uz;
              var inv = focal / vz;
              sx[vi] = cxScreen + vx * inv;
              sy[vi] = cyScreen - vy * inv;
            }
          }
          var isFlatGround = !!obj.userData.isGround;
          var faces = g.faces;
          for (var fi = 0; fi < faces.length; fi++) {
            var f = faces[fi];
            var allFront = true, zSum = 0;
            for (var k = 0; k < f.length; k++) {
              var zc = cz[f[k]];
              if (zc <= 0.35) { allFront = false; break; }
              zSum += zc;
            }
            if (!allFront) continue;
            var avgZ = zSum / f.length;
            if (isFlatGround) avgZ += 45;
            var i0 = f[0], i1 = f[1], i2 = f[2];
            // Screen-space culling for closed solids
            if (!g.isDouble && m.side !== 2) {
              var cross = (sx[i1] - sx[i0]) * (sy[i2] - sy[i0]) - (sy[i1] - sy[i0]) * (sx[i2] - sx[i0]);
              if (cross >= 0) continue;
            }
            // Shade
            var shade = 1.0;
            if (!m.isBasic) {
              var ax = wx[i1]-wx[i0], ay = wy[i1]-wy[i0], az = wz[i1]-wz[i0];
              var bx = wx[i2]-wx[i0], by = wy[i2]-wy[i0], bz = wz[i2]-wz[i0];
              var nx = ay*bz - az*by, ny = az*bx - ax*bz, nz = ax*by - ay*bx;
              var nl = Math.sqrt(nx*nx + ny*ny + nz*nz) || 1;
              var dot = (nx*sunX + ny*sunY + nz*sunZ) / nl;
              if (g.isDouble && dot < 0) dot = -dot;
              shade = ambientLevel + Math.max(0, dot) * sunLevel;
            }
            var fogT = Math.max(0, Math.min(0.88, (avgZ - fogNear) / (fogFar - fogNear)));
            var rr = (m.color.r * shade + m.emissive.r * m.emissiveIntensity);
            var gg = (m.color.g * shade + m.emissive.g * m.emissiveIntensity);
            var bb = (m.color.b * shade + m.emissive.b * m.emissiveIntensity);
            rr = rr * (1 - fogT) + fogColor.r * fogT;
            gg = gg * (1 - fogT) + fogColor.g * fogT;
            bb = bb * (1 - fogT) + fogColor.b * fogT;
            var pts = new Array(f.length * 2);
            for (var p = 0; p < f.length; p++) {
              pts[p*2] = sx[f[p]];
              pts[p*2+1] = sy[f[p]];
            }
            polys.push({
              z: avgZ,
              pts: pts,
              color: m.opacity < 0.99
                ? 'rgba(' + Math.min(255,Math.max(0,(rr*255)|0)) + ',' + Math.min(255,Math.max(0,(gg*255)|0)) + ',' + Math.min(255,Math.max(0,(bb*255)|0)) + ',' + m.opacity.toFixed(2) + ')'
                : 'rgb(' + Math.min(255,Math.max(0,(rr*255)|0)) + ',' + Math.min(255,Math.max(0,(gg*255)|0)) + ',' + Math.min(255,Math.max(0,(bb*255)|0)) + ')'
            });
          }
        }
      } else if (obj.isPoints && obj.geometry && obj.geometry.attributes.position) {
        var arr = obj.geometry.attributes.position.array;
        var col = obj.material ? obj.material.color.toCSS(1, obj.material.opacity) : 'rgba(255,240,200,0.6)';
        var pSize = (obj.material ? obj.material.size : 0.3) * 1.4;
        for (var pi = 0; pi < arr.length; pi += 3) {
          var dxp = arr[pi] - cp.x, dyp = arr[pi+1] - cp.y, dzp = arr[pi+2] - cp.z;
          var vzp = dxp*fx + dyp*fy + dzp*fz;
          if (vzp > 0.6 && vzp < 65) {
            var invp = focal / vzp;
            particles.push({
              x: cxScreen + (dxp*rx + dyp*ry + dzp*rz) * invp,
              y: cyScreen - (dxp*ux + dyp*uy + dzp*uz) * invp,
              r: Math.max(1.2, pSize * invp * 0.14),
              c: col
            });
          }
        }
      }
      for (var ci = 0; ci < obj.children.length; ci++) {
        traverse(obj.children[ci], mat);
      }
    }

    traverse(scene, ID_MAT);

    polys.sort(function (a, b) { return b.z - a.z; });
    for (var i = 0; i < polys.length; i++) {
      var pl = polys[i];
      var pt = pl.pts;
      ctx.fillStyle = pl.color;
      ctx.beginPath();
      ctx.moveTo(pt[0], pt[1]);
      for (var k = 2; k < pt.length; k += 2) ctx.lineTo(pt[k], pt[k+1]);
      ctx.closePath();
      ctx.fill();
    }

    for (var j = 0; j < particles.length; j++) {
      var pa = particles[j];
      ctx.fillStyle = pa.c;
      ctx.fillRect(pa.x, pa.y, pa.r, pa.r);
    }
  };

  window.FallbackTHREE = {
    __isFallback: true,
    Color: Color,
    Vector3: Vector3,
    Euler: Euler,
    Object3D: Object3D,
    Group: Group,
    Scene: Scene,
    Fog: Fog,
    PerspectiveCamera: PerspectiveCamera,
    BoxGeometry: BoxGeometry,
    PlaneGeometry: PlaneGeometry,
    CylinderGeometry: CylinderGeometry,
    ConeGeometry: ConeGeometry,
    SphereGeometry: SphereGeometry,
    TorusGeometry: TorusGeometry,
    RingGeometry: RingGeometry,
    BufferGeometry: BufferGeometry,
    Float32BufferAttribute: Float32BufferAttribute,
    CanvasTexture: CanvasTexture,
    MeshLambertMaterial: MeshLambertMaterial,
    MeshStandardMaterial: MeshStandardMaterial,
    MeshBasicMaterial: MeshBasicMaterial,
    PointsMaterial: PointsMaterial,
    Mesh: Mesh,
    Points: Points,
    AmbientLight: AmbientLight,
    HemisphereLight: HemisphereLight,
    DirectionalLight: DirectionalLight,
    PointLight: PointLight,
    WebGLRenderer: WebGLRenderer,
    RepeatWrapping: 1000,
    DoubleSide: 2,
    PCFSoftShadowMap: 2
  };
})();
