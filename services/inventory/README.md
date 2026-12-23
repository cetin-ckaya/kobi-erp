# Inventory servisi

Ürün kataloğu. Port 8082, kendi PostgreSQL'i (host portu 5434).

## Çalıştırma

Gerekenler: Java 21, Docker Desktop.

```
docker compose up -d inventory-db        # repo kökünde
cd services/inventory
mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

macOS / Linux'ta `mvnw.cmd` yerine `./mvnw`. Swagger: http://localhost:8082/swagger-ui.html
Testler: `mvnw.cmd verify` (veritabanı açık olmalı).

## API

| İstek | Sonuç |
|---|---|
| `POST /api/products` | 201; aynı kiracıda aynı SKU varsa 409; geçersiz veri 400 |
| `GET /api/products` | Token'daki kiracının ürünleri |

İkisi de `Authorization: Bearer <token>` ister, yoksa 401. Adım adım örnek: `http/products.http`

## JWT

RS256 imzalı token beklenir: `iss` = `kobi-erp-sales`, `sub`, `tenantId` (UUID), `roles`, `iat`, `exp`.
`roles` şimdilik yetki kontrolünde kullanılmıyor.

- **`dev` profili:** Sales'in login'i hazır olana kadar `POST /api/dev/token?tenantId=...` deneme token'ı verir.
- **Normal mod:** `INVENTORY_JWT_PUBLIC_KEY`, sales'in açık anahtarını (X.509 PEM) göstermeli, örnek
  `file:C:/keys/sales-public.pem`. Deneme token'ı adresi bu modda yoktur.
