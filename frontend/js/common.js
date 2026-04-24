function saveUser(data) {
  localStorage.setItem('opinion_user', JSON.stringify(data));
}

function getUser() {
  const raw = localStorage.getItem('opinion_user');
  return raw ? JSON.parse(raw) : null;
}

function requireAuth() {
  const user = getUser();
  if (!user || !user.token) {
    window.location.href = 'login.html';
    return null;
  }
  return user;
}

function logout() {
  localStorage.removeItem('opinion_user');
  window.location.href = 'login.html';
}

async function apiGet(path) {
  const res = await fetch(API_BASE + path);
  if (!res.ok) throw new Error('接口请求失败');
  return await res.json();
}

async function apiPost(path, body) {
  const res = await fetch(API_BASE + path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  });
  if (!res.ok) throw new Error('接口请求失败');
  return await res.json();
}

function getSentimentPill(sentiment, score) {
  let cls = 'neu';
  if (sentiment === '积极') cls = 'pos';
  if (sentiment === '消极') cls = 'neg';
  return `<span class="pill ${cls}">${sentiment} / ${score}</span>`;
}

function getQueryParam(name) {
  const params = new URLSearchParams(window.location.search);
  return params.get(name);
}

function safeText(value) {
  return value == null ? '' : String(value);
}
