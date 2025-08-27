# Hotel Reservation System - Mikroservis Mimarisi

Bu proje, otel rezervasyonlarını yöneten kapsamlı bir mikroservis mimarisi örneğidir. Spring Boot, Spring Cloud, Kafka, PostgreSQL, Redis ve Docker teknolojileri kullanılarak geliştirilmiştir.

## 🏗️ Mimari Genel Bakış

### Mikroservisler
- **Eureka Server** (8761) - Service Discovery
- **API Gateway** (8080) - Tek giriş noktası, routing ve authentication
- **Auth Service** (8081) - JWT tabanlı kimlik doğrulama ve yetkilendirme
- **Hotel Service** (8082) - Otel ve oda yönetimi
- **Reservation Service** (8083) - Rezervasyon yönetimi
- **Notification Service** (8084) - Kafka ile bildirim servisi

### Altyapı Bileşenleri
- **PostgreSQL** - Her servis için ayrı veritabanı
- **Redis** - Caching ve session yönetimi
- **Apache Kafka** - Event-driven messaging
- **Zookeeper** - Kafka koordinasyonu

## 🚀 Kurulum ve Çalıştırma

### Ön Gereksinimler
- Java 17+
- Maven 3.6+
- Docker & Docker Compose

### 1. Projeyi Klonlayın
```bash
git clone <repository-url>
cd hotel-reservation-system
```

### 2. Tüm Servisleri Build Edin
```bash
# Linux/Mac
chmod +x build-all.sh
./build-all.sh

# Windows
build-all.bat
```

### 3. Docker Compose ile Başlatın
```bash
# Tüm servisleri başlat
docker-compose up -d

# Logları takip et
docker-compose logs -f

# Servisleri durdur
docker-compose down
```

### 4. Servislerin Durumunu Kontrol Edin
```bash
# Tüm container'ları listele
docker-compose ps

# Belirli bir servisin loglarını görüntüle
docker-compose logs -f hotel-service
```

## 📋 API Endpoints

**🚀 Tüm API çağrıları API Gateway (http://localhost:8080) üzerinden yapılır!**

### API Gateway Routing (Port: 8080)

#### Authentication Routes (Kimlik doğrulama gerektirmez)
```
POST /api/auth/register → auth-service/auth/register
POST /api/auth/login    → auth-service/auth/login
GET  /api/auth/health   → auth-service/auth/health
```

#### Hotel Service Routes
```
# Public Routes (Kimlik doğrulama gerektirmez)
GET  /api/hotels              → hotel-service/hotels (Tüm otelleri listele)
GET  /api/hotels/{id}         → hotel-service/hotels/{id} (Otel detayı)
GET  /api/hotels/search       → hotel-service/hotels/search (Otel ara)
GET  /api/hotels/health       → hotel-service/hotels/health

# Protected Routes (JWT token gerektirir)
POST   /api/hotels            → hotel-service/hotels (Yeni otel oluştur)
PUT    /api/hotels/{id}       → hotel-service/hotels/{id} (Otel güncelle)
DELETE /api/hotels/{id}       → hotel-service/hotels/{id} (Otel sil)

# Room Management (JWT token gerektirir)
GET    /api/hotels/rooms/{id}           → hotel-service/hotels/rooms/{id}
POST   /api/hotels/rooms               → hotel-service/hotels/rooms
GET    /api/hotels/rooms/hotel/{id}    → hotel-service/hotels/rooms/hotel/{id}
PUT    /api/hotels/rooms/{id}          → hotel-service/hotels/rooms/{id}
DELETE /api/hotels/rooms/{id}          → hotel-service/hotels/rooms/{id}
```

#### Reservation Service Routes (JWT token gerektirir)
```
POST   /api/reservations           → reservation-service/reservations
GET    /api/reservations           → reservation-service/reservations
GET    /api/reservations/{id}      → reservation-service/reservations/{id}
PATCH  /api/reservations/{id}/cancel → reservation-service/reservations/{id}/cancel
```

#### Notification Service Routes
```
GET /api/notifications/health → notification-service/notifications/health
```

#### Gateway Management
```
GET /actuator/health - API Gateway health check
GET /eureka/web      - Eureka Dashboard (Service Registry)
```

## 🔐 Authentication & API Gateway

### JWT Authentication
Korumalı endpoint'ler JWT token gerektirir. API Gateway seviyesinde authentication kontrolü yapılır.

**Authorization Header:**
```
Authorization: Bearer <your-jwt-token>
```

### API Gateway Routing & Security

#### Public Routes (Kimlik doğrulama gerektirmez)
- `POST /api/auth/register` - Kullanıcı kaydı
- `POST /api/auth/login` - Kullanıcı girişi
- `GET /api/auth/health` - Auth service health
- `GET /api/hotels` - Otel listesi (public)
- `GET /api/hotels/{id}` - Otel detayı (public)
- `GET /api/hotels/search` - Otel arama (public)
- `GET /api/*/health` - Tüm health check endpoint'leri

#### Protected Routes (JWT token gerektirir)
- `POST/PUT/DELETE /api/hotels/**` - Otel yönetimi
- `POST/PUT/DELETE /api/hotels/rooms/**` - Oda yönetimi
- `GET/POST/PATCH /api/reservations/**` - Rezervasyon işlemleri

### Örnek Kullanım
1. **Kullanıcı kaydı (API Gateway üzerinden):**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User"
  }'
```

2. **Login (API Gateway üzerinden):**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'
```

3. **Korumalı endpoint'e erişim (API Gateway üzerinden):**
```bash
curl -X POST http://localhost:8080/api/hotels \
  -H "Authorization: Bearer <your-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Grand Hotel",
    "address": "Istanbul, Turkey",
    "starRating": 5
  }'
```

### Gateway Features
- **Load Balancing**: Eureka ile service discovery
- **JWT Authentication**: Merkezi authentication kontrolü
- **CORS Support**: Cross-origin requests desteği
- **Request Routing**: Path-based routing
- **Header Enrichment**: Downstream servislere user bilgisi ekleme

## 🏨 İş Akışı Örneği

### 1. Otel ve Oda Oluşturma
```bash
# Otel oluştur
curl -X POST http://localhost:8080/api/hotels \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Grand Hotel",
    "address": "İstanbul, Türkiye",
    "starRating": 5,
    "description": "Lüks otel",
    "phoneNumber": "+90 212 123 4567",
    "email": "info@grandhotel.com"
  }'

# Oda oluştur
curl -X POST http://localhost:8080/api/hotels/rooms \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "hotelId": 1,
    "roomNumber": "101",
    "roomType": "DELUXE",
    "capacity": 2,
    "pricePerNight": 500.00,
    "description": "Deniz manzaralı deluxe oda"
  }'
```

### 2. Rezervasyon Yapma
```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "hotelId": 1,
    "roomId": 1,
    "guestName": "John Doe",
    "guestEmail": "john@example.com",
    "guestPhone": "+90 555 123 4567",
    "checkInDate": "2024-03-15",
    "checkOutDate": "2024-03-18",
    "specialRequests": "Geç check-in"
  }'
```

## 🔧 Konfigürasyon

### Veritabanı Bağlantıları
- Auth DB: `localhost:5433/auth_db`
- Hotel DB: `localhost:5434/hotel_db`
- Reservation DB: `localhost:5435/reservation_db`

### Diğer Servisler
- Redis: `localhost:6379`
- Kafka: `localhost:9092`
- Zookeeper: `localhost:2181`

## 📊 Monitoring ve Health Checks

Tüm servisler health check endpoint'lerine sahiptir:
- Eureka: http://localhost:8761
- API Gateway: http://localhost:8080/actuator/health
- Auth Service: http://localhost:8081/auth/health
- Hotel Service: http://localhost:8082/hotels/health
- Reservation Service: http://localhost:8083/reservations/health
- Notification Service: http://localhost:8084/notifications/health

## 🧪 Test Etme

### Unit Testler
```bash
mvn test
```

### Integration Testler
```bash
mvn verify
```

## 🐛 Troubleshooting

### Yaygın Sorunlar

1. **Port çakışması**: Portların kullanımda olmadığından emin olun
2. **Docker bellek sorunu**: Docker'a yeterli bellek ayrıldığından emin olun
3. **Kafka bağlantı sorunu**: Kafka'nın tamamen başladığından emin olun

### Logları İnceleme
```bash
# Tüm servislerin logları
docker-compose logs

# Belirli bir servisin logları
docker-compose logs -f reservation-service

# Kafka logları
docker-compose logs -f kafka
```

## 🔄 Event-Driven Architecture

Sistem Kafka kullanarak event-driven mimari implementasyonu içerir:

- **Reservation Created**: Rezervasyon oluşturulduğunda
- **Reservation Cancelled**: Rezervasyon iptal edildiğinde
- **Notification Service**: Bu event'leri dinler ve email bildirimleri gönderir

## 🏗️ Geliştirme

### Yeni Özellik Ekleme
1. İlgili serviste değişiklik yapın
2. Testleri yazın
3. Build edin: `mvn clean package`
4. Docker image'ı yeniden oluşturun: `docker-compose build <service-name>`
5. Servisi yeniden başlatın: `docker-compose up -d <service-name>`

### Yeni Mikroservis Ekleme
1. Yeni Maven modülü oluşturun
2. `pom.xml`'e modülü ekleyin
3. Dockerfile oluşturun
4. `docker-compose.yml`'e servisi ekleyin

## 📝 Lisans

Bu proje MIT lisansı altında lisanslanmıştır.

## 🤝 Katkıda Bulunma

1. Fork edin
2. Feature branch oluşturun (`git checkout -b feature/amazing-feature`)
3. Commit edin (`git commit -m 'Add amazing feature'`)
4. Push edin (`git push origin feature/amazing-feature`)
5. Pull Request oluşturun
