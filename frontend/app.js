const authView = document.getElementById('auth-view');
const accountView = document.getElementById('account-view');
const loginForm = document.getElementById('login-form');
const registerForm = document.getElementById('register-form');
const tabLogin = document.getElementById('tab-login');
const tabRegister = document.getElementById('tab-register');
const message = document.getElementById('message');

const TOKEN_KEY = 'movie_token';
const USER_KEY = 'movie_user'; // {id, fullName, email, role}, read by the booking and notification pages
const API_BASE_URL = 'http://localhost:8087'; 
const REDIRECT_URL = 'movieCatalogue.html'; 

function showMessage(text, type) {
  message.textContent = text;
  message.className = type || '';
}

function selectTab(which) {
  const isLogin = which === 'login';
  tabLogin.setAttribute('aria-selected', String(isLogin));
  tabRegister.setAttribute('aria-selected', String(!isLogin));
  loginForm.hidden = !isLogin;
  registerForm.hidden = isLogin;
  showMessage('');
}

tabLogin.addEventListener('click', () => selectTab('login'));
tabRegister.addEventListener('click', () => selectTab('register'));

async function api(path, options = {}) {
  const res = await fetch(path, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options,
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.error || 'Something went wrong. Try again.');
  return data;
}

function showAccount(user) {
  authView.hidden = true;
  accountView.hidden = false;
  document.getElementById('welcome').textContent = `Welcome, ${user.fullName}`;
  document.getElementById('account-email').textContent = user.email;
}

function showAuth() {
  accountView.hidden = true;
  authView.hidden = false;
  selectTab('login');
}

registerForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  const fullName = document.getElementById('reg-name').value;
  const email = document.getElementById('reg-email').value;
  const password = document.getElementById('reg-password').value;
  const confirm = document.getElementById('reg-confirm').value;

  if (password !== confirm) {
    return showMessage('The passwords do not match.', 'error');
  }

  const button = registerForm.querySelector('button[type="submit"]');
  button.disabled = true;
  try {
    const data = await api(`${API_BASE_URL}/api/register`, {
      method: 'POST',
      body: JSON.stringify({ fullName, email, password }),
    });
    registerForm.reset();
    selectTab('login');
    document.getElementById('login-email').value = email;
    showMessage(data.message, 'ok');
  } catch (err) {
    showMessage(err.message, 'error');
  } finally {
    button.disabled = false;
  }
});

loginForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  const email = document.getElementById('login-email').value;
  const password = document.getElementById('login-password').value;

  const button = loginForm.querySelector('button[type="submit"]');
  button.disabled = true;
  try {
    const data = await api(`${API_BASE_URL}/api/login`, {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    });
    localStorage.setItem(TOKEN_KEY, data.token);
    localStorage.setItem(USER_KEY, JSON.stringify(data.user));
    loginForm.reset();
    showAccount(data.user);
    
    // after successful login, redirect to the movie catalogue page after 2 seconds
    setTimeout(() => {
      window.location.href = REDIRECT_URL;
    }, 2000);

  } catch (err) {
    showMessage(err.message, 'error');
  } finally {
    button.disabled = false;
  }
});

document.getElementById('logout').addEventListener('click', () => {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
  showAuth();
});

// On page load, restore the session if a valid token is stored.
(async function init() {
  const token = localStorage.getItem(TOKEN_KEY);
  if (!token) return;
  try {
    const user = await api(`${API_BASE_URL}/api/me`, { headers: { Authorization: `Bearer ${token}` } });
    localStorage.setItem(USER_KEY, JSON.stringify(user));
    showAccount(user);
    
    // after successful login, redirect to the movie catalogue page after 2 seconds
    setTimeout(() => {
      window.location.href = REDIRECT_URL;
    }, 2000);

  } catch {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
  }
})();