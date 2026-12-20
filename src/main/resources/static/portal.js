function $(id) {
    return document.getElementById(id);
}
const base = '/api/visa-applications';
const labels = {PENDING:'На рассмотрении', APPROVED:'Одобрено', REJECTED:'Отклонено'};

async function api(url, method = 'GET', data) {
    const options = {
        method: method,
        credentials: 'same-origin',
        cache: 'no-store',
        headers: {'Accept': 'application/json'}
    };
    if (method !== 'GET') {
        options.headers['X-Visa-Action'] = '1';
        if (data instanceof FormData) {
            options.body = data;
        } else {
            options.headers['Content-Type'] = 'application/json';
            options.body = JSON.stringify(data || {});
        }
    }
    const response = await fetch(url, options);
    if (!response.ok) {
        const error = new Error('Ошибка HTTP ' + response.status);
        error.status = response.status;
        throw error;
    }
    if (response.status === 204) return null;
    return response.json();
}
function message(id, value, error = false) {
    $(id).textContent = value;
    $(id).classList.toggle('error', error);
}
function option(select, value, text) {
    const item = document.createElement('option');
    item.value = value;
    item.textContent = text;
    select.append(item);
}
function resetSelect(select, label) {
    select.replaceChildren();
    option(select, '', label);
}
function statusTag(status) {
    const span = document.createElement('span');
    span.className = 'status ' + status;
    span.textContent = labels[status] ?? status;
    return span;
}

