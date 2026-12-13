import pandas as pd
from sklearn.model_selection import train_test_split
from sklearn.ensemble import RandomForestRegressor
from sklearn.metrics import mean_absolute_error
import joblib

print("Starting SmartBank ML Training...")

data = {
    "balance": [5000,10000,15000,20000,25000,30000,40000,50000,60000,80000,100000,120000,150000,200000,250000],
    "transactions": [5,8,10,15,18,20,25,30,35,40,45,50,55,60,70],
    "deposits": [2,3,5,6,7,8,10,12,14,16,18,20,22,25,30],
    "withdrawals": [1,2,2,3,4,5,6,7,8,10,12,13,15,18,20],
    "monthly_income": [10000,12000,15000,18000,20000,25000,30000,35000,40000,45000,50000,60000,70000,80000,100000],
    "future_balance": [5500,11000,16500,22000,27500,33000,44000,55000,66000,88000,110000,132000,165000,220000,275000]
}

df = pd.DataFrame(data)

df.to_csv("dataset.csv", index=False)

X = df[
    ["balance", "transactions", "deposits", "withdrawals", "monthly_income"]
]

y = df["future_balance"]

X_train, X_test, y_train, y_test = train_test_split(
    X,
    y,
    test_size=0.2,
    random_state=42
)

model = RandomForestRegressor(
    n_estimators=100,
    random_state=42
)

model.fit(X_train, y_train)

predictions = model.predict(X_test)

mae = mean_absolute_error(y_test, predictions)

print("Model training completed.")
print("Mean Absolute Error:", mae)

joblib.dump(model, "banking_model.pkl")

print("Model saved successfully.")
print("SmartBank ML model is ready!")
