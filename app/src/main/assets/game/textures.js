// Procedural CanvasTextures inspired by rural Larkana, Sindh (mud plaster, bricks, Ajrak, wheat, water, signboards)
window.VillageTextures = {
  createAll: function (THREE) {
    function makeCanvas(w, h, drawFn) {
      var c = document.createElement('canvas');
      c.width = w; c.height = h;
      var ctx = c.getContext('2d');
      drawFn(ctx, w, h);
      var tex = new THREE.CanvasTexture(c);
      tex.wrapS = THREE.RepeatWrapping;
      tex.wrapT = THREE.RepeatWrapping;
      return tex;
    }

    var mud = makeCanvas(128, 128, function (ctx, w, h) {
      ctx.fillStyle = '#cf9f68';
      ctx.fillRect(0, 0, w, h);
      for (var i = 0; i < 420; i++) {
        ctx.fillStyle = i % 2 === 0 ? 'rgba(135,90,46,0.14)' : 'rgba(244,214,168,0.16)';
        ctx.fillRect(Math.random() * w, Math.random() * h, 2 + Math.random() * 6, 1 + Math.random() * 2);
      }
      ctx.strokeStyle = 'rgba(110,72,36,0.18)';
      ctx.lineWidth = 1;
      for (var k = 0; k < 10; k++) {
        var x = Math.random() * w, y = Math.random() * h;
        ctx.beginPath();
        ctx.moveTo(x, y);
        ctx.lineTo(x + (Math.random() - 0.5) * 18, y + Math.random() * 14);
        ctx.stroke();
      }
    });

    var brick = makeCanvas(128, 128, function (ctx, w, h) {
      ctx.fillStyle = '#cbbba2';
      ctx.fillRect(0, 0, w, h);
      var bh = 16, bw = 32;
      for (var row = 0; row < h / bh; row++) {
        var off = (row % 2) * (bw / 2);
        for (var col = -1; col <= w / bw; col++) {
          var shade = 168 + ((row * 17 + col * 31) % 28);
          ctx.fillStyle = 'rgb(' + shade + ',' + (82 + (row * 7) % 18) + ',' + (54 + (col * 5) % 14) + ')';
          ctx.fillRect(col * bw + off + 1, row * bh + 1, bw - 2, bh - 2);
        }
      }
    });

    var ajrak = makeCanvas(128, 128, function (ctx, w, h) {
      ctx.fillStyle = '#142642';
      ctx.fillRect(0, 0, w, h);
      ctx.fillStyle = '#a82430';
      var step = 32;
      for (var y = 0; y < h; y += step) {
        for (var x = 0; x < w; x += step) {
          ctx.beginPath();
          ctx.moveTo(x + step/2, y + 3);
          ctx.lineTo(x + step - 3, y + step/2);
          ctx.lineTo(x + step/2, y + step - 3);
          ctx.lineTo(x + 3, y + step/2);
          ctx.closePath();
          ctx.fill();
          ctx.fillStyle = '#fbf3e4';
          ctx.beginPath();
          ctx.arc(x + step/2, y + step/2, 4, 0, Math.PI * 2);
          ctx.fill();
          ctx.fillStyle = '#a82430';
        }
      }
      ctx.strokeStyle = 'rgba(251,243,228,0.45)';
      ctx.lineWidth = 1.5;
      ctx.strokeRect(2, 2, w - 4, h - 4);
    });

    var ground = makeCanvas(256, 256, function (ctx, w, h) {
      ctx.fillStyle = '#9b8d57';
      ctx.fillRect(0, 0, w, h);
      for (var i = 0; i < 900; i++) {
        ctx.fillStyle = i % 3 === 0 ? 'rgba(98,128,58,0.22)' : 'rgba(196,168,112,0.18)';
        ctx.fillRect(Math.random() * w, Math.random() * h, 4 + Math.random() * 8, 4 + Math.random() * 8);
      }
    });
    ground.repeat.set(16, 16);

    var road = makeCanvas(128, 128, function (ctx, w, h) {
      ctx.fillStyle = '#c4a476';
      ctx.fillRect(0, 0, w, h);
      for (var i = 0; i < 350; i++) {
        ctx.fillStyle = i % 2 === 0 ? 'rgba(130,96,58,0.16)' : 'rgba(235,212,175,0.16)';
        ctx.fillRect(Math.random() * w, Math.random() * h, 3, 2);
      }
    });
    road.repeat.set(1, 10);

    var water = makeCanvas(128, 128, function (ctx, w, h) {
      ctx.fillStyle = '#257d8a';
      ctx.fillRect(0, 0, w, h);
      ctx.strokeStyle = 'rgba(165,232,240,0.38)';
      ctx.lineWidth = 2;
      for (var y = 8; y < h; y += 16) {
        ctx.beginPath();
        ctx.moveTo(0, y);
        ctx.quadraticCurveTo(w * 0.25, y - 4, w * 0.5, y);
        ctx.quadraticCurveTo(w * 0.75, y + 4, w, y);
        ctx.stroke();
      }
    });
    water.repeat.set(2, 18);

    var wheat = makeCanvas(128, 128, function (ctx, w, h) {
      ctx.fillStyle = '#d4a63a';
      ctx.fillRect(0, 0, w, h);
      for (var i = 0; i < 360; i++) {
        ctx.fillStyle = i % 2 === 0 ? '#ecc558' : '#b28324';
        ctx.fillRect(Math.random() * w, Math.random() * h, 2, 10);
      }
    });

    var bookshelf = makeCanvas(128, 128, function (ctx, w, h) {
      ctx.fillStyle = '#5c3a1e';
      ctx.fillRect(0, 0, w, h);
      var colors = ['#a82430', '#1e4e79', '#2e7d32', '#d4a63a', '#6a3d7d', '#c45c36'];
      for (var row = 0; row < 4; row++) {
        var sy = row * 32 + 4;
        ctx.fillStyle = '#3b2412';
        ctx.fillRect(4, sy, w - 8, 24);
        var x = 6;
        while (x < w - 12) {
          var bw = 6 + ((x * 7 + row * 13) % 7);
          ctx.fillStyle = colors[(x + row * 3) % colors.length];
          ctx.fillRect(x, sy + 2 + ((x + row) % 4), bw - 1, 20 - ((x + row) % 4));
          x += bw;
        }
      }
    });

    function makeSign(enTitle, sdTitle, bgHex, borderHex) {
      return makeCanvas(512, 160, function (ctx, w, h) {
        ctx.fillStyle = bgHex || '#142642';
        ctx.fillRect(0, 0, w, h);
        ctx.strokeStyle = borderHex || '#f2b84b';
        ctx.lineWidth = 10;
        ctx.strokeRect(8, 8, w - 16, h - 16);
        ctx.fillStyle = '#fbf3e4';
        ctx.textAlign = 'center';
        ctx.font = 'bold 34px system-ui, sans-serif';
        ctx.fillText(enTitle, w / 2, 66);
        ctx.fillStyle = '#f2b84b';
        ctx.font = 'bold 34px system-ui, sans-serif';
        ctx.fillText(sdTitle, w / 2, 122);
      });
    }

    return {
      mud: mud,
      brick: brick,
      ajrak: ajrak,
      ground: ground,
      road: road,
      water: water,
      wheat: wheat,
      bookshelf: bookshelf,
      makeSign: makeSign
    };
  }
};
