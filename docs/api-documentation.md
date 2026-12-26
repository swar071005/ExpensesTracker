# API documentation (planned)

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/health` | Health check (implemented) |
| POST | `/api/auth/register` | Register |
| POST | `/api/auth/login` | Login |
| GET | `/api/transactions` | List current user's transactions |
| POST | `/api/transactions` | Create transaction |
| PUT | `/api/transactions/{id}` | Update transaction |
| DELETE | `/api/transactions/{id}` | Delete transaction |
| GET | `/api/categories` | List categories |
| POST | `/api/budgets` | Create budget |
| GET | `/api/reports/monthly` | Monthly report |

Only `/api/health` exists in the starter scaffold; the remaining routes are planned.
