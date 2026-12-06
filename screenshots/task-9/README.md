# Task 9. JWT Impl — screenshots

Postman → collection *web-security* → run folder **Task 8. JWT** (logins), then each request of
folder **Task 9. JWT Impl**. One screenshot per request: `01.png` … `10.png`.

| # | Request | Token | Expected |
|---|---|---|---|
| 1 | GET /api/v1/items | user | 200 |
| 2 | POST /api/v1/items | user | 403 |
| 3 | POST /api/v1/items | manager | 201 |
| 4 | PUT /api/v1/items/{id} | manager | 200 |
| 5 | DELETE /api/v1/items/{id} | manager | 403 |
| 6 | DELETE /api/v1/items/{id} | admin | 204 |
| 7 | GET /api/v1/users | user | 403 |
| 8 | GET /api/v1/users | admin | 200 |
| 9 | GET /api/v1/reports/stock | manager | 200 |
| 10 | GET /api/v1/items | invalid token | 401 |
