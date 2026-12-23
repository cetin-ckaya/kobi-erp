# kobi-erp

Yapay Zekâ Destekli Mikroservis Tabanlı KOBİ ERP Platformu — Kırklareli Üniversitesi, Yazılım Mühendisliği bitirme projesi.

## Yapı

| Klasör | İçerik |
|---|---|
| `services/sales` | Sales/Order servisi: satış, satın alma, kimlik ve kiracı (port 8081) |
| `services/inventory` | Inventory servisi (port 8082) |
| `docker-compose.yml` | `sales-db` (5433), `inventory-db` (5434), Kafka (9092) |

## Çalıştırma

```bash
docker compose up -d
```

### JWT anahtarları (bir kez)

Sales, JWT'leri RS256 ile imzalar. Anahtar çifti **repoya girmez** (`keys/` `.gitignore`'da). `services/sales` klasöründe üretin:

```bash
mkdir keys
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out keys/jwt-private.pem
openssl pkey -in keys/jwt-private.pem -pubout -out keys/jwt-public.pem
```

Windows'ta `openssl` Git Bash ile birlikte gelir. Farklı bir konum için `JWT_PRIVATE_KEY_LOCATION` ve `JWT_PUBLIC_KEY_LOCATION` ortam değişkenlerini kullanın (ör. `file:C:/anahtarlar/jwt-private.pem`).

Sonra Sales'i başlatın:

```bash
cd services/sales
./mvnw spring-boot:run
```

- Sağlık: http://localhost:8081/actuator/health
- Swagger UI: http://localhost:8081/swagger-ui.html
- Açık anahtar (JWKS): http://localhost:8081/.well-known/jwks.json
