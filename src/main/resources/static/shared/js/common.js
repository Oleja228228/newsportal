async function getCurrentUser() {
    try {
        const response = await fetch("/users/me");

        if (!response.ok) {
            return null;
        }

        return await response.json();
    } catch (error) {
        console.error("Failed to get current user:", error);
        return null;
    }
}

async function logout() {
    try {
        await fetch("/logout", {
            method: "POST"
        });
    } finally {
        window.location.href = "/pages/login/login.html";
    }
}

function createHeader(user) {
    const header = document.createElement("header");
    header.className = "site-header";

    const container = document.createElement("div");
    container.className = "container header-inner";

    const logo = document.createElement("a");
    logo.className = "logo";
    logo.href = "/pages/home/index.html";
    logo.textContent = "News Portal";

    const actions = document.createElement("div");
    actions.className = "header-actions";

    if (user) {
        const userInfo = document.createElement("div");
        userInfo.className = "user-info";

        const username = document.createElement("span");
        username.className = "username";
        username.textContent = user.username;

        const role = document.createElement("span");
        role.className = "role-badge";
        role.textContent = user.role;

        const profile = document.createElement("a");
        profile.className = "btn btn-secondary";
        profile.href = "/pages/profile/profile.html";
        profile.textContent = "Профиль";

        const logoutButton = document.createElement("button");
        logoutButton.className = "btn btn-secondary";
        logoutButton.textContent = "Выйти";
        logoutButton.addEventListener("click", logout);

        userInfo.append(username, role);
        actions.append(userInfo, profile, logoutButton);

        if (user.role === "AUTHOR" || user.role === "ADMIN") {
            const createNews = document.createElement("a");
            createNews.className = "btn btn-primary";
            createNews.href = "/pages/news/news.html?mode=create";
            createNews.textContent = "Создать новость";

            actions.prepend(createNews);
        }

        if (user.role === "ADMIN") {
            const admin = document.createElement("a");
            admin.className = "btn btn-secondary";
            admin.href = "/pages/admin/admin.html";
            admin.textContent = "Админ-панель";

            actions.prepend(admin);
        }
    } else {
        const login = document.createElement("a");
        login.className = "btn btn-secondary";
        login.href = "/pages/login/login.html";
        login.textContent = "Войти";

        const register = document.createElement("a");
        register.className = "btn btn-primary";
        register.href = "/pages/register/register.html";
        register.textContent = "Регистрация";

        actions.append(login, register);
    }

    container.append(logo, actions);
    header.append(container);

    return header;
}

function setMessage(element, message, type) {
    element.textContent = message;
    element.className = `message ${type}`;
}

function clearMessage(element) {
    element.textContent = "";
    element.className = "message";
}