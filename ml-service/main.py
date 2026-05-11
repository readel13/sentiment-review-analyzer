"""
ML Service — Sentiment Analysis Microservice (Python + HuggingFace).
Uses a pre-trained multilingual BERT model to classify review text
into positive / neutral / negative.
"""

import os
from contextlib import asynccontextmanager

from fastapi import FastAPI
from pydantic import BaseModel
from transformers import pipeline


# ─── Schemas ───────────────────────────────────────────────────────────────────

class SentimentRequest(BaseModel):
    text: str


class SentimentResponse(BaseModel):
    label: str        # "positive", "neutral", "negative"
    score: float      # confidence 0..1
    rawLabel: str     # original model label (e.g. "5 stars")


# ─── Model ─────────────────────────────────────────────────────────────────────

MODEL_NAME = os.getenv("MODEL_NAME", "nlptown/bert-base-multilingual-uncased-sentiment")
sentiment_pipeline = None


@asynccontextmanager
async def lifespan(app: FastAPI):
    global sentiment_pipeline
    print(f"Loading model: {MODEL_NAME}")
    sentiment_pipeline = pipeline(
        "sentiment-analysis",
        model=MODEL_NAME,
        tokenizer=MODEL_NAME,
        truncation=True,
        max_length=512,
    )
    print("Model loaded successfully!")
    yield
    print("Shutting down ML service.")


# ─── App ───────────────────────────────────────────────────────────────────────

app = FastAPI(title="Sentiment ML Service", version="1.0.0", lifespan=lifespan)


def _map_star_label(label: str) -> str:
    """
    nlptown model returns '1 star'..'5 stars'.
    1-2 stars -> negative, 3 stars -> neutral, 4-5 stars -> positive
    """
    stars = int(label.split()[0])
    if stars <= 2:
        return "negative"
    elif stars == 3:
        return "neutral"
    else:
        return "positive"


@app.post("/predict", response_model=SentimentResponse)
async def predict_sentiment(request: SentimentRequest):
    result = sentiment_pipeline(request.text)[0]
    raw_label = result["label"]
    return SentimentResponse(
        label=_map_star_label(raw_label),
        score=round(result["score"], 4),
        rawLabel=raw_label,
    )


@app.get("/actuator/health")
async def health():
    """Health check endpoint (Spring Boot compatible path)."""
    return {"status": "UP"}


@app.get("/health")
async def health_simple():
    return {"status": "ok", "model": MODEL_NAME}
