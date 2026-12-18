# E-Bookstore Backend (AI Specialist Capstone)

Spring Boot 4 / Java 21 / PostgreSQL REST API for browsing, buying and cancelling book orders.

## Prerequisites
- JDK 21+ and Maven
- PostgreSQL with an empty database named `ebookstore`

## Configuration (environment variables, never committed)
| Variable | Purpose |
|---|---|
| `DB_USER` / `DB_PASSWORD` | PostgreSQL credentials |
| `DB_URL` | Optional. Default `jdbc:postgresql://127.0.0.1:5432/ebookstore` |
| `APP_JWT_SECRET` | Base64 HMAC key, at least 32 bytes. Generate one with `openssl rand -base64 48` |

PowerShell example:
```powershell
$env:DB_USER="ebookstore"; $env:DB_PASSWORD="<your password>"
$env:APP_JWT_SECRET=[Convert]::ToBase64String((1..48 | % { Get-Random -Max 256 }) -as [byte[]])
```

## Run
```
mvn clean install
mvn spring-boot:run
```
The server listens on `127.0.0.1:8080`. Sample books are seeded on first start.
OpenAPI JSON: `http://127.0.0.1:8080/v3/api-docs`. Swagger UI: `http://127.0.0.1:8080/swagger-ui.html`.

## API (all except `/api/auth/**` need `Authorization: Bearer <token>`)
| Journey step | Endpoint |
|---|---|
| Register / login | `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/me` |
| Categories, brands | `GET /api/categories`, `GET /api/brands` |
| Catalogue (with tentative delivery date) | `GET /api/products?categoryId=&brandId=`, `GET /api/products/{id}` |
| Related products | `GET /api/products/{id}/related` |
| Buy again, recommendations | `GET /api/me/buy-again`, `GET /api/me/recommendations` |
| Cart | `GET /api/cart`, `POST /api/cart/items`, `PUT/DELETE /api/cart/items/{productId}` |
| Delivery addresses | `GET/POST /api/addresses`, `DELETE /api/addresses/{id}` |
| Checkout (address, card, gift points) | `POST /api/orders` |
| Order history, detail | `GET /api/orders`, `GET /api/orders/{id}` |
| Cancel within 48 hours | `POST /api/orders/{id}/cancel` |

## Business rules
- Gift points: 1 point = 1 currency unit when redeemed. 1 point is earned per 10 units paid.
- Cancelling restores stock and reverses points redeemed and earned.
- Only the last four card digits are stored. The card number is Luhn-checked and never logged.
- Stock and points are updated under row locks to prevent overselling and double-spending.

## Tests
```
mvn test
```

## Git check-in
```
git init
git checkout -b feature/api-implementation
git add .
git commit -m "Implement Spring Boot API for e-commerce"
git push origin feature/api-implementation
```
