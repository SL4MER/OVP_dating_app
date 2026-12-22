// ===========================================================================
// DatingApp frontend
//
// Plain (non-module) script: index.html calls the functions below from inline
// onclick / onsubmit handlers, so everything the HTML uses must stay global.
//
// SECURITY RULE: every value that comes from the server (names, texts, file
// names, paths ...) must go through esc() before it is put into an innerHTML
// template. Otherwise a user could inject a <script> / onerror handler.
// ===========================================================================

const API_BASE = '/api';

// ---------------------------------------------------------------------------
// Session (JWT + basic user info, persisted in localStorage)
// ---------------------------------------------------------------------------
/** Reads the saved user from localStorage; damaged or missing data means "not logged in". */
function readStoredUser() {
    try {
        return JSON.parse(localStorage.getItem('user') || 'null');
    } catch (e) {
        return null;
    }
}

const session = {
    token: localStorage.getItem('token'),
    user: readStoredUser(),

    get isLoggedIn() {
        return Boolean(this.token && this.user);
    },

    /** True if the user's role string contains at least one of the given roles. */
    hasAnyRole(...roles) {
        const userRoles = (this.user && this.user.role) || '';
        return roles.some(role => userRoles.includes(role));
    },

    /** Stores the response of /auth/login or /auth/register. */
    start({ token, id, username, email, role }) {
        this.token = token;
        this.user = { id, username, email, role };
        localStorage.setItem('token', this.token);
        localStorage.setItem('user', JSON.stringify(this.user));
    },

    end() {
        this.token = null;
        this.user = null;
        localStorage.removeItem('token');
        localStorage.removeItem('user');
    },
};

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------
const $ = (id) => document.getElementById(id);
const value = (id) => $(id).value;
const intValue = (id) => (value(id) ? parseInt(value(id), 10) : null);
const formatDate = (iso) => (iso ? new Date(iso).toLocaleDateString('ru-RU') : '');
const formatDateTime = (iso) => (iso
    ? new Date(iso).toLocaleString('ru-RU', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' })
    : '');

/** Escapes text for safe use inside HTML content and quoted attribute values. */
function esc(text) {
    return String(text ?? '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

/** Like esc(), and keeps line breaks of multi-line texts. */
const escMultiline = (text) => esc(text).replace(/\r?\n/g, '<br>');

function setVisible(id, visible) {
    const element = $(id);
    // A missing element (for example removed from index.html) must not break the whole page.
    if (element) {
        element.style.display = visible ? 'inline' : 'none';
    }
}

function showError(elementId, message) {
    const element = $(elementId);
    element.textContent = message;
    element.style.display = 'block';
}

function hideError(elementId) {
    $(elementId).style.display = 'none';
}

/**
 * Calls the backend and returns the parsed JSON body (or null for empty responses).
 * Throws an Error whose message is the server's message, or `errorMessage` as a fallback.
 *
 * A 401 on a call that carried our token means the token expired (or the account was
 * deleted): the session is ended and the user is sent to the login page.
 *
 * Options: method, body (object, sent as JSON), formData (sent as multipart),
 *          auth (attach the JWT when logged in; default true), errorMessage.
 */
async function api(path, { method = 'GET', body, formData, auth = true, errorMessage = 'Ошибка запроса' } = {}) {
    const headers = {};
    const sendsToken = auth && Boolean(session.token);
    if (sendsToken) {
        headers['Authorization'] = `Bearer ${session.token}`;
    }

    let payload;
    if (formData) {
        payload = formData;
    } else if (body !== undefined) {
        headers['Content-Type'] = 'application/json';
        payload = JSON.stringify(body);
    }

    const response = await fetch(`${API_BASE}${path}`, { method, headers, body: payload });

    if (!response.ok) {
        if (response.status === 401 && sendsToken) {
            handleSessionExpired();
            throw new Error('Сессия истекла. Войдите снова');
        }
        const error = await response.json().catch(() => ({}));
        throw new Error(firstMessage(error) || errorMessage);
    }

    const text = await response.text();
    return text ? JSON.parse(text) : null;
}

/** Extracts a readable message from {message} or from the validation format {errors: {field: message}}. */
function firstMessage(error) {
    if (error.message) return error.message;
    if (error.errors) return Object.values(error.errors).join('\n');
    return '';
}

function handleSessionExpired() {
    session.end();
    updateNavigation();
    navigate('login');
    showError('loginError', 'Сессия истекла. Войдите снова');
}

/** Reads the profile fields of a form whose input ids are `<prefix>FirstName`, `<prefix>Age`, ... */
function readProfileFields(prefix, { includeGender = true } = {}) {
    const fields = {
        firstName: value(`${prefix}FirstName`),
        lastName: value(`${prefix}LastName`),
        age: intValue(`${prefix}Age`),
        city: value(`${prefix}City`),
        aboutMe: value(`${prefix}AboutMe`),
    };
    // Gender is chosen from a fixed list; if none is selected (old account without gender) it is not sent.
    if (includeGender && value(`${prefix}Gender`)) {
        fields.gender = value(`${prefix}Gender`);
    }
    return fields;
}

function fillProfileFields(prefix, profile, { includeGender = true } = {}) {
    $(`${prefix}FirstName`).value = profile.firstName || '';
    $(`${prefix}LastName`).value = profile.lastName || '';
    $(`${prefix}Age`).value = profile.age || '';
    $(`${prefix}City`).value = profile.city || '';
    $(`${prefix}AboutMe`).value = profile.aboutMe || '';
    if (includeGender) {
        $(`${prefix}Gender`).value = profile.gender || '';
    }
}

/** Asks for confirmation, sends DELETE, then runs `onDone`. */
async function deleteResource(path, confirmText, onDone) {
    if (!confirm(confirmText)) return;
    try {
        await api(path, { method: 'DELETE', errorMessage: 'Ошибка удаления' });
        onDone();
    } catch (error) {
        alert(error.message);
    }
}

// ---------------------------------------------------------------------------
// Navigation
// ---------------------------------------------------------------------------
// The administrator panel (users + news) and the moderator panel (news only) share one page element.
const PAGE_ELEMENTS = { moderator: 'admin' };

const PAGE_LOADERS = {
    feed: loadProfiles,
    news: loadNews,
    profile: loadProfile,
    admin: () => {
        $('adminTitle').textContent = 'Панель администратора';
        $('usersSection').style.display = '';
        loadAdminUsers();
        loadAdminNews();
    },
    moderator: () => {
        $('adminTitle').textContent = 'Панель модератора';
        $('usersSection').style.display = 'none';
        loadAdminNews();
    },
};

/** Each page has its own address, so links, the back button and refresh work. Keep in sync with WebConfig.PAGE_ROUTES. */
const ROUTES = {
    feed: '/',
    news: '/news',
    login: '/login',
    register: '/register',
    profile: '/profile',
    admin: '/admin',
    moderator: '/moderator',
};
const PAGE_BY_PATH = Object.fromEntries(Object.entries(ROUTES).map(([page, path]) => [path, page]));

function pageFromLocation() {
    const path = location.pathname.replace(/\/+$/, '') || '/';
    return PAGE_BY_PATH[path] || 'feed';
}

/** Redirects pages the current user may not see (this is only convenience; the server enforces access). */
function resolvePage(pageId) {
    if ((pageId === 'profile' || pageId === 'admin' || pageId === 'moderator') && !session.isLoggedIn) return 'login';
    if ((pageId === 'login' || pageId === 'register') && session.isLoggedIn) return 'profile';
    if (pageId === 'admin' && !session.hasAnyRole('ROLE_ADMIN')) {
        return session.hasAnyRole('ROLE_MODERATOR') ? 'moderator' : 'profile';
    }
    if (pageId === 'moderator' && !session.hasAnyRole('ROLE_MODERATOR')) {
        return session.hasAnyRole('ROLE_ADMIN') ? 'admin' : 'profile';
    }
    return pageId;
}

/** Shows a page and puts its address into the browser bar. Returns false so it can be used as `return navigate(...)` in links. */
function navigate(pageId, { replace = false } = {}) {
    const target = resolvePage(pageId);
    const path = ROUTES[target];
    if (location.pathname !== path) {
        history[replace ? 'replaceState' : 'pushState']({}, '', path);
    }
    showPage(target);
    markActiveNavLink(path);
    window.scrollTo({ top: 0, behavior: 'smooth' });
    return false;
}

/** Highlights the menu link of the page that is currently shown. */
function markActiveNavLink(path) {
    document.querySelectorAll('#navLinks a').forEach(link => {
        link.classList.toggle('active', link.id !== 'navLogout' && link.getAttribute('href') === path);
    });
}

// ---------------------------------------------------------------------------
// Date and time shown under the menu (uses the time zone of the visitor's device)
// ---------------------------------------------------------------------------
const DATE_FORMAT = new Intl.DateTimeFormat('ru-RU', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' });
const TIME_FORMAT = new Intl.DateTimeFormat('ru-RU', { hour: '2-digit', minute: '2-digit', second: '2-digit' });

function greetingFor(hour) {
    if (hour < 6) return 'Доброй ночи';
    if (hour < 12) return 'Доброе утро';
    if (hour < 18) return 'Добрый день';
    return 'Добрый вечер';
}

function updateClock() {
    const now = new Date();
    const date = DATE_FORMAT.format(now);
    const name = session.user && session.user.username ? `, ${session.user.username}` : '';
    $('currentDate').textContent = date.charAt(0).toUpperCase() + date.slice(1);
    $('currentTime').textContent = TIME_FORMAT.format(now);
    $('greeting').textContent = `${greetingFor(now.getHours())}${name}!`;
}

function startClock() {
    updateClock();
    setInterval(updateClock, 1000);
}

window.addEventListener('popstate', () => navigate(pageFromLocation(), { replace: true }));

document.addEventListener('DOMContentLoaded', () => {
    startClock();
    updateNavigation();
    navigate(pageFromLocation(), { replace: true });
});

function showPage(pageId) {
    document.querySelectorAll('.page').forEach(page => page.classList.remove('active'));
    const page = $(`page-${PAGE_ELEMENTS[pageId] || pageId}`);
    if (page) {
        page.classList.add('active');
    }

    const loadPageData = PAGE_LOADERS[pageId];
    if (loadPageData) {
        loadPageData();
    }
}

function updateNavigation() {
    const loggedIn = session.isLoggedIn;
    setVisible('navLogin', !loggedIn);
    setVisible('navRegister', !loggedIn);
    setVisible('navProfile', loggedIn);
    setVisible('navLogout', loggedIn);
    setVisible('navAdmin', loggedIn && session.hasAnyRole('ROLE_ADMIN'));
    setVisible('navModerator', loggedIn && session.hasAnyRole('ROLE_MODERATOR'));
}

// ---------------------------------------------------------------------------
// Auth
// ---------------------------------------------------------------------------
async function handleLogin(event) {
    event.preventDefault();

    try {
        const data = await api('/auth/login', {
            method: 'POST',
            auth: false,
            errorMessage: 'Ошибка входа',
            body: { username: value('loginUsername'), password: value('loginPassword') },
        });

        session.start(data);
        updateNavigation();
        navigate('profile');
        hideError('loginError');
    } catch (error) {
        showError('loginError', error.message);
    }
}

async function handleRegister(event) {
    event.preventDefault();

    try {
        const data = await api('/auth/register', {
            method: 'POST',
            auth: false,
            errorMessage: 'Ошибка регистрации',
            body: {
                username: value('regUsername'),
                email: value('regEmail'),
                password: value('regPassword'),
                ...readProfileFields('reg'),
            },
        });

        session.start(data);
        updateNavigation();
        navigate('profile');
        hideError('registerError');
    } catch (error) {
        showError('registerError', error.message);
    }
}

function logout() {
    session.end();
    updateNavigation();
    navigate('feed');
}

// ---------------------------------------------------------------------------
// Profiles feed (public)
// ---------------------------------------------------------------------------
async function loadProfiles() {
    try {
        const profiles = await api('/public/profiles', { auth: false });
        renderProfiles(profiles);
    } catch (error) {
        console.error('Error loading profiles:', error);
    }
}

function renderProfiles(profiles) {
    $('profilesGrid').innerHTML = profiles.map(profile => `
        <div class="profile-card-feed">
            <div class="profile-card-avatar">
                ${profile.avatarPath
                    ? `<img src="${esc(profile.avatarPath)}" alt="${esc(profile.firstName || 'avatar')}">`
                    : '👤'}
            </div>
            <div class="profile-card-body">
                <h3>${esc(profile.firstName)} ${esc(profile.lastName)}</h3>
                <div class="profile-meta">
                    ${profile.age ? `${esc(profile.age)} лет` : ''}
                    ${profile.city ? `• ${esc(profile.city)}` : ''}
                    ${profile.gender ? `• ${profile.gender === 'male' ? '♂' : '♀'}` : ''}
                </div>
                <p class="profile-about">${profile.aboutMe ? escMultiline(profile.aboutMe) : 'Пользователь пока ничего не рассказал о себе.'}</p>
            </div>
        </div>
    `).join('');
}

// ---------------------------------------------------------------------------
// Own profile page
// ---------------------------------------------------------------------------
async function loadProfile() {
    if (!session.token) return;

    try {
        const profile = await api('/user/profile', { errorMessage: 'Ошибка загрузки профиля' });
        renderProfile(profile);
        loadUserFiles();
    } catch (error) {
        console.error('Error loading profile:', error);
    }
}

function renderProfile(profile) {
    $('profileName').textContent =
        `${profile.firstName || ''} ${profile.lastName || ''}`.trim() || profile.username;
    $('profileEmail').textContent = profile.email;
    $('profileVisits').textContent = profile.visitCount || 0;
    $('profileCreated').textContent = formatDate(profile.createdAt);

    $('profileAvatar').innerHTML = profile.avatarPath
        ? `<img src="${esc(profile.avatarPath)}" alt="avatar">`
        : '👤';

    fillProfileFields('edit', profile);
}

async function handleProfileUpdate(event) {
    event.preventDefault();

    try {
        await api('/user/profile', {
            method: 'PUT',
            body: readProfileFields('edit'),
            errorMessage: 'Ошибка обновления',
        });
        alert('Профиль обновлён!');
        loadProfile();
    } catch (error) {
        alert(error.message);
    }
}

async function handleAvatarUpload(event) {
    event.preventDefault();

    const formData = new FormData();
    formData.append('file', $('avatarFile').files[0]);

    try {
        await api('/user/avatar', { method: 'POST', formData, errorMessage: 'Ошибка загрузки' });
        alert('Аватар загружен!');
        loadProfile();
    } catch (error) {
        alert(error.message);
    }
}

// ---------------------------------------------------------------------------
// Own files
// ---------------------------------------------------------------------------
async function handleFileUpload(event) {
    event.preventDefault();

    const formData = new FormData();
    for (const file of $('fileInput').files) {
        formData.append('file', file);
    }

    try {
        await api('/user/files', { method: 'POST', formData, errorMessage: 'Ошибка загрузки' });
        alert('Файлы загружены!');
        loadUserFiles();
    } catch (error) {
        alert(error.message);
    }
}

async function loadUserFiles() {
    try {
        const files = await api('/user/files');
        renderFiles(files);
    } catch (error) {
        console.error('Error loading files:', error);
    }
}

function renderFiles(files) {
    $('filesList').innerHTML = files.map(file => `
        <div class="file-item">
            <a href="${esc(file.filePath)}" target="_blank" rel="noopener noreferrer">${esc(file.fileName)}</a>
            <button class="btn btn-danger btn-sm" onclick="deleteFile(${Number(file.id)})">Удалить</button>
        </div>
    `).join('') || '<p style="color:#a0aec0">Нет загруженных файлов</p>';
}

function deleteFile(fileId) {
    // The avatar is stored as a file too, so refresh the profile (and its avatar) as well.
    return deleteResource(`/user/files/${fileId}`, 'Удалить файл?', loadProfile);
}

// ---------------------------------------------------------------------------
// News (public list)
// ---------------------------------------------------------------------------
async function loadNews() {
    try {
        const news = await api('/news', { auth: false });
        renderNews(news);
    } catch (error) {
        console.error('Error loading news:', error);
    }
}

function renderNews(news) {
    $('newsList').innerHTML = news.map(item => `
        <div class="news-card">
            <h3>${esc(item.title)}</h3>
            <div class="news-meta">
                ${item.author ? `Автор: ${esc(item.author.firstName)} ${esc(item.author.lastName || '')}` : ''}
                • ${formatDateTime(item.createdAt)}
            </div>
            <div class="news-content">${escMultiline(item.content)}</div>
        </div>
    `).join('') || '<p style="color:#a0aec0">Новостей пока нет</p>';
}

// ---------------------------------------------------------------------------
// Admin: users
// ---------------------------------------------------------------------------
async function loadAdminUsers() {
    try {
        const users = await api('/admin/users');
        renderAdminUsers(users);
    } catch (error) {
        console.error('Error loading users:', error);
    }
}

function renderAdminUsers(users) {
    const currentUserId = session.user && session.user.id;

    $('usersTableBody').innerHTML = users.map(user => `
        <tr>
            <td>${Number(user.id)}</td>
            <td>${esc(user.username)}</td>
            <td>${esc(user.email)}</td>
            <td>${esc(user.firstName)} ${esc(user.lastName)}</td>
            <td>${esc((user.roles || []).join(', '))}</td>
            <td>${Number(user.visitCount || 0)}</td>
            <td>
                <button class="btn btn-primary btn-sm" onclick="editUser(${Number(user.id)})">Изменить</button>
                ${user.id === currentUserId
                    ? ''
                    : `<button class="btn btn-danger btn-sm" onclick="deleteUser(${Number(user.id)})">Удалить</button>`}
            </td>
        </tr>
    `).join('');
}

async function editUser(userId) {
    try {
        const user = await api(`/admin/users/${userId}`, { errorMessage: 'Ошибка загрузки данных пользователя' });
        const isSelf = Boolean(session.user) && user.id === session.user.id;

        $('editUserId').value = user.id;
        fillProfileFields('adminEdit', user, { includeGender: false });

        document.querySelectorAll('.checkbox-group input[type="checkbox"]').forEach(checkbox => {
            checkbox.checked = Boolean(user.roles && user.roles.includes(checkbox.value));
            // An admin must not be able to remove their own admin role (the server enforces it too).
            checkbox.disabled = isSelf && checkbox.value === 'ROLE_ADMIN';
        });

        $('editUserModal').style.display = 'flex';
    } catch (error) {
        alert(error.message);
    }
}

function closeModal() {
    $('editUserModal').style.display = 'none';
}

async function handleEditUser(event) {
    event.preventDefault();

    const roles = [...document.querySelectorAll('.checkbox-group input[type="checkbox"]:checked')]
        .map(checkbox => checkbox.value);

    if (roles.length === 0) {
        alert('Выберите хотя бы одну роль');
        return;
    }

    try {
        await api(`/admin/users/${value('editUserId')}`, {
            method: 'PUT',
            body: { ...readProfileFields('adminEdit', { includeGender: false }), roles },
            errorMessage: 'Ошибка обновления',
        });
        closeModal();
        loadAdminUsers();
        alert('Пользователь обновлён!');
    } catch (error) {
        alert(error.message);
    }
}

function deleteUser(userId) {
    return deleteResource(`/admin/users/${userId}`, 'Удалить пользователя?', loadAdminUsers);
}

// ---------------------------------------------------------------------------
// Admin: news
// ---------------------------------------------------------------------------
/** News items currently shown in the admin list, so "edit" can look them up by id. */
let adminNewsById = new Map();

async function loadAdminNews() {
    try {
        const news = await api('/news');
        renderAdminNews(news);
    } catch (error) {
        console.error('Error loading admin news:', error);
    }
}

function renderAdminNews(news) {
    adminNewsById = new Map(news.map(item => [item.id, item]));

    $('adminNewsList').innerHTML = news.map(item => `
        <div class="admin-news-item">
            <div>
                <strong>${esc(item.title)}</strong>
                <br><small style="color:#a0aec0">${formatDateTime(item.createdAt)}</small>
            </div>
            <div class="admin-news-actions">
                <button class="btn btn-primary btn-sm" onclick="editNews(${Number(item.id)})">Изменить</button>
                <button class="btn btn-danger btn-sm" onclick="deleteNews(${Number(item.id)})">Удалить</button>
            </div>
        </div>
    `).join('');
}

function openNewsForm({ id = '', title = '', content = '' } = {}) {
    $('newsFormContainer').style.display = 'block';
    $('newsId').value = id;
    $('newsTitle').value = title;
    $('newsContent').value = content;
}

function showNewsForm() {
    openNewsForm();
}

function hideNewsForm() {
    $('newsFormContainer').style.display = 'none';
}

function editNews(id) {
    const item = adminNewsById.get(id);
    if (item) {
        openNewsForm({ id: item.id, title: item.title, content: item.content || '' });
    }
}

async function handleNewsSubmit(event) {
    event.preventDefault();

    const newsId = value('newsId');
    const isEdit = Boolean(newsId);

    try {
        await api(isEdit ? `/news/${newsId}` : '/news', {
            method: isEdit ? 'PUT' : 'POST',
            body: { title: value('newsTitle'), content: value('newsContent') },
            errorMessage: 'Ошибка сохранения',
        });
        hideNewsForm();
        loadAdminNews();
        loadNews();
    } catch (error) {
        alert(error.message);
    }
}

function deleteNews(newsId) {
    return deleteResource(`/news/${newsId}`, 'Удалить новость?', () => {
        loadAdminNews();
        loadNews();
    });
}
