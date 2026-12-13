// =====================================================
// SMARTBANK CUSTOMER SIGNUP
// =====================================================

const API_URL = "http://localhost:8080";


// =====================================================
// PAGE LOAD
// =====================================================

document.addEventListener("DOMContentLoaded", function () {

    const signupForm =
        document.getElementById("signupForm");

    if (signupForm) {

        signupForm.addEventListener(
            "submit",
            function (event) {

                event.preventDefault();

                customerSignup();

            }
        );

    }

});


// =====================================================
// CUSTOMER SIGNUP
// =====================================================

async function customerSignup() {

    const fullName =
        document.getElementById("fullName").value.trim();

    const email =
        document.getElementById("email").value.trim();

    const phone =
        document.getElementById("phone").value.trim();

    const gender =
        document.getElementById("gender").value;

    const dateOfBirth =
        document.getElementById("dateOfBirth").value;

    const address =
        document.getElementById("address").value.trim();

    const username =
        document.getElementById("username").value.trim();

    const password =
        document.getElementById("password").value;

    const confirmPassword =
        document.getElementById("confirmPassword").value;

    const message =
        document.getElementById("message");

    const button =
        document.getElementById("signupButton");


    // =================================================
    // VALIDATION
    // =================================================

    if (
        fullName === "" ||
        email === "" ||
        phone === "" ||
        gender === "" ||
        dateOfBirth === "" ||
        address === "" ||
        username === "" ||
        password === ""
    ) {

        showMessage(
            "Please fill all fields.",
            "error"
        );

        return;
    }


    if (password !== confirmPassword) {

        showMessage(
            "Passwords do not match.",
            "error"
        );

        return;
    }


    if (password.length < 6) {

        showMessage(
            "Password must contain at least 6 characters.",
            "error"
        );

        return;
    }


    if (!/^[0-9]{10}$/.test(phone)) {

        showMessage(
            "Please enter a valid 10 digit phone number.",
            "error"
        );

        return;
    }


    // =================================================
    // LOADING
    // =================================================

    button.disabled = true;

    button.innerHTML = `
        <i class="fa-solid fa-spinner fa-spin"></i>
        Creating Account...
    `;

    hideMessage();


    try {

        // =================================================
        // FORM DATA
        // =================================================

        const body =
            "fullName=" +
            encodeURIComponent(fullName) +

            "&email=" +
            encodeURIComponent(email) +

            "&phone=" +
            encodeURIComponent(phone) +

            "&gender=" +
            encodeURIComponent(gender) +

            "&dateOfBirth=" +
            encodeURIComponent(dateOfBirth) +

            "&address=" +
            encodeURIComponent(address) +

            "&username=" +
            encodeURIComponent(username) +

            "&password=" +
            encodeURIComponent(password);


        console.log(
            "Sending signup request..."
        );


        // =================================================
        // API CALL
        // =================================================

        const response =
            await fetch(
                API_URL + "/api/customer/signup",
                {

                    method: "POST",

                    headers: {

                        "Content-Type":
                            "application/x-www-form-urlencoded"

                    },

                    body: body

                }
            );


        // =================================================
        // RESPONSE
        // =================================================

        const data =
            await response.json();


        console.log(
            "Signup Response:",
            data
        );


        // =================================================
        // SUCCESS
        // =================================================

        if (
            response.ok &&
            data.success === true
        ) {

            showMessage(
                data.message ||
                "Account created successfully!",
                "success"
            );


            // Clear form

            document.getElementById(
                "signupForm"
            ).reset();


            // Redirect to login

            setTimeout(
                function () {

                    window.location.href =
                        "customer-login.html";

                },
                1500
            );

        }


        // =================================================
        // FAILED
        // =================================================

        else {

            showMessage(
                data.message ||
                "Account creation failed.",
                "error"
            );

        }

    }


    // =================================================
    // SERVER ERROR
    // =================================================

    catch (error) {

        console.error(
            "Signup Error:",
            error
        );


        showMessage(
            "Unable to connect to SmartBank server. " +
            "Make sure Java backend is running on port 8080.",
            "error"
        );

    }


    // =================================================
    // RESET BUTTON
    // =================================================

    finally {

        button.disabled = false;

        button.innerHTML = `
            <i class="fa-solid fa-user-plus"></i>
            Create Account
        `;

    }

}


// =====================================================
// SHOW MESSAGE
// =====================================================

function showMessage(text, type) {

    const message =
        document.getElementById("message");

    message.textContent =
        text;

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