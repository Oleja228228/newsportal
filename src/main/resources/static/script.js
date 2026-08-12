fetch("/news")
    .then(response => {
        if (!response.ok) {
            throw new Error("Ошибка при получении новостей");
        }

        return response.json();
    })
    .then(data => {
        const container = document.getElementById("news-container");

        container.innerHTML = "";

        data.content.forEach(news => {

            const article = document.createElement("article");

            article.addEventListener("click", () => {
                window.location.href = `/news.html?id=${news.id}`;
            });

            const categories = news.categoryResponses
                .map(category => category.name)
                .join(", ");

            article.innerHTML = `
                <h2>${news.title}</h2>

                <p class="content">
                    ${news.content}
                </p>

                <p class="categories">
                    ${categories || "Без категории"}
                </p>

                <small>
                    ${formatDate(news.createdAt)}
                </small>
            `;

            container.appendChild(article);
        });
    })
    .catch(error => {
        const container = document.getElementById("news-container");

        container.innerHTML = `
            <p class="error">
                Не удалось загрузить новости.
            </p>
        `;

        console.error(error);
    });


function formatDate(date) {
    return new Date(date).toLocaleDateString("ru-RU", {
        day: "2-digit",
        month: "2-digit",
        year: "numeric"
    });
}