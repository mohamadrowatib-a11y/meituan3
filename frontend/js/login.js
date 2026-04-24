document.getElementById('loginForm').addEventListener('submit', async (event) => {
  event.preventDefault();
  const username = document.getElementById('username').value.trim();
  const password = document.getElementById('password').value.trim();
  const messageEl = document.getElementById('loginMessage');
  messageEl.textContent = '';

  try {
    const result = await apiPost('/auth/login', { username, password });
    if (!result.success) {
      messageEl.textContent = result.message || '登录失败';
      return;
    }
    saveUser(result);
    window.location.href = 'dashboard.html';
  } catch (error) {
    messageEl.textContent = '登录失败，请检查后端是否启动';
  }
});
