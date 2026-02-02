const cardsEl = document.getElementById('cards');
const rawEl = document.getElementById('raw');
const kafkaLastEl = document.getElementById('kafkaLast');
const lastUpdatedEl = document.getElementById('lastUpdated');
const overallPillEl = document.getElementById('overallPill');

const btnRefresh = document.getElementById('btnRefresh');
const btnDemo = document.getElementById('btnDemo');
const btnKafkaLast = document.getElementById('btnKafkaLast');
const btnToggleRaw = document.getElementById('btnToggleRaw');
const btnBuild = document.getElementById('btnBuild');
const btnImages = document.getElementById('btnImages');

const imagesEl = document.getElementById('images');

const appVersionEl = document.getElementById('appVersion');
const buildTimeEl = document.getElementById('buildTime');
const gitCommitEl = document.getElementById('gitCommit');
const gitBranchEl = document.getElementById('gitBranch');

let showRaw = false;

function pretty(obj) { return JSON.stringify(obj, null, 2); }

function pill(status) {
  overallPillEl.classList.remove('ok','bad');
  if (status === 'UP') overallPillEl.classList.add('ok');
  else overallPillEl.classList.add('bad');
  overallPillEl.textContent = `Overall: ${status || '—'}`;
}

function iconSvg(name) {
  // Simple inline SVG icons (no external dependencies)
  if (name === 'postgres') {
    return `<svg viewBox="0 0 64 64" class="icon" aria-label="Postgres">
      <path fill="#6ea8fe" d="M33 6c-10 0-18 7-18 16v13c0 7 4 12 10 14 1 6 3 10 7 10 5 0 8-6 8-14V22c0-9-7-16-7-16z"/>
      <path fill="#1b2d5b" opacity="0.55" d="M22 34c0 10 4 19 11 19 2 0 3-1 4-2-4 0-7-5-7-13V21c0-5 2-9 5-12-8 2-13 9-13 16v9z"/>
    </svg>`;
  }
  if (name === 'redis') {
    return `<svg viewBox="0 0 64 64" class="icon" aria-label="Redis">
      <path fill="#fb7185" d="M32 8 10 18l22 10 22-10L32 8z"/>
      <path fill="#f43f5e" d="M10 18v18l22 10V28L10 18z"/>
      <path fill="#e11d48" d="M54 18v18L32 46V28l22-10z"/>
      <circle cx="32" cy="24" r="3" fill="#fff"/>
    </svg>`;
  }
  if (name === 'kafka') {
    return `<svg viewBox="0 0 64 64" class="icon" aria-label="Kafka">
      <circle cx="32" cy="12" r="6" fill="#e7eefc"/>
      <circle cx="18" cy="28" r="6" fill="#e7eefc"/>
      <circle cx="46" cy="28" r="6" fill="#e7eefc"/>
      <circle cx="32" cy="44" r="6" fill="#e7eefc"/>
      <path d="M32 18v20M24 28h16" stroke="#6ea8fe" stroke-width="4" stroke-linecap="round"/>
    </svg>`;
  }
  // backend
  return `<svg viewBox="0 0 64 64" class="icon" aria-label="Backend">
    <rect x="10" y="14" width="44" height="28" rx="6" fill="#22c55e" opacity="0.9"/>
    <path d="M18 48h28" stroke="#bff3cf" stroke-width="4" stroke-linecap="round"/>
  </svg>`;
}

function card(check, imageLabel) {
  const ok = (check.status || '').toUpperCase() === 'UP';
  const statusClass = ok ? 'ok' : 'bad';
  const latency = (check.latencyMs !== undefined) ? `${check.latencyMs} ms` : '—';
  const checkedAt = check.checkedAt ? new Date(check.checkedAt).toLocaleString() : '—';
  const name = check.name || 'service';

  return `
    <div class="card">
      <div class="card-header">
        <div class="card-left">
          ${iconSvg(name)}
          <div class="card-title">${name}</div>
        </div>
        <div class="card-status ${statusClass}">${check.status}</div>
      </div>
      <div class="card-body">
        <div class="kv"><span>Latency</span><strong>${latency}</strong></div>
        <div class="kv"><span>Checked</span><strong>${checkedAt}</strong></div>
        <div class="details">${check.details || ''}</div>
        <div class="badge">${imageLabel || ''}</div>
      </div>
    </div>
  `;
}

async function api(method, url) {
  const res = await fetch(url, { method, headers: { 'content-type': 'application/json' } });
  let data = {};
  try { data = await res.json(); } catch {}
  return { ok: res.ok, status: res.status, data };
}

async function loadBuildInfo() {
  const r = await api('GET', '/api/build-info');
  if (!r.ok) return;

  appVersionEl.textContent = r.data.appVersion || '—';
  buildTimeEl.textContent = r.data.buildTime || '—';
  gitCommitEl.textContent = r.data.gitCommitAbbrev || r.data.gitCommit || '—';
  gitBranchEl.textContent = r.data.gitBranch || '—';
}

async function loadImages() {
  imagesEl.textContent = 'Loading...';
  const r = await api('GET', '/api/images');
  imagesEl.textContent = pretty(r.data);
  return r.data;
}

async function loadVerify(images) {
  lastUpdatedEl.textContent = 'Loading...';
  const r = await api('GET', '/api/verify/all');

  if (!r.ok) {
    pill('DOWN');
    cardsEl.innerHTML = `
      <div class="card">
        <div class="card-header">
          <div class="card-left">${iconSvg('backend')}<div class="card-title">backend</div></div>
          <div class="card-status bad">DOWN</div>
        </div>
        <div class="card-body">
          <div class="details">Dashboard could not reach backend proxy. HTTP ${r.status}</div>
        </div>
      </div>
    `;
    rawEl.textContent = pretty(r);
    lastUpdatedEl.textContent = new Date().toLocaleString();
    return;
  }

  pill(r.data.overallStatus);
  const imgMap = {
    backend: images?.backendBase,
    postgres: images?.postgres,
    redis: images?.redis,
    kafka: images?.kafka
  };
  cardsEl.innerHTML = (r.data.checks || []).map(c => card(c, imgMap[c.name])).join('');
  rawEl.textContent = pretty(r.data);
  lastUpdatedEl.textContent = new Date(r.data.timestamp).toLocaleString();
}

async function loadKafkaLast() {
  kafkaLastEl.textContent = 'Loading...';
  const r = await api('GET', '/api/kafka/last');
  kafkaLastEl.textContent = pretty(r.data);
}

async function runDemo() {
  btnDemo.disabled = true;
  btnDemo.textContent = 'Running...';
  await api('POST', '/api/demo/transaction');
  const images = await loadImages();
  await loadVerify(images);
  await loadKafkaLast();
  await loadBuildInfo();
  btnDemo.textContent = 'Run Demo Transaction';
  btnDemo.disabled = false;
}

btnRefresh.addEventListener('click', async () => {
  const images = await loadImages();
  await loadVerify(images);
});
btnKafkaLast.addEventListener('click', loadKafkaLast);
btnBuild.addEventListener('click', loadBuildInfo);
btnImages.addEventListener('click', loadImages);

btnDemo.addEventListener('click', runDemo);

btnToggleRaw.addEventListener('click', () => {
  showRaw = !showRaw;
  rawEl.classList.toggle('hidden', !showRaw);
});

(async function init() {
  const images = await loadImages();
  await loadVerify(images);
  await loadKafkaLast();
  await loadBuildInfo();
  setInterval(async () => {
    const imgs = await loadImages();
    await loadVerify(imgs);
  }, 5000);
})();
