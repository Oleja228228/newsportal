let currentPage = 0;

const pageSize = 10;


document.addEventListener("DOMContentLoaded", async () => {

    const user = await getCurrentUser();

    if (!user || user.role !== "ADMIN") {

        window.location.href =
            "/pages/error/403.html";

        return;
    }

    document
        .getElementById("header")
        .append(createHeader(user));


    document
        .getElementById("categoryForm")
        .addEventListener(
            "submit",
            createCategory
        );


    await loadCategories();

    await loadUsers();
});


/* =========================
   Categories
   ========================= */

async function loadCategories() {

    const table =
        document.getElementById("categoriesTable");

    table.innerHTML = `
        <tr>
            <td colspan="3">
                Загрузка...
            </td>
        </tr>
    `;


    try {

        const response =
            await fetch("/categories?size=100");


        if (response.status === 403) {

            window.location.href =
                "/pages/error/403.html";

            return;
        }


        if (!response.ok) {

            table.innerHTML = `
                <tr>
                    <td colspan="3">
                        Не удалось загрузить категории.
                    </td>
                </tr>
            `;

            return;
        }


        const data =
            await response.json();

        renderCategories(
            data.content || []
        );


    } catch (error) {

        console.error(error);

        table.innerHTML = `
            <tr>
                <td colspan="3">
                    Ошибка загрузки категорий.
                </td>
            </tr>
        `;
    }
}


function renderCategories(categories) {

    const table =
        document.getElementById("categoriesTable");

    table.innerHTML = "";


    if (categories.length === 0) {

        table.innerHTML = `
            <tr>
                <td colspan="3">
                    Категорий пока нет.
                </td>
            </tr>
        `;

        return;
    }


    categories.forEach(category => {

        const row =
            document.createElement("tr");


        const id =
            document.createElement("td");

        id.textContent =
            category.id;


        const name =
            document.createElement("td");

        name.textContent =
            category.name;


        const actionCell =
            document.createElement("td");


        const deleteButton =
            document.createElement("button");

        deleteButton.className =
            "btn btn-danger delete-category-button";

        deleteButton.textContent =
            "Удалить";


        deleteButton.addEventListener(
            "click",
            () => deleteCategory(category.id)
        );


        actionCell.append(deleteButton);


        row.append(
            id,
            name,
            actionCell
        );

        table.append(row);
    });
}


/* =========================
   Create category
   ========================= */

async function createCategory(event) {

    event.preventDefault();


    const input =
        document.getElementById("categoryName");

    const name =
        input.value.trim();


    if (!name) {

        showMessage(
            "Введите название категории.",
            "error"
        );

        return;
    }


    try {

        const response =
            await fetch(
                "/categories",
                {
                    method: "POST",

                    headers: {
                        "Content-Type": "application/json"
                    },

                    body: JSON.stringify({
                        name: name
                    })
                }
            );


        if (response.status === 201) {

            input.value = "";

            await loadCategories();

            showMessage(
                "Категория успешно создана.",
                "success"
            );

            return;
        }


        if (response.status === 400) {

            const data =
                await response.json();


            if (data.errors) {

                showMessage(
                    Object.values(data.errors).join("\n"),
                    "error"
                );

            } else {

                showMessage(
                    "Некорректное название категории.",
                    "error"
                );
            }

            return;
        }


        if (response.status === 403) {

            window.location.href =
                "/pages/error/403.html";

            return;
        }


        showMessage(
            "Не удалось создать категорию.",
            "error"
        );


    } catch (error) {

        console.error(error);

        showMessage(
            "Ошибка соединения с сервером.",
            "error"
        );
    }
}


/* =========================
   Delete category
   ========================= */

async function deleteCategory(id) {

    const confirmed =
        confirm(
            "Вы действительно хотите удалить эту категорию?"
        );


    if (!confirmed) {
        return;
    }


    try {

        const response =
            await fetch(
                `/categories/${id}`,
                {
                    method: "DELETE"
                }
            );


        if (response.status === 204) {

            await loadCategories();

            showMessage(
                "Категория успешно удалена.",
                "success"
            );

            return;
        }


        if (response.status === 403) {

            window.location.href =
                "/pages/error/403.html";

            return;
        }


        if (response.status === 404) {

            showMessage(
                "Категория не найдена.",
                "error"
            );

            return;
        }


        showMessage(
            "Не удалось удалить категорию.",
            "error"
        );


    } catch (error) {

        console.error(error);

        showMessage(
            "Ошибка соединения с сервером.",
            "error"
        );
    }
}


/* =========================
   Users
   ========================= */

async function loadUsers() {

    const table =
        document.getElementById("usersTable");


    table.innerHTML = `
        <tr>
            <td colspan="5">
                Загрузка...
            </td>
        </tr>
    `;


    try {

        const response =
            await fetch(
                `/users?page=${currentPage}&size=${pageSize}`
            );


        if (response.status === 403) {

            window.location.href =
                "/pages/error/403.html";

            return;
        }


        if (!response.ok) {

            showMessage(
                "Не удалось загрузить пользователей.",
                "error"
            );

            return;
        }


        const data =
            await response.json();


        renderUsers(
            data.content || []
        );

        renderPagination(data);


    } catch (error) {

        console.error(error);

        showMessage(
            "Ошибка соединения с сервером.",
            "error"
        );
    }
}


function renderUsers(users) {

    const table =
        document.getElementById("usersTable");

    table.innerHTML = "";


    if (users.length === 0) {

        table.innerHTML = `
            <tr>
                <td colspan="5">
                    Пользователей нет.
                </td>
            </tr>
        `;

        return;
    }


    users.forEach(user => {

        const row =
            document.createElement("tr");


        const id =
            document.createElement("td");

        id.textContent =
            user.id;


        const username =
            document.createElement("td");

        username.textContent =
            user.username;


        const email =
            document.createElement("td");

        email.textContent =
            user.email;


        const roleCell =
            document.createElement("td");


        const select =
            document.createElement("select");

        select.className =
            "role-select";


        ["USER", "AUTHOR", "ADMIN"].forEach(role => {

            const option =
                document.createElement("option");

            option.value =
                role;

            option.textContent =
                role;


            if (role === user.role) {
                option.selected = true;
            }


            select.append(option);
        });


        roleCell.append(select);


        const actionCell =
            document.createElement("td");


        const button =
            document.createElement("button");

        button.className =
            "btn btn-primary";

        button.textContent =
            "Сохранить";


        button.addEventListener(
            "click",
            () => changeRole(
                user.id,
                select.value
            )
        );


        actionCell.append(button);


        row.append(
            id,
            username,
            email,
            roleCell,
            actionCell
        );


        table.append(row);
    });
}


/* =========================
   Change role
   ========================= */

async function changeRole(id, role) {

    const response =
        await fetch(
            `/users/${id}/role`,
            {
                method: "PUT",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    role: role
                })
            }
        );


    if (response.ok) {

        showMessage(
            "Роль пользователя успешно изменена.",
            "success"
        );

        return;
    }


    if (response.status === 403) {

        window.location.href =
            "/pages/error/403.html";

        return;
    }


    if (response.status === 404) {

        showMessage(
            "Пользователь не найден.",
            "error"
        );

        return;
    }


    showMessage(
        "Не удалось изменить роль.",
        "error"
    );
}


/* =========================
   Pagination
   ========================= */

function renderPagination(data) {

    const pagination =
        document.getElementById("pagination");

    pagination.innerHTML = "";


    if (!data.totalPages ||
        data.totalPages <= 1) {

        return;
    }


    for (
        let i = 0;
        i < data.totalPages;
        i++
    ) {

        const button =
            document.createElement("button");

        button.className =
            "page-button";


        if (i === currentPage) {
            button.classList.add("active");
        }


        button.textContent =
            i + 1;


        button.addEventListener(
            "click",
            () => {

                currentPage = i;

                loadUsers();

                window.scrollTo({
                    top: 0,
                    behavior: "smooth"
                });
            }
        );


        pagination.append(button);
    }
}


/* =========================
   Messages
   ========================= */

function showMessage(text, type) {

    const message =
        document.getElementById("message");


    setMessage(
        message,
        text,
        type
    );


    setTimeout(() => {

        clearMessage(message);

    }, 3000);
}