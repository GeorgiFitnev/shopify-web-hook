# shopify-webhook-task

Spring Boot 3 (Java 25, Maven) application for Shopify purchase webhook ingestion and queries.

## Run
```bash
mvn spring-boot:run
curl "http://localhost:8080/hello?name=Claude"   # Hello, Claude!
```

## Test
```bash
mvn test
```

## Purchase webhook
`POST /webhooks/purchases` accepts a purchase and stores it in memory:
```bash
curl -X POST http://localhost:8080/webhooks/purchases \
  -H "Content-Type: application/json" \
  -d '{"store_id":123,"customer_id":345,"purchase_id":909,"quantity":2,"total_price":7.5}'
```

The first delivery returns `201 Created`. An identical retry returns `200 OK`. Duplicate
detection uses the `(store_id, purchase_id)` pair, so the same purchase ID can exist for
different stores; reusing the same pair with different details returns `409 Conflict`.
Purchases are not persisted across application restarts.

Retrieve one purchase using both identifiers:
```bash
curl "http://localhost:8080/purchases/909?store_id=123"
```

Retrieve all purchases for a customer:
```bash
curl "http://localhost:8080/customers/345/purchases"
```

Retrieve a customer's total spend:
```bash
curl "http://localhost:8080/customers/345/total-spend"
```

Total spend is the sum of each matching purchase's `total_price`; customers with no
purchases receive `0`.

## Layout
- `controller/` – REST endpoints
- `service/` – business logic
- `src/test/` – MockMvc tests
