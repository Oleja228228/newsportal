const params = new URLSearchParams(window.location.search);
const id = params.get("id");

const form = document.getElementById("edit-form");
const message = document.getElementById("message");

if (!id) {

    form.style.display = "none";

    message.textContent = "ID новости не указан";

} else {

    loadNews();
}


function loadNews() {

    fetch(`/news/${id}`)
        .then(response => {

            if (!response.ok) {
                throw new Error("Новость не найдена");
            }

            return response.json();
        })
        .then(news => {

            document.getElementById("title").value =
                news.title;

            document.getElementById("content").value =
                news.content;

            const categoryIds = news.categoryResponses
                .map(category => category.id)
                .join(", ");

            document.getElementById("categoryIds").value =
                categoryIds;
        })
        .catch(error => {

            form.style.display = "none";

            message.textContent =
                "Не удалось загрузить новость";

            console.error(error);
        });
}


form.addEventListener("submit", event => {

    event.preventDefault();

    const title =
        document.getElementById("title").value;

    const content =
        document.getElementById("content").value;

    const categoryIdsText =
        document.getElementById("categoryIds").value;

    const categoryIds = categoryIdsText
        .split(",")
        .map(id => id.trim())
        .filter(id => id !== "")
        .map(Number);

    const news = {
        title: title,
        content: content,
        categoryIds: categoryIds
    };


    fetch(`/news/${id}`, {

        method: "PUT",

        headers: {
            "Content-Type": "application/json"
        },

        body: JSON.stringify(news)
    })
        .then(response => {

            if (!response.ok) {
                throw new Error(
                    "Не удалось обновить новость"
                );
            }

            return response.json();
        })
        .then(updatedNews => {

            message.textContent =
                "Новость успешно обновлена";

            setTimeout(() => {
                window.location.href =
                    `/news.html?id=${updatedNews.id}`;
            }, 1000);
        })
        .catch(error => {

            message.textContent =
                "Ошибка при обновлении новости";

            console.error(error);
        });
});