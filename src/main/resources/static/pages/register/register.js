document.addEventListener("DOMContentLoaded", () => {

    const form = document.getElementById("registerForm");
    const message = document.getElementById("message");

    form.addEventListener("submit", async (event) => {

        event.preventDefault();

        clearMessage(message);

        const user = {
            username: document.getElementById("username").value.trim(),
            email: document.getElementById("email").value.trim(),
            password: document.getElementById("password").value
        };

        try {

            const response = await fetch("/users", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(user)
            });

            if (response.status === 201) {

                setMessage(
                    message,
                    "Регистрация успешно завершена. Сейчас вы будете перенаправлены на страницу входа.",
                    "success"
                );

                setTimeout(() => {
                    window.location.href = "/pages/login/login.html";
                }, 1500);

                return;
            }

            if (response.status === 409) {

                setMessage(
                    message,
                    "Пользователь с таким именем или email уже существует.",
                    "error"
                );

                return;
            }

            if (response.status === 400) {

                const data = await response.json();

                if (data.errors) {
                    setMessage(
                        message,
                        Object.values(data.errors).join("\n"),
                        "error"
                    );
                } else {
                    setMessage(
                        message,
                        "Некорректные данные.",
                        "error"
                    );
                }

                return;
            }

            setMessage(
                message,
                "Не удалось зарегистрировать пользователя.",
                "error"
            );

        } catch (error) {

            console.error(error);

            setMessage(
                message,
                "Ошибка соединения с сервером.",
                "error"
            );
        }
    });
});