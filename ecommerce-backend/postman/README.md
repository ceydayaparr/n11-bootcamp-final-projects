# Postman Collection - E-Commerce Backend

## İçe Aktarma

1. Postman'i aç
2. **Import** butonuna tıkla → **File** seç:
   - `ecommerce-backend.postman_collection.json`
   - `ecommerce-backend.postman_environment.json`
3. Sağ üst köşeden environment olarak **"ecommerce-backend-local"** seç

## Ön Koşul

Postman testlerinden önce şu servisler ayakta olmalı:

| Servis           | Port | Kontrol |
|------------------|------|---------|
| discovery-server | 8761 | http://localhost:8761 |
| config-server    | 8762 | http://localhost:8762/actuator/health |
| api-gateway      | 8763 | — |
| user-service     | 8766 | — |
| order-service    | 8767 | — |
| product-service  | 8768 | — |
| stock-service    | 8769 | — |
| payment-service  | 8770 | — |

Eureka'da 8 servis UP görünmeli → http://localhost:8761

## Environment Değişkenleri

| Değişken         | Açıklama                                    | Nasıl Set Edilir          |
|------------------|---------------------------------------------|---------------------------|
| `baseUrl`        | `http://localhost:8763` (api-gateway)       | Sabit, değiştirme         |
| `authToken`      | JWT token                                   | Auth/Login test script'i  |
| `currentUsername`| Login olan kullanıcı adı                    | Auth/Login test script'i  |
| `lastOrderId`    | Son oluşturulan sipariş ID'si               | Create Order test script'i|

## Demo Senaryoları (Jüri İçin Adım Adım)

---

### Senaryo 1: Happy Path (Saga COMPLETED) ⭐

**Göstermek istediğimiz:** Baştan sona başarılı sipariş akışı.

1. **Auth → Signup** çalıştır → 201 Created
2. **Auth → Login** çalıştır → `authToken` otomatik set olur
3. **Stocks → Get Stock By Product ID** (URL'de `/1` → `/2` yap) → `availableQuantity: 30`
4. **Orders → 🟢 Create Order - HAPPY PATH** çalıştır
   - Response: `"status": "CREATED"` — async saga başladı
5. **5 saniye bekle** (RabbitMQ → Stock → Payment → Order)
6. **Orders → Get Order By ID** çalıştır
   - Beklenen: `"status": "COMPLETED"`
7. **Stocks → Get Stock By Product ID** (productId=2) tekrar çalıştır
   - Beklenen: `availableQuantity: 29`, `reservedQuantity: 0`
8. **Payments → Get Payments by Order** çalıştır
   - Beklenen: `"status": "SUCCESS"`, `transactionId: "MOCK-xxxx"`

**Saga zinciri:**
```
Order (CREATED)
  → [RabbitMQ] StockReserveRequestedEvent
    → Stock (reserve) → [RabbitMQ] StockReservedEvent
      → Order (STOCK_RESERVED) → [Feign] PaymentService.charge()
        → Payment (SUCCESS) → [Feign] StockService.commit()
          → Order (COMPLETED)
```

---

### Senaryo 2: Compensation (Saga PAYMENT_FAILED) 🔴

**Göstermek istediğimiz:** Ödeme başarısız olunca stok geri bırakılıyor.

1. **Stocks → Get Stock By Product ID** (URL'de id=3 yap) → `availableQuantity` değerini not et
2. **Orders → 🔴 Create Order - PAYMENT FAILS** çalıştır
   - Kart son hanesi `4` → mock FAIL
3. **5 saniye bekle**
4. **Orders → Get Order By ID** çalıştır
   - Beklenen: `"status": "PAYMENT_FAILED"`, `failureReason: "Mock payment rejected..."`
5. **Stocks → Get Stock By Product ID** (id=3) tekrar çalıştır
   - Beklenen: `availableQuantity` **değişmedi** — compensation çalıştı, stok geri döndü

**Saga zinciri:**
```
Order (CREATED)
  → [RabbitMQ] StockReserveRequestedEvent
    → Stock (reserve) → [RabbitMQ] StockReservedEvent
      → Order (STOCK_RESERVED) → [Feign] PaymentService.charge()
        → Payment (FAILED) → [Feign] StockService.release()  ← compensation!
          → Order (PAYMENT_FAILED)
```

---

### Senaryo 3: Stock Reject (Saga STOCK_REJECTED) 🟠

**Göstermek istediğimiz:** Stok yetersizse payment hiç çağrılmıyor.

1. **Orders → 🟠 Create Order - STOCK INSUFFICIENT** çalıştır
   - 9999 adet isteniyor, stokta o kadar yok
2. **3 saniye bekle**
3. **Orders → Get Order By ID** çalıştır
   - Beklenen: `"status": "STOCK_REJECTED"`
4. **Payments → Get All Payments** çalıştır → bu sipariş için kayıt yok

**Saga zinciri:**
```
Order (CREATED)
  → [RabbitMQ] StockReserveRequestedEvent
    → Stock (insufficient) → [RabbitMQ] StockRejectedEvent
      → Order (STOCK_REJECTED) ← payment hiç çağrılmadı
```

---

### Senaryo 4: Strategy Pattern - Provider Değişikliği 🔄

1. **Payments → Get Current Provider** → `{"provider":"mock"}`
2. payment-service'i durdur (`Ctrl+C`)
3. Iyzico hesabı varsa şu env variable'larla başlat:
   ```bash
   PAYMENT_PROVIDER=iyzico \
   IYZICO_API_KEY=sandbox-xxx \
   IYZICO_SECRET_KEY=sandbox-yyy \
   mvn -f payment-service/pom.xml spring-boot:run
   ```
4. **Payments → Get Current Provider** → `{"provider":"iyzico"}`
5. Senaryo 1'i tekrar çalıştır → Iyzico Sandbox'a gerçek istek gider

---

## RabbitMQ Management UI

**URL:** http://localhost:15672 (guest / guest)

| Sekme | Neye bakılacak |
|-------|----------------|
| Exchanges | `stock.events.exchange` (topic), `orders.dlx.exchange` mevcut olmalı |
| Queues | 3 queue: `stock.reserve.requested.queue`, `order.stock.reserved.queue`, `order.stock.rejected.queue` |
| Queues > Consumers | Her queue'da Consumers=1 olmalı (servisler bağlı) |
| Queues > Messages | Sipariş sonrası message count geçici artar, hemen 0'a düşer |

## Eureka Dashboard

**URL:** http://localhost:8761

8 instance UP görünmeli. Her servis kendi port'unu ve IP'sini gösterir.

## Notlar

- **Mock kart kuralı:** Son hane `4` → FAIL, diğer her şey → SUCCESS
- **Kart güvenliği:** DB'de sadece `cardLastFour` saklanır, tam numara asla yazılmaz
- **Saga async:** Order create sonrası hemen status CREATED döner, zincir arka planda ilerler
- **Iyzico test kartları:** https://docs.iyzico.com/sandbox-test-kartlari
