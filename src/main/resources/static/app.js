const state = {
  messages: [],
  suggestions: ['怎么开始测试', '如何看懂报告', '隐私安全吗'],
  questions: [],
  answers: {},
  sending: false
};

const messagesEl = document.querySelector('#messages');
const quickRepliesEl = document.querySelector('#quickReplies');
const chatInput = document.querySelector('#chatInput');

function bootChat() {
  state.messages = [{
    role: 'assistant',
    content: '你好，我是心语智能客服。关于测评流程、报告解读、隐私或页面问题，都可以直接问我。',
    meta: '智能客服 · 刚刚'
  }];
  renderChat();
}

function renderChat() {
  messagesEl.innerHTML = state.messages.map(item => `
    <div class="message-row ${item.role}">
      ${item.role === 'assistant' ? '<span class="avatar">心</span>' : ''}
      <div><div class="bubble">${escapeHtml(item.content)}</div>${item.meta ? `<small>${escapeHtml(item.meta)}</small>` : ''}</div>
    </div>`).join('');
  quickRepliesEl.innerHTML = state.suggestions.map(text => `<button type="button" data-quick="${escapeHtml(text)}">${escapeHtml(text)}</button>`).join('');
  messagesEl.scrollTop = messagesEl.scrollHeight;
}

async function sendMessage(text) {
  const message = text.trim();
  if (!message || state.sending) return;
  const history = state.messages.map(item => ({ role: item.role, content: item.content })).slice(-8);
  state.messages.push({ role: 'user', content: message });
  state.sending = true;
  state.suggestions = [];
  renderChat();
  chatInput.value = '';

  const typing = document.createElement('div');
  typing.className = 'message-row assistant typing';
  typing.innerHTML = '<span class="avatar">心</span><div class="bubble"><i></i><i></i><i></i></div>';
  messagesEl.appendChild(typing);
  messagesEl.scrollTop = messagesEl.scrollHeight;

  try {
    const response = await fetch('/api/support/chat', {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ message, history })
    });
    const data = await response.json();
    if (!response.ok) throw new Error(data.message || '暂时无法连接客服');
    state.messages.push({
      role: 'assistant', content: data.reply,
      meta: `${data.aiGenerated ? 'AI 客服' : '智能客服'} · ${data.handoffSuggested ? '建议人工跟进' : '刚刚'}`
    });
    state.suggestions = data.suggestions || [];
  } catch (error) {
    state.messages.push({ role: 'assistant', content: `${error.message}，请稍后重试。`, meta: '发送失败' });
  } finally {
    state.sending = false;
    renderChat();
    chatInput.focus();
  }
}

document.querySelector('#chatForm').addEventListener('submit', event => {
  event.preventDefault();
  sendMessage(chatInput.value);
});
chatInput.addEventListener('keydown', event => {
  if (event.key === 'Enter' && !event.shiftKey) { event.preventDefault(); sendMessage(chatInput.value); }
});
chatInput.addEventListener('input', () => {
  chatInput.style.height = 'auto';
  chatInput.style.height = `${Math.min(chatInput.scrollHeight, 120)}px`;
});
document.addEventListener('click', event => {
  const quick = event.target.closest('[data-quick]');
  const faq = event.target.closest('[data-question]');
  if (quick) sendMessage(quick.dataset.quick);
  if (faq) sendMessage(faq.dataset.question);
});
document.querySelector('#humanButton').addEventListener('click', () => sendMessage('请帮我转人工客服'));
document.querySelector('#clearChat').addEventListener('click', bootChat);

document.querySelectorAll('.nav-item').forEach(button => button.addEventListener('click', () => {
  document.querySelectorAll('.nav-item').forEach(item => item.classList.toggle('active', item === button));
  document.querySelector('#supportView').classList.toggle('hidden', button.dataset.view !== 'support');
  document.querySelector('#testView').classList.toggle('hidden', button.dataset.view !== 'test');
  if (button.dataset.view === 'test' && !state.questions.length) loadQuestions();
}));

async function loadQuestions() {
  try {
    const response = await fetch('/api/questions');
    state.questions = await response.json();
    renderQuestions();
  } catch (error) {
    document.querySelector('#testForm').innerHTML = '<p class="error">题目加载失败，请刷新重试。</p>';
  }
}

function renderQuestions() {
  const form = document.querySelector('#testForm');
  form.innerHTML = state.questions.map(question => `
    <article class="question-card">
      <div class="question-heading"><span>${question.id}</span><h2>${escapeHtml(question.title)}</h2></div>
      <div class="options">${question.options.map(option => `
        <button type="button" data-question-id="${question.id}" data-option="${option.key}" class="option ${state.answers[question.id] === option.key ? 'selected' : ''}">
          <strong>${option.key}</strong>${escapeHtml(option.text)}
        </button>`).join('')}</div>
    </article>`).join('') + '<div class="submit-area"><p id="testError" class="error"></p><button class="primary-button" type="submit">生成分析</button></div>';
}

document.querySelector('#testForm').addEventListener('click', event => {
  const option = event.target.closest('[data-question-id]');
  if (!option) return;
  state.answers[option.dataset.questionId] = option.dataset.option;
  document.querySelector('#progressText').textContent = `${Object.keys(state.answers).length} / ${state.questions.length}`;
  renderQuestions();
});
document.querySelector('#testForm').addEventListener('submit', async event => {
  event.preventDefault();
  if (Object.keys(state.answers).length !== state.questions.length) {
    document.querySelector('#testError').textContent = '请先完成全部题目。'; return;
  }
  const button = event.target.querySelector('.primary-button');
  button.disabled = true; button.textContent = '分析中…';
  try {
    const response = await fetch('/api/analyze', {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ nickname: document.querySelector('#nickname').value, answers: state.questions.map(q => ({ questionId: q.id, optionKey: state.answers[q.id] })) })
    });
    const data = await response.json();
    if (!response.ok) throw new Error(data.message);
    document.querySelector('#testContent').innerHTML = `<section class="report"><p>${data.aiGenerated ? 'AI 分析结果' : '本地分析结果'}</p><h2>你的测评报告</h2><div>${escapeHtml(data.summary)}</div><button id="restartTest" class="secondary-button">重新测试</button></section>`;
    document.querySelector('#restartTest').addEventListener('click', () => location.reload());
  } catch (error) {
    document.querySelector('#testError').textContent = error.message || '分析失败，请稍后重试。';
    button.disabled = false; button.textContent = '生成分析';
  }
});

function escapeHtml(value) {
  const div = document.createElement('div');
  div.textContent = value || '';
  return div.innerHTML;
}

bootChat();
