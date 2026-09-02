let currentUser = null;
let currentNews = null;
let editingNewsId = null;

document.addEventListener("DOMContentLoaded", async () => {

    const header = document.getElementById("header");

    currentUser = await getCurrentUser();

    header.append(createHeader(currentUser));

    const params = new URLSearchParams(window.location.search);

    const id = params.get("id");
    const mode = params.get("mode");

    if (mode === "create") {

        if (!currentUser ||
            (currentUser.role !== "AUTHOR" &&
                currentUser.role !== "ADMIN")) {

            window.location.href = "/pages/error/403.html";
            return;
        }

        showCreateForm();
        return;
    }

    if (!id) {
        window.location.href = "/pages/home/index.html";
        return;
    }

    if (mode === "edit") {
        editingNewsId = id;
        await showEditForm(id);
        return;
    }

    await showNews(id);
});


async function showNews(id) {

    const response = await fetch(`/news/${id}`);

    if (!response.ok) {

        showError("Новость не найдена.");
        return;
    }

    currentNews = await response.json();

    document.getElementById("newsView").style.display = "block";
    document.getElementById("newsFormSection").style.display = "none";

    document.getElementById("newsTitle").textContent =
        currentNews.title;

    document.getElementById("newsContent").textContent =
        currentNews.content;

    document.getElementById("newsMeta").textContent =
        buildNewsMeta(currentNews);

    renderNewsCategories(currentNews);
    renderNewsActions(currentNews);
}


function buildNewsMeta(news) {

    const author = news.author
        ? `Автор: ${news.author.username}`
        : "Автор неизвестен";

    const created = news.createdAt
        ? formatDate(news.createdAt)
        : "";

    const updated =
        news.updatedAt && news.updatedAt !== news.createdAt
            ? ` • Обновлено: ${formatDate(news.updatedAt)}`
            : "";

    return `${author} • ${created}${updated}`;
}


function renderNewsCategories(news) {

    const container =
        document.getElementById("newsCategories");

    container.innerHTML = "";

    (news.categoryResponses || []).forEach(category => {

        const badge = document.createElement("span");

        badge.className = "category-badge";
        badge.textContent = category.name;

        container.append(badge);
    });
}


function renderNewsActions(news) {

    const container =
        document.getElementById("newsActions");

    container.innerHTML = "";

    if (!currentUser) {
        return;
    }

    const isAdmin = currentUser.role === "ADMIN";

    const isAuthor =
        currentUser.role === "AUTHOR" &&
        news.author &&
        news.author.id === currentUser.id;

    if (!isAdmin && !isAuthor) {
        return;
    }

    const editButton = document.createElement("a");

    editButton.className = "btn btn-primary";
    editButton.href =
        `/pages/news/news.html?id=${news.id}&mode=edit`;
    editButton.textContent = "Редактировать";


    const deleteButton = document.createElement("button");

    deleteButton.className = "btn btn-danger";
    deleteButton.textContent = "Удалить";

    deleteButton.addEventListener("click", () => {
        deleteNews(news.id);
    });


    container.append(
        editButton,
        deleteButton
    );
}


async function deleteNews(id) {

    const confirmed =
        confirm("Вы действительно хотите удалить эту новость?");

    if (!confirmed) {
        return;
    }

    const response = await fetch(`/news/${id}`, {
        method: "DELETE"
    });

    if (response.status === 204) {

        window.location.href =
            "/pages/home/index.html";

        return;
    }

    showError("Не удалось удалить новость.");
}


async function showCreateForm() {

    document.getElementById("newsView").style.display = "none";
    document.getElementById("newsFormSection").style.display = "block";

    document.getElementById("formTitle").textContent =
        "Создать новость";

    await loadCategories();

    document
        .getElementById("newsForm")
        .addEventListener("submit", createNews);
}


async function showEditForm(id) {

    const response = await fetch(`/news/${id}`);

    if (!response.ok) {

        showError("Новость не найдена.");
        return;
    }

    currentNews = await response.json();

    document.getElementById("newsView").style.display = "none";
    document.getElementById("newsFormSection").style.display = "block";

    document.getElementById("formTitle").textContent =
        "Редактировать новость";

    document.getElementById("title").value =
        currentNews.title;

    document.getElementById("content").value =
        currentNews.content;

    await loadCategories(currentNews.categoryResponses);

    document
        .getElementById("newsForm")
        .addEventListener("submit", updateNews);
}


async function loadCategories(selectedCategories = []) {

    const container =
        document.getElementById("categories");

    const response =
        await fetch("/categories?size=100");

    if (!response.ok) {

        container.textContent =
            "Не удалось загрузить категории.";

        return;
    }

    const data = await response.json();

    const categories = data.content || [];

    container.innerHTML = "";

    const selectedIds =
        selectedCategories.map(category => category.id);

    categories.forEach(category => {

        const label = document.createElement("label");

        label.className = "category-option";

        const checkbox =
            document.createElement("input");

        checkbox.type = "checkbox";
        checkbox.value = category.id;

        if (selectedIds.includes(category.id)) {
            checkbox.checked = true;
        }

        const text =
            document.createElement("span");

        text.textContent = category.name;

        label.append(
            checkbox,
            text
        );

        container.append(label);
    });
}


function getSelectedCategoryIds() {

    return Array.from(
        document.querySelectorAll(
            "#categories input[type='checkbox']:checked"
        )
    ).map(input => Number(input.value));
}


async function createNews(event) {

    event.preventDefault();

    const news = {
        title: document.getElementById("title").value.trim(),
        content: document.getElementById("content").value.trim(),
        categoryIds: getSelectedCategoryIds()
    };

    const response = await fetch("/news", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(news)
    });

    if (response.status === 201) {

        const createdNews = await response.json();

        window.location.href =
            `/pages/news/news.html?id=${createdNews.id}`;

        return;
    }

    if (response.status === 403) {

        window.location.href =
            "/pages/error/403.html";

        return;
    }

    showError("Не удалось создать новость.");
}


async function updateNews(event) {

    event.preventDefault();

    const news = {
        title: document.getElementById("title").value.trim(),
        content: document.getElementById("content").value.trim(),
        categoryIds: getSelectedCategoryIds()
    };

    const response = await fetch(
        `/news/${editingNewsId}`,
        {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(news)
        }
    );

    if (response.ok) {

        window.location.href =
            `/pages/news/news.html?id=${editingNewsId}`;

        return;
    }

    if (response.status === 403) {

        window.location.href =
            "/pages/error/403.html";

        return;
    }

    showError("Не удалось обновить новость.");
}


function showError(message) {

    const element =
        document.getElementById("message");

    setMessage(
        element,
        message,
        "error"
    );
}


function formatDate(date) {

    if (!date) {
        return "";
    }

    return new Date(date).toLocaleString("ru-RU");
}