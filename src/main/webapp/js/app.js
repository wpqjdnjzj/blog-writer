// 화면을 편하게 하는 기능만 있습니다. 지시문 만들기와 사실 확인은 모두 서버에서 합니다.
'use strict';

const $ = (id) => document.getElementById(id);

// 지우기 전에 한 번 묻기
document.addEventListener('submit', (event) => {
    const message = event.target.dataset.confirm;
    if (message && !confirm(message)) event.preventDefault();
});

// 글자 수를 넘긴 붙여넣기는 브라우저가 말없이 자르므로 알려 주기
document.addEventListener('input', ({ target }) => {
    if (!(target.maxLength > 0)) return;
    const full = target.value.length >= target.maxLength;
    let note = target.parentElement.querySelector(':scope > .limit');
    if (full && !note) {
        note = document.createElement('p');
        note.className = 'notice limit';
        note.setAttribute('role', 'status');
        note.textContent = `${target.maxLength.toLocaleString()}자까지만 들어갑니다. 뒷부분이 잘리지 않았는지 확인해 주세요.`;
        target.after(note);
    } else if (!full) {
        note?.remove();
    }
});

// 복사 버튼
async function copyText(text) {
    try {
        await navigator.clipboard.writeText(text);
        return true;
    } catch {
        const area = document.createElement('textarea');
        area.value = text;
        document.body.append(area);
        area.select();
        const copied = document.execCommand('copy');
        area.remove();
        return copied;
    }
}

// 디자인까지 복사: clipboard.write는 브라우저가 글꼴 같은 모양을 덧붙일 수 있어, 만들어 둔 HTML을 그대로 넣는다
function copyStyled(source) {
    const fill = (event) => {
        event.preventDefault();
        event.clipboardData.setData('text/html', source.innerHTML);
        event.clipboardData.setData('text/plain', [...source.children].map((line) => line.textContent.trim()).join('\n'));
    };
    getSelection().selectAllChildren(source);
    document.addEventListener('copy', fill);
    const copied = document.execCommand('copy');
    document.removeEventListener('copy', fill);
    getSelection().removeAllRanges();
    return copied;
}

document.addEventListener('click', async (event) => {
    const button = event.target.closest('[data-copy]');
    if (!button) return;
    const source = $(button.dataset.copy);
    const copied = 'rich' in button.dataset ? copyStyled(source) : await copyText(source.value ?? source.textContent);
    button.dataset.label ??= button.textContent;
    button.textContent = copied ? '복사했습니다' : '복사하지 못했습니다';
    setTimeout(() => { button.textContent = button.dataset.label; }, 1800);
});

// 분위기나 단어를 고르면 새로고침 없이 지시문만 바꾸기
const promptForm = $('prompt-form');
if (promptForm) {
    const max = Number(promptForm.dataset.maxKeywords);
    const boxes = [...promptForm.querySelectorAll('[name=keyword]')];
    const limit = () => {
        const full = boxes.filter((box) => box.checked).length >= max;
        boxes.forEach((box) => { box.disabled = full && !box.checked; });
    };
    let latest = 0;
    limit();
    promptForm.addEventListener('change', async (event) => {
        if (event.target.name === 'custom') return;
        limit();
        const turn = ++latest;
        const data = new FormData(promptForm);
        data.delete('custom');
        const response = await fetch(promptForm.action, { method: 'POST', body: new URLSearchParams(data) });
        const page = new DOMParser().parseFromString(await response.text(), 'text/html');
        const prompt = page.getElementById('prompt');
        if (!prompt) location.reload();
        else if (turn === latest) $('prompt').value = prompt.value;
    });
}

// 사실 확인: 글에서 위치 보기, 고친 뒤에는 다시 확인하기 전까지 복사 막기
const post = $('post');
if (post) {
    const guarded = [...document.querySelectorAll('[data-needs-check]:not(:disabled)')];
    const update = () => {
        const edited = guarded.length > 0 && post.value !== post.defaultValue;
        $('edited').hidden = !edited;
        guarded.forEach((button) => { button.disabled = edited; });
    };
    post.addEventListener('input', update);
    update();

    // 사실 확인은 강조 표시를 뺀 글로 하므로, 남은 글자가 원래 글의 몇 번째인지 센다
    const plainPositions = () => {
        const marks = new Set();
        for (const { 0: marked, index } of post.value.matchAll(/\{\{[^{}]+\}\}|\{[^{}]+\}/g)) {
            for (let i = 0; marked[i] === '{'; i++) marks.add(index + i).add(index + marked.length - 1 - i);
        }
        return [...Array(post.value.length).keys()].filter((i) => !marks.has(i));
    };

    document.querySelectorAll('[data-find]').forEach((button) => button.addEventListener('click', () => {
        const word = button.dataset.find;
        const positions = plainPositions();
        const plain = positions.map((i) => post.value[i]).join('');
        let start = Number(button.dataset.at);
        if (!plain.startsWith(word, start)) start = plain.indexOf(word);
        if (start < 0) return;
        post.focus();
        post.setSelectionRange(positions[start], positions[start + word.length - 1] + 1);
        post.scrollTop = post.scrollHeight * (positions[start] / post.value.length) - post.clientHeight / 2;
    }));

    // 선택한 말을 강조 표시로 묶기. 같은 표시가 있으면 풀고, 다른 표시가 있으면 바꾼다
    document.querySelectorAll('[data-emphasis]').forEach((button) => button.addEventListener('click', () => {
        const text = post.value;
        let [start, end] = [post.selectionStart, post.selectionEnd];
        while (start < end && /\s/.test(text[start])) start++;
        while (start < end && /\s/.test(text[end - 1])) end--;
        if (start === end) {
            $('emphasis-help').textContent = '먼저 글에서 강조할 말을 선택해 주세요.';
            return;
        }
        while (text[start - 1] === '{') start--;
        while (text[end] === '}') end++;
        const picked = text.slice(start, end);
        const word = picked.replace(/[{}]/g, '');
        const level = Number(button.dataset.emphasis);
        const marked = picked.match(/^\{*/)[0].length === level ? word : '{'.repeat(level) + word + '}'.repeat(level);
        const scroll = post.scrollTop;
        post.focus();
        post.setSelectionRange(start, end);
        // setRangeText와 달리 Ctrl+Z로 되돌릴 수 있다
        if (!document.execCommand('insertText', false, marked)) {
            post.setRangeText(marked);
            update();
        }
        post.setSelectionRange(start, start + marked.length);
        post.scrollTop = scroll;
    }));
}
