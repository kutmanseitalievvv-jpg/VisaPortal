let applications = [];
function showLogin() { $('dashboard').hidden = true; $('login-panel').hidden = false; }
function render() {
    const country = $('by-country').value;
    const selected = applications.filter(a => !country || a.countryId === country);
    $('total').textContent = selected.length;
    for (const [status,id] of [['PENDING','pending-count'],['APPROVED','approved-count'],['REJECTED','rejected-count']]) $(''+id).textContent = selected.filter(a => a.status === status).length;
    $('rows').replaceChildren();
    const items = selected.filter(a => $('filter').value === 'ALL' || a.status === $('filter').value);
    for (const a of items) {
        const tr = document.createElement('tr');
        function cell(text, detail) {
            const td = document.createElement('td'); td.textContent = text;
            if (detail) { const small = document.createElement('small'); small.textContent = detail; td.append(small); }
            tr.append(td); return td;
        }
        cell(a.applicantName, a.reference + ' · ' + a.citizenship);
        cell(a.countryName, a.visaType + ' · ' + a.validityDays + ' дней · $' + a.feeUsd);
        const docCell = cell(a.purpose);
        const docButton = document.createElement('button'); docButton.className='secondary document-button'; docButton.textContent='Документы';
        docButton.addEventListener('click', async () => {
            try {
                const doc = await api(base + '/admin/' + encodeURIComponent(a.reference) + '/document');
                $('doc-fields').replaceChildren();
                for (const [label,value] of [['Заявитель',a.applicantName],['Гражданство',a.citizenship],['Номер документа',doc.passportId],['Дата рождения',doc.birthDate],['Срок действия',doc.expiryDate],['Страна',a.countryName],['Виза',a.visaType]]) {
                    const dt=document.createElement('dt');dt.textContent=label;const dd=document.createElement('dd');dd.textContent=value;$('doc-fields').append(dt,dd);
                }
                $('admin-photo').hidden = !doc.photoSubmitted;
                $('doc-dialog').showModal();
            } catch(e) { message('admin-message', e.status===404?'Эта заявка была создана без документа.':e.message,true); }
        }); docCell.append(docButton);
        cell('').append(statusTag(a.status));
        const actions = cell('');
        if (a.status === 'PENDING') {
            for (const [status,text,style] of [['APPROVED','Одобрить','approve'],['REJECTED','Отклонить','reject']]) {
                const b = document.createElement('button'); b.textContent = text; b.className = style;
                b.addEventListener('click', async () => {
                    if (!confirm(text + ' заявку? Решение будет сохранено.')) return;
                    for (const button of actions.querySelectorAll('button')) button.disabled = true;
                    try { await api(base + '/admin/' + encodeURIComponent(a.reference) + '/decision', 'POST', {status}); await load(); message('admin-message','Решение сохранено.'); }
                    catch(e) { message('admin-message', e.status === 409 ? 'Решение уже принято. Обновите список.' : e.message, true); if (e.status === 401) showLogin(); else for (const button of actions.querySelectorAll('button')) button.disabled = false; }
                }); actions.append(b);
            }
        } else actions.textContent = 'Рассмотрена';
        $('rows').append(tr);
    }
    if (!items.length) { const tr = document.createElement('tr'); const td = document.createElement('td'); td.colSpan = 5; td.textContent = 'Заявок с выбранным статусом нет.'; tr.append(td); $('rows').append(tr); }
}
let requestNumber = 0;
async function load(automatic = false) {
    const request = ++requestNumber;
    try {
        const latest = await api(base + '/admin/list');
        if (request !== requestNumber) return;
        if (automatic === true && JSON.stringify(latest) === JSON.stringify(applications)) return;
        applications = latest;
        const filter = $('by-country');
        const previous = filter.value;
        filter.replaceChildren(new Option('Все страны', ''));
        const countries = new Map();
        for (const a of applications) countries.set(a.countryId, a.countryName);
        for (const [id, name] of countries) filter.add(new Option(name, id));
        if (countries.has(previous)) filter.value = previous;
        $('login-panel').hidden = true; $('dashboard').hidden = false; render();
     } catch(e) {
        if (request !== requestNumber) return;
        if (e.status === 401) showLogin(); else message($('dashboard').hidden ? 'login-message' : 'admin-message',e.message,true); }
}
$('login-form').addEventListener('submit', async event => {
    event.preventDefault();
    try { await api(base + '/admin/login','POST',{username:$('username').value,password:$('password').value}); $('password').value = ''; message('login-message',''); await load(); }
    catch(e) { message('login-message',e.status === 503 ? 'Вход временно недоступен.' : e.status === 401 ? 'Неверный логин или пароль.' : e.message,true); }
});
$('logout').addEventListener('click', async () => { try { await api(base + '/admin/logout','POST'); location.replace('/admin.html'); } catch(e) { message('admin-message',e.message,true); } });
$('doc-close').addEventListener('click', () => $('doc-dialog').close());
$('refresh').addEventListener('click',load);
$('by-country').addEventListener('change',render);
$('filter').addEventListener('change',render);
load();

function refreshQueue() {
    if (document.hidden || $('dashboard').hidden || $('doc-dialog').open) return;
    if ($('rows').querySelector('button:disabled')) return;
    load(true);
}
setInterval(refreshQueue, 5000);
document.addEventListener('visibilitychange', refreshQueue);
