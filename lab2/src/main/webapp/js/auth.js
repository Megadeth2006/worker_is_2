function switchAuthMode(mode) {
    const isLogin = mode === 'login';
    document.getElementById('loginPane').classList.toggle('d-none', !isLogin);
    document.getElementById('registerPane').classList.toggle('d-none', isLogin);
    document.getElementById('tabBtnLogin').classList.toggle('active', isLogin);
    document.getElementById('tabBtnRegister').classList.toggle('active', !isLogin);
    hideFormError('loginError');
    hideFormError('regError');
}

async function loginUser() {
    hideFormError('loginError');
    try {
        const username = document.getElementById('loginUsername').value.trim();
        const password = document.getElementById('loginPassword').value;
        if (!username || !password) throw new Error('Введите логин и пароль');

        const data = await apiFetch('/auth/login', {
            method: 'POST',
            body: JSON.stringify({ username, password })
        });
        setAuth(data);
        showToast(`Вход выполнен: ${data.username} (${data.role})`);
        renderAuthState();
    } catch (e) {
        showFormError('loginError', e.message);
    }
}

async function registerUser() {
    hideFormError('regError');
    try {
        const username = document.getElementById('regUsername').value.trim();
        const password = document.getElementById('regPassword').value;
        const role = document.getElementById('regRole').value;
        if (!username || !password) throw new Error('Введите логин и пароль');

        const data = await apiFetch('/auth/register', {
            method: 'POST',
            body: JSON.stringify({ username, password, role })
        });
        setAuth(data);
        showToast(`Зарегистрирован: ${data.username} (${data.role})`);
        renderAuthState();
    } catch (e) {
        showFormError('regError', e.message);
    }
}

function quickFillLogin(u, p) {
    switchAuthMode('login');
    document.getElementById('loginUsername').value = u;
    document.getElementById('loginPassword').value = p;
    loginUser();
}

function logoutUser() {
    clearAuth();
    renderAuthState();
    showToast('Вы вышли из системы', 'info');
}

async function loadIsolationLevel() {
    try {
        const data = await apiFetch('/auth/isolation');
        const sel = document.getElementById('isolationSelect');
        if (sel && data.isolationLevel) {
            sel.value = data.isolationLevel;
        }
        const badge = document.getElementById('isolationBadge');
        if (badge) {
            badge.textContent = 'Изоляция: ' + data.isolationLevel;
        }
    } catch (e) {
        console.error(e);
    }
}

async function changeIsolationLevel() {
    try {
        const level = document.getElementById('isolationSelect').value;
        const data = await apiFetch('/auth/isolation?level=' + encodeURIComponent(level), {
            method: 'POST'
        });
        document.getElementById('isolationBadge').textContent = 'Изоляция: ' + data.isolationLevel;
        showToast(`Уровень изоляции изменён на ${data.isolationLevel}`);
    } catch (e) {
        showToast(e.message, 'danger');
        loadIsolationLevel();
    }
}