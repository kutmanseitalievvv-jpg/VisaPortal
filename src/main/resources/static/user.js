
let currentReference = '';
let expanded = false;
const country = $('country');
const visa = $('visa');
const flags = {"Japan": "🇯🇵", "Germany": "🇩🇪", "Kazakhstan": "🇰🇿", "United States": "🇺🇸", "Canada": "🇨🇦", "United Kingdom": "🇬🇧", "Australia": "🇦🇺", "Singapore": "🇸🇬", "South Korea": "🇰🇷", "United Arab Emirates": "🇦🇪", "Turkey": "🇹🇷", "France": "🇫🇷", "Italy": "🇮🇹", "Spain": "🇪🇸", "Netherlands": "🇳🇱", "China": "🇨🇳", "India": "🇮🇳", "Malaysia": "🇲🇾", "Thailand": "🇹🇭", "Uzbekistan": "🇺🇿", "Kyrgyzstan": "🇰🇬", "Brazil": "🇧🇷", "Egypt": "🇪🇬", "New Zealand": "🇳🇿"};
const cards = document.querySelectorAll('.country-card');
for (const card of cards) {
    const name = card.querySelector('h3').textContent.trim();
    card.querySelector('.country-flag').textContent = flags[name] || '🌐';
    card.querySelector('.choose-country').addEventListener('click', function () {
        country.value = card.dataset.country;
        country.dispatchEvent(new Event('change'));
        $('apply').scrollIntoView({behavior: 'smooth'});
    });
}
function filterCountries() {
    const query = $('country-search').value.trim().toLowerCase();
    let count = 0;
    for (const card of cards) {
        const title = card.querySelector('.country-top').textContent.toLowerCase();
        const match = title.includes(query);
        card.hidden = !match || (!expanded && count >= 4);
        if (match) count++;
    }
    $('all-countries').hidden = count <= 4;
    $('all-countries').textContent = expanded ? 'Свернуть каталог' : 'Показать все страны (' + count + ')';
    $('catalog-message').textContent = count ? '' : 'Страна не найдена';
}
$('country-search').oninput = () => { expanded = false; filterCountries(); };
$('all-countries').onclick = () => { expanded = !expanded; filterCountries(); };
filterCountries();
country.onchange = function () {
    resetSelect(visa, country.value ? 'Выберите тип визы' : 'Сначала выберите страну');
    $('submit').disabled = true;
    $('visa-info').hidden = true;
    for (const card of cards) {
        if (card.dataset.country !== country.value) continue;
        for (const row of card.querySelectorAll('li')) {
            const data = row.dataset;
            const item = new Option(data.type, data.type);
            item.title = data.days + ' дней · сбор $' + data.fee;
            visa.add(item);
        }
    }
    visa.disabled = visa.options.length === 1;
    if (country.value && visa.disabled) visa.options[0].text = 'Для этой страны нет виз';
};
visa.onchange = function () {
    $('submit').disabled = !visa.value;
    $('visa-info').hidden = !visa.value;
    $('visa-info').textContent = visa.selectedOptions[0].title;
};

function setupPreview(inputId, fileName) {
    $(inputId).addEventListener('change', async function () {
        const file = $(inputId).files[0];
        const preview = $(inputId + '-preview');
        preview.hidden = true;
        if (!file) return;
        try {
            const sample = new Uint8Array(await (await fetch('/' + fileName)).arrayBuffer());
            if (file.size !== sample.length) throw new Error('Выберите PNG по ссылке в форме.');
            const actual = new Uint8Array(await file.arrayBuffer());
            for (let i = 0; i < sample.length; i++) {
                if (actual[i] !== sample[i]) throw new Error('Выберите PNG по ссылке в форме.');
            }
            if ($(inputId).files[0] !== file) return;
            preview.src = '/' + fileName;
            preview.hidden = false;
            message('submit-message', 'Файл прикреплён.');
        } catch (error) {
            if ($(inputId).files[0] !== file) return;
            $(inputId).value = '';
            message('submit-message', error.message, true);
        }
    });
}
setupPreview('document', 'document.png');
setupPreview('photo', 'photo.png');
function showApplication(item) {
    currentReference = item.reference;
    $('reference').value = item.reference;
    $('status').className = 'status ' + item.status;
    $('status').textContent = labels[item.status] ?? item.status;
    const data = [['Номер',item.reference],['Заявитель',item.applicantName],['Страна',item.countryName],['Виза',item.visaType],['Срок',item.validityDays + ' дней'],['Сбор', '$' + item.feeUsd]];
    $('details').replaceChildren();
    for (const [name, value] of data) {
        const dt = document.createElement('dt'); dt.textContent = name;
        const dd = document.createElement('dd'); dd.textContent = value;
        $('details').append(dt, dd);
    }
    $('decision-note').textContent = item.status === 'APPROVED' ? 'Заявка одобрена. Уведомление не заменяет визу.' : item.status === 'REJECTED' ? 'Заявка отклонена администратором.' : 'Заявка ожидает решения администратора. Проверьте статус позже.';
    $('result').hidden = false;
}
$('attach').onchange = function () {
    $('attachments').disabled = !this.checked;
    $('attachments').hidden = !this.checked;
};
$('attach').onchange();

$('application-form').addEventListener('submit', async event => {
    event.preventDefault();
    $('submit').disabled = true;
    try {
        const form = new FormData(event.currentTarget);
        let item;
        if ($('attach').checked) {
            if ($('document-preview').hidden || $('photo-preview').hidden) {
                throw new Error('Прикрепите оба файла со страницы.');
            }
            item = await api(base + '/with-document', 'POST', form);
        } else {
            item = await api(base, 'POST', Object.fromEntries(form));
        }
        showApplication(item);
        $('track').scrollIntoView();
        message('submit-message', 'Заявка отправлена! Сохраните её номер в блоке проверки статуса.');
    } catch (e) { message('submit-message', 'Не удалось отправить заявку. ' + e.message, true); }
    finally { $('submit').disabled = !visa.value; }
});
$('track-form').addEventListener('submit', async event => {
    event.preventDefault();
    try {
        showApplication(await api(base + '/' + encodeURIComponent($('reference').value.trim())));
        message('track-message', 'Статус обновлён.');
    } catch (e) {
        $('result').hidden = true;
        message('track-message', e.status === 404 ? 'Заявка не найдена. Проверьте номер.' : e.message, true);
    }
});
$('copy').addEventListener('click', async () => {
    try { await navigator.clipboard.writeText(currentReference); message('track-message','Номер скопирован.'); }
    catch { $('reference').focus(); $('reference').select(); message('track-message','Скопируйте выделенный номер вручную.'); }
});

async function refreshDecision() {
    const reference = currentReference;
    if (document.hidden || $('result').hidden || !$('status').classList.contains('PENDING')) return;
    if (!reference || $('reference').value.trim() !== reference) return;
    try {
        const item = await api(base + '/' + encodeURIComponent(reference));
        if (item.status !== 'PENDING' && currentReference === reference &&
            $('reference').value.trim() === reference && !$('result').hidden) {
            showApplication(item);
        }
    } catch {
        message('track-message', 'Не удалось обновить статус. Повторим проверку автоматически.', true);
    }
}
setInterval(refreshDecision, 5000);
document.addEventListener('visibilitychange', refreshDecision);

if (!country.value && country.querySelector('option[value="C001"]')) {
    country.value = 'C001';
    country.onchange();
    if (visa.querySelector('option[value="Tourist Visa"]')) {
        visa.value = 'Tourist Visa';
        visa.onchange();
    }
}
