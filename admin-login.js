// =====================================================
// SMARTBANK ADMIN LOGIN
// =====================================================

const API_URL = "http://localhost:8080";


document.addEventListener("DOMContentLoaded", function () {

    const form =
        document.getElementById("adminLoginForm");

    if (form) {

        form.addEventListener(
            "submit",
            function (event) {

                event.preventDefault();

                adminLogin();

            }
        );

    }

});


// =====================================================
// ADMIN LOGIN
// =====================================================

async function adminLogin() {

    const username =
        document.getElementById("username")
            .value
            .trim();

    const password =
        document.getElementById("password")
            .value;

    const message =
        document.getElementById("message");

    const button =
        document.getElementById("loginButton");


    // VALIDATION

    if (username === "" || password === "") {

        showMessage(
            "Please enter username and password.",
            "error"
        );

        return;
    }


    // LOADING

    button.disabled = true;

    button.innerHTML = `
        <i class="fa-solid fa-spinner fa-spin"></i>
        Logging in...
    `;

    hideMessage();


    try {

        const body =
            "username=" +
            encodeURIComponent(username) +
            "&password=" +
            encodeURIComponent(password);


        const response =
            await fetch(
                API_URL + "/api/admin/login",
                {

                    method: "POST",

                    headers: {

                        "Content-Type":
                            "application/x-www-form-urlencoded"

                    },

                    body: body

                }
            );


        const data =
            await response.json();


        console.log(
            "Admin Login Response:",
            data
        );


        if (
            response.ok &&
            data.success === true
        ) {

            // Save admin session

            localStorage.setItem(
                "adminId",
                data.id
            );


            localStorage.setItem(
                "adminUsername",
                data.username
            );


            localStorage.setItem(
                "smartbank_admin",
                JSON.stringify(data)
            );


            showMessage(
                "Admin login successful! Redirecting...",
                "success"
            );


            setTimeout(
                function () {

                    window.location.href =
                        "admin-dashboard.html";

                },
                800
            );

        }

        else {

            showMessage(
                data.message ||
                "Invalid admin username or password.",
                "error"
            );

        }

    }

    catch (error) {

        console.error(
            "Admin Login Error:",
            error
        );


        showMessage(
            "Unable to connect to SmartBank server. " +
            "Make sure Java backend is running on port 8080.",
            "error"
        );

    }

    finally {

        button.disabled = false;

        button.innerHTML = `
            <i class="fa-solid fa-right-to-bracket"></i>
            Admin Login
        `;

    }

}


// =====================================================
// MESSAGE
// =====================================================

function showMessage(text, type) {

    const message =
        document.getElementById("message");

    message.textContent =
        text;

    message.className =
        "show " + type;

}


function hideMessage() {

    const message =
        document.getElementById("message");

    message.textContent = "";

    message.className = "";

}