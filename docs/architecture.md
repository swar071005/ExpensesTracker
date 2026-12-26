# Architecture

Browser frontend -> REST API (Spring Boot) -> Service layer -> Spring Data JPA -> MySQL.

## Planned modules
- Authentication and user profile
- Transactions (income and expenses)
- Categories
- Monthly budgets
- Reports and dashboard summaries

## Security requirements
- Hash passwords with BCrypt.
- Authenticate API requests.
- Derive the user identity from the authenticated principal; never trust a user ID supplied by the browser for ownership.
- Validate all request DTOs.
- Keep secrets outside source control.
