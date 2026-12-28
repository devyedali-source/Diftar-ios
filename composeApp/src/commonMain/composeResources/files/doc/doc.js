/*
 * ورقة «تحريراتي»: صفحة واحدة للكتابة والتصفح والطباعة (ما يراه الأستاذ وهو يكتب هو ما يُطبع).
 *   DOC.mode: "edit" (الكتابة على الورقة مباشرة) | "view" (التصفح والقراءة) | "print" (PDF)
 *   DOC.body: نص الورقة؛ يبدأ بـ <!--html--> للورقة المكتوبة بالمحرر، وإلا فهو نص قديم يُحوَّل.
 * العناصر الخاصة تُحفظ «فارغة» بمعطياتها، وتُرسم عند الفتح:
 *   <span class="mx" data-tex="...">  معادلة KaTeX (و class="mx d" معادلة في سطر مستقل)
 *   <div class="fig gr" data-spec="..."> منحنى       <img data-id="..."> صورة (من DOC.images)
 *   <div class="quran" data-ref="24:1-3"> آيات من المصحف (من DOC.quran أو من التطبيق)
 *   <div class="lines" data-n="3"> سطور الإجابة     <div class="ntext"> نص مرقّم الأسطر
 */
(function () {
  "use strict";
  var D = window.DOC || {};
  var MODE = D.mode || "print";
  var HTML_MARK = "<!--html-->";

  function esc(s) {
    return String(s).replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
  }
  // نص قرآني منسوخ بترميز خط مجمع الملك فهد: علامات التنوين المتتابع بالرموز القياسية ليعرضها خط المصحف
  function qfix(q) { return q.replace(/\u0656/g, "\u08F2").replace(/\u0657/g, "\u08F0").replace(/\u065E/g, "\u08F1"); }
  function bridge() { return window.Bridge || null; }

  /* ---------- النص القديم (كتابة بالعلامات) ← HTML ---------- */
  function mdInline(s) {
    var out = "", re = /\$\$[\s\S]+?\$\$|\$[^$]+?\$/g, m, last = 0;
    while ((m = re.exec(s)) !== null) {
      out += fmt(s.slice(last, m.index));
      var d = m[0].charAt(1) === "$", tex = d ? m[0].slice(2, -2) : m[0].slice(1, -1);
      out += '<span class="mx' + (d ? " d" : "") + '" data-tex="' + esc(tex) + '"></span>';
      last = m.index + m[0].length;
    }
    return out + fmt(s.slice(last));
  }
  function fmt(t) {
    return esc(t).replace(/\*\*([^*]+)\*\*/g, "<b>$1</b>").replace(/__([^_]+)__/g, "<u>$1</u>")
      .replace(/﴿([^﴾]*)﴾/g, function (_, q) { return '<span class="qr">﴿' + qfix(q) + "﴾</span>"; });
  }
  function mdToHtml(src) {
    var lines = String(src || "").replace(/\r/g, "").split("\n"), out = [], i = 0, m;
    while (i < lines.length) {
      var ln = lines[i], tr = ln.trim();
      if (/^\|.*\|$/.test(tr)) {
        var rows = [];
        while (i < lines.length && /^\|.*\|$/.test(lines[i].trim())) { rows.push(lines[i].trim()); i++; }
        rows = rows.filter(function (r) { return !/^\|[\s:|-]+\|$/.test(r); });
        out.push("<table>" + rows.map(function (r, k) {
          return "<tr>" + r.slice(1, -1).split("|").map(function (c) {
            return (k === 0 ? "<th>" : "<td>") + mdInline(c.trim()) + (k === 0 ? "</th>" : "</td>");
          }).join("") + "</tr>";
        }).join("") + "</table>");
        continue;
      }
      if (/^\[\[\s*(نص|texte|text)\s*\]\]$/i.test(tr)) {
        i++;
        var rowsT = [];
        while (i < lines.length && !/^\[\[\s*\/\s*(نص|texte|text)\s*\]\]$/i.test(lines[i].trim())) {
          rowsT.push("<div>" + (lines[i].trim() ? mdInline(lines[i]) : "<br>") + "</div>"); i++;
        }
        i++;
        out.push('<div class="ntext">' + rowsT.join("") + "</div>");
        continue;
      }
      i++;
      if (!tr) { out.push("<p><br></p>"); continue; }
      if ((m = /^\[\[\s*(?:قرآن|القرآن|coran|quran)\s*:\s*(\d+)\s*:\s*(\d+)(?:\s*-\s*(\d+))?\s*\]\]$/i.exec(tr))) {
        out.push('<div class="quran" data-ref="' + m[1] + ":" + m[2] + "-" + (m[3] || m[2]) + '"></div>'); continue;
      }
      if ((m = /^\[\[\s*(?:courbe|curve|منحنى)\s*:(.+)\]\]$/i.exec(tr))) { out.push('<div class="fig gr" data-spec="' + esc(m[1].trim()) + '"></div>'); continue; }
      if ((m = /^\[\[\s*img\s*:\s*([\w-]+)\s*(?:\|\s*(\d+))?\s*\]\]$/i.exec(tr))) {
        out.push('<div class="fig"><img data-id="' + m[1] + '" style="width:' + (m[2] ? Math.min(100, +m[2]) : 60) + '%"></div>'); continue;
      }
      if ((m = /^\[\[\s*(?:سطور|lignes|lines)\s*:\s*(\d+)\s*\]\]$/i.exec(tr))) { out.push('<div class="lines" data-n="' + Math.min(40, +m[1]) + '"></div>'); continue; }
      if (/^\[\[\s*(?:صفحة|page)\s*\]\]$/i.test(tr)) { out.push('<div class="pbreak"></div>'); continue; }
      if (tr.indexOf("***") > 0) {
        var hs = tr.split("***");
        out.push('<div class="bayt"><span>' + mdInline(hs[0].trim()) + "</span><span>" + mdInline(hs.slice(1).join(" ").trim()) + "</span></div>");
        continue;
      }
      if ((m = /^#\s*(.*)$/.exec(tr))) {
        var pr = m[1].split("||");
        out.push("<h3><span>" + mdInline(pr[0].trim()) + "</span>" + (pr[1] ? '<span class="r">' + mdInline(pr[1].trim()) + "</span>" : "") + "</h3>");
        continue;
      }
      if ((m = /^>\s*(.*)$/.exec(tr))) { out.push('<p class="box">' + mdInline(m[1]) + "</p>"); continue; }
      if ((m = /^\^\s*(.*)$/.exec(tr))) { out.push('<p style="text-align:center">' + mdInline(m[1]) + "</p>"); continue; }
      out.push("<p>" + mdInline(ln) + "</p>");
    }
    return out.join("");
  }

  /* ---------- رسم العناصر الخاصة ---------- */
  var seq = 0;
  function key(e) { if (!e.getAttribute("data-k")) e.setAttribute("data-k", "k" + (++seq)); return e.getAttribute("data-k"); }

  function quranData(ref) {
    var q = (D.quran || {})[ref];
    if (q) return q;
    try { var b = bridge(); if (b && b.quran) { q = JSON.parse(b.quran(ref)); (D.quran = D.quran || {})[ref] = q; return q; } } catch (e) {}
    return null;
  }
  function drawQuran(e) {
    var ref = e.getAttribute("data-ref") || "", Q = quranData(ref), p = ref.split(/[:-]/);
    if (!Q || !Q.v || !Q.v.length) { e.innerHTML = '<span class="err">' + esc(ref) + "</span>"; return; }
    var h = '<span class="br">﴿</span>';
    Q.v.forEach(function (v) { h += esc(v.t) + ' <span class="an">' + v.a + "</span> "; });
    h += '<span class="br">﴾</span><span class="ref">[' + esc(Q.s) + ": " + (p[1] === p[2] ? p[1] : p[1] + " - " + p[2]) + "]</span>";
    e.innerHTML = h;
  }
  function drawMath(e) {
    try {
      katex.render(e.getAttribute("data-tex") || "", e, { displayMode: e.classList.contains("d"), throwOnError: false, strict: "ignore" });
    } catch (x) { e.textContent = e.getAttribute("data-tex"); }
  }
  function drawGraph(e) {
    try { e.innerHTML = window.DocPlot.plot(e.getAttribute("data-spec") || ""); }
    catch (x) { e.innerHTML = '<span class="err">' + esc(e.getAttribute("data-spec") || "") + "</span>"; }
  }
  function drawLines(e) {
    var n = Math.max(1, Math.min(40, +(e.getAttribute("data-n") || 3))), h = "";
    for (var i = 0; i < n; i++) h += "<div></div>";
    e.innerHTML = h;
  }
  function renumber(root) {
    root.querySelectorAll(".ntext").forEach(function (t) {
      var n = 0;
      Array.prototype.forEach.call(t.children, function (c) {
        if (c.textContent.trim()) { n++; if (n % 5 === 0) c.setAttribute("data-n", n); else c.removeAttribute("data-n"); }
        else c.removeAttribute("data-n");
      });
    });
  }
  var LOCKED = ".mx, .gr, .quran, .lines, .pbreak, .fig";
  function hydrate(root) {
    root.querySelectorAll(".mx:empty").forEach(drawMath);
    root.querySelectorAll(".gr:empty").forEach(drawGraph);
    root.querySelectorAll(".quran:empty").forEach(drawQuran);
    root.querySelectorAll(".lines:empty").forEach(drawLines);
    root.querySelectorAll("img[data-id]").forEach(function (im) {
      var b = (D.images || {})[im.getAttribute("data-id")];
      if (b && !im.getAttribute("src")) im.src = "data:image/jpeg;base64," + b;
    });
    root.querySelectorAll(LOCKED).forEach(function (e) { e.setAttribute("contenteditable", "false"); key(e); });
    renumber(root);
  }
  /* الورقة للحفظ: العناصر الخاصة بمعطياتها فقط */
  function clean(root) {
    var c = root.cloneNode(true);
    c.querySelectorAll(".mx, .gr, .quran, .lines").forEach(function (e) { e.innerHTML = ""; });
    c.querySelectorAll("img[data-id]").forEach(function (im) { im.removeAttribute("src"); });
    c.querySelectorAll("[data-k]").forEach(function (e) { e.removeAttribute("data-k"); });
    c.querySelectorAll("[contenteditable]").forEach(function (e) { e.removeAttribute("contenteditable"); });
    c.querySelectorAll('[style=""], [data-c]').forEach(function (e) { e.removeAttribute("style"); e.removeAttribute("data-c"); });
    return HTML_MARK + c.innerHTML;
  }

  /* ---------- الرأس والطابع ---------- */
  /* رأسية الإدارة الرسمية: العربية يمينًا والفرنسية يسارًا والشعار في الوسط، ثم المؤسسة والرقم، ثم نوع الوثيقة وعنوانها */
  function adminHeader() {
    var A = D.admin, h = D.head || {}, L = A.labels || {};
    var ar = (A.ar || []).map(function (t, i) { return "<div" + (i === 0 ? ' class="b"' : "") + ">" + esc(t) + "</div>"; }).join("");
    var fr = (A.fr || []).map(function (t, i) { return "<div" + (i === 0 ? ' class="b"' : "") + ">" + esc(t) + "</div>"; }).join("");
    var right = document.documentElement.dir === "rtl";
    var info = "<div><b>" + esc(L.school) + "</b> " + esc(A.school || "") + (A.wilaya ? " — <b>" + esc(L.wilaya) + "</b> " + esc(A.wilaya) : "") + "</div>" +
      (h.number ? "<div><b>" + esc(L.number) + "</b> " + esc(h.number) + "</div>" : "");
    return '<div class="ahead" id="head"><div class="off"><div class="ar">' + ar + '</div><div class="seal">' +
      (A.seal ? '<img src="data:image/png;base64,' + A.seal + '">' : "") + '</div><div class="fr">' + fr + "</div></div>" +
      '<div class="ainfo">' + info + "</div>" +
      '<div class="atitle"><div class="t">' + esc(D.typeLabel || "") + "</div>" + (D.title ? '<div class="s">' + esc(D.title) + "</div>" : "") + "</div></div>";
  }
  /* توقيع المدير في آخر الوثيقة: مكان التحرير وتاريخه، ثم «المدير» واسمه، ومكان الختم والتوقيع */
  function adminSign() {
    var A = D.admin, h = D.head || {}, L = A.labels || {};
    var when = (h.place ? esc(L.place) + " " + esc(h.place) + " " : "") + (h.date ? esc(L.at) + " " + esc(h.date) : "");
    return '<div class="asign" id="stamp">' + (when ? '<div class="when">' + when + "</div>" : "") +
      '<div class="who">' + esc(L.director) + "</div>" + (h.director ? '<div class="name">' + esc(h.director) + "</div>" : "") +
      '<div class="space"></div></div>';
  }
  function header() {
    if (D.admin) return adminHeader();
    var h = D.head || {}, L = D.labels || {};
    var title = D.title ? esc(D.title) : esc(D.typeLabel || "");
    var r2 = [];
    if (h.teacher) r2.push("<div><b>" + esc(L.teacher) + "</b> " + esc(h.teacher) + "</div>");
    if (D.subject) r2.push("<div><b>" + esc(L.subject) + "</b> " + esc(D.subject) + "</div>");
    if (h.duration) r2.push("<div><b>" + esc(L.duration) + "</b> " + esc(h.duration) + "</div>");
    if (h.date) r2.push("<div>" + esc(h.date) + "</div>");
    return '<div class="head" id="head"><div class="r1"><div class="school">' + esc(h.school || "") + "</div>" +
      '<div class="ttl">' + (D.title && D.typeLabel ? "<small>" + esc(D.typeLabel) + "</small>" : "") + title + "</div>" +
      '<div class="cls">' + (h.cls ? esc(L.cls) + " " + esc(h.cls) : "") + "</div></div>" +
      (r2.length ? '<div class="r2">' + r2.join("") + "</div>" : "") + "</div>";
  }
  function stamp() {
    if (D.admin) return adminSign();
    var s = D.stamp || [];
    if (!s.length) return MODE === "edit" ? '<div class="end" id="stamp"><div class="sig">' + esc(D.signature || "") +
      '</div><div class="stamp empty">' + esc(D.stampEmpty || "") + "</div></div>" : "";
    return '<div class="end" id="stamp"><div class="sig">' + esc(D.signature || "") + '</div><div class="stamp">' +
      s.map(function (t) { return "<div>" + esc(t) + "</div>"; }).join("") + "</div></div>";
  }

  /* ---------- بناء الصفحة ---------- */
  var page = document.getElementById("doc");
  document.body.classList.add("m-" + MODE);
  var src = String(D.body || "");
  var bodyHtml = src.indexOf(HTML_MARK) === 0 ? src.slice(HTML_MARK.length) : mdToHtml(src);
  if (MODE === "edit" && !bodyHtml.replace(/<[^>]*>/g, "").trim() && !/class="/.test(bodyHtml)) bodyHtml = "<p><br></p>";
  page.innerHTML = '<div class="sheet">' + header() + '<div class="body" id="ed">' + bodyHtml + "</div>" + stamp() + "</div>";
  var ed = document.getElementById("ed");
  hydrate(ed);
  if (MODE !== "edit") {
    // في التصفح والطباعة: ما كتبه الأستاذ بنفسه بين $...$ يُرسم معادلة أيضًا
    try { renderMathInElement(ed, { delimiters: [{ left: "$$", right: "$$", display: true }, { left: "$", right: "$", display: false }], throwOnError: false, strict: "ignore" }); } catch (e) {}
  }
  function done() { try { var b = bridge(); if (b && b.ready) b.ready(); } catch (e) {} }
  if (document.fonts && document.fonts.ready) document.fonts.ready.then(function () { setTimeout(done, 60); });
  else setTimeout(done, 300);
  if (MODE !== "edit") return;

  /* ---------- الكتابة على الورقة ---------- */
  ed.setAttribute("contenteditable", "true");
  ed.setAttribute("spellcheck", "false");
  try { document.execCommand("defaultParagraphSeparator", false, "p"); } catch (e) {}
  var saved = null;
  document.addEventListener("selectionchange", function () {
    var s = window.getSelection();
    if (s.rangeCount && ed.contains(s.getRangeAt(0).commonAncestorContainer)) saved = s.getRangeAt(0).cloneRange();
  });
  function restore() {
    var s = window.getSelection();
    // التحديد الحالي داخل الورقة أولى؛ وإلا آخر تحديد محفوظ (الضغط على زر خارج الورقة قد يُفقدها التركيز)
    if (s.rangeCount && ed.contains(s.getRangeAt(0).commonAncestorContainer)) { saved = s.getRangeAt(0).cloneRange(); ed.focus(); return; }
    ed.focus();
    if (saved) { s.removeAllRanges(); s.addRange(saved); }
    else if (!s.rangeCount || !ed.contains(s.getRangeAt(0).commonAncestorContainer)) {
      var r = document.createRange(); r.selectNodeContents(ed); r.collapse(false); s.removeAllRanges(); s.addRange(r);
    }
  }
  var changeTimer = null;
  function changed() {
    renumber(ed);
    clearTimeout(changeTimer);
    changeTimer = setTimeout(function () { try { var b = bridge(); if (b && b.changed) b.changed(); } catch (e) {} }, 250);
  }
  ed.addEventListener("input", changed);
  page.addEventListener("click", function (ev) {
    var b = bridge(); if (!b || !b.edit) return;
    var t = ev.target && ev.target.closest ? ev.target : (ev.target && ev.target.parentNode);
    if (!t || !t.closest) return;
    var e = t.closest(".mx");
    if (e) { b.edit("math", key(e), (e.classList.contains("d") ? "D" : "I") + (e.getAttribute("data-tex") || "")); return; }
    e = t.closest(".gr"); if (e) { b.edit("graph", key(e), e.getAttribute("data-spec") || ""); return; }
    e = t.closest(".lines"); if (e) { b.edit("lines", key(e), e.getAttribute("data-n") || "3"); return; }
    e = t.closest(".quran"); if (e) { b.edit("quran", key(e), e.getAttribute("data-ref") || ""); return; }
    e = t.closest("img[data-id]"); if (e) { b.edit("image", key(e.parentNode), String(parseInt(e.style.width, 10) || 60)); return; }
    if (t.closest("#head")) { b.edit("head", "", ""); return; }
    if (t.closest("#stamp")) { b.edit("stamp", "", ""); return; }
  });

  function selHtml() {
    var s = window.getSelection();
    if (!s.rangeCount || s.isCollapsed) return "";
    var d = document.createElement("div"); d.appendChild(s.getRangeAt(0).cloneContents()); return d.innerHTML;
  }
  function saveNow() {
    var s = window.getSelection();
    if (s.rangeCount && ed.contains(s.getRangeAt(0).commonAncestorContainer)) saved = s.getRangeAt(0).cloneRange();
  }
  function caretIn(el, selectAll) {
    var r = document.createRange();
    if (selectAll && el.textContent) r.selectNodeContents(el); else { r.selectNodeContents(el); r.collapse(true); }
    var s = window.getSelection(); s.removeAllRanges(); s.addRange(r); saved = r.cloneRange();
  }
  function topBlock(n) { while (n && n.parentNode !== ed) { if (n === ed) return null; n = n.parentNode; } return n; }
  /* إدراج كتلة (جدول، منحنى، آيات…) بعد السطر الذي فيه المؤشر، أو مكانه إن كان فارغًا؛ data-c مكان المؤشر بعده */
  function insert(html) {
    restore();
    var s = window.getSelection(), b = s.rangeCount ? topBlock(s.getRangeAt(0).startContainer) : null;
    var tmp = document.createElement("div"); tmp.innerHTML = html;
    var nodes = Array.prototype.slice.call(tmp.childNodes);
    if (b && b.nodeName === "P" && !b.textContent.trim() && !b.querySelector("img,.mx")) {
      nodes.forEach(function (n) { ed.insertBefore(n, b); }); ed.removeChild(b);
    } else if (b) {
      var after = b.nextSibling; nodes.forEach(function (n) { ed.insertBefore(n, after); });
    } else nodes.forEach(function (n) { ed.appendChild(n); });
    hydrate(ed);
    var c = ed.querySelector("[data-c]");
    if (c) { var all = c.getAttribute("data-c") === "all"; c.removeAttribute("data-c"); ed.focus(); caretIn(c, all); }
    changed();
  }
  /* إدراج عنصر داخل السطر (معادلة) عند المؤشر */
  function insertInline(el) {
    restore();
    var s = window.getSelection(); if (!s.rangeCount) return;
    var r = s.getRangeAt(0); r.deleteContents();
    var sp = document.createTextNode("\u00a0");
    r.insertNode(sp); r.insertNode(el);
    hydrate(ed);
    var r2 = document.createRange(); r2.setStartAfter(sp); r2.collapse(true); s.removeAllRanges(); s.addRange(r2); saved = r2.cloneRange();
    changed();
  }
  function blockOf(node) {
    while (node && node !== ed) { if (node.nodeType === 1 && /^(P|H3|DIV|LI|TD|TH)$/.test(node.nodeName)) return node; node = node.parentNode; }
    return null;
  }
  function curBlock() { var s = window.getSelection(); return s.rangeCount ? blockOf(s.getRangeAt(0).startContainer) : null; }
  function byKey(k) { return ed.querySelector('[data-k="' + k + '"]'); }
  function removeEl(e) { if (e && e.parentNode) e.parentNode.removeChild(e); changed(); }

  window.DOCED = {
    get: function () { return clean(ed); },
    cmd: function (c, v) { restore(); document.execCommand(c, false, v || null); saveNow(); changed(); },
    /* تكبير/تصغير الكلمات المحددة (أو ما سيُكتب بعد المؤشر): 7 درجات */
    size: function (d) {
      restore();
      var cur = parseInt(document.queryCommandValue("fontSize"), 10) || 3;
      document.execCommand("fontSize", false, String(Math.max(1, Math.min(7, cur + d))));
      saveNow(); changed();
    },
    /* إحاطة المحدد بقوسين أو علامتين؛ بلا تحديد يُكتبان والمؤشر بينهما */
    wrap: function (open, close) {
      restore();
      var h = selHtml();
      if (h) document.execCommand("insertHTML", false, esc(open) + h + esc(close));
      else {
        document.execCommand("insertText", false, open + close);
        var s = window.getSelection(); if (s.rangeCount && s.modify) s.modify("move", "backward", "character");
      }
      saveNow(); changed();
    },
    /* مستطيل حول الكلمات المحددة، أو حول السطر كله بلا تحديد (الضغطة الثانية تزيله) */
    box: function () {
      restore();
      var h = selHtml();
      if (h) { document.execCommand("insertHTML", false, '<span class="boxed">' + h + "</span>&#8203;"); saveNow(); changed(); return; }
      var s = window.getSelection(), n = s.rangeCount ? s.getRangeAt(0).startContainer : null;
      var el = n ? (n.nodeType === 1 ? n : n.parentNode) : null;
      var inBox = el && el.closest ? el.closest(".boxed") : null;
      if (inBox && ed.contains(inBox)) inBox.outerHTML = inBox.innerHTML;
      else { var b = curBlock(); if (b) b.classList.toggle("box"); }
      changed();
    },
    align: function (a) { restore(); var b = curBlock(); if (b) b.style.textAlign = a; changed(); },
    /* السطر الذي فيه المؤشر يصير عنوانًا (كبيرًا عريضًا)، والضغطة الثانية ترجعه */
    title: function () { restore(); var b = curBlock(); if (b) b.classList.toggle("ttl2"); changed(); },
    exercise: function (label, pts) {
      insert("<h3><span>" + esc(label) + '</span><span class="r">' + esc(pts) + "</span></h3><p data-c><br></p>");
    },
    math: function (tex, display) {
      var e = document.createElement("span"); e.className = "mx" + (display ? " d" : ""); e.setAttribute("data-tex", tex);
      insertInline(e);
    },
    setMath: function (k, tex, display) {
      var e = byKey(k); if (!e) return;
      if (!tex) { removeEl(e); return; }
      e.setAttribute("data-tex", tex); e.classList.toggle("d", !!display); drawMath(e); changed();
    },
    graph: function (spec) { insert('<div class="fig gr" data-spec="' + esc(spec) + '"></div><p data-c><br></p>'); },
    setGraph: function (k, spec) {
      var e = byKey(k); if (!e) return;
      if (!spec) { removeEl(e); return; }
      e.setAttribute("data-spec", spec); drawGraph(e); changed();
    },
    quran: function (ref) { insert('<div class="quran" data-ref="' + esc(ref) + '"></div><p data-c><br></p>'); },
    remove: function (k) { removeEl(byKey(k)); },
    image: function (id, b64) {
      (D.images = D.images || {})[id] = b64;
      insert('<div class="fig"><img data-id="' + esc(id) + '" style="width:60%"></div><p data-c><br></p>');
    },
    setImage: function (k, w) {
      var e = byKey(k); if (!e) return;
      if (!(+w)) { removeEl(e); return; }
      var im = e.querySelector("img"); if (im) im.style.width = Math.max(15, Math.min(100, +w)) + "%"; changed();
    },
    table: function (r, c) {
      var h = "<table>";
      for (var i = 0; i < r; i++) { h += "<tr>"; for (var j = 0; j < c; j++) h += (i === 0 ? (j === 0 ? "<th data-c><br></th>" : "<th><br></th>") : "<td><br></td>"); h += "</tr>"; }
      insert(h + "</table><p><br></p>");
    },
    /* عمليات على الجدول الذي فيه المؤشر: addRow addCol delRow delCol؛ false إن لم يكن المؤشر في جدول */
    tableOp: function (op) {
      restore();
      var s = window.getSelection(); if (!s.rangeCount) return false;
      var n = s.getRangeAt(0).startContainer; n = n.nodeType === 1 ? n : n.parentNode;
      var cell = n && n.closest ? n.closest("td,th") : null; if (!cell || !ed.contains(cell)) return false;
      var row = cell.parentNode, table = row.closest("table"), ci = Array.prototype.indexOf.call(row.children, cell);
      if (op === "addRow") {
        var nr = document.createElement("tr");
        for (var i = 0; i < row.children.length; i++) { var td = document.createElement("td"); td.innerHTML = "<br>"; nr.appendChild(td); }
        row.parentNode.insertBefore(nr, row.nextSibling);
      } else if (op === "addCol") {
        table.querySelectorAll("tr").forEach(function (tr) {
          var c = document.createElement(tr.children[0] && tr.children[0].nodeName === "TH" ? "th" : "td"); c.innerHTML = "<br>";
          tr.insertBefore(c, tr.children[ci + 1] || null);
        });
      } else if (op === "delRow") {
        if (table.querySelectorAll("tr").length <= 1) table.parentNode.removeChild(table); else row.parentNode.removeChild(row);
      } else if (op === "delCol") {
        table.querySelectorAll("tr").forEach(function (tr) { if (tr.children[ci]) tr.removeChild(tr.children[ci]); });
        if (!table.querySelector("td,th")) table.parentNode.removeChild(table);
      }
      changed(); return true;
    },
    bayt: function () { insert('<div class="bayt"><span data-c><br></span><span><br></span></div><p><br></p>'); },
    ntext: function () { insert('<div class="ntext"><div data-c><br></div></div><p><br></p>'); },
    lines: function (n) { insert('<div class="lines" data-n="' + (+n || 3) + '"></div><p data-c><br></p>'); },
    setLines: function (k, n) {
      var e = byKey(k); if (!e) return;
      if (!(+n)) { removeEl(e); return; }
      e.setAttribute("data-n", Math.min(40, +n)); drawLines(e); changed();
    },
    pagebreak: function () { insert('<div class="pbreak"></div><p data-c><br></p>'); },
    text: function (t) { restore(); document.execCommand("insertText", false, t); saveNow(); changed(); },
    /* إدراج هيكل جاهز (عناوين التمارين والأقسام) */
    html: function (h) { insert(h); }
  };
})();
