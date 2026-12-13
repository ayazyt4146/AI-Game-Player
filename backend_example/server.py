import os
from typing import Optional
import requests
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

app = FastAPI(title="AI Game Player API", version="1.0.0")
app.add_middleware(CORSMiddleware, allow_origins=["*"], allow_credentials=False, allow_methods=["GET","POST"], allow_headers=["*"])

class ChatRequest(BaseModel):
    message: str = Field(min_length=1, max_length=6000)
    game_url: Optional[str] = Field(default="", max_length=2000)

@app.get("/health")
def health():
    return {"status":"ok","service":"AI Game Player API","groq_configured":bool(os.getenv("GROQ_API_KEY"))}

@app.post("/chat")
def chat(payload: ChatRequest):
    key=os.getenv("GROQ_API_KEY")
    if not key:
        raise HTTPException(status_code=503,detail="Sunucuda GROQ_API_KEY ayarlanmamış.")
    model=os.getenv("GROQ_MODEL","llama-3.3-70b-versatile")
    context=payload.game_url.strip() or "Kullanıcı oyun bağlantısı eklemedi."
    messages=[
        {"role":"system","content":"Sen AI Game Player adlı Türkçe oyun yardımcısısın. Uygulanabilir ve dürüst taktikler ver. Bilmediğin ayrıntıları uydurma; emin değilsen bunu söyle ve kullanıcıdan ekran görüntüsü veya ayrıntı iste. Oyun bağlantısı yalnızca bağlamdır; bağlantıyı açtığını, videoyu izlediğini veya ekranı gördüğünü iddia etme. Hile, anti-cheat atlatma veya hesap güvenliğini tehlikeye atan yöntem önerme. Türkçe yanıt ver."},
        {"role":"user","content":f"Oyun bağlantısı/bağlamı: {context}\n\nKullanıcının mesajı: {payload.message}"}
    ]
    try:
        response=requests.post("https://api.groq.com/openai/v1/chat/completions",headers={"Authorization":f"Bearer {key}","Content-Type":"application/json"},json={"model":model,"messages":messages,"temperature":0.6,"max_tokens":900},timeout=45)
        if response.status_code>=400:
            raise HTTPException(status_code=502,detail=f"Groq API hatası ({response.status_code}): {response.text[:1200]}")
        return {"reply":response.json()["choices"][0]["message"]["content"],"model":model}
    except requests.RequestException as exc:
        raise HTTPException(status_code=502,detail=f"Groq bağlantı hatası: {exc}")
    except (KeyError,IndexError,ValueError):
        raise HTTPException(status_code=502,detail="Groq yanıtı beklenen biçimde değil.")
