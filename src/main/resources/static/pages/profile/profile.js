document.addEventListener("DOMContentLoaded", async () => {

    const header = document.getElementById("header");
    const message = document.getElementById("message");

    const user = await getCurrentUser();

    if (!user) {
        window.location.href = "/pages/login/login.html";
        return;
    }

    header.append(createHeader(user));

    document.getElementById("username").textContent = user.username;
    document.getElementById("userUsername").textContent = user.username;
    document.getElementById("email").textContent = user.email;
    document.getElementById("role").textContent = user.role;
    document.getElementById("userRole").textContent = user.role;

    document.getElementById("avatar").textContent =
        user.username.charAt(0).toUpperCase();
});