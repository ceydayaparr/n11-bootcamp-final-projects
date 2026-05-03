# 🛒 E-Commerce Microservices - Bootcamp Bitirme Projesi

[![Backend CI](https://github.com/<USER>/<REPO>/actions/workflows/backend-ci.yml/badge.svg)](https://github.com/<USER>/<REPO>/actions/workflows/backend-ci.yml)
[![Docker Build](https://github.com/<USER>/<REPO>/actions/workflows/docker-build.yml/badge.svg)](https://github.com/<USER>/<REPO>/actions/workflows/docker-build.yml)
[![Frontend CI](https://github.com/<USER>/<REPO>/actions/workflows/frontend-ci.yml/badge.svg)](https://github.com/<USER>/<REPO>/actions/workflows/frontend-ci.yml)

Mikroservis mimarisi ile geliştirilmiş, **Saga Choreography Pattern** uygulayan
e-ticaret sistemi. JWT auth, RabbitMQ event-driven mesajlaşma, Iyzico ödeme
entegrasyonu (Strategy pattern), React frontend + Spring Boot backend.

## 🎯 Proje Özellikleri

### Backend
- ✅ **8 Mikroservis** + 1 Discovery Server
- ✅ **Saga Choreography Pattern** (RabbitMQ event-driven)
- ✅ **Compensation Pattern** (rollback için stock release)
- ✅ **JWT Authentication & Authorization**
- ✅ **Strategy Pattern** (Mock + Iyzico ödeme provider'ları)
- ✅ **Pagination + Filtering + Search**
- ✅ **Feign Client** (servisler arası senkron çağrı)
- ✅ **Spring Cloud Config** (centralized config)
- ✅ **Eureka** (service discovery)
- ✅ **API Gateway** (routing + CORS)
- ✅ **PostgreSQL** (DB-per-service pattern, 6 ayrı DB)
- ✅ **Swagger/OpenAPI 3** (her servise dokümantasyon)
- ✅ **Logback** (rolling file appender, error/info ayrı)
- ✅ **Docker + Jib** (Dockerfile-less image)
- ✅ **DLX/DLQ** (Dead Letter Queue, failure handling)
- ✅ **Optimistic Locking** (race condition için @Version)

### Frontend
- ✅ React 18 + TypeScript + Vite
- ✅ Tailwind CSS
- ✅ React Router v6
- ✅ Zustand (state management)
- ✅ Axios (interceptor ile JWT auto-inject)
- ✅ React Hook Form + Zod (form validation)
- ✅ React Hot Toast (notifications)
- ✅ **Saga Canlı Takip** (2sn polling)
- ✅ Image fallback + lazy loading
- ✅ Responsive design

### DevOps
- ✅ GitHub Actions CI/CD (3 workflow: backend, frontend, docker)
- ✅ Dependabot (Maven + GitHub Actions auto-update)
- ✅ Docker Compose (infra + full stack)

## 🏗️ Mimari

```
                          ┌──────────────────┐
                          │   API Gateway    │ :8763
                          │   (WebFlux)      │
                          └────────┬─────────┘
                                   │
        ┌──────────────┬───────────┼──────────────┬─────────────┐
        ▼              ▼           ▼              ▼             ▼
   ┌────────┐    ┌─────────┐  ┌──────────┐  ┌──────────┐  ┌────────┐
   │  User  │    │ Product │  │  Order   │◄─│ Payment  │  │  Cart  │
   │  :8766 │    │  :8768  │  │  :8767   │  │  :8770   │  │  :8771 │
   └────┬───┘    └─────────┘  └────┬─────┘  └──────────┘  └────┬───┘
        │                          │                            │
        │                     [RabbitMQ]                        │
        │                          │                            │
        │                    ┌─────▼──────┐                     │
        │                    │   Stock    │ :8769               │
        │                    │  Service   │                     │
        │                    └────────────┘                     │
        │                                                       │
        └────────────────[ Eureka :8761 ]──────────────────────┘
                                  │
                          [ Config :8762 ]
                                  │
                          [ PostgreSQL :5433 ]
```

## 🔄 Saga Akışı

**Happy Path** (COMPLETED):
```
Order CREATED ──► [event: stock.reserve.requested] ──► Stock RESERVED
                                                              │
                          [event: stock.reserved] ◄───────────┘
                                  │
                                  ▼
                          Payment CHARGE (Feign)
                                  │
                       ┌──────────┴──────────┐
                       ▼ SUCCESS             ▼ FAIL
                Stock COMMIT          Stock RELEASE (compensation)
                       │                     │
                       ▼                     ▼
                Order COMPLETED       Order PAYMENT_FAILED
```

**Erken Red** (STOCK_REJECTED):
```
Order CREATED ──► Stock REJECTED (insufficient stock)
                       │
                       ▼
              Order STOCK_REJECTED
              (Payment hiç çağrılmadı - early reject)
```

## 🚀 Hızlı Başlangıç

### Önkoşullar
- Java 21+ (Temurin)
- Maven 3.9+
- Docker + Docker Compose
- Node.js 20+ (frontend için)
- 8 GB RAM

### 1. Infrastructure başlat
```bash
cd ecommerce-backend
docker-compose up -d
# postgres :5433 + rabbitmq :5672/15672 ayağa kalkar
```

### 2. Servisleri başlat (IntelliJ Compound Run önerilen)

Sırayla 8 terminal:
```bash
cd discovery-server && mvn spring-boot:run    # 8761
cd config-server && mvn spring-boot:run        # 8762
cd api-gateway && mvn spring-boot:run          # 8763
cd user-service && mvn spring-boot:run         # 8766
cd order-service && mvn spring-boot:run        # 8767
cd product-service && mvn spring-boot:run      # 8768
cd stock-service && mvn spring-boot:run        # 8769
cd payment-service && mvn spring-boot:run      # 8770
cd shopping-cart-service && mvn spring-boot:run # 8771
```

VEYA IntelliJ'de:
- Run → Edit Configurations → "+" → Compound → "All Services"
- 8 Spring Boot config ekle, save, tek tıkla başlat

### 3. Frontend başlat
```bash
cd ../ecommerce-frontend
npm install
npm run dev
# http://localhost:5173
```

### 4. Doğrulama
```bash
# Eureka: 8 servis görmeli
curl http://localhost:8761/eureka/apps -H "Accept: application/json" \
  | grep -o '"name":"[A-Z][^"]*"' | sort -u

# 18 ürün dönmeli
curl 'http://localhost:8763/api/products?size=20'

# 18 stok kaydı
curl http://localhost:8763/api/stocks
```

### 5. Browser tabları
- http://localhost:5173 — Frontend
- http://localhost:8761 — Eureka
- http://localhost:15672 — RabbitMQ (guest/guest)
- http://localhost:8763/swagger-ui.html — Swagger

## 📡 API Endpoints

### Auth
- `POST /api/auth/signup` - Kayıt
- `POST /api/auth/login` - Giriş (JWT döner)

### Products
- `GET /api/products?page=0&size=12&sort=price,asc` - Liste + pagination
- `GET /api/products?category=ELECTRONICS` - Kategori filtresi
- `GET /api/products?search=apple` - Arama (name + description + brand)
- `GET /api/products/{id}` - Detay

### Cart
- `POST /api/carts/items` - Sepete ekle
- `GET /api/carts?username=xxx` - Sepet
- `PUT /api/carts/items/{productId}` - Qty güncelle
- `DELETE /api/carts/items/{productId}` - Sil
- `POST /api/carts/checkout` - Ödeme + sipariş (saga başlatır)

### Orders
- `POST /api/orders` - Direkt sipariş (saga başlatır)
- `GET /api/orders?username=xxx` - Sipariş geçmişi
- `GET /api/orders/{id}` - Detay (saga durumu canlı)

### Payments
- `GET /api/payments/provider` - Aktif provider (mock/iyzico)

### Stocks
- `GET /api/stocks` - Tüm stoklar
- `GET /api/stocks/{productId}` - Belirli ürün

## 🧪 Test

```bash
# Tüm servislerde test
for s in product-service order-service user-service; do
  cd $s && mvn test && cd ..
done

# Toplam ~14 unit test (Mockito + JUnit 5 + AssertJ)
# H2 in-memory DB ile integration testler
```

## 📝 Test Kartları

**Mock Provider** (default):
- `5528790000000008` ✅ SUCCESS (son hane 8)
- `4111111111111114` ❌ FAIL (son hane 4)

**Iyzico Sandbox** (PAYMENT_PROVIDER=iyzico):
```bash
PAYMENT_PROVIDER=iyzico \
IYZICO_API_KEY=sandbox-... \
IYZICO_SECRET_KEY=sandbox-... \
mvn spring-boot:run
```
- `5528790000000008` ✅ Halkbank Mastercard
- `4111111111111129` ❌ Insufficient Funds

CVC: `123`, Expiry: `12/2030`

## 🐳 Docker Deploy

```bash
# Jib ile tüm servisleri build et
for s in discovery-server config-server api-gateway user-service \
         product-service stock-service order-service payment-service \
         shopping-cart-service; do
  cd $s && mvn compile jib:dockerBuild -DskipTests && cd ..
done

# Tüm stack'i başlat
docker-compose -f docker-compose.full.yml up -d
```

## 📚 Tasarım Desenleri

| Pattern | Yer | Amaç |
|---------|-----|------|
| **Saga Choreography** | Order ↔ Stock ↔ Payment | Distributed transaction |
| **Compensation** | Stock release on payment fail | Rollback |
| **Strategy** | PaymentProvider | Mock vs Iyzico geçişi |
| **Repository** | Tüm servisler | Data access abstraction |
| **DTO** | Tüm controller'lar | Decouple entity from API |
| **Builder** | Lombok @Builder | Object construction |
| **Singleton** | Spring Beans | DI |
| **Observer** | RabbitMQ Events | Event-driven mesajlaşma |
| **Circuit Breaker** | Feign Client | Fault tolerance (config'de) |

## 📂 Dizin Yapısı

```
ecommerce-backend/
├── discovery-server/          # Eureka :8761
├── config-server/             # Spring Cloud Config :8762
├── api-gateway/               # WebFlux Gateway :8763
├── user-service/              # Auth + JWT :8766
├── product-service/           # Ürün katalog :8768
├── stock-service/             # Envanter + saga :8769
├── order-service/             # Sipariş + saga orchestration :8767
├── payment-service/           # Ödeme (mock/iyzico) :8770
├── shopping-cart-service/     # Sepet :8771
├── postman/                   # Postman koleksiyonu
├── docker-compose.yml         # Sadece infra (postgres + rabbit)
├── docker-compose.full.yml    # Infra + 9 servis
├── JURY-DEMO.md              # Jüri sunum kılavuzu
└── .github/workflows/         # CI/CD pipelines
    ├── backend-ci.yml
    ├── docker-build.yml
    └── frontend-ci.yml

ecommerce-frontend/
├── src/
│   ├── api/         # Axios + tipli endpoint wrapper'lar
│   ├── store/       # Zustand stores
│   ├── components/  # Reusable UI components
│   ├── pages/       # 8 page (Home, ProductDetail, Login, ...)
│   └── lib/         # Utils
├── public/
└── package.json
```

## 🎬 Sunum / Demo

Detaylı sunum akışı için: [JURY-DEMO.md](./JURY-DEMO.md)

## 👤 Author
Bootcamp Bitirme Projesi - 2026

## 📄 License
MIT