const STORAGE_KEY = 'clipspark_pwa_vault_v1';
const PLATFORM_LIMITS = { Shorts: 5, Reels: 6, TikTok: 5 };
const POWER_WORDS = new Set([
  'secret','nobody','wild','unreal','wait','twist','mistake','crazy','hidden',
  'stopped','truth','never','worst','best','smart','missed','changed','why','how','vs','real'
]);
const STOP_WORDS = new Set([
  'the','a','an','and','or','for','to','in','on','of','at','by','is','it','my','this','that','with','from'
]);

let deferredPrompt = null;
window.addEventListener('beforeinstallprompt', (e) => {
  e.preventDefault();
  deferredPrompt = e;
  document.getElementById('installBtn').classList.remove('hidden');
});
document.getElementById('installBtn').addEventListener('click', async () => {
  if (!deferredPrompt) return;
  deferredPrompt.prompt();
  await deferredPrompt.userChoice;
  deferredPrompt = null;
  document.getElementById('installBtn').classList.add('hidden');
});

if ('serviceWorker' in navigator) {
  window.addEventListener('load', () => navigator.serviceWorker.register('./sw.js').catch(() => {}));
}

function showToast(msg) {
  const t = document.getElementById('toast');
  t.textContent = msg;
  t.classList.remove('hidden');
  clearTimeout(window._toastTimer);
  window._toastTimer = setTimeout(() => t.classList.add('hidden'), 1900);
}

function copyTextSafe(text) {
  if (navigator.clipboard && window.isSecureContext) {
    navigator.clipboard.writeText(text)
      .then(() => showToast('Copied!'))
      .catch(() => fallbackCopy(text));
  } else {
    fallbackCopy(text);
  }
}

function fallbackCopy(text) {
  try {
    const ta = document.createElement('textarea');
    ta.value = text;
    ta.style.position = 'fixed';
    ta.style.opacity = '0';
    document.body.appendChild(ta);
    ta.focus();
    ta.select();
    const ok = document.execCommand('copy');
    document.body.removeChild(ta);
    showToast(ok ? 'Copied!' : 'Copy blocked by browser');
  } catch {
    showToast('Copy unavailable');
  }
}

document.querySelectorAll('.tab').forEach((btn) => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.tab').forEach((b) => b.classList.remove('active'));
    document.querySelectorAll('.panel').forEach((p) => p.classList.remove('active'));
    btn.classList.add('active');
    document.getElementById(`panel-${btn.dataset.tab}`).classList.add('active');
    if (btn.dataset.tab === 'vault') renderVault();
  });
});

function escapeHtml(s) {
  return String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;' }[c]));
}

function extractKeyword(topic) {
  const cleaned = topic.split(/\s+/)
    .map((w) => w.replace(/[^\p{L}\p{M}\p{N}]/gu, ''))
    .filter(Boolean);
  return cleaned.find((w) => w.length >= 4 && !STOP_WORDS.has(w.toLowerCase())) || cleaned[0] || 'creator';
}

function normalizeHashtags(raw) {
  const tokens = Array.isArray(raw) ? raw : String(raw || '').split(/[\s,]+/);
  return [...new Set(
    tokens
      .map((t) => String(t).trim().replace(/^#+/, '').replace(/[^\p{L}\p{M}\p{N}_]/gu, '').toLowerCase())
      .filter(Boolean)
      .map((t) => `#${t}`)
  )];
}

function analyzeSeo(title, desc, tagsRaw, platform = 'Shorts') {
  const cleanTitle = String(title || '').trim();
  const cleanDesc = String(desc || '').trim();
  const limit = PLATFORM_LIMITS[platform] || 5;
  const tags = normalizeHashtags(tagsRaw);
  const words = cleanTitle.toLowerCase().split(/[^\p{L}\p{M}\p{N}]+/u).filter(Boolean);
  const kws = words.filter((w) => w.length >= 3 && !STOP_WORDS.has(w));
  const first125 = cleanDesc.slice(0, 125).toLowerCase();
  const hasCta = /[?]|comment|follow|subscribe|save|share|credit/i.test(cleanDesc);
  const letters = [...cleanTitle].filter((ch) => /\p{L}/u.test(ch));
  const upperCount = letters.filter((ch) => ch === ch.toUpperCase() && ch !== ch.toLowerCase()).length;
  const cleanCasing = letters.length < 8 || upperCount / letters.length < 0.72;
  const checks = [
    { label: `Title length (${cleanTitle.length} chars)`, ok: cleanTitle.length >= 32 && cleanTitle.length <= 68, tip: 'Aim for 32–68 chars.' },
    { label: 'Curiosity, number, or power word', ok: words.some((w) => POWER_WORDS.has(w)) || /[?!0-9]/.test(cleanTitle), tip: 'Add a hook word or number.' },
    { label: 'Keyword in first 125 chars of description', ok: kws.length > 0 && kws.some((k) => first125.includes(k)), tip: 'Repeat a main topic word early.' },
    { label: `Unique hashtags (${tags.length})`, ok: tags.length >= 3 && tags.length <= limit, tip: `Use 3–${limit} focused hashtags for ${platform}.` },
    { label: 'Engagement prompt or source credit', ok: hasCta, tip: 'Ask a question, invite saves/shares, and credit the creator.' },
    { label: 'Clean casing (readable, not all-caps)', ok: cleanCasing, tip: 'Save ALL CAPS for 1–2 emphasis words.' },
  ];
  const score = Math.round((checks.filter((c) => c.ok).length / checks.length) * 100);
  return { score, checks };
}

function loadVault() {
  try {
    const parsed = JSON.parse(localStorage.getItem(STORAGE_KEY) || '[]');
    return Array.isArray(parsed) ? parsed.filter((x) => x && x.id && x.topic) : [];
  } catch {
    return [];
  }
}

function saveVault(items) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(items));
    return true;
  } catch {
    showToast('Storage full or blocked');
    return false;
  }
}

function buildTitles(topic, style) {
  if (style === 'High Energy') {
    return [
      `UNREAL Moment From ${topic}!`,
      `Peak Chaos in ${topic} (Watch Closely)`,
      `The Craziest Clip From ${topic}`,
      `Instant Replay: ${topic} Goes Off`,
    ];
  }
  if (style === 'Value / Tip') {
    return [
      `The Smart Takeaway From ${topic}`,
      `3 Lessons Hidden Inside ${topic}`,
      `What ${topic} Gets Right (Breakdown)`,
      `Save This Key Tip From ${topic}`,
    ];
  }
  if (style === 'Story Arc') {
    return [
      `How ${topic} Escalated in 30 Seconds`,
      `The Turning Point of ${topic}`,
      `From Quiet Start to Big Payoff: ${topic}`,
      `When ${topic} Almost Went Wrong`,
    ];
  }
  return [
    `Nobody Expected This in ${topic}...`,
    `The 10 Seconds From ${topic} Everyone Missed`,
    `Why ${topic} Took a Wild Turn`,
    `Wait Until the End of ${topic}`,
  ];
}

function buildHooks(topic, style) {
  if (style === 'High Energy') {
    return [
      'No way this actually happened on camera!',
      'Here is the exact second everything blew up.',
      'Turn your volume up for this clip.',
    ];
  }
  if (style === 'Value / Tip') {
    return [
      `Steal this exact move from ${topic}.`,
      'Notice how fast this shifts once you spot the pattern.',
      'Here is the quick takeaway in under 30 seconds.',
    ];
  }
  if (style === 'Story Arc') {
    return [
      'It started simple—until this moment hit.',
      'Nobody saw the twist coming halfway through.',
      'Look closely at how this scene sets up the ending.',
    ];
  }
  return [
    'Pause right here—most people completely missed what happens next.',
    'Watch the reaction in 3... 2... 1.',
    'This single choice flipped the entire outcome.',
  ];
}

function renderPack(pack) {
  const out = document.getElementById('createOutput');
  const tagsLine = (pack.searchTags || []).join(', ');
  const copyAllText = [
    `ClipSpark SEO Pack — ${pack.topic} (${pack.platform} · ${pack.style})`,
    '',
    'Top Titles:',
    ...pack.titles.map((t, i) => `${i + 1}. ${t}`),
    '',
    '3-Second Hooks:',
    ...(pack.hooks || []).map((h) => `- ${h}`),
    ...(tagsLine ? ['', `Search Tags: ${tagsLine}`] : []),
    '',
    'Cross-Platform Ready Posts:',
    ...pack.variants.map((v) => `[${v.platform} · ${v.len}]\n${v.caption}\n${v.hashtags.join(' ')}`),
  ].join('\n');

  out.innerHTML = `
    <div class="card">
      <h2>Sample SEO Pack · ${escapeHtml(pack.platform)} · ${escapeHtml(pack.style)}</h2>
      <p class="meta" style="margin:-6px 0 10px">Readiness estimate only (not a guarantee of virality).</p>
      ${pack.titles.map((t) => `<div class="item-line"><span>${escapeHtml(t)}</span><button class="ghost-btn copy-btn" data-text="${escapeHtml(t)}" type="button">Copy</button></div>`).join('')}
      ${(pack.hooks || []).length ? `
        <h3 style="font-size:0.95rem;margin:14px 0 6px">3-Second Hook Openers</h3>
        ${pack.hooks.map((h) => `<div class="item-line"><span>“${escapeHtml(h)}”</span><button class="ghost-btn copy-btn" data-text="${escapeHtml(h)}" type="button">Copy</button></div>`).join('')}
      ` : ''}
      ${tagsLine ? `
        <div class="item-line" style="margin-top:8px">
          <div><strong style="font-size:0.86rem">Search Tags</strong><br/><span class="meta">${escapeHtml(tagsLine)}</span></div>
          <button class="ghost-btn copy-btn" data-text="${escapeHtml(tagsLine)}" type="button">Copy</button>
        </div>
      ` : ''}
      <h3 style="font-size:0.95rem;margin:14px 0 2px">Cross-Platform Ready Captions</h3>
      ${pack.variants.map((v) => {
        const block = `${v.caption}\n\n${v.hashtags.join(' ')}`;
        return `<div class="variant-box">
          <div class="variant-head">
            <div><div class="variant-title">${escapeHtml(v.platform)}</div><div class="meta">${escapeHtml(v.len)}</div></div>
            <button class="ghost-btn copy-btn" data-text="${escapeHtml(block)}" type="button">Copy</button>
          </div>
          <p class="caption-body">${escapeHtml(v.caption)}</p>
          <div class="tags-line">${escapeHtml(v.hashtags.join(' '))}</div>
          ${v.tip ? `<div class="meta" style="margin-top:6px">${escapeHtml(v.tip)}</div>` : ''}
        </div>`;
      }).join('')}
      <div class="actions">
        <button id="savePackBtn" class="primary-btn" style="flex:1;margin:0" type="button">Save to Vault</button>
        <button id="sendAuditBtn" class="ghost-btn" type="button">Open in Audit</button>
        <button class="ghost-btn copy-btn" data-text="${escapeHtml(copyAllText)}" type="button">Copy All</button>
      </div>
    </div>`;

  out.querySelectorAll('.copy-btn').forEach((b) =>
    b.addEventListener('click', () => copyTextSafe(b.dataset.text))
  );
  document.getElementById('savePackBtn').addEventListener('click', () => {
    const existing = loadVault().filter((x) => x.id !== pack.id);
    if (saveVault([pack, ...existing])) showToast('Saved to offline Vault');
  });
  document.getElementById('sendAuditBtn').addEventListener('click', () => {
    document.getElementById('auditPlatform').value = pack.platform;
    document.getElementById('auditTitle').value = pack.titles[0] || '';
    document.getElementById('auditDesc').value = pack.desc || '';
    const primaryVariant = pack.variants.find((v) => v.platform.toLowerCase().includes(pack.platform.toLowerCase())) || pack.variants[0];
    document.getElementById('auditTags').value = (primaryVariant ? primaryVariant.hashtags : []).join(' ');
    refreshAudit();
    document.querySelector('.tab[data-tab="audit"]').click();
  });
}

document.getElementById('generateBtn').addEventListener('click', () => {
  const topic = document.getElementById('topicInput').value.trim();
  if (!topic) return showToast('Enter a video title or topic first.');
  const url = document.getElementById('urlInput').value.trim();
  const notes = document.getElementById('notesInput').value.trim();
  const platform = document.getElementById('platformSelect').value;
  const style = document.getElementById('styleSelect').value;
  const kw = extractKeyword(topic);
  const tagSlug = kw.toLowerCase();

  const titles = buildTitles(topic, style);
  const hooks = buildHooks(topic, style);
  const credit = url ? `\nCredit: ${url}` : '';
  const variants = [
    {
      key: 'Shorts',
      platform: 'YouTube Shorts',
      len: '25–45s',
      caption: `${titles[0]}${credit}\nDrop your take below!`,
      hashtags: normalizeHashtags(['#shorts', `#${tagSlug}`, '#youtubeclips', '#youtubeshorts', '#highlights']),
      tip: 'Pin a curiosity question. Keep captions clear of right-side icons & bottom title bar.',
    },
    {
      key: 'Reels',
      platform: 'Instagram Reels',
      len: '20–40s',
      caption: `Wait for the twist in ${topic} 👇 Save & share this!${credit}`,
      hashtags: normalizeHashtags(['#reels', '#instagramreels', `#${tagSlug}`, '#clips', '#explorepage', '#reelitfeelit']),
      tip: 'Use a clean 4:5 cover frame. Leave top 14% and bottom 20% clear.',
    },
    {
      key: 'TikTok',
      platform: 'TikTok',
      len: '18–38s',
      caption: `${hooks[0]} (${topic})${credit}\nWatch till the end 👀`,
      hashtags: normalizeHashtags(['#tiktok', `#${tagSlug}`, '#storytime', '#fyp', '#clips']),
      tip: 'Repeat your keyword in on-screen text during the first 3 seconds.',
    },
  ];
  const primaryVariant = variants.find((v) => v.key === platform) || variants[0];
  const searchTags = [...new Set([topic, `${kw} clip`, `${kw} highlight`, `${platform.toLowerCase()} clip`, `${style.toLowerCase()} hook`, 'short form video seo'])];
  const fullDesc = `${topic} — ${primaryVariant.platform} clip.${notes ? `\nMoment: ${notes}` : ''}${credit}\nWould you agree? Drop your take below!`;
  const pack = {
    id: `${Date.now()}`,
    topic,
    url,
    platform,
    style,
    titles,
    hooks,
    searchTags,
    variants,
    desc: fullDesc,
    sample: true,
  };
  renderPack(pack);
});

function refreshAudit() {
  const res = analyzeSeo(
    document.getElementById('auditTitle').value,
    document.getElementById('auditDesc').value,
    document.getElementById('auditTags').value,
    document.getElementById('auditPlatform').value
  );
  const badge = document.getElementById('auditScore');
  badge.textContent = res.score;
  badge.classList.toggle('good', res.score >= 80);
  document.getElementById('auditChecks').innerHTML = res.checks
    .map((c) => `<li class="${c.ok ? 'pass' : 'warn'}"><strong>${c.ok ? '✓' : '•'} ${escapeHtml(c.label)}</strong><br/><span style="color:#A0A8BA">${escapeHtml(c.tip)}</span></li>`)
    .join('');
}
['auditTitle', 'auditDesc', 'auditTags', 'auditPlatform'].forEach((id) => {
  document.getElementById(id).addEventListener('input', refreshAudit);
  document.getElementById(id).addEventListener('change', refreshAudit);
});
refreshAudit();

function renderVault() {
  const list = loadVault();
  const host = document.getElementById('vaultList');
  if (!list.length) {
    host.innerHTML = '<p style="color:#A0A8BA">No saved clip packs yet. Build one in Create and save it here.</p>';
    return;
  }
  host.innerHTML = list.map((p) => `
    <div class="item-line">
      <div>
        <strong>${escapeHtml(p.topic)}</strong><br/>
        <span class="meta">${escapeHtml(p.platform)} · ${escapeHtml(p.style)}</span>
      </div>
      <div class="vault-actions">
        <button class="ghost-btn open-btn" data-id="${escapeHtml(p.id)}" type="button">Open</button>
        <button class="ghost-btn del-btn" data-id="${escapeHtml(p.id)}" type="button">Delete</button>
      </div>
    </div>`).join('');
  host.querySelectorAll('.open-btn').forEach((b) =>
    b.addEventListener('click', () => {
      const target = loadVault().find((x) => x.id === b.dataset.id);
      if (!target) return;
      document.getElementById('topicInput').value = target.topic || '';
      document.getElementById('urlInput').value = target.url || '';
      document.getElementById('platformSelect').value = target.platform || 'Shorts';
      document.getElementById('styleSelect').value = target.style || 'Curiosity';
      renderPack(target);
      document.querySelector('.tab[data-tab="create"]').click();
    })
  );
  host.querySelectorAll('.del-btn').forEach((b) =>
    b.addEventListener('click', () => {
      saveVault(loadVault().filter((x) => x.id !== b.dataset.id));
      renderVault();
      showToast('Deleted');
    })
  );
}

// ---------- Private App Lock (Salted SHA-256, works on HTTPS & HTTP) ----------
const PIN_STORAGE_KEY = 'clipspark_pwa_pin_v1';

function sha256Hex(str) {
  const utf8 = new TextEncoder().encode(str);
  const K = [
    0x428a2f98,0x71374491,0xb5c0fbcf,0xe9b5dba5,0x3956c25b,0x59f111f1,0x923f82a4,0xab1c5ed5,
    0xd807aa98,0x12835b01,0x243185be,0x550c7dc3,0x72be5d74,0x80deb1fe,0x9bdc06a7,0xc19bf174,
    0xe49b69c1,0xefbe4786,0x0fc19dc6,0x240ca1cc,0x2de92c6f,0x4a7484aa,0x5cb0a9dc,0x76f988da,
    0x983e5152,0xa831c66d,0xb00327c8,0xbf597fc7,0xc6e00bf3,0xd5a79147,0x06ca6351,0x14292967,
    0x27b70a85,0x2e1b2138,0x4d2c6dfc,0x53380d13,0x650a7354,0x766a0abb,0x81c2c92e,0x92722c85,
    0xa2bfe8a1,0xa81a664b,0xc24b8b70,0xc76c51a3,0xd192e819,0xd6990624,0xf40e3585,0x106aa070,
    0x19a4c116,0x1e376c08,0x2748774c,0x34b0bcb5,0x391c0cb3,0x4ed8aa4a,0x5b9cca4f,0x682e6ff3,
    0x748f82ee,0x78a5636f,0x84c87814,0x8cc70208,0x90befffa,0xa4506ceb,0xbef9a3f7,0xc67178f2,
  ];
  const rotr = (x, n) => (x >>> n) | (x << (32 - n));
  const paddedLen = Math.ceil((utf8.length + 9) / 64) * 64;
  const bytes = new Uint8Array(paddedLen);
  bytes.set(utf8);
  bytes[utf8.length] = 0x80;
  const view = new DataView(bytes.buffer);
  const bitLen = utf8.length * 8;
  view.setUint32(paddedLen - 8, Math.floor(bitLen / 0x100000000), false);
  view.setUint32(paddedLen - 4, bitLen >>> 0, false);

  let h0 = 0x6a09e667, h1 = 0xbb67ae85, h2 = 0x3c6ef372, h3 = 0xa54ff53a;
  let h4 = 0x510e527f, h5 = 0x9b05688c, h6 = 0x1f83d9ab, h7 = 0x5be0cd19;
  const w = new Uint32Array(64);

  for (let i = 0; i < paddedLen; i += 64) {
    for (let t = 0; t < 16; t++) w[t] = view.getUint32(i + t * 4, false);
    for (let t = 16; t < 64; t++) {
      const s0 = rotr(w[t - 15], 7) ^ rotr(w[t - 15], 18) ^ (w[t - 15] >>> 3);
      const s1 = rotr(w[t - 2], 17) ^ rotr(w[t - 2], 19) ^ (w[t - 2] >>> 10);
      w[t] = (w[t - 16] + s0 + w[t - 7] + s1) >>> 0;
    }
    let a = h0, b = h1, c = h2, d = h3, e = h4, f = h5, g = h6, h = h7;
    for (let t = 0; t < 64; t++) {
      const S1 = rotr(e, 6) ^ rotr(e, 11) ^ rotr(e, 25);
      const ch = (e & f) ^ (~e & g);
      const temp1 = (h + S1 + ch + K[t] + w[t]) >>> 0;
      const S0 = rotr(a, 2) ^ rotr(a, 13) ^ rotr(a, 22);
      const maj = (a & b) ^ (a & c) ^ (b & c);
      const temp2 = (S0 + maj) >>> 0;
      h = g; g = f; f = e; e = (d + temp1) >>> 0;
      d = c; c = b; b = a; a = (temp1 + temp2) >>> 0;
    }
    h0 = (h0 + a) >>> 0; h1 = (h1 + b) >>> 0; h2 = (h2 + c) >>> 0; h3 = (h3 + d) >>> 0;
    h4 = (h4 + e) >>> 0; h5 = (h5 + f) >>> 0; h6 = (h6 + g) >>> 0; h7 = (h7 + h) >>> 0;
  }
  return [h0,h1,h2,h3,h4,h5,h6,h7].map((v) => v.toString(16).padStart(8, '0')).join('');
}

function randomSaltHex() {
  const arr = new Uint8Array(16);
  if (window.crypto && window.crypto.getRandomValues) {
    window.crypto.getRandomValues(arr);
  } else {
    for (let i = 0; i < arr.length; i++) arr[i] = Math.floor(Math.random() * 256);
  }
  return Array.from(arr, (b) => b.toString(16).padStart(2, '0')).join('');
}

function timingSafeEqual(a, b) {
  if (typeof a !== 'string' || typeof b !== 'string' || a.length !== b.length) return false;
  let diff = 0;
  for (let i = 0; i < a.length; i++) diff |= a.charCodeAt(i) ^ b.charCodeAt(i);
  return diff === 0;
}

function isValidPin(pin) {
  return /^\d{4,8}$/.test(pin);
}

function loadPinRecord() {
  try {
    const rec = JSON.parse(localStorage.getItem(PIN_STORAGE_KEY) || 'null');
    return rec && rec.salt && rec.hash ? rec : null;
  } catch {
    return null;
  }
}

function verifyStoredPin(pin) {
  const rec = loadPinRecord();
  if (!rec) return false;
  return timingSafeEqual(sha256Hex(`${rec.salt}:${pin}`), rec.hash);
}

const lockBtn = document.getElementById('lockBtn');
const lockOverlay = document.getElementById('lockOverlay');
const lockModal = document.getElementById('lockModal');
const unlockPinInput = document.getElementById('unlockPinInput');
const unlockPinError = document.getElementById('unlockPinError');
const lockModalError = document.getElementById('lockModalError');
const currentPinWrap = document.getElementById('currentPinWrap');
const currentPinInput = document.getElementById('currentPinInput');
const newPinInput = document.getElementById('newPinInput');
const confirmPinInput = document.getElementById('confirmPinInput');
const lockNowBtn = document.getElementById('lockNowBtn');
const removePinBtn = document.getElementById('removePinBtn');
const savePinBtn = document.getElementById('savePinBtn');
const lockModalDesc = document.getElementById('lockModalDesc');

function updateLockUi() {
  const enabled = Boolean(loadPinRecord());
  lockBtn.textContent = enabled ? '🔒 Locked' : '🔓 Lock';
  lockBtn.classList.toggle('active', enabled);
}

function setErr(el, msg) {
  el.textContent = msg || '';
  el.classList.toggle('hidden', !msg);
}

function openLockOverlay() {
  unlockPinInput.value = '';
  setErr(unlockPinError, '');
  lockOverlay.classList.remove('hidden');
  lockModal.classList.add('hidden');
  setTimeout(() => unlockPinInput.focus(), 40);
}

function attemptUnlock() {
  const val = unlockPinInput.value.replace(/\D/g, '').slice(0, 8);
  if (verifyStoredPin(val)) {
    lockOverlay.classList.add('hidden');
    unlockPinInput.value = '';
    setErr(unlockPinError, '');
  } else {
    unlockPinInput.value = '';
    setErr(unlockPinError, 'Incorrect PIN. Try again.');
  }
}

document.getElementById('unlockPinBtn').addEventListener('click', attemptUnlock);
unlockPinInput.addEventListener('keydown', (e) => {
  if (e.key === 'Enter') attemptUnlock();
});

lockBtn.addEventListener('click', () => {
  const enabled = Boolean(loadPinRecord());
  currentPinInput.value = '';
  newPinInput.value = '';
  confirmPinInput.value = '';
  setErr(lockModalError, '');
  currentPinWrap.classList.toggle('hidden', !enabled);
  lockNowBtn.classList.toggle('hidden', !enabled);
  removePinBtn.classList.toggle('hidden', !enabled);
  savePinBtn.textContent = enabled ? 'Update PIN' : 'Save PIN';
  lockModalDesc.textContent = enabled
    ? 'PIN lock is active. Lock anytime, update your PIN, or remove it below.'
    : 'Set a 4–8 digit PIN so only you can open ClipSpark in this browser.';
  lockModal.classList.remove('hidden');
});

document.getElementById('cancelLockBtn').addEventListener('click', () => {
  lockModal.classList.add('hidden');
});

lockNowBtn.addEventListener('click', () => {
  if (loadPinRecord()) openLockOverlay();
});

savePinBtn.addEventListener('click', () => {
  const enabled = Boolean(loadPinRecord());
  const cur = currentPinInput.value.replace(/\D/g, '');
  const next = newPinInput.value.replace(/\D/g, '');
  const confirm = confirmPinInput.value.replace(/\D/g, '');
  if (enabled && !verifyStoredPin(cur)) return setErr(lockModalError, 'Incorrect current PIN.');
  if (!isValidPin(next)) return setErr(lockModalError, 'PIN must be 4 to 8 numbers.');
  if (next !== confirm) return setErr(lockModalError, 'New PINs do not match.');
  const salt = randomSaltHex();
  try {
    localStorage.setItem(PIN_STORAGE_KEY, JSON.stringify({ salt, hash: sha256Hex(`${salt}:${next}`) }));
  } catch {
    return setErr(lockModalError, 'Storage full or blocked.');
  }
  lockModal.classList.add('hidden');
  updateLockUi();
  showToast('PIN lock enabled');
});

removePinBtn.addEventListener('click', () => {
  const cur = currentPinInput.value.replace(/\D/g, '');
  if (!verifyStoredPin(cur)) return setErr(lockModalError, 'Enter your current PIN to remove lock.');
  try {
    localStorage.removeItem(PIN_STORAGE_KEY);
  } catch {}
  lockModal.classList.add('hidden');
  updateLockUi();
  showToast('PIN lock removed');
});

updateLockUi();
if (loadPinRecord()) openLockOverlay();
