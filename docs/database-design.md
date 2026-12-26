# Database design (planned)

## users
id, name, email (unique), password_hash, created_at

## categories
id, name, type (INCOME or EXPENSE), user_id (nullable for built-in categories)

## transactions
id, amount (DECIMAL), type, description, transaction_date, user_id, category_id

## budgets
id, amount (DECIMAL), month, year, user_id, category_id

Relationships:
- One user has many transactions.
- One user has many budgets.
- One category can be referenced by many transactions and budgets.
