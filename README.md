# E-commerce Review Sentiment Analyzer (Java Edition)

Платформа аналізу тональності відгуків покупців для e-commerce.  
Повністю на Java стеці з MySQL.

## Архітектура

```
┌─────────────┐     ┌──────────────────┐     ┌─────────────────────┐
│  Frontend   │────▶│     Backend      │────▶│     ML Service      │
│  (nginx)    │     │ (Spring Boot 3)  │     │ (Spring Boot + DJL) │
│  :3000      │     │  :8080           │     │  :8081              │
└─────────────┘     └────────┬─────────┘     └─────────────────────┘
                             │
                      ┌──────▼───────┐
                      │   MySQL 8    │
                      ��   :3306      │
                      └──────────────┘
```

## Технологічний стек

| Компонент    | Технологія                                      |
|-------------|------------------------------------------------|
| Backend     | Java 17, Spring Boot 3.2, Spring Data JPA, WebFlux |
| ML Service  | Java 17, Spring Boot 3.2, DJL (Deep Java Library), PyTorch, BERT |
| Database    | MySQL 8.0                                       |
| Frontend    | HTML5, Vanilla JS, Chart.js                     |
| API Docs    | SpringDoc OpenAPI (Swagger UI)                  |
| Infra       | Docker, Docker Compose                          |

## Швидкий старт

### 1. ��апуск всіх сервісів
```bash
docker-compose up --build
```

> ⚠️ Перший запуск ML-сервісу може зайняти 2-5 хвилин — він завантажує BERT модель (~700MB).

### 2. Завантаження тестових даних
```bash
chmod +x seed_data.sh
./seed_data.sh
```

### 3. Використання
- **Dashboard:** http://localhost:3000
- **Backend Swagger UI:** http://localhost:8080/swagger-ui.html
- **ML Service Health:** http://localhost:8081/actuator/health

## API Endpoints

### Products
| Method | URL                    | Опис              |
|--------|------------------------|-------------------|
| POST   | /api/v1/products       | Створити товар    |
| GET    | /api/v1/products       | Список товарів    |
| GET    | /api/v1/products/{id}  | Товар за ID       |

### Reviews
| Method | URL                                          | Опис                    |
|--------|----------------------------------------------|-------------------------|
| POST   | /api/v1/reviews                              | Додати відгук + аналіз |
| GET    | /api/v1/reviews?productId=1&sentiment=negative | Фільтрація відгуків   |
| GET    | /api/v1/reviews/{id}                         | Відгук за ID            |

### Analytics
| Method | URL                                | Опис                        |
|--------|------------------------------------|-----------------------------|
| GET    | /api/v1/analytics/sentiment        | Статистика по всіх товарах  |
| GET    | /api/v1/analytics/sentiment/{id}   | Статистика конкретного товару|

## ML Model

Використовується модель `nlptown/bert-base-multilingual-uncased-sentiment` через DJL (Deep Java Library).  
Модель підтримує 6 мов: англійську, голландську, німецьку, французьку, іспанську та італійську.  
Класифікує текст за шкалою 1-5 зірок, яка маппиться:
- 1-2 зірки → **negative**
- 3 зірки → **neutral**  
- 4-5 зірок → **positive**

## Структура проєкту

```
sentiment-platform-java/
├── docker-compose.yml
├── seed_data.sh
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/sentiment/
│       ├── BackendApplication.java
│       ├── config/
│       ├── controller/
│       ├── dto/
│       ├── model/
│       ├── repository/
│       └── service/
├── ml-service/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/sentiment/ml/
│       ├── MlServiceApplication.java
│       ├── config/
│       ├── controller/
│       ├── dto/
│       └── service/
└── frontend/
    ├── Dockerfile
    └── index.html
```
