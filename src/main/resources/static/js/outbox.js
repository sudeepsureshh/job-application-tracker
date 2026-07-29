/* Outbox — the only client-side behaviour in the app.
 *
 * Everything data-driven is rendered by Thymeleaf on the server. This file
 * handles the three things that genuinely need a browser: tooltips on the
 * decay line, opening the form drawer, and showing which file you picked.
 */

/* ── dispatch line ──────────────────────────────────────
 * Reads the counts the server already rendered into the gauges, so there
 * is no second source of truth and no extra request.
 */
(function () {
  var line = document.getElementById("line");
  if (!line) return;

  var n = function (id) {
    var el = document.getElementById(id);
    return el ? parseInt(el.textContent, 10) || 0 : 0;
  };

  var live = n("g-live"), chase = n("g-chase"), reply = n("g-reply"), week = n("g-week");

  var pool = [];
  if (live > 0)  pool.push("<b>" + live + "</b> still open. Every one of them is a door you opened yourself.");
  if (chase > 0) pool.push("<b>" + chase + "</b> sitting in the chase window. A follow-up gets answered more often than a first send.");
  if (week > 0)  pool.push("<b>" + week + "</b> sent in the last seven days. Steady hand — that's the whole job right now.");
  if (reply > 0) pool.push("<b>" + live + "</b> in the air, <span class=\"jade\">" + reply + "</span> moving. Both of those numbers are normal.");
  if (!pool.length) pool.push("Nothing logged yet. The first one is the hard one.");

  line.innerHTML = pool[Math.floor(Math.random() * pool.length)];

  var stamp = document.getElementById("stamp");
  if (stamp) {
    stamp.textContent = new Date().toLocaleDateString("en-GB", {
      weekday: "long", day: "numeric", month: "long"
    }) + " · ledger open";
  }
})();

/* ── decay line tooltips ────────────────────────────────
 * The ticks themselves are server-rendered; this only positions the
 * hover label above whichever one you are pointing at.
 */
(function () {
  var tip = document.getElementById("tip");
  if (!tip) return;

  document.querySelectorAll(".tick").forEach(function (tick) {
    var show = function () {
      tip.innerHTML = "<b>" + tick.dataset.company + "</b><em>" +
                      tick.dataset.days + " days quiet · " + tick.dataset.role + "</em>";
      tip.classList.add("on");
      var pct = parseFloat(tick.dataset.pct);
      tip.style.left = pct + "%";
      tip.style.transform = "translateX(" + (pct > 70 ? "-90%" : pct < 12 ? "0" : "-50%") + ")";
    };
    var hide = function () { tip.classList.remove("on"); };

    tick.addEventListener("mouseenter", show);
    tick.addEventListener("focus", show);
    tick.addEventListener("mouseleave", hide);
    tick.addEventListener("blur", hide);
  });
})();

/* ── form drawer ────────────────────────────────────── */
(function () {
  var scrim = document.getElementById("scrim");
  var form  = document.getElementById("form");
  var open  = document.getElementById("open-form");
  if (!scrim || !form) return;

  function show() {
    scrim.classList.add("on");
    form.classList.add("on");
    form.setAttribute("aria-hidden", "false");
    var first = form.querySelector("input, select, textarea");
    if (first) first.focus();
  }

  function hide() {
    scrim.classList.remove("on");
    form.classList.remove("on");
    form.setAttribute("aria-hidden", "true");
  }

  if (open) open.addEventListener("click", show);
  scrim.addEventListener("click", hide);
  document.addEventListener("keydown", function (e) { if (e.key === "Escape") hide(); });
  document.addEventListener("click", function (e) {
    if (e.target.closest("[data-close]")) hide();
  });

  // Validation failed server-side, so reopen the drawer with the errors showing.
  if (form.dataset.openOnLoad === "true") show();
})();

/* ── file pickers ───────────────────────────────────── */
document.querySelectorAll(".slot").forEach(function (slot) {
  var drop   = slot.querySelector(".drop");
  var input  = slot.querySelector("input[type=file]");
  var picked = slot.querySelector(".picked");
  if (!drop || !input || !picked) return;

  function show(f) {
    if (!f) return;
    picked.querySelector(".nm").textContent = f.name;
    picked.querySelector(".sz").textContent =
      f.size / 1024 > 1024 ? (f.size / 1048576).toFixed(1) + " MB"
                           : Math.round(f.size / 1024) + " KB";
    picked.querySelector(".glyph").textContent =
      f.name.toLowerCase().endsWith(".docx") ? "DOC" : "PDF";
    picked.classList.add("on");
    drop.style.display = "none";
  }

  input.addEventListener("change", function (e) { show(e.target.files[0]); });

  picked.querySelector(".drop-x").addEventListener("click", function () {
    input.value = "";
    picked.classList.remove("on");
    drop.style.display = "block";
  });

  ["dragover", "dragenter"].forEach(function (t) {
    drop.addEventListener(t, function (e) { e.preventDefault(); drop.classList.add("hot"); });
  });
  ["dragleave", "drop"].forEach(function (t) {
    drop.addEventListener(t, function () { drop.classList.remove("hot"); });
  });
  drop.addEventListener("drop", function (e) {
    e.preventDefault();
    var f = e.dataTransfer.files[0];
    if (f) { input.files = e.dataTransfer.files; show(f); }
  });
});
