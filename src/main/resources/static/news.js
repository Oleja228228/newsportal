const params = new URLSearchParams(window.location.search);
const id = params.get("id");

const newsContainer = document.getElementById("news");
const deleteButton = document.getElementById("delete-button");
const editButton = document.getElementById("edit-button");
const message = document.getElementById("message");

editButton.href = `/edit-news.html?id=${id}`;

if (!id) {

    newsContainer.innerHTML = "<p>Новость не найдена.</p>";
    deleteButton.style.display = "none";

} else {

    fetch(`/news/${id}`)
        .then(response => {

            if (!response.ok) {
                throw new Error("Новость не найдена");
            }

            return response.json();
        })
        .then(news => {

            const categories = news.categoryResponses
                .map(category => category.name)
                .join(", ");

            newsContainer.innerHTML = `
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
        })
        .catch(error => {

            newsContainer.innerHTML = `
                <p class="error">
                    Не удалось загрузить новость.
                </p>
            `;

            deleteButton.style.display = "none";

            console.error(error);
        });
}


deleteButton.addEventListener("click", () => {

    const confirmed = confirm(
        "Вы действительно хотите удалить эту новость?"
    );

    if (!confirmed) {
        return;
    }

    fetch(`/news/${id}`, {
        method: "DELETE"
    })
        .then(response => {

            if (!response.ok) {
                throw new Error("Не удалось удалить новость");
            }

            message.textContent = "Новость успешно удалена";

            deleteButton.style.display = "none";

            setTimeout(() => {
                window.location.href = "/";
            }, 1000);
        })
        .catch(error => {

            message.textContent =
                "Ошибка при удалении новости";

            console.error(error);
        });
});


function formatDate(date) {

    return new Date(date).toLocaleDateString("ru-RU", {
        day: "2-digit",
        month: "2-digit",
        year: "numeric"
    });
}