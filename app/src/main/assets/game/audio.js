// Procedural Web Audio engine for rural Sindh ambience, folk music, animals, vehicles, combat, and fallback voices
(function () {
  var ctx = null;
  var masterGain = null;
  var musicGain = null;
  var sfxGain = null;
  var voiceGain = null;
  var engineOsc = null;
  var engineGain = null;
  var engineFilter = null;
  var ambienceStarted = false;
  var musicTimer = null;
  var celebrationMode = false;
  var noiseBuffer = null;

  var settings = {
    masterSound: true,
    musicVolume: 0.55,
    sfxVolume: 0.85,
    voiceVolume: 0.95,
    fallbackVoiceChime: true
  };

  function ensureContext() {
    if (!ctx) {
      var AC = window.AudioContext || window.webkitAudioContext;
      if (!AC) return null;
      ctx = new AC();
      masterGain = ctx.createGain();
      musicGain = ctx.createGain();
      sfxGain = ctx.createGain();
      voiceGain = ctx.createGain();
      musicGain.connect(masterGain);
      sfxGain.connect(masterGain);
      voiceGain.connect(masterGain);
      masterGain.connect(ctx.destination);
      applyGains();
      createNoiseBuffer();
    }
    if (ctx.state === 'suspended') {
      ctx.resume().catch(function () {});
    }
    if (!ambienceStarted && ctx) {
      startAmbience();
    }
    return ctx;
  }

  function createNoiseBuffer() {
    if (!ctx) return;
    var sr = ctx.sampleRate;
    var len = sr * 2;
    noiseBuffer = ctx.createBuffer(1, len, sr);
    var data = noiseBuffer.getChannelData(0);
    for (var i = 0; i < len; i++) {
      data[i] = Math.random() * 2 - 1;
    }
  }

  function applyGains() {
    if (!ctx || !masterGain) return;
    var t = ctx.currentTime;
    masterGain.gain.setTargetAtTime(settings.masterSound ? 0.9 : 0.0, t, 0.05);
    musicGain.gain.setTargetAtTime(settings.musicVolume * 0.32, t, 0.08);
    sfxGain.gain.setTargetAtTime(settings.sfxVolume * 0.55, t, 0.05);
    voiceGain.gain.setTargetAtTime(settings.voiceVolume * 0.45, t, 0.05);
  }

  function startAmbience() {
    if (!ctx || ambienceStarted || !noiseBuffer) return;
    ambienceStarted = true;

    // Gentle canal water & village breeze noise bed
    var breeze = ctx.createBufferSource();
    breeze.buffer = noiseBuffer;
    breeze.loop = true;
    var filter = ctx.createBiquadFilter();
    filter.type = 'bandpass';
    filter.frequency.value = 380;
    filter.Q.value = 0.7;
    var g = ctx.createGain();
    g.gain.value = 0.09;
    breeze.connect(filter);
    filter.connect(g);
    g.connect(musicGain);
    breeze.start();

    // Subtle Sindhi folk melody loop (Kafi / Pahadi inspired notes in D)
    var calmNotes = [293.66, 329.63, 349.23, 440.0, 392.0, 349.23, 329.63, 293.66, 261.63, 293.66, 440.0, 523.25, 440.0, 392.0, 349.23, 293.66];
    var festiveNotes = [293.66, 369.99, 440.0, 587.33, 523.25, 440.0, 493.88, 587.33, 659.25, 587.33, 440.0, 369.99, 440.0, 523.25, 587.33, 440.0];
    var step = 0;

    function tickMusic() {
      if (!ctx || ctx.state !== 'running' || !settings.masterSound) {
        musicTimer = setTimeout(tickMusic, 600);
        return;
      }
      var notes = celebrationMode ? festiveNotes : calmNotes;
      var interval = celebrationMode ? 240 : 620;
      var freq = notes[step % notes.length];

      // Tanpura / Ektara drone on beat 0 & 4
      if (step % 4 === 0) {
        playTone(146.83, 'triangle', celebrationMode ? 0.55 : 1.1, 0.14, musicGain);
        playTone(220.0, 'sine', celebrationMode ? 0.45 : 0.9, 0.07, musicGain);
      }

      // Plucked folk melody note
      if (celebrationMode || step % 2 === 0 || Math.random() < 0.65) {
        playPluck(freq, celebrationMode ? 0.35 : 0.5, celebrationMode ? 0.24 : 0.11, musicGain);
      }

      // Dholak hand-drum in celebration mode
      if (celebrationMode) {
        if (step % 2 === 0) playDrum(step % 4 === 0 ? 92 : 165, 0.16, 0.28, musicGain);
        if (step % 4 === 3) playDrum(220, 0.09, 0.18, musicGain);
      } else if (Math.random() < 0.14) {
        // Distant village bird chirp
        playBirdChirp();
      }

      step++;
      musicTimer = setTimeout(tickMusic, interval);
    }
    musicTimer = setTimeout(tickMusic, 400);
  }

  function playTone(freq, type, dur, vol, dest) {
    if (!ctx) return;
    var t = ctx.currentTime;
    var osc = ctx.createOscillator();
    var g = ctx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(freq, t);
    g.gain.setValueAtTime(0.0001, t);
    g.gain.linearRampToValueAtTime(vol, t + 0.02);
    g.gain.exponentialRampToValueAtTime(0.0001, t + dur);
    osc.connect(g);
    g.connect(dest || sfxGain);
    osc.start(t);
    osc.stop(t + dur + 0.02);
  }

  function playPluck(freq, dur, vol, dest) {
    if (!ctx) return;
    var t = ctx.currentTime;
    var osc = ctx.createOscillator();
    var filt = ctx.createBiquadFilter();
    var g = ctx.createGain();
    osc.type = 'sawtooth';
    osc.frequency.setValueAtTime(freq, t);
    filt.type = 'lowpass';
    filt.frequency.setValueAtTime(freq * 4.5, t);
    filt.frequency.exponentialRampToValueAtTime(freq * 1.1, t + dur);
    g.gain.setValueAtTime(0.0001, t);
    g.gain.linearRampToValueAtTime(vol, t + 0.01);
    g.gain.exponentialRampToValueAtTime(0.0001, t + dur);
    osc.connect(filt);
    filt.connect(g);
    g.connect(dest || sfxGain);
    osc.start(t);
    osc.stop(t + dur + 0.03);
  }

  function playDrum(pitch, dur, vol, dest) {
    if (!ctx) return;
    var t = ctx.currentTime;
    var osc = ctx.createOscillator();
    var g = ctx.createGain();
    osc.type = 'sine';
    osc.frequency.setValueAtTime(pitch * 1.4, t);
    osc.frequency.exponentialRampToValueAtTime(pitch * 0.55, t + dur);
    g.gain.setValueAtTime(vol, t);
    g.gain.exponentialRampToValueAtTime(0.0001, t + dur);
    osc.connect(g);
    g.connect(dest || sfxGain);
    osc.start(t);
    osc.stop(t + dur + 0.02);
  }

  function playNoiseBurst(dur, freq, q, vol) {
    if (!ctx || !noiseBuffer) return;
    var t = ctx.currentTime;
    var src = ctx.createBufferSource();
    src.buffer = noiseBuffer;
    var f = ctx.createBiquadFilter();
    f.type = 'bandpass';
    f.frequency.setValueAtTime(freq, t);
    f.Q.value = q;
    var g = ctx.createGain();
    g.gain.setValueAtTime(vol, t);
    g.gain.exponentialRampToValueAtTime(0.0001, t + dur);
    src.connect(f);
    f.connect(g);
    g.connect(sfxGain);
    src.start(t);
    src.stop(t + dur + 0.02);
  }

  function playBirdChirp() {
    if (!ctx) return;
    var t = ctx.currentTime;
    var osc = ctx.createOscillator();
    var g = ctx.createGain();
    var base = 1800 + Math.random() * 900;
    osc.type = 'sine';
    osc.frequency.setValueAtTime(base, t);
    osc.frequency.exponentialRampToValueAtTime(base * 1.35, t + 0.07);
    osc.frequency.exponentialRampToValueAtTime(base * 0.9, t + 0.14);
    g.gain.setValueAtTime(0.0001, t);
    g.gain.linearRampToValueAtTime(0.04, t + 0.02);
    g.gain.exponentialRampToValueAtTime(0.0001, t + 0.15);
    osc.connect(g);
    g.connect(musicGain);
    osc.start(t);
    osc.stop(t + 0.17);
  }

  window.VillageAudio = {
    unlock: function () {
      ensureContext();
    },
    updateSettings: function (s) {
      if (!s) return;
      if (typeof s.masterSound === 'boolean') settings.masterSound = s.masterSound;
      if (typeof s.musicVolume === 'number') settings.musicVolume = s.musicVolume;
      if (typeof s.sfxVolume === 'number') settings.sfxVolume = s.sfxVolume;
      if (typeof s.voiceVolume === 'number') settings.voiceVolume = s.voiceVolume;
      if (typeof s.fallbackVoiceChime === 'boolean') settings.fallbackVoiceChime = s.fallbackVoiceChime;
      applyGains();
    },
    setCelebration: function (enabled) {
      celebrationMode = !!enabled;
      ensureContext();
    },
    playStep: function (running) {
      if (!ensureContext() || !settings.masterSound) return;
      playNoiseBurst(running ? 0.08 : 0.06, running ? 320 : 240, 1.2, running ? 0.12 : 0.06);
    },
    playHoof: function () {
      if (!ensureContext() || !settings.masterSound) return;
      playDrum(150 + Math.random() * 35, 0.06, 0.18, sfxGain);
      playNoiseBurst(0.04, 700, 1.5, 0.09);
    },
    playJump: function () {
      if (!ensureContext() || !settings.masterSound) return;
      var t = ctx.currentTime;
      var osc = ctx.createOscillator();
      var g = ctx.createGain();
      osc.type = 'sine';
      osc.frequency.setValueAtTime(170, t);
      osc.frequency.exponentialRampToValueAtTime(340, t + 0.14);
      g.gain.setValueAtTime(0.16, t);
      g.gain.exponentialRampToValueAtTime(0.0001, t + 0.16);
      osc.connect(g);
      g.connect(sfxGain);
      osc.start(t);
      osc.stop(t + 0.18);
    },
    playGoat: function () {
      if (!ensureContext() || !settings.masterSound) return;
      var t = ctx.currentTime;
      var osc = ctx.createOscillator();
      var lfo = ctx.createOscillator();
      var lfoGain = ctx.createGain();
      var filt = ctx.createBiquadFilter();
      var g = ctx.createGain();
      osc.type = 'sawtooth';
      var base = 240 + Math.random() * 90;
      osc.frequency.setValueAtTime(base, t);
      osc.frequency.linearRampToValueAtTime(base * 0.84, t + 0.42);
      lfo.frequency.value = 18;
      lfoGain.gain.value = 26;
      lfo.connect(lfoGain);
      lfoGain.connect(osc.frequency);
      filt.type = 'bandpass';
      filt.frequency.value = 780;
      filt.Q.value = 2.6;
      g.gain.setValueAtTime(0.0001, t);
      g.gain.linearRampToValueAtTime(0.24, t + 0.04);
      g.gain.exponentialRampToValueAtTime(0.0001, t + 0.45);
      osc.connect(filt);
      filt.connect(g);
      g.connect(sfxGain);
      osc.start(t);
      lfo.start(t);
      osc.stop(t + 0.47);
      lfo.stop(t + 0.47);
    },
    playHorse: function () {
      if (!ensureContext() || !settings.masterSound) return;
      var t = ctx.currentTime;
      var osc = ctx.createOscillator();
      var lfo = ctx.createOscillator();
      var lg = ctx.createGain();
      var filt = ctx.createBiquadFilter();
      var g = ctx.createGain();
      osc.type = 'sawtooth';
      osc.frequency.setValueAtTime(520, t);
      osc.frequency.linearRampToValueAtTime(700, t + 0.15);
      osc.frequency.exponentialRampToValueAtTime(240, t + 0.6);
      lfo.frequency.value = 14;
      lg.gain.value = 38;
      lfo.connect(lg);
      lg.connect(osc.frequency);
      filt.type = 'bandpass';
      filt.frequency.value = 950;
      filt.Q.value = 1.9;
      g.gain.setValueAtTime(0.0001, t);
      g.gain.linearRampToValueAtTime(0.26, t + 0.05);
      g.gain.exponentialRampToValueAtTime(0.0001, t + 0.62);
      osc.connect(filt);
      filt.connect(g);
      g.connect(sfxGain);
      osc.start(t);
      lfo.start(t);
      osc.stop(t + 0.65);
      lfo.stop(t + 0.65);
    },
    playHorn: function () {
      if (!ensureContext() || !settings.masterSound) return;
      playTone(410, 'sawtooth', 0.24, 0.16, sfxGain);
      playTone(515, 'sawtooth', 0.24, 0.12, sfxGain);
    },
    updateEngine: function (mode, speedNorm) {
      if (!ctx || !settings.masterSound) {
        if (engineGain) engineGain.gain.setTargetAtTime(0.0, ctx ? ctx.currentTime : 0, 0.08);
        return;
      }
      if (mode === 'bike' || mode === 'tractor') {
        if (!engineOsc) {
          engineOsc = ctx.createOscillator();
          engineFilter = ctx.createBiquadFilter();
          engineGain = ctx.createGain();
          engineOsc.type = 'sawtooth';
          engineFilter.type = 'lowpass';
          engineFilter.frequency.value = 260;
          engineGain.gain.value = 0.0;
          engineOsc.connect(engineFilter);
          engineFilter.connect(engineGain);
          engineGain.connect(sfxGain);
          engineOsc.start();
        }
        var t = ctx.currentTime;
        var base = mode === 'tractor' ? 38 : 68;
        var span = mode === 'tractor' ? 45 : 135;
        engineOsc.frequency.setTargetAtTime(base + speedNorm * span, t, 0.06);
        engineFilter.frequency.setTargetAtTime(mode === 'tractor' ? 190 + speedNorm * 140 : 280 + speedNorm * 420, t, 0.06);
        engineGain.gain.setTargetAtTime(0.09 + speedNorm * 0.11, t, 0.08);
      } else if (engineGain) {
        engineGain.gain.setTargetAtTime(0.0, ctx.currentTime, 0.08);
      }
    },
    playPunch: function (hit) {
      if (!ensureContext() || !settings.masterSound) return;
      playNoiseBurst(0.11, hit ? 280 : 640, 1.0, hit ? 0.35 : 0.18);
      if (hit) playDrum(110, 0.14, 0.38, sfxGain);
    },
    playKick: function (hit) {
      if (!ensureContext() || !settings.masterSound) return;
      playNoiseBurst(0.14, hit ? 210 : 520, 0.9, hit ? 0.42 : 0.22);
      if (hit) playDrum(82, 0.19, 0.45, sfxGain);
    },
    playBlock: function () {
      if (!ensureContext() || !settings.masterSound) return;
      playDrum(240, 0.09, 0.25, sfxGain);
      playNoiseBurst(0.07, 900, 2.0, 0.18);
    },
    playWater: function () {
      if (!ensureContext() || !settings.masterSound) return;
      playNoiseBurst(0.32, 1100, 0.8, 0.22);
      playTone(520, 'sine', 0.18, 0.09, sfxGain);
    },
    playHarvest: function () {
      if (!ensureContext() || !settings.masterSound) return;
      playNoiseBurst(0.18, 1600, 1.2, 0.22);
      playPluck(440, 0.22, 0.18, sfxGain);
      setTimeout(function () { playPluck(587.33, 0.26, 0.18, sfxGain); }, 70);
    },
    playPickup: function () {
      if (!ensureContext() || !settings.masterSound) return;
      playTone(523.25, 'triangle', 0.16, 0.2, sfxGain);
      setTimeout(function () { playTone(659.25, 'triangle', 0.18, 0.2, sfxGain); }, 70);
      setTimeout(function () { playTone(783.99, 'triangle', 0.24, 0.22, sfxGain); }, 140);
    },
    playObjective: function () {
      if (!ensureContext() || !settings.masterSound) return;
      [440, 554.37, 659.25, 880].forEach(function (n, i) {
        setTimeout(function () { playPluck(n, 0.35, 0.22, sfxGain); }, i * 85);
      });
    },
    playLevelComplete: function () {
      if (!ensureContext() || !settings.masterSound) return;
      [293.66, 369.99, 440, 587.33, 739.99, 880].forEach(function (n, i) {
        setTimeout(function () { playPluck(n, 0.55, 0.26, sfxGain); }, i * 100);
      });
    },
    playVoiceCadence: function (speakerId, syllables) {
      if (!ensureContext() || !settings.masterSound || !settings.fallbackVoiceChime) return;
      var pitchMap = {
        ahmed: 195, ali: 235, aamir: 168, ashan: 265,
        nazeer: 145, azeez: 175, umar: 210, baag: 158,
        doctor: 205, patient: 230, villager: 245, enemy: 120, boss: 105
      };
      var base = pitchMap[speakerId] || 200;
      var count = Math.max(3, Math.min(9, syllables || 5));
      for (var i = 0; i < count; i++) {
        (function (idx) {
          setTimeout(function () {
            var mult = [1.0, 1.12, 0.96, 1.18, 1.05, 0.92][idx % 6];
            playTone(base * mult, 'triangle', 0.12, 0.22, voiceGain);
          }, idx * 105);
        })(i);
      }
    }
  };
})();
