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
    const s = Math.floor(Math.random() * 100000);
    const sample = [
        {
            name: "Импорт Работник А-" + s,
            salary: 120000,
            rating: 7,
            position: "MANAGER",
            status: "HIRED",
            coordinates: { x: s + 0.5, y: s + 1.0 },
            organization: {
                fullName: "ООО Импорт-Альфа " + s,
                type: "COMMERCIAL",
                annualTurnover: 5000000,
                employeesCount: 80,
                officialAddress: {
                    zipCode: "10" + s,
                    town: { x: s + 1, y: s + 2.5, z: s + 3.0, name: "Москва" }
                },
                postalAddress: null
            },
            person: {
                eyeColor: "BLUE",
                hairColor: "YELLOW",
                weight: 76.5,
                nationality: "USA",
                location: { x: s + 4, y: s + 5.0, z: s + 6.0, name: "Главный офис" }
            }
        },
        {
            name: "Импорт Работник Б-" + s,
            salary: 95000,
            rating: 4,
            position: "HUMAN_RESOURCES",
            status: "REGULAR",
            coordinates: { x: s + 10.0, y: s + 11.5 },
            organization: {
                fullName: "ГУП Импорт-Бета " + s,
                type: "GOVERNMENT",
                annualTurnover: 1200000,
                employeesCount: 35,
                officialAddress: {
                    zipCode: "19" + s,
                    town: { x: s + 7, y: s + 8.0, z: s + 9.0, name: "СПб" }
                },
                postalAddress: {
                    zipCode: "19" + (s + 1),
                    town: { x: s + 12, y: s + 13.0, z: s + 14.0, name: "СПб Центр" }
                }
            },
            person: {
                eyeColor: "RED",
                hairColor: null,
                weight: 62.0,
                nationality: "JAPAN",
                location: { x: s + 15, y: s + 16.0, z: s + 17.0, name: "Филиал" }
            }
        }
    ];

    const blob = new Blob([JSON.stringify(sample, null, 2)], { type: 'application/json' });
    const a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = `workers-import-${s}.json`;
    a.click();
    URL.revokeObjectURL(a.href);
}