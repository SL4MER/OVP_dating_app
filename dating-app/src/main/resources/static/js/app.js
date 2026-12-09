// API Configuration
const API_BASE = '/api';
let currentToken = localStorage.getItem('token');
let currentUser = JSON.parse(localStorage.getItem('user') || 'null');

// Initialize app
document.addEventListener('DOMContentLoaded', () => {
    updateNavigation();
    showPage('feed');
    loadProfiles();
    loadNews();
});

// Navigation
function showPage(pageId) {
    document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
    const page = document.getElementById('page-' + pageId);
    if (page) {
        page.classList.add('active');
    }

    // Load data based on page
    if (pageId === 'feed') loadProfiles();
    if (pageId === 'news') loadNews();
    if (pageId === 'profile') loadProfile();
    if (pageId === 'admin') { loadAdminUsers(); loadAdminNews(); }
}

function updateNavigation() {
    const isLoggedIn = currentToken && currentUser;
    document.getElementById('navLogin').style.display = isLoggedIn ? 'none' : 'inline';
    document.getElementById('navRegister').style.display = isLoggedIn ? 'none' : 'inline';
    document.getElementById('navProfile').style.display = isLoggedIn ? 'inline' : 'none';
    document.getElementById('navLogout').style.display = isLoggedIn ? 'inline' : 'none';

    // Show admin link if user has admin role
    const isAdmin = isLoggedIn && currentUser.role && 
        (currentUser.role.includes('ROLE_ADMIN') || currentUser.role.includes('ROLE_MODERATOR'));
    document.getElementById('navAdmin').style.display = isAdmin ? 'inline' : 'none';
}

// Auth
async function handleLogin(event) {
    event.preventDefault();
    const username = document.getElementById('loginUsername').value;
    const password = document.getElementById('loginPassword').value;

    try {
        const response = await fetch(`${API_BASE}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });

        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || 'Ошибка входа');
        }

        const data = await response.json();
        currentToken = data.token;
        currentUser = {
            id: data.id,
            username: data.username,
            email: data.email,
            role: data.role
        };

        localStorage.setItem('token', currentToken);
        localStorage.setItem('user', JSON.stringify(currentUser));

        updateNavigation();
        showPage('profile');
        document.getElementById('loginError').style.display = 'none';
    } catch (error) {
        document.getElementById('loginError').textContent = error.message;
        document.getElementById('loginError').style.display = 'block';
    }
}

async function handleRegister(event) {
    event.preventDefault();
    const data = {
        username: document.getElementById('regUsername').value,
        email: document.getElementById('regEmail').value,
        password: document.getElementById('regPassword').value,
        firstName: document.getElementById('regFirstName').value,
        lastName: document.getElementById('regLastName').value,
        age: document.getElementById('regAge').value ? parseInt(document.getElementById('regAge').value) : null,
        gender: document.getElementById('regGender').value,
        city: document.getElementById('regCity').value,
        aboutMe: document.getElementById('regAboutMe').value
    };

    try {
        const response = await fetch(`${API_BASE}/auth/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });

        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || 'Ошибка регистрации');
        }

        const result = await response.json();
        currentToken = result.token;
        currentUser = {
            id: result.id,
            username: result.username,
            email: result.email,
            role: result.role
        };

        localStorage.setItem('token', currentToken);
        localStorage.setItem('user', JSON.stringify(currentUser));

        updateNavigation();
        showPage('profile');
        document.getElementById('registerError').style.display = 'none';
    } catch (error) {
        document.getElementById('registerError').textContent = error.message;
        document.getElementById('registerError').style.display = 'block';
    }
}

function logout() {
    currentToken = null;
    currentUser = null;
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    updateNavigation();
    showPage('feed');
}

// API Helper
function authHeaders() {
    return {
        'Authorization': `Bearer ${currentToken}`,
        'Content-Type': 'application/json'
    };
}

// Profiles
async function loadProfiles() {
    try {
        const response = await fetch(`${API_BASE}/public/profiles`);
        const profiles = await response.json();
        renderProfiles(profiles);
    } catch (error) {
        console.error('Error loading profiles:', error);
    }
}

function renderProfiles(profiles) {
    const grid = document.getElementById('profilesGrid');
    grid.innerHTML = profiles.map(profile => `
        <div class="profile-card-feed">
            <div class="profile-card-avatar">
                ${profile.avatarPath 
                    ? `<img src="${profile.avatarPath}" alt="${profile.username}">`
                    : '👤'}
            </div>
            <div class="profile-card-body">
                <h3>${profile.firstName || ''} ${profile.lastName || ''}</h3>
                <div class="profile-meta">
                    ${profile.age ? `${profile.age} лет` : ''} 
                    ${profile.city ? `• ${profile.city}` : ''}
                    ${profile.gender ? `• ${profile.gender === 'male' ? '♂' : '♀'}` : ''}
                </div>
                <p class="profile-about">${profile.aboutMe || 'Пользователь пока ничего не рассказал о себе.'}</p>
            </div>
        </div>
    `).join('');
}

// Profile Page
async function loadProfile() {
    if (!currentToken) return;

    try {
        const response = await fetch(`${API_BASE}/user/profile`, {
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });

        if (!response.ok) throw new Error('Ошибка загрузки профиля');

        const profile = await response.json();
        renderProfile(profile);
        loadUserFiles();
    } catch (error) {
        console.error('Error loading profile:', error);
    }
}

function renderProfile(profile) {
    document.getElementById('profileName').textContent = 
        `${profile.firstName || ''} ${profile.lastName || ''}`.trim() || profile.username;
    document.getElementById('profileEmail').textContent = profile.email;
    document.getElementById('profileVisits').textContent = profile.visitCount || 0;
    document.getElementById('profileCreated').textContent = 
        profile.createdAt ? new Date(profile.createdAt).toLocaleDateString('ru-RU') : '';

    if (profile.avatarPath) {
        document.getElementById('profileAvatar').innerHTML = 
            `<img src="${profile.avatarPath}" alt="avatar">`;
    }

    // Fill edit form
    document.getElementById('editFirstName').value = profile.firstName || '';
    document.getElementById('editLastName').value = profile.lastName || '';
    document.getElementById('editAge').value = profile.age || '';
    document.getElementById('editGender').value = profile.gender || '';
    document.getElementById('editCity').value = profile.city || '';
    document.getElementById('editAboutMe').value = profile.aboutMe || '';
}

async function handleProfileUpdate(event) {
    event.preventDefault();
    const data = {
        firstName: document.getElementById('editFirstName').value,
        lastName: document.getElementById('editLastName').value,
        age: document.getElementById('editAge').value ? parseInt(document.getElementById('editAge').value) : null,
        gender: document.getElementById('editGender').value,
        city: document.getElementById('editCity').value,
        aboutMe: document.getElementById('editAboutMe').value
    };

    try {
        const response = await fetch(`${API_BASE}/user/profile`, {
            method: 'PUT',
            headers: authHeaders(),
            body: JSON.stringify(data)
        });

        if (!response.ok) throw new Error('Ошибка обновления');
        alert('Профиль обновлён!');
        loadProfile();
    } catch (error) {
        alert(error.message);
    }
}

async function handleAvatarUpload(event) {
    event.preventDefault();
    const fileInput = document.getElementById('avatarFile');
    const formData = new FormData();
    formData.append('file', fileInput.files[0]);

    try {
        const response = await fetch(`${API_BASE}/user/avatar`, {
            method: 'POST',
            headers: { 'Authorization': `Bearer ${currentToken}` },
            body: formData
        });

        if (!response.ok) throw new Error('Ошибка загрузки');
        alert('Аватар загружен!');
        loadProfile();
    } catch (error) {
        alert(error.message);
    }
}

async function handleFileUpload(event) {
    event.preventDefault();
    const fileInput = document.getElementById('fileInput');
    const formData = new FormData();
    
    for (const file of fileInput.files) {
        formData.append('file', file);
    }

    try {
        const response = await fetch(`${API_BASE}/user/files`, {
            method: 'POST',
            headers: { 'Authorization': `Bearer ${currentToken}` },
            body: formData
        });

        if (!response.ok) throw new Error('Ошибка загрузки');
        alert('Файлы загружены!');
        loadUserFiles();
    } catch (error) {
        alert(error.message);
    }
}

async function loadUserFiles() {
    try {
        const response = await fetch(`${API_BASE}/user/files`, {
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        const files = await response.json();
        renderFiles(files);
    } catch (error) {
        console.error('Error loading files:', error);
    }
}

function renderFiles(files) {
    const list = document.getElementById('filesList');
    list.innerHTML = files.map(file => `
        <div class="file-item">
            <a href="${file.filePath}" target="_blank">${file.fileName}</a>
            <button class="btn btn-danger btn-sm" onclick="deleteFile(${file.id})">Удалить</button>
        </div>
    `).join('') || '<p style="color:#a0aec0">Нет загруженных файлов</p>';
}

async function deleteFile(fileId) {
    if (!confirm('Удалить файл?')) return;
    try {
        await fetch(`${API_BASE}/user/files/${fileId}`, {
            method: 'DELETE',
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        loadUserFiles();
    } catch (error) {
        alert('Ошибка удаления');
    }
}

// News
async function loadNews() {
    try {
        const response = await fetch(`${API_BASE}/news`);
        const news = await response.json();
        renderNews(news);
    } catch (error) {
        console.error('Error loading news:', error);
    }
}

function renderNews(news) {
    const list = document.getElementById('newsList');
    list.innerHTML = news.map(item => `
        <div class="news-card">
            <h3>${item.title}</h3>
            <div class="news-meta">
                ${item.author ? `Автор: ${item.author.firstName || ''} ${item.author.lastName || item.author.username}` : ''}
                • ${item.createdAt ? new Date(item.createdAt).toLocaleDateString('ru-RU') : ''}
            </div>
            <div class="news-content">${item.content}</div>
        </div>
    `).join('') || '<p style="color:#a0aec0">Новостей пока нет</p>';
}

// Admin
async function loadAdminUsers() {
    try {
        const response = await fetch(`${API_BASE}/admin/users`, {
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        const users = await response.json();
        renderAdminUsers(users);
    } catch (error) {
        console.error('Error loading users:', error);
    }
}

function renderAdminUsers(users) {
    const tbody = document.getElementById('usersTableBody');
    tbody.innerHTML = users.map(user => `
        <tr>
            <td>${user.id}</td>
            <td>${user.username}</td>
            <td>${user.email}</td>
            <td>${user.firstName || ''} ${user.lastName || ''}</td>
            <td>${(user.roles || []).join(', ')}</td>
            <td>${user.visitCount || 0}</td>
            <td>
                <button class="btn btn-primary btn-sm" onclick="editUser(${user.id})">Изменить</button>
                <button class="btn btn-danger btn-sm" onclick="deleteUser(${user.id})">Удалить</button>
            </td>
        </tr>
    `).join('');
}

async function editUser(userId) {
    try {
        const response = await fetch(`${API_BASE}/admin/users/${userId}`, {
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        const user = await response.json();

        document.getElementById('editUserId').value = user.id;
        document.getElementById('adminEditFirstName').value = user.firstName || '';
        document.getElementById('adminEditLastName').value = user.lastName || '';
        document.getElementById('adminEditAge').value = user.age || '';
        document.getElementById('adminEditCity').value = user.city || '';
        document.getElementById('adminEditAboutMe').value = user.aboutMe || '';

        // Set checkboxes
        const checkboxes = document.querySelectorAll('.checkbox-group input[type="checkbox"]');
        checkboxes.forEach(cb => {
            cb.checked = user.roles && user.roles.includes(cb.value);
        });

        document.getElementById('editUserModal').style.display = 'flex';
    } catch (error) {
        alert('Ошибка загрузки данных пользователя');
    }
}

function closeModal() {
    document.getElementById('editUserModal').style.display = 'none';
}

async function handleEditUser(event) {
    event.preventDefault();
    const userId = document.getElementById('editUserId').value;
    const roles = [];
    document.querySelectorAll('.checkbox-group input[type="checkbox"]:checked').forEach(cb => {
        roles.push(cb.value);
    });

    const data = {
        firstName: document.getElementById('adminEditFirstName').value,
        lastName: document.getElementById('adminEditLastName').value,
        age: document.getElementById('adminEditAge').value ? parseInt(document.getElementById('adminEditAge').value) : null,
        city: document.getElementById('adminEditCity').value,
        aboutMe: document.getElementById('adminEditAboutMe').value,
        roles: roles
    };

    try {
        const response = await fetch(`${API_BASE}/admin/users/${userId}`, {
            method: 'PUT',
            headers: authHeaders(),
            body: JSON.stringify(data)
        });

        if (!response.ok) throw new Error('Ошибка обновления');
        closeModal();
        loadAdminUsers();
        alert('Пользователь обновлён!');
    } catch (error) {
        alert(error.message);
    }
}

async function deleteUser(userId) {
    if (!confirm('Удалить пользователя?')) return;
    try {
        await fetch(`${API_BASE}/admin/users/${userId}`, {
            method: 'DELETE',
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        loadAdminUsers();
    } catch (error) {
        alert('Ошибка удаления');
    }
}

// Admin News
async function loadAdminNews() {
    try {
        const response = await fetch(`${API_BASE}/news`, {
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        const news = await response.json();
        renderAdminNews(news);
    } catch (error) {
        console.error('Error loading admin news:', error);
    }
}

function renderAdminNews(news) {
    const list = document.getElementById('adminNewsList');
    list.innerHTML = news.map(item => `
        <div class="admin-news-item">
            <div>
                <strong>${item.title}</strong>
                <br><small style="color:#a0aec0">${item.createdAt ? new Date(item.createdAt).toLocaleDateString('ru-RU') : ''}</small>
            </div>
            <div class="admin-news-actions">
                <button class="btn btn-primary btn-sm" onclick="editNews(${item.id}, '${item.title.replace(/'/g, "\\'")}', \`${(item.content || '').replace(/`/g, '\\`')}\`)">Изменить</button>
                <button class="btn btn-danger btn-sm" onclick="deleteNews(${item.id})">Удалить</button>
            </div>
        </div>
    `).join('');
}

function showNewsForm() {
    document.getElementById('newsFormContainer').style.display = 'block';
    document.getElementById('newsId').value = '';
    document.getElementById('newsTitle').value = '';
    document.getElementById('newsContent').value = '';
}

function hideNewsForm() {
    document.getElementById('newsFormContainer').style.display = 'none';
}

function editNews(id, title, content) {
    document.getElementById('newsFormContainer').style.display = 'block';
    document.getElementById('newsId').value = id;
    document.getElementById('newsTitle').value = title;
    document.getElementById('newsContent').value = content;
}

async function handleNewsSubmit(event) {
    event.preventDefault();
    const newsId = document.getElementById('newsId').value;
    const data = {
        title: document.getElementById('newsTitle').value,
        content: document.getElementById('newsContent').value
    };

    const url = newsId ? `${API_BASE}/news/${newsId}` : `${API_BASE}/news`;
    const method = newsId ? 'PUT' : 'POST';

    try {
        const response = await fetch(url, {
            method: method,
            headers: authHeaders(),
            body: JSON.stringify(data)
        });

        if (!response.ok) throw new Error('Ошибка сохранения');
        hideNewsForm();
        loadAdminNews();
        loadNews();
    } catch (error) {
        alert(error.message);
    }
}

async function deleteNews(newsId) {
    if (!confirm('Удалить новость?')) return;
    try {
        await fetch(`${API_BASE}/news/${newsId}`, {
            method: 'DELETE',
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        loadAdminNews();
        loadNews();
    } catch (error) {
        alert('Ошибка удаления');
    }
}
