// =====================================================
// SMARTBANK ADMIN DASHBOARD
// =====================================================

const API_URL = "http://localhost:8080";


// =====================================================
// PAGE LOAD
// =====================================================

document.addEventListener(
    "DOMContentLoaded",
    function () {

        const adminId =
            localStorage.getItem("adminId");

        const adminUsername =
            localStorage.getItem("adminUsername");


        // ---------------------------------------------
        // CHECK ADMIN LOGIN
        // ---------------------------------------------

        if (!adminId) {

            alert(
                "Admin session not found. Please login again."
            );

            window.location.href =
                "admin-login.html";

            return;

        }


        // ---------------------------------------------
        // DISPLAY ADMIN DATA
        // ---------------------------------------------

        document.getElementById(
            "adminId"
        ).textContent =
            adminId;


        document.getElementById(
            "adminIdInfo"
        ).textContent =
            adminId;


        document.getElementById(
            "adminUsername"
        ).textContent =
            adminUsername || "Admin";


        // ---------------------------------------------
        // LOAD DASHBOARD
        // ---------------------------------------------

        loadDashboard();

    }
);


// =====================================================
// LOAD DASHBOARD
// =====================================================

async function loadDashboard() {

    checkServer();

    loadCustomerCount();

}


// =====================================================
// CHECK SERVER
// =====================================================

async function checkServer() {

    const status =
        document.getElementById(
            "serverStatus"
        );

    const message =
        document.getElementById(
            "statusMessage"
        );


    try {

        const response =
            await fetch(
                API_URL + "/api/test"
            );


        const data =
            await response.json();


        if (
            response.ok &&
            data.success === true
        ) {

            status.textContent =
                "Online";


            message.textContent =
                "SmartBank backend is running successfully.";

        }

        else {

            status.textContent =
                "Offline";

            message.textContent =
                "SmartBank backend is not responding.";

        }

    }

    catch (error) {

        console.error(
            "Server error:",
            error
        );


        status.textContent =
            "Offline";


        message.textContent =
            "Unable to connect to Java backend.";

    }

}


// =====================================================
// CUSTOMER COUNT
// =====================================================

async function loadCustomerCount() {

    const element =
        document.getElementById(
            "totalCustomers"
        );


    try {

        const response =
            await fetch(
                API_URL + "/api/customer/count"
            );


        const data =
            await response.json();


        console.log(
            "Customer Count:",
            data
        );


        if (response.ok) {

            /*
             * Backend may return:
             *
             * {"success":true,"count":5}
             *
             * or
             *
             * {"count":5}
             */

            const count =
                data.count ??
                data.totalCustomers ??
                data.customerCount ??
                0;


            element.textContent =
                count;

        }

        else {

            element.textContent =
                "0";

        }

    }

    catch (error) {

        console.error(
            "Customer count error:",
            error
        );


        element.textContent =
            "0";

    }

}


// =====================================================
// LOGOUT
// =====================================================

function logout() {

    localStorage.removeItem(
        "adminId"
    );

    localStorage.removeItem(
        "adminUsername"
    );

    localStorage.removeItem(
        "smartbank_admin"
    );


    window.location.href =
        "admin-login.html";

}