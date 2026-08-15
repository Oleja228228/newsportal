const authContainer = document.getElementById("auth-container");
const newsContainer = document.getElementById("news-container");

let currentUser = null;


// ===============================
// Проверка авторизации
// ===============================

async function loadCurrentUser() {

    try {

        const response = await fetch("/users/me");

        if (response.ok) {

            currentUser = await response.json();

            showAuthorizedUser();

        } else {

            showUnauthorizedUser();
        }

    } catch (error) {

        console.error("Ошибка получения пользователя:", error);

        showUnauthorizedUser();
    }
}


// ===============================
// Неавторизованный пользователь
// ===============================

function showUnauthorizedUser() {

    authContainer.innerHTML = `
        <a href="/login.html">Войти</a>
        <a href="/register.html">Регистрация</a>
    `;
}


// ===============================
// Авторизованный пользователь
// ===============================

function showAuthorizedUser() {

    let buttons = `
        <span>
            ${currentUser.username}
            (${currentUser.role})
        </span>

        <button onclick="logout()">Выйти</button>
    `;

    if (
        currentUser.role === "AUTHOR" ||
        currentUser.role === "ADMIN"
    ) {

        buttons += `
            <a href="/create-news.html">
                Создать новость
            </a>
        `;
    }

    if (currentUser.role === "ADMIN") {

        buttons += `
            <a href="/admin.html">
                Админ-панель
            </a>
        `;
    }

    authContainer.innerHTML = buttons;
}


// ===============================
// Logout
// ===============================

async function logout() {

    try {

        const response = await fetch("/logout", {
            method: "POST"
        });

        if (response.ok) {

            window.location.href = "/login.html?logout=true";

        } else {

            console.error("Не удалось выйти из аккаунта");
        }

    } catch (error) {

        console.error("Ошибка logout:", error);
    }
}


// ===============================
// Получение новостей
// ===============================

async function loadNews() {

    try {

        const response = await fetch("/news");

        if (!response.ok) {

            newsContainer.innerHTML =
                "<p>Не удалось загрузить новости</p>";

            return;
        }

        const data = await response.json();

        displayNews(data);

    } catch (error) {

        console.error("Ошибка загрузки новостей:", error);

        newsContainer.innerHTML =
            "<p>Не удалось подключиться к серверу</p>";
    }
}


// ===============================
// Отображение новостей
// ===============================

function displayNews(data) {

    newsContainer.innerHTML = "";

    if (!data.content || data.content.length === 0) {

        newsContainer.innerHTML =
            "<p>Новостей пока нет</p>";

        return;
    }

    data.content.forEach(news => {

        const article = document.createElement("article");

        article.className = "news-card";

        article.innerHTML = `
            <h2>${escapeHtml(news.title)}</h2>

            <p>
                ${escapeHtml(news.content)}
            </p>

            <a href="/news.html?id=${news.id}">
                Читать далее
            </a>
        `;

        newsContainer.appendChild(article);
    });
}


// ===============================
// Защита от вставки HTML
// ===============================

function escapeHtml(value) {

    const div = document.createElement("div");

    div.textContent = value;

    return div.innerHTML;
}


// ===============================
// Запуск
// ===============================

loadCurrentUser();
loadNews();

const loginLink = document.getElementById("login-link");
const registerLink = document.getElementById("register-link");

const userInfo = document.getElementById("user-info");
const createNewsLink = document.getElementById("create-news-link");
const profileLink = document.getElementById("profile-link");
const logoutButton = document.getElementById("logout-button");


function loadCurrentUser() {

    fetch("/users/me")
        .then(response => {

            if (!response.ok) {
                throw new Error("User is not authenticated");
            }

            return response.json();
        })
        .then(user => {

            loginLink.style.display = "none";
            registerLink.style.display = "none";

            userInfo.style.display = "inline";
            profileLink.style.display = "inline";
            logoutButton.style.display = "inline";

            userInfo.textContent =
                `${user.username} (${user.role})`;

            if (
                user.role === "AUTHOR" ||
                user.role === "ADMIN"
            ) {
                createNewsLink.style.display = "inline";
            }
        })
        .catch(() => {

            loginLink.style.display = "inline";
            registerLink.style.display = "inline";

            userInfo.style.display = "none";
            createNewsLink.style.display = "none";
            profileLink.style.display = "none";
            logoutButton.style.display = "none";
        });
}


logoutButton.addEventListener("click", () => {

    fetch("/logout", {
        method: "POST"
    })
        .then(() => {
            window.location.href =
                "/login.html?logout=true";
        });
});


loadCurrentUser();