const form = document.getElementById("news-form");
const message = document.getElementById("message");

form.addEventListener("submit", event => {

    event.preventDefault();

    const title = document.getElementById("title").value;
    const content = document.getElementById("content").value;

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

    fetch("/news", {
        method: "POST",

        headers: {
            "Content-Type": "application/json"
        },

        body: JSON.stringify(news)
    })
        .then(response => {

            if (!response.ok) {
                throw new Error("Не удалось создать новость");
            }

            return response.json();
        })
        .then(createdNews => {

            message.textContent =
                `Новость "${createdNews.title}" успешно создана`;

            form.reset();
        })
        .catch(error => {

            message.textContent =
                "Ошибка при создании новости";

            console.error(error);
        });
});