/* Logisim Web — arayüz katmanı.
 * Tüm simülasyon Logisim-evolution 5.1.0 çekirdeğinde (TeaVM ile JS'e derlenmiş) çalışır.
 * Bu dosya yalnızca yerleştirme, çizim ve etkileşim yapar.
 */
(function () {
  "use strict";

  // ---- çekirdek sarmalayıcı ------------------------------------------------
  var core = {
    catalog: function () { return JSON.parse(window.catalog()); },
    reset: function () { return JSON.parse(window.reset()); },
    place: function (n, x, y) { return JSON.parse(window.place(n, x, y)); },
    wire: function (a, ap, b, bp) { return JSON.parse(window.wire(a, ap, b, bp)); },
    wirePoint: function (x1, y1, x2, y2) { return JSON.parse(window.wirePoint(x1, y1, x2, y2)); },
    setPinKind: function (id, inp) { return JSON.parse(window.setPinKind(id, inp)); },
    setInput: function (id, v) { return JSON.parse(window.setInput(id, v)); },
    simulate: function () { return JSON.parse(window.simulate()); },
    version: function () { return window.version(); },
    props: function (id) { return JSON.parse(window.props(id)); },
    setProp: function (id, key, value) { return JSON.parse(window.setProp(id, key, value)); }
  };

  // ---- model ---------------------------------------------------------------
  var GRID = 10;
  var model = { comps: [], wires: [] };
  var mode = "select";          // select | place | wire
  var pendingFactory = null;    // place modunda
  var pendingKind = null;       // "input" | "output"
  var wireStart = null;         // {x,y} veya port
  var selectedId = null;
  var lastSnap = null;
  var dragComp = null;          // sürüklenen bileşen
  var dragStart = null;         // {x,y} fare başlangıcı
  var dragOffset = null;        // {x,y} fare ile bileşen merkezi arasındaki fark
  var ctxMenu = null;           // {x,y,comp} sağ tık menüsü
  var scale = 1;                // zoom oranı (1 = %100)
  var minScale = 0.25;
  var maxScale = 4;
  var panX = 0, panY = 0;       // kaydırma (mantıksal canvas koordinatları)
  var panStart = null;          // orta fare tuşu kaydırması

  // ---- DOM -----------------------------------------------------------------
  var cv = document.getElementById("cv");
  var ctx = cv.getContext("2d");
  var elComps = document.getElementById("kComps");
  var elWires = document.getElementById("kWires");
  var elSim = document.getElementById("kSim");
  var elSize = document.getElementById("kSize");
  var elStatus = document.getElementById("status");
  var elGates = document.getElementById("gates");
  var elLog = document.getElementById("log");
  var elHint = document.getElementById("hint");
  var btnWire = document.getElementById("btnWire");
  var btnSelect = document.getElementById("btnSelect");
  var btnDelete = document.getElementById("btnDelete");

  // Özellikler paneli
  var elPropPanel = document.getElementById("propPanel");
  var elPropTitle = document.getElementById("propTitle");
  var elPropFields = document.getElementById("propFields");
  var btnPropClose = document.getElementById("propClose");

  function log(msg, kind) {
    var div = document.createElement("div");
    if (kind) { div.className = kind; }
    div.textContent = msg;
    elLog.insertBefore(div, elLog.firstChild);
    while (elLog.childNodes.length > 60) { elLog.removeChild(elLog.lastChild); }
  }

  function snap(v) { return Math.round(v / GRID) * GRID; }

  /** Açılış perdesini kaldırır; perde yoksa hiçbir şey yapmaz. */
  function hideBoot() {
    var boot = document.getElementById("boot");
    if (!boot) { return; }
    boot.className = "hidden";
    boot.setAttribute("hidden", "");
    boot.style.display = "none";
  }

  // ---- yardımcılar ---------------------------------------------------------
  function portsOf(comp) { return (comp && comp.ports) || []; }

  function findComp(id) {
    for (var i = 0; i < model.comps.length; i++) {
      if (model.comps[i].id === id) { return model.comps[i]; }
    }
    return null;
  }

  function compAt(x, y) {
    for (var i = model.comps.length - 1; i >= 0; i--) {
      var c = model.comps[i];
      if (x >= c.x - 4 && x <= c.x + c.w + 4 && y >= c.y - 4 && y <= c.y + c.h + 4) {
        return c;
      }
    }
    return null;
  }

  function portAt(x, y) {
    var best = null, bestD = 14 * 14;
    for (var i = 0; i < model.comps.length; i++) {
      var ps = portsOf(model.comps[i]);
      for (var j = 0; j < ps.length; j++) {
        var dx = ps[j].x - x, dy = ps[j].y - y;
        var d = dx * dx + dy * dy;
        if (d <= bestD) { bestD = d; best = { x: ps[j].x, y: ps[j].y, id: model.comps[i].id, port: ps[j].i, dir: ps[j].dir }; }
      }
    }
    return best;
  }
  // ---- yönlendirme (kablo yolu) --------------------------------------------
  function allSegs() {
    var out = [];
    for (var i = 0; i < model.wires.length; i++) {
      out = out.concat(model.wires[i].segs);
    }
    return out;
  }

  function segRect(seg, r, pad) {
    var p = pad || 1;
    if (seg.y1 === seg.y2) {
      return seg.y1 > r.y + p && seg.y1 < r.y + r.h - p
        && Math.max(seg.x1, seg.x2) > r.x + p && Math.min(seg.x1, seg.x2) < r.x + r.w - p;
    }
    return seg.x1 > r.x + p && seg.x1 < r.x + r.w - p
      && Math.max(seg.y1, seg.y2) > r.y + p && Math.min(seg.y1, seg.y2) < r.y + r.h - p;
  }

  function segSegCross(a, b) {
    var ah = a.y1 === a.y2, bh = b.y1 === b.y2;
    if (ah === bh) { return false; } // paralel: çakışma ayrı kontrol edilir
    var h = ah ? a : b, v = ah ? b : a;
    var hx1 = Math.min(h.x1, h.x2), hx2 = Math.max(h.x1, h.x2);
    var vy1 = Math.min(v.y1, v.y2), vy2 = Math.max(v.y1, v.y2);
    return v.x1 > hx1 && v.x1 < hx2 && h.y1 > vy1 && h.y1 < vy2;
  }

  function segsOverlap(a, b) {
    var ah = a.y1 === a.y2, bh = b.y1 === b.y2;
    if (ah !== bh) { return false; }
    if (ah) {
      if (a.y1 !== b.y1) { return false; }
      var a1 = Math.min(a.x1, a.x2), a2 = Math.max(a.x1, a.x2);
      var b1 = Math.min(b.x1, b.x2), b2 = Math.max(b.x1, b.x2);
      return Math.max(a1, b1) < Math.min(a2, b2);
    }
    if (a.x1 !== b.x1) { return false; }
    var c1 = Math.min(a.y1, a.y2), c2 = Math.max(a.y1, a.y2);
    var d1 = Math.min(b.y1, b.y2), d2 = Math.max(b.y1, b.y2);
    return Math.max(c1, d1) < Math.min(c2, d2);
  }

  function pathConflicts(segs, ignoreIds) {
    var existing = allSegs();
    var i, j;
    for (i = 0; i < segs.length; i++) {
      for (j = 0; j < existing.length; j++) {
        if (segSegCross(segs[i], existing[j]) || segsOverlap(segs[i], existing[j])) { return true; }
      }
      for (j = 0; j < segs.length; j++) {
        if (j !== i && (segSegCross(segs[i], segs[j]) || segsOverlap(segs[i], segs[j]))) { return true; }
      }
      for (j = 0; j < model.comps.length; j++) {
        var c = model.comps[j];
        if (ignoreIds.indexOf(c.id) >= 0) { continue; }
        if (segRect(segs[i], c)) { return true; }
      }
    }
    return false;
  }

  function candidates(p1, p2) {
    var out = [];
    if (p1.x === p2.x || p1.y === p2.y) {
      out.push([{ x1: p1.x, y1: p1.y, x2: p2.x, y2: p2.y }]);
      return out;
    }
    var mids = [Math.round((p1.x + p2.x) / 2 / GRID) * GRID];
    var step, k;
    for (step = 1; step <= 8; step++) {
      k = step * 20 * GRID / 10;
      mids.push(mids[0] - k, mids[0] + k);
    }
    for (var i = 0; i < mids.length; i++) {
      var mx = mids[i];
      out.push([
        { x1: p1.x, y1: p1.y, x2: mx, y2: p1.y },
        { x1: mx, y1: p1.y, x2: mx, y2: p2.y },
        { x1: mx, y1: p2.y, x2: p2.x, y2: p2.y }
      ]);
    }
    var yMids = [Math.round((p1.y + p2.y) / 2 / GRID) * GRID];
    for (step = 1; step <= 6; step++) {
      k = step * 20;
      yMids.push(yMids[0] - k, yMids[0] + k);
    }
    for (i = 0; i < yMids.length; i++) {
      var my = yMids[i];
      out.push([
        { x1: p1.x, y1: p1.y, x2: p1.x, y2: my },
        { x1: p1.x, y1: my, x2: p2.x, y2: my },
        { x1: p2.x, y1: my, x2: p2.x, y2: p2.y }
      ]);
    }
    return out;
  }

  function routeWire(p1, p2, ignoreIds) {
    var cands = candidates(p1, p2);
    for (var i = 0; i < cands.length; i++) {
      if (!pathConflicts(cands[i], ignoreIds)) { return cands[i]; }
    }
    return null;
  }

  function portHasWire(p) {
    var segs = allSegs();
    for (var i = 0; i < segs.length; i++) {
      var s = segs[i];
      if ((s.x1 === p.x && s.y1 === p.y) || (s.x2 === p.x && s.y2 === p.y)) { return true; }
    }
    return false;
  }
  // ---- model işlemleri -----------------------------------------------------
  function rebuild() {
    var r0 = core.reset();
    if (!r0.ok) { log("sıfırlama hatası: " + r0.error, "bad"); return; }
    var i;
    for (i = 0; i < model.comps.length; i++) {
      var c = model.comps[i];
      var r = core.place(c.name, c.cx, c.cy);
      if (!r.ok) { log("yerleştirme hatası (" + c.name + "): " + r.error, "bad"); return; }
      c.id = r.component.id;
      c.x = r.component.x; c.y = r.component.y; c.w = r.component.w; c.h = r.component.h;
      c.ports = r.component.ports;
      if (c.kind === "output") {
        var k = core.setPinKind(c.id, false);
        if (!k.ok) { log("pin türü hatası: " + k.error, "bad"); }
        else { c.ports = k.component.ports; }
      } else if (c.kind === "input") {
        var s = core.setInput(c.id, Number(c.value) === 1 ? 1 : 0);
        if (!s.ok) { log("giriş hatası: " + s.error, "bad"); }
      }
    }
    for (i = 0; i < model.wires.length; i++) {
      var segs = model.wires[i].segs;
      for (var j = 0; j < segs.length; j++) {
        var g = segs[j];
        var res = core.wirePoint(g.x1, g.y1, g.x2, g.y2);
        if (!res.ok) { log("kablo hatası: " + res.error, "bad"); }
      }
    }
    refresh();
  }

  function refresh() {
    var t0 = (window.performance && performance.now) ? performance.now() : Date.now();
    var snap = core.simulate();
    var dt = ((window.performance && performance.now) ? performance.now() : Date.now()) - t0;
    if (!snap.ok) { log("simülasyon hatası: " + snap.error, "bad"); return; }
    lastSnap = snap;
    var byId = {};
    snap.components.forEach(function (c) { byId[c.id] = c; });
    model.comps.forEach(function (c) {
      var s = byId[c.id];
      if (s) {
        c.x = s.x; c.y = s.y; c.w = s.w; c.h = s.h;
        c.ports = s.ports; c.kind = s.kind;
        // s.value JSON'dan string gelir; görüntü için sakla, mantık için sayısal value kullan.
        c.disp = s.value;
      }
    });
    elComps.textContent = snap.counts.components;
    elWires.textContent = snap.counts.wires;
    elSim.textContent = dt.toFixed(1) + " ms";
    draw();
  }

  function addComponent(name, kind, cx, cy) {
    model.comps.push({ name: name, kind: kind, cx: cx, cy: cy, value: 0 });
    selectedId = null;
    rebuild();
    log(name + " eklendi (" + cx + "," + cy + ")");
  }

  // ---- özellikler paneli (sağ tık) ----------------------------------------

  function hideCtxMenu() {
    ctxMenu = null;
    elPropPanel.className = "hidden";
  }

  function applyProp(key, value) {
    if (selectedId === null) { return; }
    var res = core.setProp(selectedId, key, value);
    if (!res.ok) { log("özellik hatası: " + res.error, "bad"); return; }
    rebuild();
  }

  function renderProps(comp) {
    var r = core.props(comp.id);
    if (!r.ok) { log("özellik okunamadı: " + r.error, "bad"); return; }
    elPropTitle.textContent = r.name + " (" + r.kind + ")";
    elPropFields.innerHTML = "";
    r.items.forEach(function (item) {
      var row = document.createElement("div");
      row.className = "prop-row";
      var label = document.createElement("label");
      label.textContent = item.key;
      row.appendChild(label);

      var input;
      if (item.type === "choice") {
        input = document.createElement("select");
        item.choices.forEach(function (c) {
          var o = document.createElement("option");
          o.value = c;
          o.textContent = c;
          if (c === item.value) { o.selected = true; }
          input.appendChild(o);
        });
        input.addEventListener("change", function () { applyProp(item.key, input.value); });
      } else if (item.type === "int") {
        input = document.createElement("input");
        input.type = "number";
        input.min = item.min;
        input.max = item.max;
        input.value = item.value;
        input.addEventListener("change", function () { applyProp(item.key, input.value); });
      } else {
        input = document.createElement("input");
        input.type = "text";
        input.value = item.value;
        input.addEventListener("change", function () { applyProp(item.key, input.value); });
      }
      row.appendChild(input);
      elPropFields.appendChild(row);
    });
    elPropPanel.style.left = ctxMenu.x + "px";
    elPropPanel.style.top = ctxMenu.y + "px";
    elPropPanel.className = "";
  }

  function showCtxMenu(x, y, comp) {
    ctxMenu = { x: x, y: y, comp: comp };
    selectedId = comp.id;
    renderProps(comp);
    draw();
  }

  // ---- sürükle bırak ------------------------------------------------------

  function startDrag(comp, clientX, clientY) {
    dragComp = comp;
    dragStart = { x: clientX, y: clientY };
    dragOffset = { x: clientX - comp.cx, y: clientY - comp.cy };
    selectedId = comp.id;
    mode = "select";
    btnSelect.setAttribute("aria-pressed", "true");
    btnWire.setAttribute("aria-pressed", "false");
    draw();
  }

  function moveDrag(clientX, clientY) {
    if (!dragComp) { return; }
    var r = cv.getBoundingClientRect();
    var sx = cv.width / r.width, sy = cv.height / r.height;
    var dx = ((clientX - dragStart.x) * sx) / scale;
    var dy = ((clientY - dragStart.y) * sy) / scale;
    dragComp.cx = snap(dragComp.cx + dx);
    dragComp.cy = snap(dragComp.cy + dy);
    // çizim konumu (x,y) ve portları da hareket ettir (sadece görsel, rebuild yok)
    dragComp.x = dragComp.cx - (dragComp.w || 60) / 2;
    dragComp.y = dragComp.cy - (dragComp.h || 60) / 2;
    if (dragComp.ports) {
      dragComp.ports.forEach(function (p) {
        p.x += dx;
        p.y += dy;
      });
    }
    dragStart = { x: clientX, y: clientY };
    draw();
  }

  function endDrag() {
    if (!dragComp) { return; }
    rebuild();
    selectedId = dragComp.id;  // rebuild() atar bileşen kimliğini; yeni ID'yi takip et
    log("taşıdı: " + dragComp.name + " → (" + dragComp.cx + "," + dragComp.cy + ")");
    dragComp = null;
    dragStart = null;
    dragOffset = null;
    draw();
  }

  function connect(a, b) {
    if (a.x === b.x && a.y === b.y) { log("aynı port seçildi", "bad"); return; }
    if (portHasWire(a)) { log("bu portta zaten kablo var (fan-out v1'de yok)", "bad"); return; }
    if (portHasWire(b)) { log("hedef portta zaten kablo var", "bad"); return; }
    var segs = routeWire(a, b, [a.id, b.id]);
    if (!segs) { log("kablo için çakışmasız yol yok — bileşenleri kaydır", "bad"); return; }
    model.wires.push({ segs: segs });
    rebuild();
    log("kablo: (" + a.x + "," + a.y + ") → (" + b.x + "," + b.y + ")");
  }

  function toggle(c) {
    if (c.kind !== "input") { return; }
    c.value = (Number(c.value) === 1) ? 0 : 1;
    rebuild();
  }

  function removeComp(c) {
    var ps = portsOf(c);
    function touches(seg) {
      for (var i = 0; i < ps.length; i++) {
        var p = ps[i];
        if ((seg.x1 === p.x && seg.y1 === p.y) || (seg.x2 === p.x && seg.y2 === p.y)) { return true; }
        if (seg.y1 === seg.y2 && seg.y1 === p.y
          && p.x > Math.min(seg.x1, seg.x2) && p.x < Math.max(seg.x1, seg.x2)) { return true; }
        if (seg.x1 === seg.x2 && seg.x1 === p.x
          && p.y > Math.min(seg.y1, seg.y2) && p.y < Math.max(seg.y1, seg.y2)) { return true; }
      }
      return false;
    }
    var before = model.wires.length;
    model.wires = model.wires.filter(function (w) { return !w.segs.some(touches); });
    model.comps = model.comps.filter(function (x) { return x !== c; });
    selectedId = null;
    rebuild();
    log("silindi; " + (before - model.wires.length) + " kablo da kaldırıldı");
  }

  function clearAll() {
    model.comps = [];
    model.wires = [];
    selectedId = null;
    wireStart = null;
    rebuild();
    log("devre temizlendi", "hi");
  }

  /** Örnek: A,B → XOR → NOT → S1 (XNOR) ve XOR çıkışından T ile S2 (XOR). */
  function demo() {
    clearAll();
    model.comps = [
      { name: "Pin", kind: "input", cx: 80, cy: 160, value: 0 },
      { name: "Pin", kind: "input", cx: 80, cy: 240, value: 0 },
      { name: "XOR Gate", kind: "gate", cx: 280, cy: 200 },
      { name: "NOT Gate", kind: "gate", cx: 420, cy: 200 },
      { name: "Pin", kind: "output", cx: 560, cy: 200 },
      { name: "Pin", kind: "output", cx: 560, cy: 320 }
    ];
    model.wires = [
      { segs: [{ x1: 80, y1: 160, x2: 155, y2: 160 }, { x1: 155, y1: 160, x2: 155, y2: 180 }, { x1: 155, y1: 180, x2: 230, y2: 180 }] },
      { segs: [{ x1: 80, y1: 240, x2: 155, y2: 240 }, { x1: 155, y1: 240, x2: 155, y2: 220 }, { x1: 155, y1: 220, x2: 230, y2: 220 }] },
      { segs: [{ x1: 280, y1: 200, x2: 390, y2: 200 }] },
      { segs: [{ x1: 420, y1: 200, x2: 560, y2: 200 }] },
      { segs: [{ x1: 340, y1: 200, x2: 340, y2: 320 }, { x1: 340, y1: 320, x2: 560, y2: 320 }] }
    ];
    rebuild();
    log("örnek devre yüklendi: XNOR (S1) ve XOR (S2)", "hi");
  }
  // ---- çizim ---------------------------------------------------------------
  function cssVar(n) {
    return getComputedStyle(document.body).getPropertyValue(n).trim();
  }

  function shorten(name) {
    var n = name.replace(" Gate", "");
    if (name === "Controlled Buffer") { return "CTRL"; }
    if (name === "Controlled Inverter") { return "CTRL-INV"; }
    if (name === "Odd Parity") { return "ODD"; }
    if (name === "Even Parity") { return "EVEN"; }
    return n.toUpperCase();
  }

  function isNegated(name) {
    return name.indexOf("NOT") === 0 || name.indexOf("NAND") === 0
      || name.indexOf("NOR") === 0 || name.indexOf("XNOR") === 0
      || name.indexOf("Inverter") > 0;
  }

  function drawGate(c, wireColor) {
    var x = c.x, y = c.y, w = c.w, h = c.h;
    var name = c.name;
    var midY = y + h / 2;
    var bubble = isNegated(name) ? 7 : 0;
    var bodyW = w - bubble;
    ctx.beginPath();
    if (name.indexOf("AND") === 0 || name.indexOf("NAND") === 0) {
      ctx.moveTo(x, y);
      ctx.lineTo(x + bodyW * 0.55, y);
      ctx.arc(x + bodyW * 0.55, midY, h / 2, -Math.PI / 2, Math.PI / 2);
      ctx.lineTo(x, y + h);
      ctx.closePath();
    } else if (name.indexOf("OR") === 0 || name.indexOf("NOR") === 0
      || name.indexOf("XOR") === 0 || name.indexOf("XNOR") === 0) {
      ctx.moveTo(x, y);
      ctx.quadraticCurveTo(x + bodyW * 0.55, y, x + bodyW, midY);
      ctx.quadraticCurveTo(x + bodyW * 0.55, y + h, x, y + h);
      ctx.quadraticCurveTo(x + bodyW * 0.22, midY, x, y);
      ctx.closePath();
    } else if (name.indexOf("NOT") === 0 || name.indexOf("Buffer") === 0) {
      ctx.moveTo(x, y);
      ctx.lineTo(x + bodyW, midY);
      ctx.lineTo(x, y + h);
      ctx.closePath();
    } else {
      var r = 4;
      ctx.moveTo(x + r, y);
      ctx.lineTo(x + bodyW - r, y);
      ctx.quadraticCurveTo(x + bodyW, y, x + bodyW, y + r);
      ctx.lineTo(x + bodyW, y + h - r);
      ctx.quadraticCurveTo(x + bodyW, y + h, x + bodyW - r, y + h);
      ctx.lineTo(x + r, y + h);
      ctx.quadraticCurveTo(x, y + h, x, y + h - r);
      ctx.lineTo(x, y + r);
      ctx.quadraticCurveTo(x, y, x + r, y);
      ctx.closePath();
    }
    ctx.fillStyle = cssVar("--panel");
    ctx.fill();
    ctx.strokeStyle = wireColor;
    ctx.lineWidth = 2;
    ctx.stroke();

    if (bubble) {
      ctx.beginPath();
      ctx.arc(x + bodyW + bubble / 2 - 1, midY, bubble / 2, 0, Math.PI * 2);
      ctx.fillStyle = cssVar("--panel");
      ctx.fill();
      ctx.stroke();
    }

    ctx.fillStyle = cssVar("--ink");
    ctx.font = "600 11px ui-monospace, Menlo, Consolas, monospace";
    ctx.textAlign = "center";
    ctx.textBaseline = "middle";
    ctx.fillText(shorten(name), x + bodyW * 0.45, midY);
    ctx.textAlign = "start";
  }

  function valueColor(v) {
    if (v === "1") { return cssVar("--on"); }
    if (v === "0") { return cssVar("--muted"); }
    return "#d14343";
  }

  function drawPin(c, wireColor) {
    var isInput = c.kind === "input";
    var v = (c.disp !== undefined && c.disp !== "") ? c.disp : String(c.value);
    var col = valueColor(v);
    var cx = c.x + c.w / 2, cy = c.y + c.h / 2, r = Math.max(9, c.w / 2);
    ctx.beginPath();
    if (isInput) {
      ctx.rect(cx - r, cy - r, r * 2, r * 2);
      ctx.fillStyle = v === "1" ? col : cssVar("--panel");
      ctx.fill();
      ctx.strokeStyle = col;
    } else {
      ctx.arc(cx, cy, r, 0, Math.PI * 2);
      ctx.fillStyle = v === "1" ? col : cssVar("--panel");
      ctx.fill();
      ctx.strokeStyle = col;
    }
    ctx.lineWidth = 2;
    ctx.stroke();
    ctx.fillStyle = v === "1" ? "#fff" : col;
    ctx.font = "700 11px ui-monospace, Menlo, Consolas, monospace";
    ctx.textAlign = "center";
    ctx.textBaseline = "middle";
    ctx.fillText(v === "" ? "?" : v, cx, cy + 0.5);
    ctx.textAlign = "start";
  }

  function draw() {
    var W = cv.width, H = cv.height;
    var wireColor = cssVar("--wire");
    ctx.clearRect(0, 0, W, H);

    ctx.save();
    ctx.translate(panX, panY);
    ctx.scale(scale, scale);

    // ızgara
    ctx.strokeStyle = cssVar("--grid");
    ctx.lineWidth = 1;
    for (var gx = 0; gx <= W; gx += 20) {
      ctx.globalAlpha = gx % 100 === 0 ? 0.9 : 0.45;
      ctx.beginPath(); ctx.moveTo(gx + 0.5, 0); ctx.lineTo(gx + 0.5, H); ctx.stroke();
    }
    for (var gy = 0; gy <= H; gy += 20) {
      ctx.globalAlpha = gy % 100 === 0 ? 0.9 : 0.45;
      ctx.beginPath(); ctx.moveTo(0, gy + 0.5); ctx.lineTo(W, gy + 0.5); ctx.stroke();
    }
    ctx.globalAlpha = 1;

    // kablolar
    ctx.strokeStyle = wireColor;
    ctx.lineWidth = 2.5;
    ctx.lineCap = "round";
    ctx.lineJoin = "round";
    model.wires.forEach(function (w) {
      ctx.beginPath();
      w.segs.forEach(function (s, i) {
        if (i === 0) { ctx.moveTo(s.x1, s.y1); } else { ctx.moveTo(s.x1, s.y1); }
        ctx.lineTo(s.x2, s.y2);
      });
      ctx.stroke();
    });

    // bileşenler
    model.comps.forEach(function (c) {
      if (c.name === "Pin") { drawPin(c, wireColor); } else { drawGate(c, wireColor); }
      if (c.id === selectedId) {
        ctx.strokeStyle = cssVar("--accent");
        ctx.setLineDash([5, 4]);
        ctx.lineWidth = 3;
        ctx.strokeRect(c.x - 5, c.y - 5, c.w + 10, c.h + 10);
        ctx.setLineDash([]);
      }
      portsOf(c).forEach(function (p) {
        ctx.beginPath();
        ctx.arc(p.x, p.y, 3, 0, Math.PI * 2);
        ctx.fillStyle = cssVar("--accent");
        ctx.globalAlpha = 0.75;
        ctx.fill();
        ctx.globalAlpha = 1;
      });
    });

    if (wireStart) {
      ctx.strokeStyle = cssVar("--accent");
      ctx.lineWidth = 2;
      ctx.beginPath();
      ctx.arc(wireStart.x, wireStart.y, 8, 0, Math.PI * 2);
      ctx.stroke();
    }
    ctx.restore();
  }
  // ---- etkileşim -----------------------------------------------------------
  function setMode(m) {
    mode = m;
    if (m !== "wire") { wireStart = null; }
    if (m !== "place") { pendingFactory = null; pendingKind = null; }
    btnWire.setAttribute("aria-pressed", m === "wire" ? "true" : "false");
    btnSelect.setAttribute("aria-pressed", m === "select" ? "true" : "false");
    document.querySelectorAll("[data-pin]").forEach(function (b) {
      b.setAttribute("aria-pressed", (m === "place" && b.getAttribute("data-pin") === pendingKind) ? "true" : "false");
    });
    cv.style.cursor = m === "place" ? "crosshair" : (m === "wire" ? "cell" : "default");
    hintFor(m);
    draw();
  }

  function hintFor(m) {
    if (m === "wire") { elHint.textContent = "Kablo: önce kaynak porta, sonra hedef porta tıkla."; }
    else if (m === "place") { elHint.textContent = "Yerleştirme: tuvale tıkla. Izgara 10 birim."; }
    else { elHint.textContent = "Seç: bileşene tıkla. Giriş pinine tıklayınca 0/1 değişir."; }
  }

  function updateZoomLabel() {
    var el = document.getElementById("zoomLevel");
    if (el) { el.textContent = Math.round(scale * 100) + "%"; }
  }

  // Belirli bir CSS noktasını sabit tutarak yeni ölçeğe geç
  function zoomAt(newScale, cx, cy) {
    if (newScale < minScale) newScale = minScale;
    if (newScale > maxScale) newScale = maxScale;
    if (newScale === scale) { return; }
    var lx = (cx - panX) / scale;
    var ly = (cy - panY) / scale;
    scale = newScale;
    panX = cx - lx * scale;
    panY = cy - ly * scale;
    draw();
    updateZoomLabel();
  }

  function zoomIn() {
    var r = cv.getBoundingClientRect();
    zoomAt(Math.min(scale * 1.2, maxScale), r.width / 2, r.height / 2);
  }

  function zoomOut() {
    var r = cv.getBoundingClientRect();
    zoomAt(Math.max(scale / 1.2, minScale), r.width / 2, r.height / 2);
  }

  function pickFactory(name, kind) {
    pendingFactory = name;
    pendingKind = kind;
    setMode("place");
  }

  function canvasPoint(ev) {
    var r = cv.getBoundingClientRect();
    var sx = cv.width / r.width, sy = cv.height / r.height;
    var cx = (ev.clientX - r.left) * sx;
    var cy = (ev.clientY - r.top) * sy;
    return {
      x: snap((cx - panX) / scale),
      y: snap((cy - panY) / scale)
    };
  }

  cv.addEventListener("pointerdown", function (ev) {
    // Sağ tık contextmenu ile işlenir; burada sadece sol/orthok tık
    if (ev.button === 2) { return; }

    // Orta tuş: kaydırma (pan) başlat
    if (ev.button === 1) {
      ev.preventDefault();
      panStart = { x: ev.clientX, y: ev.clientY, panX: panX, panY: panY };
      cv.style.cursor = "grabbing";
      return;
    }

    ev.preventDefault();
    var pt = canvasPoint(ev);

    if (mode === "place" && pendingFactory) {
      addComponent(pendingFactory, pendingKind || "gate", pt.x, pt.y);
      if (!ev.shiftKey) { setMode("select"); } else { setMode("place"); }
      return;
    }

    if (mode === "wire") {
      // Kablonun her iki ucu da boşta kalabilir (fan-out / geçici uçlar için)
      if (!wireStart) {
        wireStart = { x: pt.x, y: pt.y, id: null };
        draw();
        return;
      }
      var end = { x: pt.x, y: pt.y, id: null };
      // Her iki ucu da aynı nokta olmasın
      if (wireStart.x === end.x && wireStart.y === end.y) {
        log("aynı nokta seçildi", "bad"); wireStart = null; draw(); return;
      }
      var segs = routeWire(wireStart, end, []);
      if (!segs) { log("kablo için çakışmasız yol yok", "bad"); wireStart = null; draw(); return; }
      model.wires.push({ segs: segs });
      rebuild();
      wireStart = null;
      draw();
      return;
    }

    // Select modu: sol tık ile seçim veya sürükleme başlangıcı
    var c = compAt(pt.x, pt.y);
    if (window.__LSDEBUG) {
      (window.__hits = window.__hits || []).push({
        x: pt.x, y: pt.y, hit: c ? c.id : null,
        vals: model.comps.map(function (k) { return k.id + ":" + k.value + "(" + typeof k.value + ")"; }).join(",")
      });
    }
    if (c) {
      selectedId = c.id;
      if (c.kind === "input") { toggle(c); return; }
      startDrag(c, ev.clientX, ev.clientY);
      return;
    }
    selectedId = null;
    hideCtxMenu();
    draw();
  });

  cv.addEventListener("pointermove", function (ev) {
    if (panStart) {
      var r = cv.getBoundingClientRect();
      var sx = cv.width / r.width, sy = cv.height / r.height;
      var dx = ((ev.clientX - panStart.x) * sx) / scale;
      var dy = ((ev.clientY - panStart.y) * sy) / scale;
      panX = panStart.panX + dx;
      panY = panStart.panY + dy;
      draw();
      return;
    }
    if (dragComp) {
      moveDrag(ev.clientX, ev.clientY);
    }
  });

  cv.addEventListener("pointerup", function (ev) {
    if (ev.button === 1) {
      panStart = null;
      cv.style.cursor = "";
      return;
    }
    endDrag();
  });

  // Ctrl + tekerleyici: fare imlecinin olduğu noktaya odaklanarak zoom
  cv.addEventListener("wheel", function (ev) {
    if (!ev.ctrlKey) { return; }
    ev.preventDefault();
    var factor = ev.deltaY < 0 ? 1.15 : (1 / 1.15);
    var r = cv.getBoundingClientRect();
    var sx = cv.width / r.width, sy = cv.height / r.height;
    var cx = (ev.clientX - r.left) * sx;
    var cy = (ev.clientY - r.top) * sy;
    zoomAt(Math.min(Math.max(scale * factor, minScale), maxScale), cx, cy);
  }, { passive: false });

  // Çevreye tıklandığında özellikler panelini kapat
  document.addEventListener("pointerdown", function (ev) {
    if (ctxMenu && !elPropPanel.contains(ev.target)) {
      hideCtxMenu();
      draw();
    }
  });

  document.addEventListener("keydown", function (ev) {
    if ((ev.key === "Delete" || ev.key === "Backspace") && selectedId !== null) {
      var c = findComp(selectedId);
      if (c) { removeComp(c); ev.preventDefault(); }
    }
    if (ev.key === "Escape") { setMode("select"); }
  });

  btnWire.addEventListener("click", function () { setMode("wire"); });
  btnSelect.addEventListener("click", function () { setMode("select"); });
  btnDelete.addEventListener("click", function () {
    var c = selectedId !== null ? findComp(selectedId) : null;
    if (c) { removeComp(c); } else { log("önce bir bileşen seç", "bad"); }
  });
  document.getElementById("btnClear").addEventListener("click", clearAll);
  document.getElementById("btnDemo").addEventListener("click", demo);
  document.getElementById("btnZoomIn").addEventListener("click", zoomIn);
  document.getElementById("btnZoomOut").addEventListener("click", zoomOut);
  btnPropClose.addEventListener("click", hideCtxMenu);
  cv.addEventListener("contextmenu", function (ev) {
    ev.preventDefault();
    var pt = canvasPoint(ev);
    var c = compAt(pt.x, pt.y);
    hideCtxMenu();
    if (c) { showCtxMenu(ev.clientX, ev.clientY, c); }
  });
  document.querySelectorAll("[data-pin]").forEach(function (b) {
    b.addEventListener("click", function () {
      pickFactory("Pin", b.getAttribute("data-pin") === "in" ? "input" : "output");
    });
  });

  // ---- başlat --------------------------------------------------------------
  function init() {
    elStatus.textContent = core.version();
    var cat = core.catalog();
    var gates = cat.gates || [];
    gates.forEach(function (name) {
      var b = document.createElement("button");
      b.textContent = shorten(name);
      b.title = name + " ekle";
      b.addEventListener("click", function () { pickFactory(name, "gate"); });
      elGates.appendChild(b);
    });

    fetch("../build/generated/teavm/js/logisim-web-core.js", { method: "HEAD" })
      .then(function (r) {
        var len = r.headers.get("content-length");
        elSize.textContent = len ? (Number(len) / 1024).toFixed(0) + " KB" : "—";
      })
      .catch(function () { elSize.textContent = "—"; });

    window.addEventListener("resize", function () { draw(); });
    demo();
    setMode("select");
    updateZoomLabel();
    log("hazır — " + gates.length + " kapı yüklendi", "hi");

    // Test/otomasyon kancası (üretimde tanımsız; yalnızca window.__LSDEBUG ile açılır)
    if (window.__LSDEBUG) {
      window.__lsDebug = { compAt: compAt, portAt: portAt, model: model, toggle: toggle, rebuild: rebuild };
    }

    // Açılış perdesini kaldır (arayüz gerçekten hazır).
    // Perde script'ten sonra DOM'a girme ihtimaline karşı hem şimdi hem DOM hazır olunca dene.
    window.__lsReady = true;
    hideBoot();
    if (document.readyState === "loading") {
      document.addEventListener("DOMContentLoaded", hideBoot);
    }
    window.addEventListener("load", hideBoot);
    // Son güvenlik ağı: perde bir şekilde kalmışsa görünmez yap
    setTimeout(hideBoot, 1500);
  }

  try {
    init();
  } catch (e) {
    elStatus.textContent = "hata";
    log("başlatma hatası: " + (e && e.message ? e.message : e), "bad");
  }
})();