document.addEventListener("DOMContentLoaded", () => {

    const message = document.getElementById("message");

    const params = new URLSearchParams(window.location.search);

    if (params.get("error") === "true") {
        setMessage(
            message,
            "Неверное имя пользователя или пароль.",
            "error"
        );
    }

    if (params.get("logout") === "true") {
        setMessage(
            message,
            "Вы успешно вышли из аккаунта.",
            "success"
        );
    }
});