import pandas as pd
import joblib

print("================================")
print("     SmartBank ML Prediction")
print("================================")

# Load trained model
model = joblib.load("banking_model.pkl")

# Customer data
data = pd.DataFrame({
    "balance": [12000],
    "transactions": [8],
    "deposits": [3],
    "withdrawals": [2],
    "monthly_income": [15000]
})

# Make prediction
prediction = model.predict(data)

print()
print("Customer Financial Data")
print("-----------------------")
print("Balance          :", data["balance"].iloc[0])
print("Transactions     :", data["transactions"].iloc[0])
print("Deposits         :", data["deposits"].iloc[0])
print("Withdrawals      :", data["withdrawals"].iloc[0])
print("Monthly Income   :", data["monthly_income"].iloc[0])

print()
print("Predicted Future Balance:",
      round(prediction[0], 2))

print()
print("SmartBank ML prediction completed!")