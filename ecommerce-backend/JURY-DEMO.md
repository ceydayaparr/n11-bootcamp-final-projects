# 🎤 Jüri Sunumu - Demo Akışı

Bu rehber jüri önünde projeyi nasıl göstereceğini step-by-step anlatır.
**Toplam süre: 12-15 dakika**.

## ⏱ 0. SUNUMDAN ÖNCE Hazırlık (5 dk önceden)

### Backend ayakta mı?
```bash
docker-compose up -d
# 8 servis IntelliJ Compound Run'dan başlat ya da 8 terminal

# Doğrulama
curl http://localhost:8761                       # Eureka 200
curl 'http://localhost:8763/api/products?size=20' # 18 ürün
curl http://localhost:8763/api/stocks            # 18 stok
curl http://localhost:8763/api/payments/provider # mock
```

### Frontend ayakta mı?
```bash
cd ../ecommerce-frontend && npm run dev
# http://localhost:5173
```

### Browser - 5 tab önceden aç:
- **Tab 1**: http://localhost:5173 (frontend)
- **Tab 2**: http://localhost:8761 (Eureka)
- **Tab 3**: http://localhost:15672 (RabbitMQ - guest/guest)
- **Tab 4**: http://localhost:8763/swagger-ui.html (Swagger)
- **Tab 5**: GitHub repo > Actions sekmesi

### Postman/Terminal hazır
- Postman koleksiyonu açık (postman/ klasörü)
- Terminal hazır (curl + log tail için)
- Mevcut sipariş geçmişini temizle (opsiyonel):
```bash
docker exec bootcamp-postgres psql -U postgres -d order_db -c "DELETE FROM order_items; DELETE FROM orders;"
docker exec bootcamp-postgres psql -U postgres -d cart_db -c "DELETE FROM cart_items; DELETE FROM carts;"
```

---

## 🎬 1. MİMARİ ANLATIMI (2 dk)

**Söyle**:
> "Sistemim 8 mikroservis + 1 discovery server'dan oluşuyor. Spring Cloud
> ekosisteminde geliştirildi: Eureka discovery, Spring Cloud Config, API Gateway,
> ve 6 business service var. Saga Choreography Pattern ile distributed transaction
> yönetiyorum. Mesajlaşma RabbitMQ üzerinden event-driven, senkron çağrılar
> Feign Client ile. Her servisin kendi PostgreSQL DB'si - DB-per-service pattern."

**Göster**: README'deki mimari diagram veya ekran kağıdına çiz

---

## 🌐 2. EUREKA & SERVICE DISCOVERY (1 dk)

**Tab 2** → http://localhost:8761

**Söyle**:
> "Tüm servislerim Eureka'ya kayıtlı. Service-to-service çağrıda servis adı ile
> resolve oluyorum, IP/port hardcode etmiyorum. Bu sayede instance'lar dinamik
> olarak ölçeklenebilir."

**Göster**: 8 servis "UP" listesi (DISCOVERY hariç tüm servisler)

---

## 🛒 3. FRONTEND DEMO (5 dk)

### 3a. Anasayfa
**Tab 1** → http://localhost:5173

**Göster**:
- 18 ürün, gerçek Unsplash görselleri
- Kategori filtreleri (ELECTRONICS, BOOKS, vb.)
- Search "apple" → iPhone, MacBook, iPad
- Search "pamuk" → Adidas + Levi's (description'da arama)

**Söyle**:
> "Backend'de pagination + JPQL ile name + description + brand'da arama
> yapıyorum. Frontend axios interceptor ile JWT'yi her isteğe ekliyor."

### 3b. Login
- /signup → yeni kullanıcı kayıt
- /login → giriş yap
- Navbar'da username görünür

### 3c. Sepete ekleme
- MacBook'a "Ekle" tıkla
- **Custom toast**: "Sepete Eklendi" + "Sepete Git" butonu
- Birkaç ürün daha ekle (Sony Kulaklık, Clean Code)
- Navbar rozeti güncellenir

### 3d. ⭐ SAGA HAPPY PATH (EN KRİTİK)
- /cart → "Ödemeye Geç" → /checkout
- Kart: `5528790000000008`
- Holder: `Test User`, Expiry: `12/2030`, CVC: `123`
- Submit → /orders/<id>'ye yönlendirilir

**CANLI SAGA TIMELINE** (jüriye göster!):
```
✓ Sipariş Oluşturuldu       (anında)
✓ Stok Rezerve Edildi       (1-2 sn)
✓ Ödeme İşlendi             (3-4 sn)
✓ Tamamlandı ✅              (5 sn)
```

**Söyle**:
> "Bu canlı timeline 2 saniyede bir polling ile güncelleniyor. Status COMPLETED'a
> ulaşınca polling otomatik duruyor. Arkada saga şu adımları yapıyor:
> 1. Order CREATED event'i RabbitMQ'ya yazılıyor
> 2. Stock service consume edip rezerve ediyor, success event yayınlıyor
> 3. Order service Payment service'i Feign ile çağırıyor
> 4. Success → Stock commit, status COMPLETED
> 5. Fail → Stock release (compensation), status PAYMENT_FAILED"

### 3e. ⭐ COMPENSATION DEMO
- Yeni ürün ekle, /checkout
- Kart: `4111111111111114` (son hane 4 = FAIL)

**Saga timeline**:
```
✓ Sipariş Oluşturuldu
✓ Stok Rezerve Edildi
✗ Ödeme Reddedildi (PAYMENT_FAILED)
```

**Sonra terminale geç**:
```bash
curl http://localhost:8763/api/stocks/<productId>
# availableQuantity AYNI, reservedQuantity 0
# = Compensation çalıştı, stok release edildi
```

**Söyle**:
> "Compensation transaction'ında Stock service stoğu otomatik serbest bıraktı.
> Distributed transaction'da rollback simülasyonu - eventually consistent."

### 3f. STOCK_REJECTED Demo (opsiyonel, vakit varsa)
```bash
curl -X POST http://localhost:8763/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "username":"<username>",
    "items":[{"productId":1,"productName":"iPhone","quantity":9999,"unitPrice":54999.00}],
    "cardNumber":"5528790000000008","cardHolder":"Test","expiryMonth":"12","expiryYear":"2030","cvc":"123"
  }'
# Frontend'de /orders/<id>: STOCK_REJECTED, payment hiç çağrılmadı
```

---

## 🐰 4. RABBITMQ KONSOL (1 dk)

**Tab 3** → http://localhost:15672 (guest/guest)

**Göster**:
- **Exchanges** tab: stock.events.exchange (topic), orders.dlx.exchange
- **Queues** tab:
  - order.stock.reserve.requested.queue
  - order.stock.reserved.queue
  - order.stock.rejected.queue
  - order.created.dlq.queue (DLQ)

**Söyle**:
> "Topic exchange ile routing key bazlı yayın yapıyorum. Dead Letter Queue var,
> başarısız mesajlar manuel inceleme için DLQ'ya düşüyor. Retry mekanizması
> Spring AMQP ile manuel ack pattern'i kullanılıyor."

---

## 📚 5. SWAGGER DOKÜMANTASYONU (1 dk)

**Tab 4** → http://localhost:8763/swagger-ui.html

**Söyle**:
> "Springdoc OpenAPI 3 ile her servisin dokümantasyonu otomatik üretiliyor.
> API Gateway üzerinden tek noktadan erişilebilir."

**Göster**: Endpoint'lerden 1-2 tanesini "Try it out" ile çalıştır

---

## 🔄 6. CI/CD GITHUB ACTIONS (1 dk)

**Tab 5** → GitHub repo > Actions

**Söyle**:
> "GitHub Actions ile CI/CD pipeline kurdum:
> - Backend CI: 9 servisi paralel build (matrix strategy), Java 21 + Maven cache
> - Docker Build: main'e merge'de Jib ile image üretip GHCR'ye push
> - Frontend CI: Lint + Build
> - Dependabot: Maven + GitHub Actions için haftalık auto-update PR'ları"

**Göster**: Yeşil tikler

---

## 💳 7. IYZICO STRATEGY PATTERN (Bonus, 1 dk)

**Söyle**:
> "Strategy pattern ile mock ve Iyzico provider'ları arasında geçiş tek env
> variable ile: PAYMENT_PROVIDER=iyzico. Iyzico SDK pom'da entegre, sandbox
> API'ye gerçek istek atabiliyorum. Demoda mock kullandım çünkü saga akışını
> test etmek için kart son hanesi ile deterministik kontrol sağlıyor."

```bash
curl http://localhost:8763/api/payments/provider
# {"provider":"mock"}

# Restart with: PAYMENT_PROVIDER=iyzico mvn spring-boot:run
```

---

## 🎯 8. KAPANIŞ (1 dk)

**Söyle**:
> "Saga choreography, compensation, JWT auth, Feign, RabbitMQ event-driven,
> Eureka discovery, Config Server, API Gateway, Strategy pattern, CI/CD,
> Docker - tüm bootcamp konseptleri uygulamada var. Frontend React 18 +
> TypeScript + Tailwind ile yazıldı, backend'le tam entegre. Sorularınızı
> bekliyorum."

---

## ❓ OLASI SORULAR & CEVAPLAR

### Q: Saga'da neden choreography seçtin, orchestration değil?
> Choreography'de central orchestrator yok, servisler birbirini event'lerle takip
> ediyor. Daha decoupled, ölçeklenebilir. Tradeoff: debugging zor, ben Order
> service'te status tracking ile bunu çözdüm. Orchestration daha açık akış sağlar
> ama bottleneck oluşturabilir.

### Q: Distributed transaction'da consistency nasıl?
> Eventually consistent. ACID değil BASE. Saga adımları 2-3 saniye içinde
> finalize oluyor, kullanıcı UI'da real-time görüyor. Tutarlılık gerekirse
> 2PC (2-Phase Commit) kullanılabilirdi ama performans tradeoff var.

### Q: RabbitMQ down olursa ne olur?
> Order CREATED status'unda kalır. Spring AMQP'nin retry mekanizması var,
> RabbitMQ ayağa kalkınca devam eder. DLQ'da takılı mesajlar görüntülenebilir.
> Production'da Kafka da düşünülebilir - daha durable.

### Q: Neden DB-per-service?
> Microservice prensibi: her servisin kendi data ownership'i. Cross-service
> query yok, sadece API üzerinden iletişim. Data isolation sağlanıyor, schema
> migration'lar bağımsız.

### Q: Production'da AWS'e nasıl deploy edersin?
> Jib image'larını ECR'ye push, ECS Fargate'te task'lar çalıştırırım. RDS
> PostgreSQL, MQ Service (RabbitMQ), ALB ile gateway exposed. Secrets
> Manager ile JWT secret + Iyzico key'leri. CloudWatch ile log aggregation.

### Q: Test coverage düşük, neden?
> Zaman kısıtı. Sembolik unit test'ler ekledim (Mockito + JUnit 5 + AssertJ).
> Production'a giderken integration test (TestContainers ile real DB) ve E2E
> (Cypress) eklerdim. JaCoCo ile coverage raporu otomatik üretilirdi.

### Q: Cart'ta race condition?
> Optimistic locking @Version annotation ile. Stock'ta da var: aynı anda iki
> istek gelirse biri OptimisticLockException alır, retry yapılır. Pessimistic
> locking de düşünülebilir ama performans cost'u yüksek.

### Q: JWT secret nasıl yönetiliyor?
> Şu an config-server'da. Production'da AWS Secrets Manager veya Vault
> kullanılmalı. Token expiration 24 saat, refresh token mantığı eklenebilir.

### Q: Saga'da idempotency var mı?
> Order ID'si unique, aynı orderId ile gelen request'ler skip ediliyor. Stock
> reservation'da reservation key kullanıyorum. RabbitMQ'da at-least-once
> delivery var, consumer'lar idempotent olmalı - bu uygulanmış durumda.

### Q: API Gateway neden WebFlux?
> Reactive non-blocking I/O. Throughput Tomcat (Servlet) gateway'den yüksek.
> Spring Cloud Gateway zaten Netty üzerine kurulu, WebFlux native.

### Q: Frontend neden Zustand, Redux değil?
> Zustand çok daha lightweight (~1KB). Redux için boilerplate fazla, app
> büyüklüğüne göre overkill. Zustand persist middleware ile localStorage
> entegrasyonu da kolay.

### Q: CORS nasıl yönetiliyor?
> API Gateway'de Spring Cloud Gateway global CORS filter ile. allowedOrigins:
> "*" demo için, production'da sadece frontend domain whitelist edilmeli.

---

## 🚨 SUNUM SIRASINDA SORUN ÇIKARSA

### Frontend açılmıyor
```bash
# Vite zaten ayaktaysa Cmd+Shift+R
# Değilse:
cd ecommerce-frontend && npm run dev
```

### Saga STOCK_REJECTED takılıyor
```bash
# Stoğu sıfırla
docker exec bootcamp-postgres psql -U postgres -d stock_db -c \
  "UPDATE product_stock SET available_quantity = 100, reserved_quantity = 0;"
```

### Bir servis crashlanmış
- Logu hızlıca kontrol et
- Restart: cd <service> && mvn spring-boot:run
- Eureka'da görünene kadar 30 sn bekle

### "Backend cevap vermiyor" hatası
```bash
# Tüm servisler ayakta mı?
for p in 8761 8762 8763 8766 8767 8768 8769 8770 8771; do
  curl -sf http://localhost:$p/actuator/health > /dev/null && echo "✅ $p" || echo "❌ $p"
done
```

### RabbitMQ takılı mesaj
```bash
# Konsol: http://localhost:15672 → Queues → "Get messages"
# Veya Purge ile temizle
```

---

## ✅ SUNUM ÖNCESI SON KONTROL LİSTESİ

- [ ] Backend 9 servis ayakta (8761-8771)
- [ ] Frontend ayakta (5173)
- [ ] Eureka 8 servis "UP" gösteriyor
- [ ] Tab'lar açık (5 adet)
- [ ] Postman koleksiyonu açık (yedek)
- [ ] Sepet ve sipariş geçmişi temizlenmiş (opsiyonel)
- [ ] GitHub repo açık + Actions yeşil (eğer push'ladıysan)
- [ ] Internet bağlantısı stabil (Iyzico API ihtiyacı için)
- [ ] Demo provası 1 kez yapıldı
- [ ] Söyleyeceklerin ezberlendi (özellikle saga akışı)

---

İYİ SUNUMLAR! 🎉
