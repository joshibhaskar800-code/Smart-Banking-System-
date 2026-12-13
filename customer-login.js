// =====================================================
// SMARTBANK CUSTOMER LOGIN
// =====================================================

const API_URL = "http://localhost:8080";


// =====================================================
// LOGIN FORM
// =====================================================

document.addEventListener("DOMContentLoaded", function () {

    const loginForm =
        document.getElementById("loginForm");


    if (loginForm) {

        loginForm.addEventListener(
            "submit",
            function (event) {

                event.preventDefault();

                customerLogin();

            }
        );

    }

});


// =====================================================
// CUSTOMER LOGIN
// =====================================================

async function customerLogin() {

    const usernameInput =
        document.getElementById("username");

    const passwordInput =
        document.getElementById("password");

    const message =
        document.getElementById("message");

    const loginButton =
        document.getElementById("loginButton");


    const username =
        usernameInput.value.trim();

    const password =
        passwordInput.value;


    // =================================================
    // VALIDATION
    // =================================================

    if (username === "" || password === "") {

        showMessage(
            "Please enter username and password.",
            "error"
        );

        return;
    }


    // =================================================
    // LOADING
    // =================================================

    loginButton.disabled = true;

    loginButton.innerHTML = `
        <i class="fa-solid fa-spinner fa-spin"></i>
        Logging in...
    `;


    hideMessage();


    try {

        // =============================================
        // FORM DATA
        // =============================================

        const body =
            "username=" +
            encodeURIComponent(username) +
            "&password=" +
            encodeURIComponent(password);


        console.log(
            "Sending login request..."
        );


        // =============================================
        // API CALL
        // =============================================

        const response =
            await fetch(
                API_URL + "/api/customer/login",
                {
                    method: "POST",

                    headers: {
                        "Content-Type":
                            "application/x-www-form-urlencoded"
                    },

                    body: body
                }
            );


        // =============================================
        // RESPONSE
        // =============================================

        const data =
            await response.json();


        console.log(
            "Login Response:",
            data
        );


        // =============================================
        // SUCCESS
        // =============================================

        if (
            response.ok &&
            data.success === true
        ) {

            // Save Customer ID

            localStorage.setItem(
                "customerId",
                data.id
            );


            // Save username

            localStorage.setItem(
                "customerUsername",
                data.username
            );


            // Save complete customer data

            localStorage.setItem(
                "smartbank_customer",
                JSON.stringify(data)
            );


            showMessage(
                "Login successful! Redirecting...",
                "success"
            );


            // =========================================
            // REDIRECT
            // =========================================

            setTimeout(
                function () {

                    window.location.href =
                        "customer-dashboard.html";

                },
                800
            );

        }

        // =============================================
        // LOGIN FAILED
        // =============================================

        else {

            showMessage(
                data.message ||
                "Invalid username or password.",
                "error"
            );

        }

    }
    catch (error) {

        console.error(
            "Customer Login Error:",
            error
        );


        showMessage(
            "Unable to connect to SmartBank server. " +
            "Make sure Java backend is running on port 8080.",
            "error"
        );

    }
    finally {

        // =============================================
        // RESET BUTTON
        // =============================================

        loginButton.disabled = false;

        loginButton.innerHTML = `
            <i class="fa-solid fa-right-to-bracket"></i>
            Login
        `;

    }

}


// =====================================================
// SHOW MESSAGE
// =====================================================

function showMessage(text, type) {

    const message =
        document.getElementById("message");


    message.textContent = text;


    message.className =
        "show " + type;

}


// =====================================================
// HIDE MESSAGE
// =====================================================

function hideMessage() {

    const message =
        document.getElementById("message");


    message.className = "";

    message.textContent = "";

}