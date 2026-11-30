/* =====================================================================
   HCTC - Huffman Coding Text Compressor : frontend logic
   Talks to the Java backend with fetch():
     POST /api/compress    (body = text)            -> stats + .hctc file (base64)
     POST /api/decompress  (body = .hctc bytes)     -> restored text
     POST /api/visualize   (body = text)            -> tree + codes (not saved to history)
     GET  /api/history, /api/stats ; POST /api/history/clear
   ===================================================================== */
(() => {
'use strict';

/* ---------- helpers ---------- */
const $ = (s, r = document) => r.querySelector(s);
const $$ = (s, r = document) => [...r.querySelectorAll(s)];
const esc = s => String(s).replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const page = document.body.dataset.page;

const ICONS = {
  home:'<path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/>',
  grid:'<rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/>',
  compress:'<polyline points="4 14 10 14 10 20"/><polyline points="20 10 14 10 14 4"/><line x1="14" y1="10" x2="21" y2="3"/><line x1="3" y1="21" x2="10" y2="14"/>',
  expand:'<polyline points="15 3 21 3 21 9"/><polyline points="9 21 3 21 3 15"/><line x1="21" y1="3" x2="14" y2="10"/><line x1="3" y1="21" x2="10" y2="14"/>',
  tree:'<line x1="6" y1="3" x2="6" y2="15"/><circle cx="18" cy="6" r="3"/><circle cx="6" cy="18" r="3"/><path d="M18 9a9 9 0 0 1-9 9"/>',
  clock:'<circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/>',
  info:'<circle cx="12" cy="12" r="10"/><line x1="12" y1="16" x2="12" y2="12"/><line x1="12" y1="8" x2="12.01" y2="8"/>',
  upload:'<path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" y1="3" x2="12" y2="15"/>',
  download:'<path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/>',
  trash:'<polyline points="3 6 5 6 21 6"/><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/><path d="M10 11v6M14 11v6"/>',
  zap:'<polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/>',
  shield:'<path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>',
  database:'<ellipse cx="12" cy="5" rx="9" ry="3"/><path d="M21 12c0 1.66-4 3-9 3s-9-1.34-9-3"/><path d="M3 5v14c0 1.66 4 3 9 3s9-1.34 9-3V5"/>',
  file:'<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>',
  menu:'<line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="18" x2="21" y2="18"/>',
  check:'<polyline points="20 6 9 17 4 12"/>',
  alert:'<path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/><line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/>',
  arrow:'<line x1="5" y1="12" x2="19" y2="12"/><polyline points="12 5 19 12 12 19"/>',
  copy:'<rect x="9" y="9" width="13" height="13" rx="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/>',
  layers:'<polygon points="12 2 2 7 12 12 22 7 12 2"/><polyline points="2 17 12 22 22 17"/><polyline points="2 12 12 17 22 12"/>',
  cpu:'<rect x="4" y="4" width="16" height="16" rx="2"/><rect x="9" y="9" width="6" height="6"/><line x1="9" y1="1" x2="9" y2="4"/><line x1="15" y1="1" x2="15" y2="4"/><line x1="9" y1="20" x2="9" y2="23"/><line x1="15" y1="20" x2="15" y2="23"/><line x1="20" y1="9" x2="23" y2="9"/><line x1="20" y1="14" x2="23" y2="14"/><line x1="1" y1="9" x2="4" y2="9"/><line x1="1" y1="14" x2="4" y2="14"/>',
  chart:'<line x1="18" y1="20" x2="18" y2="10"/><line x1="12" y1="20" x2="12" y2="4"/><line x1="6" y1="20" x2="6" y2="14"/>',
  refresh:'<polyline points="23 4 23 10 17 10"/><polyline points="1 20 1 14 7 14"/><path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"/>'
};
const ico = (n, s = 18) => `<svg class="ico" width="${s}" height="${s}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">${ICONS[n] || ''}</svg>`;
function hydrate(root = document) {
  $$('[data-ico]', root).forEach(el => { if (!el.dataset.done) { el.innerHTML = ico(el.dataset.ico, +el.dataset.size || 18); el.dataset.done = 1; } });
}

const fmtBytes = n => {
  const sign = n < 0 ? '-' : ''; n = Math.abs(n);
  if (n < 1024) return sign + Math.round(n) + ' B';
  if (n < 1048576) return sign + (n / 1024).toFixed(2) + ' KB';
  return sign + (n / 1048576).toFixed(2) + ' MB';
};
const pctHtml = p => `<span class="${p >= 0 ? 'good' : 'bad'}">${p.toFixed(2)}%</span>`;
const codePointLength = s => { let n = 0; for (const _ of s) n++; return n; };

function toast(msg, type = 'info') {
  const t = document.createElement('div');
  t.className = 'toast ' + type;
  t.innerHTML = `<span>${ico(type === 'ok' ? 'check' : type === 'err' ? 'alert' : 'info', 18)}</span><span>${esc(msg)}</span>`;
  $('#toasts').appendChild(t);
  setTimeout(() => { t.style.transition = 'all .4s'; t.style.opacity = 0; t.style.transform = 'translateX(40px)'; setTimeout(() => t.remove(), 400); }, 4200);
}

/** One place for all backend calls + friendly error messages. */
async function api(path, opts = {}) {
  let res, data;
  try { res = await fetch(path, opts); } catch (e) { throw new Error('Cannot reach the Java backend. Start the server and open http://localhost:8080'); }
  try { data = await res.json(); } catch (e) { throw new Error('The server returned an unexpected response.'); }
  if (!res.ok || data.ok === false) throw new Error(data.error || 'Request failed');
  return data;
}

function countUp(el, to, fmt = v => Math.round(v).toLocaleString()) {
  const t0 = performance.now(), d = 900;
  const step = t => { const p = Math.min(1, (t - t0) / d), e = 1 - Math.pow(1 - p, 3); el.textContent = fmt(to * e); if (p < 1) requestAnimationFrame(step); };
  requestAnimationFrame(step);
}

function downloadBlob(blob, name) {
  const a = document.createElement('a');
  a.href = URL.createObjectURL(blob); a.download = name;
  document.body.appendChild(a); a.click(); a.remove();
  setTimeout(() => URL.revokeObjectURL(a.href), 2000);
}
const b64ToBytes = b64 => Uint8Array.from(atob(b64), c => c.charCodeAt(0));
const baseName = n => n.replace(/\.[^.]*$/, '') || 'text';
const empty = (icon, msg, cta = '') => `<div class="empty">${ico(icon, 40)}<p>${msg}</p>${cta}</div>`;

/* ---------- app shell (sidebar + navbar) ---------- */
const NAV = [
  ['index.html', 'home', 'Home', 'home'], ['dashboard.html', 'grid', 'Dashboard', 'dashboard'],
  ['compressor.html', 'compress', 'Text Compressor', 'compressor'], ['decompressor.html', 'expand', 'Text Decompressor', 'decompressor'],
  ['visualizer.html', 'tree', 'Tree Visualizer', 'visualizer'], ['history.html', 'clock', 'Compression History', 'history'],
  ['about.html', 'info', 'About', 'about']
];
const TITLES = {
  dashboard: ['Dashboard', 'Overview of your compression activity'], compressor: ['Text Compressor', 'Encode text with Huffman coding'],
  decompressor: ['Text Decompressor', 'Restore the original text from a .hctc file'], visualizer: ['Huffman Tree Visualizer', 'See how codes are built'],
  history: ['Compression History', 'Every operation handled by the backend'], about: ['About Huffman Coding', 'The algorithm behind the project']
};

function buildShell() {
  const sb = $('#sidebar'), tb = $('#topbar');
  if (!sb || !tb) return;
  sb.innerHTML = `<a class="brand" href="index.html"><div class="logo">HCTC</div><div><b>Huffman Coding</b><small>Text Compressor</small></div></a>
    <div class="nav-label">Navigation</div>
    <nav class="nav">${NAV.map(n => `<a href="${n[0]}" class="${n[3] === page ? 'active' : ''}">${ico(n[1], 19)}<span>${n[2]}</span></a>`).join('')}</nav>
    <div class="glass side-foot"><b>Compress Text.</b><span class="muted">Save Space. Preserve Data.</span></div>`;
  const [t, s] = TITLES[page] || ['HCTC', ''];
  tb.innerHTML = `<button class="menu-btn" id="menuBtn" aria-label="Menu">${ico('menu', 20)}</button>
    <div><h1>${t}</h1><div class="sub">${s}</div></div><div class="spacer"></div>
    <span class="pill" id="serverPill"><span class="dot"></span><span>Checking server...</span></span>
    <a class="btn btn-primary btn-sm" href="compressor.html">${ico('compress', 16)} New Compression</a>`;
  $('#menuBtn').onclick = () => sb.classList.toggle('open');
  $('.main').addEventListener('click', () => sb.classList.remove('open'));
}

async function checkServer() {
  const pills = $$('#serverPill, #heroPill');
  try {
    await api('/api/health');
    pills.forEach(p => { p.className = 'pill on'; p.lastElementChild.textContent = 'Java backend online'; });
    return true;
  } catch (e) {
    pills.forEach(p => { p.className = 'pill off'; p.lastElementChild.textContent = 'Backend offline'; });
    if (location.protocol === 'file:') toast('Open the site through the Java server (http://localhost:8080), not as a file.', 'err');
    else toast(e.message, 'err');
    return false;
  }
}

/* ---------- reusable tables ---------- */
function codesTable(rows) {
  return `<div class="table-wrap"><table><thead><tr><th>Character</th><th>Unicode</th><th>Frequency</th><th>Share</th><th>Huffman code</th><th>Bits</th></tr></thead><tbody>
    ${rows.map(r => `<tr><td><span class="chr">${esc(r[0])}</span></td><td class="mono muted">${r[1]}</td><td>${(+r[2]).toLocaleString()}</td><td>${r[3]}%</td><td class="code">${r[4]}</td><td>${r[5]}</td></tr>`).join('')}
  </tbody></table></div>`;
}
function historyTable(recs) {
  if (!recs.length) return empty('clock', 'No operations yet.', `<a class="btn btn-primary btn-sm" href="compressor.html" style="margin-top:14px">Compress some text</a>`);
  return `<div class="table-wrap"><table><thead><tr><th>File name</th><th>Operation</th><th>Original size</th><th>Compressed size</th><th>Saved</th><th>Date and time</th><th>Status</th></tr></thead><tbody>
    ${recs.map(r => `<tr><td>${esc(r.fileName)}</td><td><span class="badge op">${r.operation}</span></td>
      <td>${fmtBytes(r.originalSize)}</td><td>${fmtBytes(r.compressedSize)}</td><td>${r.status === 'COMPLETED' ? pctHtml(r.percentSaved) : '-'}</td>
      <td class="muted">${esc(r.timestamp)}</td><td><span class="badge ${r.status === 'COMPLETED' ? 'ok' : 'fail'}">${r.status}</span></td></tr>`).join('')}
  </tbody></table></div>`;
}

/* ---------- SVG charts (no libraries) ---------- */
function barChart(recs) {
  if (!recs.length) return empty('chart', 'Compress some text to see this chart.');
  const W = 560, H = 270, L = 54, B = 44, T = 14, n = recs.length;
  const max = Math.max(...recs.map(r => r.originalSize), 1), ph = H - B - T, gw = (W - L - 10) / n, bw = Math.min(26, gw * .3);
  let s = `<svg class="chart" viewBox="0 0 ${W} ${H}"><defs><linearGradient id="g1" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#a855f7"/><stop offset="1" stop-color="#6366f1"/></linearGradient><linearGradient id="g2" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#38bdf8"/><stop offset="1" stop-color="#6366f1"/></linearGradient></defs>`;
  for (let i = 0; i <= 4; i++) { const y = T + ph - ph * i / 4; s += `<line x1="${L}" x2="${W}" y1="${y}" y2="${y}" stroke="rgba(255,255,255,.07)"/><text x="${L - 8}" y="${y + 4}" text-anchor="end">${fmtBytes(max * i / 4)}</text>`; }
  recs.forEach((r, i) => {
    const cx = L + gw * i + gw / 2, h1 = ph * r.originalSize / max, h2 = ph * r.compressedSize / max;
    s += `<rect class="bar" style="animation-delay:${i * 70}ms" x="${cx - bw - 2}" y="${T + ph - h1}" width="${bw}" height="${h1}" rx="5" fill="url(#g1)"><title>Original: ${fmtBytes(r.originalSize)}</title></rect>
          <rect class="bar" style="animation-delay:${i * 70 + 40}ms" x="${cx + 2}" y="${T + ph - h2}" width="${bw}" height="${h2}" rx="5" fill="url(#g2)"><title>Compressed: ${fmtBytes(r.compressedSize)}</title></rect>
          <text x="${cx}" y="${H - 22}" text-anchor="middle">${esc(r.fileName.length > 11 ? r.fileName.slice(0, 10) + '...' : r.fileName)}</text>`;
  });
  return s + `</svg><div class="legend"><span><i style="background:#a855f7"></i>Original</span><span><i style="background:#38bdf8"></i>Compressed</span></div>`;
}
function donutChart(orig, comp) {
  if (!orig) return empty('database', 'No storage data yet.');
  const saved = Math.max(0, orig - comp), cShare = Math.min(1, comp / orig), r = 70, C = 2 * Math.PI * r;
  const pct = (orig - comp) * 100 / orig;
  return `<div style="display:flex;align-items:center;gap:30px;flex-wrap:wrap;justify-content:center"><svg viewBox="0 0 200 200" width="210" height="210">
    <circle cx="100" cy="100" r="${r}" fill="none" stroke="rgba(255,255,255,.07)" stroke-width="24"/>
    <circle cx="100" cy="100" r="${r}" fill="none" stroke="#38bdf8" stroke-width="24" stroke-dasharray="${C * cShare} ${C}" transform="rotate(-90 100 100)" stroke-linecap="butt"><animate attributeName="stroke-dasharray" from="0 ${C}" to="${C * cShare} ${C}" dur=".9s" fill="freeze"/></circle>
    <circle cx="100" cy="100" r="${r}" fill="none" stroke="#a855f7" stroke-width="24" stroke-dasharray="${C * (saved / orig)} ${C}" stroke-dashoffset="${-C * cShare}" transform="rotate(-90 100 100)"><animate attributeName="stroke-dasharray" from="0 ${C}" to="${C * (saved / orig)} ${C}" dur=".9s" fill="freeze"/></circle>
    <text x="100" y="98" text-anchor="middle" style="fill:#fff;font-size:26px;font-weight:800">${pct.toFixed(1)}%</text><text x="100" y="118" text-anchor="middle" fill="#9aa3c7" style="font-size:11px">${pct >= 0 ? 'saved overall' : 'larger overall'}</text></svg>
    <div class="legend" style="flex-direction:column;gap:12px"><span><i style="background:#38bdf8"></i>Compressed: <b style="color:#fff">${fmtBytes(comp)}</b></span><span><i style="background:#a855f7"></i>Saved: <b style="color:#fff">${fmtBytes(orig - comp)}</b></span><span><i style="background:rgba(255,255,255,.2)"></i>Original: <b style="color:#fff">${fmtBytes(orig)}</b></span></div></div>`;
}
function lineChart(recs) {
  if (recs.length < 1) return empty('chart', 'Compress some text to see the trend.');
  const W = 560, H = 230, L = 46, B = 28, T = 16, vals = recs.map(r => r.percentSaved);
  const lo = Math.min(0, ...vals), hi = Math.max(10, ...vals), ph = H - B - T, pw = W - L - 16;
  const X = i => L + (recs.length === 1 ? pw / 2 : pw * i / (recs.length - 1)), Y = v => T + ph - ph * (v - lo) / (hi - lo);
  const pts = vals.map((v, i) => `${X(i)},${Y(v)}`).join(' ');
  let s = `<svg class="chart" viewBox="0 0 ${W} ${H}"><defs><linearGradient id="g3" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#a855f7" stop-opacity=".45"/><stop offset="1" stop-color="#a855f7" stop-opacity="0"/></linearGradient></defs>`;
  for (let i = 0; i <= 4; i++) { const v = lo + (hi - lo) * i / 4; s += `<line x1="${L}" x2="${W}" y1="${Y(v)}" y2="${Y(v)}" stroke="rgba(255,255,255,.07)"/><text x="${L - 8}" y="${Y(v) + 4}" text-anchor="end">${v.toFixed(0)}%</text>`; }
  s += `<line x1="${L}" x2="${W}" y1="${Y(0)}" y2="${Y(0)}" stroke="rgba(255,255,255,.3)" stroke-dasharray="4 4"/>`;
  s += `<polygon points="${X(0)},${Y(lo)} ${pts} ${X(vals.length - 1)},${Y(lo)}" fill="url(#g3)"/><polyline points="${pts}" fill="none" stroke="#c084fc" stroke-width="3" stroke-linejoin="round" stroke-linecap="round"/>`;
  vals.forEach((v, i) => s += `<circle cx="${X(i)}" cy="${Y(v)}" r="5" fill="#0e1330" stroke="#c084fc" stroke-width="2.5"><title>${esc(recs[i].fileName)}: ${v.toFixed(2)}%</title></circle>`);
  return s + '</svg>';
}

/* ====================== PAGE: HOME ====================== */
async function initHome() {
  const ok = await checkServer(), box = $('#heroDemo');
  if (!ok) { box.innerHTML = empty('alert', 'Start the Java server to see live output.'); return; }
  try {
    const d = await api('/api/visualize', { method: 'POST', body: 'abracadabra' });
    box.innerHTML = d.table.map(r => `<div class="row"><span><span class="chr">${esc(r[0])}</span> <span class="muted">x${r[2]}</span></span><span class="code">${r[4]}</span></div>`).join('')
      + `<div class="row"><span class="muted">${d.originalChars} characters x 8 bits</span><b>${d.originalChars * 8} bits</b></div>
         <div class="row"><span class="muted">Huffman encoded</span><b class="good">${d.totalBits} bits</b></div>`;
  } catch (e) { box.innerHTML = empty('alert', esc(e.message)); }
}

/* ====================== PAGE: DASHBOARD ====================== */
async function initDashboard() {
  if (!(await checkServer())) return;
  try {
    const [s, h] = await Promise.all([api('/api/stats'), api('/api/history')]);
    countUp($('#statFiles'), s.filesProcessed);
    countUp($('#statOrig'), s.totalOriginal, fmtBytes);
    countUp($('#statComp'), s.totalCompressed, fmtBytes);
    countUp($('#statSaved'), s.totalSaved, fmtBytes);
    const comps = h.records.filter(r => r.operation === 'COMPRESS' && r.status === 'COMPLETED').reverse();
    $('#chartBar').innerHTML = barChart(comps.slice(-7));
    $('#chartDonut').innerHTML = donutChart(s.totalOriginal, s.totalCompressed);
    $('#chartLine').innerHTML = lineChart(comps.slice(-12));
    $('#statTiles').innerHTML = [
      [s.decompressions, 'Files decompressed'], [s.averagePercent.toFixed(2) + '%', 'Average saving'],
      [s.bestPercent.toFixed(2) + '%', 'Best saving'], [s.failedOperations, 'Failed operations']
    ].map(t => `<div class="tile"><div class="v">${t[0]}</div><div class="l">${t[1]}</div></div>`).join('');
    $('#recent').innerHTML = historyTable(h.records.slice(0, 6));
  } catch (e) { toast(e.message, 'err'); }
}

/* ====================== PAGE: COMPRESSOR ====================== */
function initCompressor() {
  checkServer();
  const input = $('#inputText'); let fileName = 'pasted-text.txt', last = null, lastText = '';
  const updateCount = () => $('#charCount').textContent = 'Original length: ' + codePointLength(input.value).toLocaleString() + ' characters';
  input.addEventListener('input', updateCount);

  $('#fileInput').addEventListener('change', e => {
    const f = e.target.files[0]; if (!f) return;
    if (f.size > 8 * 1024 * 1024) { toast('File is too large (limit 8 MB).', 'err'); return; }
    const rd = new FileReader();
    rd.onload = () => { input.value = rd.result; fileName = f.name; $('#fileLabel').textContent = f.name + ' (' + fmtBytes(f.size) + ')'; updateCount(); toast('File loaded: ' + f.name, 'ok'); };
    rd.onerror = () => toast('Could not read that file.', 'err');
    rd.readAsText(f);
    e.target.value = '';
  });

  $('#btnClear').onclick = () => {
    input.value = ''; fileName = 'pasted-text.txt'; $('#fileLabel').textContent = ''; updateCount();
    $('#results').hidden = true; last = null;
    $('#summary').innerHTML = empty('layers', 'Your compression summary will appear here.<br>Huffman coding runs on the Java backend.');
    hydrate();
  };

  $('#btnCompress').onclick = async () => {
    const text = input.value;
    if (!text.length) { input.classList.add('shake'); setTimeout(() => input.classList.remove('shake'), 400); toast('Input is empty. Enter or upload some text first.', 'err'); return; }
    const btn = $('#btnCompress'); btn.disabled = true; btn.innerHTML = '<span class="spin"></span> Compressing...';
    try {
      const d = await api('/api/compress', { method: 'POST', headers: { 'X-File-Name': encodeURIComponent(fileName), 'Content-Type': 'text/plain; charset=utf-8' }, body: text });
      last = d; lastText = text; render(d);
      toast('Compressed in ' + d.timeMs + ' ms by the Java backend.', 'ok');
    } catch (e) { toast(e.message, 'err'); }
    finally { btn.disabled = false; btn.innerHTML = ico('compress', 18) + ' Compress Text'; }
  };

  function render(d) {
    const neg = d.percentSaved < 0;
    $('#summary').innerHTML = `<div class="card-head"><h2>Compression Summary</h2></div><div class="tiles">
      <div class="tile"><div class="v">${fmtBytes(d.originalSize)}</div><div class="l">Original size</div></div>
      <div class="tile"><div class="v">${fmtBytes(d.compressedSize)}</div><div class="l">Compressed size</div></div>
      <div class="tile"><div class="v ${neg ? 'bad' : 'good'}">${d.percentSaved.toFixed(2)}%</div><div class="l">Compression percentage</div></div>
      <div class="tile"><div class="v ${neg ? 'bad' : 'good'}">${fmtBytes(d.savedBytes)}</div><div class="l">Space saved</div></div></div>
      ${neg ? `<div class="note" style="margin-top:16px">This text is very short, so the stored frequency table (${d.headerSize} bytes) costs more than the bits saved. Huffman coding pays off on longer text.</div>` : ''}
      <div class="actions"><button class="btn btn-primary" id="dl1">${ico('download')} Download compressed file</button></div>`;
    $('#dl1').onclick = download;
    const r = $('#results'); r.hidden = false;
    r.innerHTML = `<div class="glass card reveal"><div class="card-head"><h2>Compression Details</h2><div class="spacer"></div>
        <button class="btn btn-ghost btn-sm" id="toViz">${ico('tree', 16)} Open in Visualizer</button>
        <button class="btn btn-primary btn-sm" id="dl2">${ico('download', 16)} Download .hctc</button></div>
      <div class="tiles">${[[d.originalChars.toLocaleString(), 'Original length (characters)'], [d.distinctChars, 'Distinct characters'], [d.totalBits.toLocaleString(), 'Encoded bits'],
        [d.avgBitsPerChar, 'Average bits per character'], [fmtBytes(d.headerSize), 'Metadata (header)'], [fmtBytes(d.payloadSize), 'Compressed data'], [d.timeMs + ' ms', 'Backend time']]
        .map(t => `<div class="tile"><div class="v">${t[0]}</div><div class="l">${t[1]}</div></div>`).join('')}</div></div>
      <div class="grid-2"><div class="glass card reveal"><div class="card-head"><h2>Character Frequencies and Huffman Codes</h2></div>${codesTable(d.table)}</div>
        <div class="glass card reveal"><div class="card-head"><h2>Encoded Binary Output</h2><div class="spacer"></div><button class="btn btn-ghost btn-sm" id="cpBits">${ico('copy', 16)} Copy</button></div>
          <div class="bits" id="bitsBox">${d.bitsPreview}</div>
          ${d.bitsTruncated ? `<p class="muted" style="font-size:.8rem;margin-top:8px">Showing the first ${d.bitsPreview.length.toLocaleString()} of ${d.totalBits.toLocaleString()} bits.</p>` : ''}
          <p class="muted" style="font-size:.82rem;margin-top:16px">Unique characters (sorted): <span class="mono">${esc(d.uniqueSorted)}</span></p>
          <p class="muted" style="font-size:.82rem;margin-top:6px">First-appearance order: <span class="mono">${esc(d.uniqueInOrder)}</span></p></div></div>`;
    $('#dl2').onclick = download;
    $('#cpBits').onclick = () => navigator.clipboard.writeText(d.bitsPreview).then(() => toast('Binary copied.', 'ok'), () => toast('Copy failed.', 'err'));
    $('#toViz').onclick = () => { try { sessionStorage.setItem('hctc.viz', lastText.slice(0, 100000)); } catch (e) {} location.href = 'visualizer.html'; };
    hydrate(); r.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }
  function download() {
    if (!last) return;
    downloadBlob(new Blob([b64ToBytes(last.fileBase64)], { type: 'application/octet-stream' }), baseName(last.fileName) + '.hctc');
    toast('Compressed file downloaded.', 'ok');
  }
}

/* ====================== PAGE: DECOMPRESSOR ====================== */
function initDecompressor() {
  checkServer();
  let file = null, restoredText = '';
  const status = (cls, html) => $('#decStatus').innerHTML = `<span class="${cls}">${html}</span>`;
  const pick = f => {
    if (!f) return; file = f; $('#cfileName').textContent = f.name + ' (' + fmtBytes(f.size) + ')';
    $('#btnDecompress').disabled = false; status('', '<span class="dot"></span> Ready to decompress');
    if (!f.name.toLowerCase().endsWith('.hctc')) toast('This file does not end with .hctc, it may not be valid.', 'info');
  };
  $('#cfile').addEventListener('change', e => pick(e.target.files[0]));
  const drop = $('#drop');
  ['dragenter', 'dragover'].forEach(ev => drop.addEventListener(ev, e => { e.preventDefault(); drop.classList.add('over'); }));
  ['dragleave', 'drop'].forEach(ev => drop.addEventListener(ev, e => { e.preventDefault(); drop.classList.remove('over'); }));
  drop.addEventListener('drop', e => pick(e.dataTransfer.files[0]));

  $('#btnDecompress').onclick = async () => {
    if (!file) { toast('Choose a .hctc file first.', 'err'); return; }
    const btn = $('#btnDecompress'); btn.disabled = true;
    status('', '<span class="spin"></span> Decompressing on the Java backend...');
    try {
      const buf = await file.arrayBuffer();
      const d = await api('/api/decompress', { method: 'POST', headers: { 'X-File-Name': encodeURIComponent(file.name), 'Content-Type': 'application/octet-stream' }, body: buf });
      restoredText = d.text;
      status('good', ico('check', 18) + ' Decompression successful');
      $('#decResult').hidden = false; $('#restored').value = d.text;
      $('#decTiles').innerHTML = [[fmtBytes(d.compressedSize), 'Compressed file'], [fmtBytes(d.restoredSize), 'Restored size'], [d.chars.toLocaleString(), 'Characters'], [d.distinctChars, 'Distinct characters'], [d.timeMs + ' ms', 'Backend time']]
        .map(t => `<div class="tile"><div class="v">${t[0]}</div><div class="l">${t[1]}</div></div>`).join('');
      toast('Original text restored.', 'ok');
    } catch (e) { status('bad', ico('alert', 18) + ' ' + esc(e.message)); toast(e.message, 'err'); $('#decResult').hidden = true; }
    finally { btn.disabled = false; }
  };
  $('#btnDownload').onclick = () => { downloadBlob(new Blob([restoredText], { type: 'text/plain;charset=utf-8' }), baseName(file.name) + '-restored.txt'); toast('Restored text downloaded.', 'ok'); };
  $('#btnCopy').onclick = () => navigator.clipboard.writeText(restoredText).then(() => toast('Text copied.', 'ok'), () => toast('Copy failed.', 'err'));
}

/* ====================== PAGE: VISUALIZER ====================== */
const SAMPLES = ['abracadabra', 'huffman coding', 'mississippi river', 'to be or not to be', 'aaaaabbbcc', 'java is fun'];
function drawTree(root) {
  const SX = 76, SY = 96, PAD = 50, st = { leaf: 0, id: 0, depth: 0 }, parent = {};
  (function lay(n, d, p) {
    n.id = st.id++; n.depth = d; parent[n.id] = p; st.depth = Math.max(st.depth, d);
    if (n.leaf) n.x = st.leaf++; else { lay(n.left, d + 1, n.id); lay(n.right, d + 1, n.id); n.x = (n.left.x + n.right.x) / 2; }
  })(root, 0, null);
  const W = Math.max(320, PAD * 2 + (st.leaf - 1) * SX), H = 70 + st.depth * SY;
  const px = n => PAD + n.x * SX + (W - (PAD * 2 + (st.leaf - 1) * SX)) / 2, py = n => 36 + n.depth * SY;
  let edges = '', nodes = '';
  (function walk(n) {
    const x = px(n), y = py(n), delay = (n.depth * 0.14).toFixed(2);
    if (!n.leaf) for (const [c, bit] of [[n.left, 0], [n.right, 1]]) {
      const cx = px(c), cy = py(c), mx = (x + cx) / 2 + (bit ? 12 : -12), my = (y + cy) / 2;
      edges += `<line class="edge" data-to="${c.id}" x1="${x}" y1="${y + 22}" x2="${cx}" y2="${cy - 22}"/><text class="bit" x="${mx}" y="${my}" fill="${bit ? '#f0abfc' : '#38bdf8'}">${bit}</text>`;
      walk(c);
    }
    if (n.leaf) {
      const label = n.ch === 'SPACE' ? '\u2423' : n.ch, fs = label.length > 2 ? 11 : 16;
      nodes += `<g class="nd leaf" style="animation-delay:${delay}s" data-id="${n.id}" data-code="${n.code}" data-ch="${esc(n.ch)}"><rect class="shape" x="${x - 23}" y="${y - 23}" width="46" height="46" rx="12" fill="url(#lg)"/><text x="${x}" y="${y - 1}" style="font-size:${fs}px">${esc(label)}</text><text x="${x}" y="${y + 15}" style="font-size:10px;opacity:.8">${n.freq}</text></g>`;
    } else {
      nodes += `<g class="nd" style="animation-delay:${delay}s"><circle class="shape" cx="${x}" cy="${y}" r="22" fill="#1a2150" stroke="#6366f1" stroke-width="2"/><text x="${x}" y="${y + 5}" style="font-size:14px">${n.freq}</text></g>`;
    }
  })(root);
  const svg = `<svg width="${W}" height="${H}" viewBox="0 0 ${W} ${H}"><defs><linearGradient id="lg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#9333ea"/><stop offset="1" stop-color="#6366f1"/></linearGradient></defs>${edges}${nodes}</svg>`;
  const box = $('#treeBox'); box.innerHTML = svg;
  const banner = $('#codeBanner'), hint = 'Hover over a leaf node to trace its path from the root.';
  $$('.nd.leaf', box).forEach(g => {
    g.onmouseenter = () => {
      for (let id = +g.dataset.id; id !== null && id !== undefined; id = parent[id]) { const e = $(`.edge[data-to="${id}"]`, box); if (e) e.classList.add('hot'); }
      banner.innerHTML = `Character <span class="chr">${g.dataset.ch}</span> &rarr; code <b class="code">${g.dataset.code}</b> &nbsp;(${g.dataset.code.length} bit${g.dataset.code.length > 1 ? 's' : ''}; 0 = left, 1 = right)`;
    };
    g.onmouseleave = () => { $$('.edge.hot', box).forEach(e => e.classList.remove('hot')); banner.textContent = hint; };
  });
  if (st.leaf === 1) banner.textContent = 'Only one distinct character: the tree is a single leaf, which gets the code 0.';
}

function initVisualizer() {
  checkServer();
  const input = $('#vizText'); let i = 0;
  async function build() {
    const text = input.value;
    if (!text.length) { toast('Enter some text to build a tree.', 'err'); return; }
    const btn = $('#btnBuild'); btn.disabled = true;
    try {
      const d = await api('/api/visualize', { method: 'POST', body: text });
      $('#vizOut').hidden = false;
      $('#vizTiles').innerHTML = [[d.originalChars.toLocaleString(), 'Characters'], [d.leafNodes, 'Leaf nodes'], [d.internalNodes, 'Parent nodes'], [d.treeHeight, 'Tree height'], [d.totalBits.toLocaleString(), 'Encoded bits'], [d.avgBitsPerChar, 'Avg bits / char']]
        .map(t => `<div class="tile reveal"><div class="v">${t[0]}</div><div class="l">${t[1]}</div></div>`).join('');
      drawTree(d.tree);
      $('#vizTable').innerHTML = codesTable(d.table);
      if (d.leafNodes > 40) toast('Large tree: scroll the tree box sideways to explore it.', 'info');
    } catch (e) { toast(e.message, 'err'); }
    finally { btn.disabled = false; }
  }
  $('#btnBuild').onclick = build;
  input.addEventListener('keydown', e => { if (e.key === 'Enter') build(); });
  $('#btnSample').onclick = () => { input.value = SAMPLES[i++ % SAMPLES.length]; build(); };
  let incoming = null;
  try { incoming = sessionStorage.getItem('hctc.viz'); sessionStorage.removeItem('hctc.viz'); } catch (e) {}
  if (incoming) input.value = incoming;
  build();
}

/* ====================== PAGE: HISTORY ====================== */
async function initHistory() {
  if (!(await checkServer())) return;
  let all = [];
  const view = () => {
    const q = $('#search').value.toLowerCase(), f = $('#filter').value;
    const rows = all.filter(r => r.fileName.toLowerCase().includes(q) && (!f || (f === 'FAILED' ? r.status === 'FAILED' : r.operation === f)));
    $('#histTable').innerHTML = historyTable(rows); hydrate(); return rows;
  };
  async function load() { try { all = (await api('/api/history')).records; view(); } catch (e) { toast(e.message, 'err'); } }
  $('#search').addEventListener('input', view); $('#filter').addEventListener('change', view);
  $('#btnCsv').onclick = () => {
    const rows = view(); if (!rows.length) { toast('Nothing to export.', 'info'); return; }
    const csv = ['File,Operation,Original bytes,Compressed bytes,Saved %,Date,Status']
      .concat(rows.map(r => [`"${r.fileName.replace(/"/g, '""')}"`, r.operation, r.originalSize, r.compressedSize, r.percentSaved, `"${r.timestamp}"`, r.status].join(','))).join('\n');
    downloadBlob(new Blob([csv], { type: 'text/csv' }), 'hctc-history.csv'); toast('History exported.', 'ok');
  };
  $('#btnClearHist').onclick = async () => {
    if (!all.length) { toast('History is already empty.', 'info'); return; }
    if (!confirm('Delete the whole compression history?')) return;
    try { await api('/api/history/clear', { method: 'POST' }); toast('History cleared.', 'ok'); load(); } catch (e) { toast(e.message, 'err'); }
  };
  load();
}

/* ---------- start ---------- */
buildShell();
hydrate();
const starters = { home: initHome, dashboard: initDashboard, compressor: initCompressor, decompressor: initDecompressor, visualizer: initVisualizer, history: initHistory };
if (starters[page]) starters[page]();
else if (page === 'about') checkServer();
setTimeout(hydrate, 0);
})();
