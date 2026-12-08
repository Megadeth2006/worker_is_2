document.addEventListener('DOMContentLoaded', () => {
    ['workerModal', 'workerDetailsModal', 'locationModal', 'coordinatesModal',
        'addressModal', 'personModal', 'organizationModal'].forEach(id => {
        modals[id] = new bootstrap.Modal(document.getElementById(id));
    });

    let filterTimer;
    document.querySelectorAll('.filter-input').forEach(inp => {
        inp.addEventListener('input', () => {
            clearTimeout(filterTimer);
            filterTimer = setTimeout(() => {
                state.filters[inp.dataset.filter] = inp.value;
                state.page = 0;
                loadWorkers();
            }, 300);
        });
    });

    updateSortIcons();
    renderAuthState();
    connectWebSocket();
});

function renderAuthState() {
    const auth = getAuth();
    const isLoggedIn = !!(auth && auth.token);

    document.getElementById('authScreen').classList.toggle('d-none', isLoggedIn);
    document.getElementById('appContainer').classList.toggle('d-none', !isLoggedIn);
    document.getElementById('mainNavMenu').classList.toggle('d-none', !isLoggedIn);
    document.getElementById('userControls').classList.toggle('d-none', !isLoggedIn);

    if (isLoggedIn) {
        document.getElementById('currentUserBadge').textContent = `${auth.username} (${auth.role})`;
        const isAdmin = auth.role === 'ADMIN';
        document.getElementById('adminIsolationBox').classList.toggle('d-none', !isAdmin);

        loadAllAux();
        loadWorkers();
        loadIsolationLevel();
        loadImportHistory();
    }
}

function switchSection(name) {
    ['workers', 'aux', 'operations', 'import'].forEach(sec => {
        document.getElementById('view-' + sec).classList.toggle('d-none', sec !== name);
        document.getElementById('nav-' + sec).classList.toggle('active', sec === name);
    });
    if (name === 'operations') {
        loadRatingGroups();
        loadWorkersForOps();
    } else if (name === 'import') {
        loadImportHistory();
        loadIsolationLevel();
    }
}

function connectWebSocket() {
    const proto = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const wsUrl = `${proto}//${window.location.host}${BASE_PATH}/ws/updates`;
    const badge = document.getElementById('wsStatusBadge');

    const ws = new WebSocket(wsUrl);
    ws.onopen = () => {
        badge.className = 'badge bg-success';
        badge.textContent = 'WS: подключено';
    };
    ws.onmessage = (event) => {
        if (!getAuth()) return;
        loadAllAux();
        loadWorkers();
        if (!document.getElementById('view-operations').classList.contains('d-none')) {
            loadRatingGroups();
            loadWorkersForOps();
        }
        if (!document.getElementById('view-import').classList.contains('d-none')) {
            loadImportHistory();
        }
        showToast('Данные обновлены (' + event.data + ')', 'info');
    };
    ws.onclose = () => {
        badge.className = 'badge bg-danger';
        badge.textContent = 'WS: переподключение...';
        setTimeout(connectWebSocket, 3000);
    };
    ws.onerror = () => ws.close();
}