async function uploadImportFile() {
    const out = document.getElementById('importResultAlert');
    out.classList.add('d-none');

    const auth = getAuth();
    if (!auth || !auth.token) {
        showToast('Сначала войдите в систему', 'danger');
        return;
    }

    const fileInput = document.getElementById('importFileInput');
    if (!fileInput.files || fileInput.files.length === 0) {
        out.className = 'alert alert-warning mt-3 mb-0';
        out.textContent = 'Выберите JSON-файл для загрузки';
        out.classList.remove('d-none');
        return;
    }

    const formData = new FormData();
    formData.append('file', fileInput.files[0]);

    try {
        const res = await fetch(BASE_PATH + '/import-file', {
            method: 'POST',
            headers: {
                'Authorization': 'Bearer ' + auth.token
            },
            body: formData
        });

        const data = await res.json();
        if (!res.ok) {
            throw new Error(data.error || `Ошибка импорта HTTP ${res.status}`);
        }

        out.className = 'alert alert-success mt-3 mb-0';
        out.textContent = `Импорт #${data.id} завершён успешно! Добавлено объектов Worker: ${data.addedCount}`;
        out.classList.remove('d-none');
        fileInput.value = '';
        showToast(`Импортировано объектов: ${data.addedCount}`);

        await loadImportHistory();
        await loadAllAux();
        await loadWorkers();
    } catch (e) {
        out.className = 'alert alert-danger mt-3 mb-0';
        out.textContent = `Ошибка импорта (транзакция отменена, объекты не добавлены): ${e.message}`;
        out.classList.remove('d-none');
        showToast('Импорт отклонён', 'danger');
        await loadImportHistory();
    }
}

async function loadImportHistory() {
    try {
        const list = await apiFetch('/import-history');
        const tbody = document.getElementById('importHistoryBody');
        if (!list || list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted py-3">История импорта пуста</td></tr>';
            return;
        }
        tbody.innerHTML = list.map(h => {
            const badge = h.status === 'SUCCESS'
                ? '<span class="badge bg-success">SUCCESS</span>'
                : (h.status === 'FAILED' ? '<span class="badge bg-danger">FAILED</span>' : '<span class="badge bg-warning text-dark">IN_PROGRESS</span>');
            const countText = h.status === 'SUCCESS' && h.addedCount !== null ? h.addedCount : '—';
            return `
                <tr>
                    <td>${h.id}</td>
                    <td>${badge}</td>
                    <td>${escapeHtml(h.username)}</td>
                    <td class="fw-semibold">${countText}</td>
                    <td class="small text-danger">${h.errorMessage ? escapeHtml(h.errorMessage) : '<span class="text-muted">—</span>'}</td>
                    <td class="small">${formatDate(h.createdAt)}</td>
                </tr>
            `;
        }).join('');
    } catch (e) {
        showToast(e.message, 'danger');
    }
}

function downloadSampleJson() {
    const suffix = Math.floor(Math.random() * 100000);
    const sample = [
        {
            name: "Импорт Работник А-" + suffix,
            salary: 120000,
            rating: 7,
            position: "MANAGER",
            status: "HIRED",
            coordinates: { x: 12.5, y: 45.0 },
            organization: {
                fullName: "ООО Импорт-Альфа " + suffix,
                type: "COMMERCIAL",
                annualTurnover: 5000000,
                employeesCount: 80,
                officialAddress: {
                    zipCode: "101000",
                    town: { x: 10, y: 20.5, z: 30.0, name: "Москва" }
                },
                postalAddress: null
            },
            person: {
                eyeColor: "BLUE",
                hairColor: "YELLOW",
                weight: 76.5,
                nationality: "USA",
                location: { x: 5, y: 6.0, z: 7.0, name: "Главный офис" }
            }
        },
        {
            name: "Импорт Работник Б-" + suffix,
            salary: 95000,
            rating: 4,
            position: "HUMAN_RESOURCES",
            status: "REGULAR",
            coordinates: { x: 3.0, y: 8.5 },
            organization: {
                fullName: "ГУП Импорт-Бета " + suffix,
                type: "GOVERNMENT",
                annualTurnover: 1200000,
                employeesCount: 35,
                officialAddress: {
                    zipCode: "190000",
                    town: { x: 1, y: 2.0, z: 3.0, name: "СПб" }
                },
                postalAddress: {
                    zipCode: "191000",
                    town: { x: 2, y: 3.0, z: 4.0, name: "СПб Центр" }
                }
            },
            person: {
                eyeColor: "RED",
                hairColor: null,
                weight: 62.0,
                nationality: "JAPAN",
                location: { x: 8, y: 9.0, z: 10.0, name: "Филиал" }
            }
        }
    ];

    const blob = new Blob([JSON.stringify(sample, null, 2)], { type: 'application/json' });
    const a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = `workers-import-${suffix}.json`;
    a.click();
    URL.revokeObjectURL(a.href);
}