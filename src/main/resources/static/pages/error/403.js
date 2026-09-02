document.addEventListener("DOMContentLoaded", async () => {

    const user = await getCurrentUser();

    document
        .getElementById("header")
        .append(createHeader(user));
});