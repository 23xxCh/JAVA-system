/**
 * TaskFlow 前端 — 调用后端 API，操作看板。
 *
 * 功能：登录注册、任务 CRUD、点赞、抢夺、截止提醒
 */

const API = '/api';
let token = localStorage.getItem('token');
let currentUser = null;
let currentUserId = null;

// ==================== 认证 ====================

async function login() {
    const username = document.getElementById('login-username').value;
    const password = document.getElementById('login-password').value;

    const res = await fetch(`${API}/auth/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password })
    });
    const result = await res.json();

    if (result.code === 200) {
        token = result.data.token;
        currentUser = result.data.user;
        currentUserId = currentUser.id;
        localStorage.setItem('token', token);
        localStorage.setItem('userId', currentUserId);
        showMainPanel();
    } else {
        alert(result.message);
    }
}

async function register() {
    const username = document.getElementById('reg-username').value;
    const password = document.getElementById('reg-password').value;
    const nickname = document.getElementById('reg-nickname').value;

    const res = await fetch(`${API}/auth/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password, nickname })
    });
    const result = await res.json();

    if (result.code === 200) {
        token = result.data.token;
        currentUser = result.data.user;
        currentUserId = currentUser.id;
        localStorage.setItem('token', token);
        localStorage.setItem('userId', currentUserId);
        showMainPanel();
    } else {
        alert(result.message);
    }
}

function logout() {
    token = null;
    currentUser = null;
    currentUserId = null;
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    document.getElementById('auth-panel').style.display = 'block';
    document.getElementById('main-panel').style.display = 'none';
}

function showTab(tab) {
    document.getElementById('login-form').style.display = tab === 'login' ? 'block' : 'none';
    document.getElementById('register-form').style.display = tab === 'register' ? 'block' : 'none';
    document.querySelectorAll('.tab-btn').forEach(btn => btn.classList.remove('active'));
    event.target.classList.add('active');
}

function showMainPanel() {
    document.getElementById('auth-panel').style.display = 'none';
    document.getElementById('main-panel').style.display = 'block';
    document.getElementById('user-info').textContent = currentUser.nickname || currentUser.username;
    loadAll();
}

// ==================== 数据加载 ====================

async function loadAll() {
    await Promise.all([loadTasks(), loadReminders(), loadStats()]);
}

async function loadTasks() {
    const res = await fetch(`${API}/tasks`, {
        headers: { 'Authorization': `Bearer ${token}` }
    });
    const result = await res.json();
    if (result.code === 200) {
        renderBoard(result.data);
    }
}

async function loadReminders() {
    const res = await fetch(`${API}/reminders`);
    const result = await res.json();
    if (result.code === 200 && result.data.length > 0) {
        const bar = document.getElementById('reminder-bar');
        const text = document.getElementById('reminder-text');
        const items = result.data.map(t => `"${t.title}" (${t.hoursLeft}小时后到期)`).join('、');
        text.textContent = `有 ${result.data.length} 个任务即将到期：${items}`;
        bar.style.display = 'flex';
    } else {
        document.getElementById('reminder-bar').style.display = 'none';
    }
}

async function loadStats() {
    // 从看板数据统计
    const res = await fetch(`${API}/tasks`, {
        headers: { 'Authorization': `Bearer ${token}` }
    });
    const result = await res.json();
    if (result.code === 200) {
        const tasks = result.data;
        document.getElementById('stat-total').textContent = tasks.length;
        document.getElementById('stat-todo').textContent = tasks.filter(t => t.status === 'TODO').length;
        document.getElementById('stat-progress').textContent = tasks.filter(t => t.status === 'IN_PROGRESS').length;
        document.getElementById('stat-done').textContent = tasks.filter(t => t.status === 'DONE').length;
    }

    const rRes = await fetch(`${API}/reminders`);
    const rResult = await rRes.json();
    if (rResult.code === 200) {
        document.getElementById('stat-reminders').textContent = rResult.data.length;
    }
}

// ==================== 看板渲染 ====================

function renderBoard(tasks) {
    const todoList = document.getElementById('list-todo');
    const progressList = document.getElementById('list-progress');
    const doneList = document.getElementById('list-done');

    todoList.innerHTML = '';
    progressList.innerHTML = '';
    doneList.innerHTML = '';

    let todoCount = 0, progressCount = 0, doneCount = 0;

    tasks.forEach(task => {
        const card = createTaskCard(task);
        switch (task.status) {
            case 'TODO': todoList.appendChild(card); todoCount++; break;
            case 'IN_PROGRESS': progressList.appendChild(card); progressCount++; break;
            case 'DONE': doneList.appendChild(card); doneCount++; break;
        }
    });

    document.getElementById('count-todo').textContent = todoCount;
    document.getElementById('count-progress').textContent = progressCount;
    document.getElementById('count-done').textContent = doneCount;
}

function createTaskCard(task) {
    const div = document.createElement('div');
    div.className = `task-card priority-${task.priority.toLowerCase()}`;
    div.id = `task-${task.id}`;

    const priorityLabel = task.priority === 'HIGH' ? '高' : task.priority === 'MEDIUM' ? '中' : '低';
    const isOverdue = task.deadline && new Date(task.deadline) < new Date() && task.status !== 'DONE';
    const deadlineClass = isOverdue ? 'deadline-overdue' : '';

    let deadlineHtml = '';
    if (task.deadline) {
        const d = new Date(task.deadline);
        const formatted = `${d.getMonth()+1}-${d.getDate()} ${d.getHours().toString().padStart(2,'0')}:${d.getMinutes().toString().padStart(2,'0')}`;
        deadlineHtml = `<span class="deadline ${deadlineClass}">${isOverdue ? '&#9888; ' : ''}${formatted}</span>`;
    }

    div.innerHTML = `
        <div class="card-header">
            <h3>${task.title}</h3>
            <span class="priority">${priorityLabel}</span>
        </div>
        <p class="card-desc">${task.description || ''}</p>
        <div class="task-meta">
            ${deadlineHtml}
        </div>
        <div class="task-actions">
            ${task.status !== 'TODO' ? `<button class="action-btn" onclick="moveTask(${task.id}, 'TODO')">&#8592; 待办</button>` : ''}
            ${task.status !== 'IN_PROGRESS' ? `<button class="action-btn" onclick="moveTask(${task.id}, 'IN_PROGRESS')">&#8594; 进行中</button>` : ''}
            ${task.status !== 'DONE' ? `<button class="action-btn" onclick="moveTask(${task.id}, 'DONE')">&#10003; 完成</button>` : ''}
            <button class="action-btn delete-btn" onclick="deleteTask(${task.id})">&#10005; 删除</button>
        </div>
        <div class="card-footer">
            <button class="like-btn" id="like-btn-${task.id}" onclick="toggleLike(${task.id})">
                <span id="like-icon-${task.id}">&#9825;</span>
                <span id="like-count-${task.id}">0</span>
            </button>
            ${task.status === 'TODO' ? `<button class="grab-btn" id="grab-btn-${task.id}" onclick="grabTask(${task.id})">&#9881; 抢任务</button>` : ''}
        </div>
    `;

    // 加载点赞数
    loadLikeCount(task.id);

    return div;
}

// ==================== 任务操作 ====================

async function createTask() {
    const title = document.getElementById('new-title').value.trim();
    if (!title) { alert('请输入标题'); return; }

    const deadlineInput = document.getElementById('new-deadline').value;
    let deadline = null;
    if (deadlineInput) {
        deadline = deadlineInput.replace('T', ' ');
    }

    const res = await fetch(`${API}/tasks`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
            title,
            description: document.getElementById('new-desc').value,
            priority: document.getElementById('new-priority').value,
            deadline
        })
    });

    if (res.ok) {
        document.getElementById('new-title').value = '';
        document.getElementById('new-desc').value = '';
        document.getElementById('new-deadline').value = '';
        loadAll();
    }
}

async function moveTask(taskId, newStatus) {
    await fetch(`${API}/tasks/${taskId}/move?status=${newStatus}`, {
        method: 'PUT',
        headers: { 'Authorization': `Bearer ${token}` }
    });
    loadAll();
}

async function deleteTask(taskId) {
    if (!confirm('确定删除？')) return;
    await fetch(`${API}/tasks/${taskId}`, {
        method: 'DELETE',
        headers: { 'Authorization': `Bearer ${token}` }
    });
    loadAll();
}

// ==================== 点赞 ====================

async function loadLikeCount(taskId) {
    const res = await fetch(`${API}/tasks/${taskId}/like`);
    const result = await res.json();
    if (result.code === 200) {
        document.getElementById(`like-count-${taskId}`).textContent = result.data.likeCount;
    }
}

async function toggleLike(taskId) {
    const userId = currentUserId || localStorage.getItem('userId');
    if (!userId) return;

    const icon = document.getElementById(`like-icon-${taskId}`);
    const isLiked = icon.innerHTML.includes('10084'); // &#10084; = heart

    if (isLiked) {
        // 取消点赞
        const res = await fetch(`${API}/tasks/${taskId}/like?userId=${userId}`, {
            method: 'DELETE'
        });
        const result = await res.json();
        if (result.code === 200) {
            icon.innerHTML = '&#9825;';
            document.getElementById(`like-count-${taskId}`).textContent = result.data.likeCount;
        }
    } else {
        // 点赞
        const res = await fetch(`${API}/tasks/${taskId}/like?userId=${userId}`, {
            method: 'POST'
        });
        const result = await res.json();
        if (result.code === 200) {
            icon.innerHTML = '&#10084;';
            document.getElementById(`like-count-${taskId}`).textContent = result.data.likeCount;
        } else {
            alert(result.message);
        }
    }
}

// ==================== 抢夺任务 ====================

async function grabTask(taskId) {
    const userId = currentUserId || localStorage.getItem('userId');
    if (!userId) return;

    const res = await fetch(`${API}/tasks/${taskId}/grab?userId=${userId}`, {
        method: 'POST'
    });
    const result = await res.json();

    if (result.code === 200 && result.data.grabbed) {
        alert('抢到了！任务已转入进行中');
        loadAll();
    } else {
        alert(result.data.message || '抢夺失败');
    }
}

// ==================== 启动 ====================

if (token) {
    currentUserId = localStorage.getItem('userId');
    showMainPanel();
}
