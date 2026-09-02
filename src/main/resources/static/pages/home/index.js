let currentPage = 0;
const pageSize = 9;

document.addEventListener("DOMContentLoaded", async () => {
    const user = await getCurrentUser();

    document
        .getElementById("header")
        .append(createHeader(user));

    await loadCategories();
    await loadNews();

    document
        .getElementById("searchButton")
        .addEventListener("click", () => {
            currentPage = 0;
            loadNews();
        });

    document
        .getElementById("resetButton")
        .addEventListener("click", () => {
            document.getElementById("search").value = "";
            document.getElementById("category").value = "";

            currentPage = 0;
            loadNews();
        });
});

async function loadCategories() {
    const response = await fetch("/categories?size=100");

    if (!response.ok) {
        return;
    }

    const data = await response.json();
    const categories = data.content || [];

    const select = document.getElementById("category");

    categories.forEach(category => {
        const option = document.createElement("option");

        option.value = category.id;
        option.textContent = category.name;

        select.append(option);
    });
}

async function loadNews() {
    const container = document.getElementById("newsContainer");

    container.innerHTML = "<div class='empty'>Загрузка...</div>";

    const search = document.getElementById("search").value.trim();
    const categoryId = document.getElementById("category").value;

    const params = new URLSearchParams();

    params.set("page", currentPage);
    params.set("size", pageSize);

    if (search) {
        params.set("search", search);
    }

    if (categoryId) {
        params.set("categoryId", categoryId);
    }

    try {
        const response = await fetch(`/news?${params}`);

        if (!response.ok) {
            container.innerHTML =
                "<div class='empty'>Не удалось загрузить новости.</div>";
            return;
        }

        const data = await response.json();

        renderNews(data.content || []);
        renderPagination(data);

    } catch (error) {
        console.error(error);

        container.innerHTML =
            "<div class='empty'>Ошибка загрузки новостей.</div>";
    }
}

function renderNews(news) {
    const container = document.getElementById("newsContainer");

    container.innerHTML = "";

    if (news.length === 0) {
        container.innerHTML =
            "<div class='empty'>Новостей не найдено.</div>";
        return;
    }

    news.forEach(item => {
        const card = document.createElement("article");
        card.className = "news-card";

        const title = document.createElement("h2");
        title.textContent = item.title;

        const content = document.createElement("p");
        content.className = "news-content";
        content.textContent = item.content;

        const meta = document.createElement("div");
        meta.className = "news-meta";

        const author = item.author
            ? `Автор: ${item.author.username}`
            : "";

        meta.textContent = `${author} • ${formatDate(item.createdAt)}`;

        const categories = document.createElement("div");
        categories.className = "categories";

        (item.categoryResponses || []).forEach(category => {
            const badge = document.createElement("span");

            badge.className = "category-badge";
            badge.textContent = category.name;

            categories.append(badge);
        });

        const button = document.createElement("a");

        button.className = "btn btn-primary";
        button.href = `/pages/news/news.html?id=${item.id}`;
        button.textContent = "Читать";

        card.append(
            title,
            content,
            meta,
            categories,
            button
        );

        container.append(card);
    });
}

function renderPagination(data) {
    const pagination = document.getElementById("pagination");

    pagination.innerHTML = "";

    if (!data.totalPages || data.totalPages <= 1) {
        return;
    }

    for (let i = 0; i < data.totalPages; i++) {
        const button = document.createElement("button");

        button.className = "page-button";

        if (i === currentPage) {
            button.classList.add("active");
        }

        button.textContent = i + 1;

        button.addEventListener("click", () => {
            currentPage = i;
            loadNews();

            window.scrollTo({
                top: 0,
                behavior: "smooth"
            });
        });

        pagination.append(button);
    }
}

function formatDate(date) {
    if (!date) {
        return "";
    }

    return new Date(date).toLocaleString("ru-RU");
}