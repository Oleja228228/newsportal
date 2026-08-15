const newsContainer = document.getElementById("news");
const editButton = document.getElementById("edit-button");
const deleteButton = document.getElementById("delete-button");
const message = document.getElementById("message");

const params = new URLSearchParams(window.location.search);
const newsId = params.get("id");

let currentUser = null;
let currentNews = null;


// ===============================
// Получение новости
// ===============================

async function loadNews() {

    if (!newsId || Number(newsId) <= 0) {

        showError("Некорректный ID новости");
        return;
    }

    try {

        const response = await fetch(`/news/${newsId}`);

        if (response.status === 404) {

            showError("Новость не найдена");
            return;
        }

        if (!response.ok) {

            showError("Не удалось загрузить новость");
            return;
        }

        currentNews = await response.json();

        displayNews();

        await loadCurrentUser();

    } catch (error) {

        console.error(error);

        showError("Не удалось подключиться к серверу");
    }
}


// ===============================
// Отображение новости
// ===============================

function displayNews() {

    newsContainer.innerHTML = `
        <h1>${escapeHtml(currentNews.title)}</h1>

        <div class="news-meta">

            <p>
                Автор:
                ${escapeHtml(currentNews.author.username)}
            </p>

            <p>
                Дата:
                ${formatDate(currentNews.createdAt)}
            </p>

        </div>

        <div class="news-content">
            ${escapeHtml(currentNews.content)}
        </div>
    `;
}


// ===============================
// Получение текущего пользователя
// ===============================

async function loadCurrentUser() {

    try {

        const response = await fetch("/users/me");

        if (!response.ok) {

            hideActions();

            return;
        }

        currentUser = await response.json();

        checkPermissions();

    } catch (error) {

        console.error(error);

        hideActions();
    }
}


// ===============================
// Проверка прав
// ===============================

function checkPermissions() {

    if (!currentUser || !currentNews.author) {

        hideActions();

        return;
    }

    const isAdmin =
        currentUser.role === "ADMIN";

    const isAuthor =
        currentNews.author.id === currentUser.id;

    if (isAdmin || isAuthor) {

        showActions();

    } else {

        hideActions();
    }
}


// ===============================
// Показать кнопки
// ===============================

function showActions() {

    editButton.style.display = "inline-block";
    deleteButton.style.display = "inline-block";

    editButton.href =
        `/edit-news.html?id=${currentNews.id}`;
}


// ===============================
// Скрыть кнопки
// ===============================

function hideActions() {

    editButton.style.display = "none";
    deleteButton.style.display = "none";
}


// ===============================
// Удаление новости
// ===============================

deleteButton.addEventListener("click", async function () {

    const confirmed = confirm(
        "Вы действительно хотите удалить эту новость?"
    );

    if (!confirmed) {
        return;
    }

    try {

        const response = await fetch(
            `/news/${currentNews.id}`,
            {
                method: "DELETE"
            }
        );

        if (response.status === 204) {

            window.location.href = "/";

            return;
        }

        if (response.status === 403) {

            showMessage(
                "У вас нет прав для удаления этой новости",
                true
            );

            return;
        }

        if (response.status === 404) {

            showMessage(
                "Новость не найдена",
                true
            );

            return;
        }

        showMessage(
            "Не удалось удалить новость",
            true
        );

    } catch (error) {

        console.error(error);

        showMessage(
            "Не удалось подключиться к серверу",
            true
        );
    }
});


// ===============================
// Форматирование даты
// ===============================

function formatDate(date) {

    if (!date) {
        return "";
    }

    return new Date(date).toLocaleString("ru-RU");
}


// ===============================
// Ошибка
// ===============================

function showError(text) {

    newsContainer.innerHTML = `
        <p class="error">
            ${escapeHtml(text)}
        </p>
    `;

    hideActions();
}


// ===============================
// Сообщение
// ===============================

function showMessage(text, isError = false) {

    message.textContent = text;

    message.className =
        isError ? "error" : "success";
}


// ===============================
// Защита HTML
// ===============================

function escapeHtml(value) {

    const div = document.createElement("div");

    div.textContent = value ?? "";

    return div.innerHTML;
}


// ===============================
// Запуск
// ===============================

loadNews();