async function predictFutureBalance() {

    const balance =
        Number(document.getElementById("mlBalance").value);

    const transactions =
        Number(document.getElementById("mlTransactions").value);

    const deposits =
        Number(document.getElementById("mlDeposits").value);

    const withdrawals =
        Number(document.getElementById("mlWithdrawals").value);

    const monthly_income =
        Number(document.getElementById("mlIncome").value);


    if (
        !balance ||
        !transactions ||
        !deposits ||
        !withdrawals ||
        !monthly_income
    ) {

        document.getElementById("mlResult").innerHTML =
            "Please enter all financial details.";

        return;
    }


    try {

        const response = await fetch(
            "http://localhost:5000/predict",
            {
                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({

                    balance: balance,

                    transactions: transactions,

                    deposits: deposits,

                    withdrawals: withdrawals,

                    monthly_income: monthly_income

                })
            }
        );


        const data = await response.json();


        if (data.success) {

            document.getElementById("mlResult").innerHTML =
                `
                <h3>AI Prediction</h3>

                <p>
                    Predicted Future Balance:
                    <strong>₹${data.predictedFutureBalance}</strong>
                </p>
                `;

        } else {

            document.getElementById("mlResult").innerHTML =
                "Prediction failed.";

        }

    } catch (error) {

        console.error(error);

        document.getElementById("mlResult").innerHTML =
            "ML Server is not running.";
    }
}