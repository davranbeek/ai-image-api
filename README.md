# 🎨 AI Image API

Matndan rasm yaratuvchi REST API. Prompt yuborasiz — [HuggingFace Inference](https://huggingface.co/docs/inference-providers) orqali
**FLUX.1-schnell** modeli rasm chizadi, natija PostgreSQL'ga saqlanadi va API orqali qaytariladi.

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15+-336791?logo=postgresql&logoColor=white)
![HuggingFace](https://img.shields.io/badge/HuggingFace-FLUX.1-FFD21E?logo=huggingface&logoColor=black)

## ✨ Imkoniyatlar

- Prompt bo'yicha rasm yaratish (5 xil o'lcham: `1:1`, `16:9`, `9:16`, `3:4`, `4:3`)
- Har bir so'rov holati saqlanadi: `PENDING` → `SUCCESS` / `FAILED` (xato matni bilan)
- Rasmni to'g'ridan-to'g'ri brauzerda ko'rish (`/view` → `image/png`)
- Sahifalash, saralash va prompt bo'yicha qidiruv
- Swagger UI, validatsiya va yagona xato formati

## 🧱 Arxitektura

```
Client ──► ImageController ──► ImageService ──► HuggingFaceClient ──► HF Inference API
                                    │
                                    └──► ImageRepository (JPA) ──► PostgreSQL
```

| Qatlam | Fayl |
|---|---|
| REST | `controller/ImageController.java` |
| Biznes logika | `service/impl/ImageServiceImpl.java` |
| Tashqi API | `client/HuggingFaceClient.java` |
| DTO ↔ Entity | `mapper/ImageMapper.java` (MapStruct) |
| Xatolar | `exception/GlobalExceptionHandler.java` |

## 🚀 Ishga tushirish

**Talablar:** JDK 17–21, PostgreSQL, [HuggingFace token](https://huggingface.co/settings/tokens).

```bash
git clone https://github.com/davranbeek/ai-image-api.git
cd ai-image-api
cp .env.example .env      # HF token va DB parolini yozing
```

Bazani va jadvalni yarating:

```sql
CREATE DATABASE nano_banana;

CREATE TABLE generated_images (
    id            BIGSERIAL PRIMARY KEY,
    prompt        VARCHAR(1000) NOT NULL,
    aspect_ratio  VARCHAR(10)   NOT NULL,
    sample_count  INTEGER       NOT NULL,
    image_data    TEXT,
    file_path     VARCHAR(500),
    status        VARCHAR(20)   NOT NULL,
    error_message TEXT,
    created_at    TIMESTAMP,
    updated_at    TIMESTAMP
);
```

> Yoki `.env` ga `DDL_AUTO=update` qo'shing — jadval avtomatik yaratiladi.

```bash
./gradlew bootRun
```

- API: `http://localhost:9091`
- Swagger UI: `http://localhost:9091/swagger-ui/index.html`

### Muhit o'zgaruvchilari

| O'zgaruvchi | Majburiy | Default |
|---|---|---|
| `HF` | ✅ | — |
| `DB_PASSWORD` | ✅ | — |
| `DB_URL` | | `jdbc:postgresql://localhost:5432/nano_banana` |
| `DB_USERNAME` | | `postgres` |
| `HF_MODEL` | | `black-forest-labs/FLUX.1-schnell` |
| `PORT` | | `9091` |
| `DDL_AUTO` | | `none` |
| `SHOW_SQL` | | `false` |

## 📡 API

| Metod | Endpoint | Tavsif |
|---|---|---|
| `POST` | `/api/v1/images/generate` | Rasm yaratish |
| `GET` | `/api/v1/images/{id}` | Bitta yozuv |
| `GET` | `/api/v1/images/{id}/view` | Rasmning o'zi (PNG) |
| `GET` | `/api/v1/images?page=0&size=10&sort=createdAt,desc` | Hammasi, sahifalab |
| `GET` | `/api/v1/images/search?keyword=sunset` | Prompt bo'yicha qidiruv |
| `GET` | `/api/v1/images/recent` | So'nggi 10 ta muvaffaqiyatli rasm |
| `DELETE` | `/api/v1/images/{id}` | O'chirish |

**Misol:**

```bash
curl -X POST http://localhost:9091/api/v1/images/generate \
  -H "Content-Type: application/json" \
  -d '{"prompt": "A lone astronaut on Mars, cinematic, 8k", "aspectRatio": "16:9"}'
```

```json
{
  "id": 1,
  "prompt": "A lone astronaut on Mars, cinematic, 8k",
  "aspectRatio": "16:9",
  "sampleCount": 1,
  "imageData": "iVBORw0KGgo...",
  "status": "SUCCESS",
  "createdAt": "2026-05-06 10:30:00"
}
```

Keyin rasmni brauzerda oching: `http://localhost:9091/api/v1/images/1/view`

### Xato kodlari

| Kod | Sabab |
|---|---|
| `400` | Validatsiya xatosi (`fieldErrors` ichida tafsilot) |
| `401` | HuggingFace token noto'g'ri |
| `404` | Rasm topilmadi yoki yaratilmagan |
| `503` | Model yuklanmoqda — 20 soniyadan keyin qayta urining |
| `504` | HuggingFace 120 soniyada javob bermadi |

## 🧪 Testlar

```bash
./gradlew test
```

## 📄 Litsenziya

MIT
