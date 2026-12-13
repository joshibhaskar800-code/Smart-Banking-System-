// =====================================================
// SMARTBANK CUSTOMER DASHBOARD
// =====================================================

const API_URL = "http://localhost:8080";
const ML_API_URL = "http://localhost:5000";


// =====================================================
// CUSTOMER ID
// =====================================================

let customerId = localStorage.getItem("customerId");


// =====================================================
// PAGE LOAD
// =====================================================

document.addEventListener("DOMContentLoaded", function () {

    if (!customerId) {

        alert("Customer session not found. Please login again.");

        window.location.href = "customer-login.html";

        return;
    }

    // Show customer ID
    const customerIdDisplay =
        document.getElementById("customerIdDisplay");

    if (customerIdDisplay) {
        customerIdDisplay.textContent = customerId;
    }

    loadCustomerData();
    loadTransactions();

});


// =====================================================
// LOAD CUSTOMER DATA
// =====================================================

async function loadCustomerData() {

    try {

        console.log("Loading customer:", customerId);

        // IMPORTANT:
        // Backend endpoint is /api/customer/profile
        const response = await fetch(
            API_URL +
            "/api/customer/profile?customerId=" +
            encodeURIComponent(customerId)
        );


        if (!response.ok) {

            throw new Error(
                "Customer profile request failed: " +
                response.status
            );

        }


        const data = await response.json();

        console.log(
            "Customer Profile Response:",
            data
        );


        // Backend may return:
        // {success:true, customer:{...}}
        // OR directly customer object

        const customer =
            data.customer ||
            data.data ||
            data;


        // =================================================
        // FULL NAME
        // =================================================

        const fullName =
            customer.fullName ||
            customer.full_name ||
            customer.name ||
            customer.username ||
            "Customer";


        const welcomeName =
            document.getElementById("welcomeName");

        const profileName =
            document.getElementById("profileName");


        if (welcomeName) {

            welcomeName.textContent =
                fullName;

        }


        if (profileName) {

            profileName.textContent =
                fullName;

        }


        // =================================================
        // EMAIL
        // =================================================

        const email =
            customer.email ||
            "N/A";


        const profileEmail =
            document.getElementById("profileEmail");


        if (profileEmail) {

            profileEmail.textContent =
                email;

        }


        // =================================================
        // PHONE
        // =================================================

        const phone =
            customer.phone ||
            "N/A";


        const profilePhone =
            document.getElementById("profilePhone");


        if (profilePhone) {

            profilePhone.textContent =
                phone;

        }


        // =================================================
        // ACCOUNT NUMBER
        // =================================================

        const accountNumber =
            customer.accountNumber ||
            customer.account_number ||
            "N/A";


        const accountElement =
            document.getElementById("accountNumber");


        if (accountElement) {

            accountElement.textContent =
                accountNumber;

        }


        // =================================================
        // BALANCE
        // =================================================

        let balance =
            customer.balance ??
            customer.accountBalance ??
            customer.account_balance ??
            0;


        balance =
            Number(balance);


        const balanceElement =
            document.getElementById("balance");


        if (balanceElement) {

            balanceElement.textContent =
                "₹" +
                balance.toLocaleString(
                    "en-IN",
                    {
                        minimumFractionDigits: 2,
                        maximumFractionDigits: 2
                    }
                );

        }


        // =================================================
        // AUTO FILL ML CURRENT BALANCE
        // =================================================

        const mlBalance =
            document.getElementById("mlBalance");


        if (mlBalance) {

            mlBalance.value =
                balance;

        }


        console.log(
            "Customer loaded successfully:",
            customer
        );

    }
    catch (error) {

        console.error(
            "Customer loading error:",
            error
        );


        const welcomeName =
            document.getElementById("welcomeName");


        const profileName =
            document.getElementById("profileName");


        if (welcomeName) {

            welcomeName.textContent =
                "Customer";

        }


        if (profileName) {

            profileName.textContent =
                "Unable to load";

        }

    }

}


// =====================================================
// LOAD TRANSACTIONS
// =====================================================

async function loadTransactions() {

    const transactionList =
        document.getElementById("transactionList");


    if (!transactionList) {
        return;
    }


    try {

        transactionList.innerHTML = `
            <div style="
                padding:20px;
                text-align:center;
            ">
                Loading transactions...
            </div>
        `;


        const response =
            await fetch(
                API_URL +
                "/api/customer/transactions?customerId=" +
                encodeURIComponent(customerId)
            );


        if (!response.ok) {

            throw new Error(
                "Transaction request failed: " +
                response.status
            );

        }


        const data =
            await response.json();


        console.log(
            "Transaction Response:",
            data
        );


        let transactions =
            data.transactions ||
            data.data ||
            data;


        if (!Array.isArray(transactions)) {

            transactions = [];

        }


        displayTransactions(
            transactions
        );

    }
    catch (error) {

        console.error(
            "Transaction error:",
            error
        );


        transactionList.innerHTML = `
            <div style="
                padding:25px;
                text-align:center;
            ">

                <div style="font-size:35px;">
                    ⚠️
                </div>

                <h3>
                    Unable to load transactions
                </h3>

                <p>
                    Please check your Java backend.
                </p>

            </div>
        `;

    }

}


// =====================================================
// DISPLAY TRANSACTIONS
// =====================================================

function displayTransactions(transactions) {

    const transactionList =
        document.getElementById("transactionList");


    if (!transactionList) {
        return;
    }


    if (
        !transactions ||
        transactions.length === 0
    ) {

        transactionList.innerHTML = `
            <div style="
                padding:25px;
                text-align:center;
            ">

                <div style="font-size:35px;">
                    💳
                </div>

                <h3>
                    No transactions yet
                </h3>

                <p>
                    Your recent transactions will appear here.
                </p>

            </div>
        `;

        return;

    }


    transactionList.innerHTML = "";


    transactions.forEach(
        function (transaction) {

            const type =
                transaction.type ||
                "TRANSACTION";


            const amount =
                Number(
                    transaction.amount || 0
                );


            const date =
                transaction.createdAt ||
                transaction.created_at ||
                transaction.timestamp ||
                transaction.date ||
                "";


            const upperType =
                String(type).toUpperCase();


            // =================================================
            // POSITIVE / NEGATIVE
            // =================================================

            const isPositive =
                upperType === "DEPOSIT" ||
                upperType === "TRANSFER_IN" ||
                upperType === "CREDIT";


            const sign =
                isPositive ? "+" : "-";


            // =================================================
            // ICON
            // =================================================

            let icon =
                "fa-money-bill-transfer";


            if (upperType === "DEPOSIT") {

                icon =
                    "fa-arrow-down";

            }
            else if (
                upperType === "WITHDRAW"
            ) {

                icon =
                    "fa-arrow-up";

            }
            else if (
                upperType.includes("TRANSFER")
            ) {

                icon =
                    "fa-arrow-right-arrow-left";

            }


            // =================================================
            // TRANSACTION ITEM
            // =================================================

            const item =
                document.createElement("div");


            item.className =
                "transaction-item";


            item.innerHTML = `

                <div class="transaction-icon">

                    <i class="fa-solid ${icon}"></i>

                </div>


                <div class="transaction-info">

                    <h3>
                        ${formatTransactionType(type)}
                    </h3>

                    <p>
                        Transaction ID:
                        ${transaction.id || "N/A"}
                    </p>

                    <small>
                        ${formatDate(date)}
                    </small>

                </div>


                <div class="transaction-amount">

                    <strong class="
                        ${isPositive
                            ? "positive"
                            : "negative"}
                    ">

                        ${sign}₹${amount.toLocaleString(
                            "en-IN",
                            {
                                minimumFractionDigits: 2,
                                maximumFractionDigits: 2
                            }
                        )}

                    </strong>


                    <small>
                        ${type}
                    </small>

                </div>

            `;


            transactionList.appendChild(
                item
            );

        }
    );

}


// =====================================================
// FORMAT TRANSACTION TYPE
// =====================================================

function formatTransactionType(type) {

    if (!type) {

        return "Transaction";

    }


    return String(type)
        .toLowerCase()
        .replace(/_/g, " ")
        .replace(
            /\b\w/g,
            function (letter) {

                return letter.toUpperCase();

            }
        );

}


// =====================================================
// FORMAT DATE
// =====================================================

function formatDate(date) {

    if (!date) {

        return "Date not available";

    }


    try {

        const newDate =
            new Date(date);


        if (
            isNaN(
                newDate.getTime()
            )
        ) {

            return date;

        }


        return newDate.toLocaleString(
            "en-IN",
            {
                day: "2-digit",
                month: "short",
                year: "numeric",
                hour: "2-digit",
                minute: "2-digit"
            }
        );

    }
    catch (error) {

        return date;

    }

}


// =====================================================
// DEPOSIT MONEY
// =====================================================

async function depositMoney() {

    let amount =
        prompt(
            "Enter deposit amount:"
        );


    if (amount === null) {
        return;
    }


    amount =
        Number(amount);


    if (
        isNaN(amount) ||
        amount <= 0
    ) {

        alert(
            "Please enter a valid amount."
        );

        return;

    }


    try {

        const response =
            await fetch(
                API_URL +
                "/api/customer/deposit",
                {
                    method: "POST",

                    headers: {
                        "Content-Type":
                            "application/json"
                    },

                    body: JSON.stringify({

                        customerId:
                            Number(customerId),

                        amount:
                            amount

                    })

                }
            );


        const data =
            await response.json();


        console.log(
            "Deposit Response:",
            data
        );


        if (
            response.ok &&
            data.success !== false
        ) {

            alert(
                "₹" +
                amount +
                " deposited successfully."
            );


            refreshCustomer();

        }
        else {

            alert(
                data.message ||
                "Deposit failed."
            );

        }

    }
    catch (error) {

        console.error(
            "Deposit error:",
            error
        );


        alert(
            "Server error. Please check Java backend."
        );

    }

}


// =====================================================
// WITHDRAW MONEY
// =====================================================

async function withdrawMoney() {

    let amount =
        prompt(
            "Enter withdrawal amount:"
        );


    if (amount === null) {
        return;
    }


    amount =
        Number(amount);


    if (
        isNaN(amount) ||
        amount <= 0
    ) {

        alert(
            "Please enter a valid amount."
        );

        return;

    }


    try {

        const response =
            await fetch(
                API_URL +
                "/api/customer/withdraw",
                {
                    method: "POST",

                    headers: {
                        "Content-Type":
                            "application/json"
                    },

                    body: JSON.stringify({

                        customerId:
                            Number(customerId),

                        amount:
                            amount

                    })

                }
            );


        const data =
            await response.json();


        console.log(
            "Withdraw Response:",
            data
        );


        if (
            response.ok &&
            data.success !== false
        ) {

            alert(
                "₹" +
                amount +
                " withdrawn successfully."
            );


            refreshCustomer();

        }
        else {

            alert(
                data.message ||
                "Withdrawal failed."
            );

        }

    }
    catch (error) {

        console.error(
            "Withdraw error:",
            error
        );


        alert(
            "Server error. Please check Java backend."
        );

    }

}


// =====================================================
// TRANSFER MONEY
// =====================================================

async function transferMoney() {

    let receiverId =
        prompt(
            "Enter receiver customer ID:"
        );


    if (receiverId === null) {
        return;
    }


    receiverId =
        receiverId.trim();


    if (receiverId === "") {

        alert(
            "Please enter receiver ID."
        );

        return;

    }


    let amount =
        prompt(
            "Enter transfer amount:"
        );


    if (amount === null) {
        return;
    }


    amount =
        Number(amount);


    if (
        isNaN(amount) ||
        amount <= 0
    ) {

        alert(
            "Please enter a valid amount."
        );

        return;

    }


    try {

        const response =
            await fetch(
                API_URL +
                "/api/customer/transfer",
                {
                    method: "POST",

                    headers: {
                        "Content-Type":
                            "application/json"
                    },

                    body: JSON.stringify({

                        senderId:
                            Number(customerId),

                        receiverId:
                            Number(receiverId),

                        amount:
                            amount

                    })

                }
            );


        const data =
            await response.json();


        console.log(
            "Transfer Response:",
            data
        );


        if (
            response.ok &&
            data.success !== false
        ) {

            alert(
                "₹" +
                amount +
                " transferred successfully."
            );


            refreshCustomer();

        }
        else {

            alert(
                data.message ||
                "Transfer failed."
            );

        }

    }
    catch (error) {

        console.error(
            "Transfer error:",
            error
        );


        alert(
            "Server error. Please check Java backend."
        );

    }

}


// =====================================================
// ML PREDICTION
// =====================================================

async function predictFutureBalance() {

    const balance =
        Number(
            document.getElementById(
                "mlBalance"
            ).value
        );


    const transactions =
        Number(
            document.getElementById(
                "mlTransactions"
            ).value
        );


    const deposits =
        Number(
            document.getElementById(
                "mlDeposits"
            ).value
        );


    const withdrawals =
        Number(
            document.getElementById(
                "mlWithdrawals"
            ).value
        );


    const monthlyIncome =
        Number(
            document.getElementById(
                "mlIncome"
            ).value
        );


    const result =
        document.getElementById(
            "mlResult"
        );


    const button =
        document.getElementById(
            "mlButton"
        );


    // =================================================
    // VALIDATION
    // =================================================

    if (
        isNaN(balance) ||
        isNaN(transactions) ||
        isNaN(deposits) ||
        isNaN(withdrawals) ||
        isNaN(monthlyIncome)
    ) {

        result.innerHTML =
            "Please enter all ML values.";

        return;

    }


    if (
        balance < 0 ||
        transactions < 0 ||
        deposits < 0 ||
        withdrawals < 0 ||
        monthlyIncome < 0
    ) {

        result.innerHTML =
            "Values cannot be negative.";

        return;

    }


    // =================================================
    // LOADING
    // =================================================

    if (button) {

        button.disabled =
            true;

        button.innerHTML = `
            <i class="fa-solid fa-spinner fa-spin"></i>
            Predicting...
        `;

    }


    result.innerHTML =
        "AI is analyzing your account...";


    try {

        const response =
            await fetch(
                ML_API_URL +
                "/predict",
                {
                    method: "POST",

                    headers: {
                        "Content-Type":
                            "application/json"
                    },

                    body: JSON.stringify({

                        balance:
                            balance,

                        transactions:
                            transactions,

                        deposits:
                            deposits,

                        withdrawals:
                            withdrawals,

                        monthly_income:
                            monthlyIncome

                    })

                }
            );


        const data =
            await response.json();


        console.log(
            "ML Response:",
            data
        );


        if (
            !response.ok ||
            data.success !== true
        ) {

            throw new Error(
                data.message ||
                "Prediction failed"
            );

        }


        const predicted =
            Number(
                data.predictedFutureBalance
            );


        result.innerHTML = `

            <i class="fa-solid fa-chart-line"></i>

            Predicted Future Balance:

            <strong>
                ₹${predicted.toLocaleString(
                    "en-IN",
                    {
                        minimumFractionDigits: 2,
                        maximumFractionDigits: 2
                    }
                )}
            </strong>

        `;


    }
    catch (error) {

        console.error(
            "ML Prediction Error:",
            error
        );


        result.innerHTML = `
            <i class="fa-solid fa-triangle-exclamation"></i>

            Unable to connect to ML API.

            <br>

            <small>
                Make sure Python ML API is running
                on port 5000.
            </small>
        `;

    }
    finally {

        if (button) {

            button.disabled =
                false;

            button.innerHTML = `
                <i class="fa-solid fa-brain"></i>
                Predict Future Balance
            `;

        }

    }

}


// =====================================================
// REFRESH
// =====================================================

function refreshCustomer() {

    loadCustomerData();

    loadTransactions();

}


// =====================================================
// LOGOUT
// =====================================================

function logout() {

    localStorage.removeItem(
        "customerId"
    );

    localStorage.removeItem(
        "customerUsername"
    );

    localStorage.removeItem(
        "smartbank_customer"
    );

    localStorage.removeItem(
        "customer"
    );

    localStorage.removeItem(
        "customerData"
    );


    window.location.href =
        "customer-login.html";

}