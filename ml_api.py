from fastapi import FastAPI
from pydantic import BaseModel
import pandas as pd
import joblib


# =========================================
# SMARTBANK ML API
# =========================================

app = FastAPI(
    title="SmartBank ML API",
    description="Machine Learning API for SmartBank",
    version="1.0"
)


# =========================================
# LOAD MODEL
# =========================================

model = joblib.load("banking_model.pkl")


# =========================================
# REQUEST DATA
# =========================================

class PredictionRequest(BaseModel):

    balance: float
    transactions: int
    deposits: int
    withdrawals: int
    monthly_income: float


# =========================================
# HOME API
# =========================================

@app.get("/")
def home():

    return {
        "success": True,
        "message": "SmartBank ML API is running"
    }


# =========================================
# HEALTH API
# =========================================

@app.get("/health")
def health():

    return {
        "success": True,
        "model_loaded": True,
        "service": "SmartBank ML"
    }


# =========================================
# PREDICTION API
# =========================================

@app.post("/predict")
def predict(data: PredictionRequest):

    input_data = pd.DataFrame({

        "balance": [data.balance],

        "transactions": [data.transactions],

        "deposits": [data.deposits],

        "withdrawals": [data.withdrawals],

        "monthly_income": [data.monthly_income]

    })


    prediction = model.predict(input_data)[0]


    return {

        "success": True,

        "predictedFutureBalance":
            round(float(prediction), 2)

    }