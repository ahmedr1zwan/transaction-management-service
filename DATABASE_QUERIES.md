# How to Check Database Contents

## Quick Commands

### Option 1: Using the Script
```bash
cd transaction-management-service
./check-database.sh
```

### Option 2: Direct PostgreSQL Commands

#### Connect to the database:
```bash
psql -d transaction_db
```

Or if you need to specify user:
```bash
psql -U rizw23 -d transaction_db
```

#### Once connected, you can run SQL queries:

**View all accounts:**
```sql
SELECT id, account_number, account_holder_name, balance, created_at, updated_at 
FROM accounts 
ORDER BY id;
```

**View all transactions:**
```sql
SELECT id, type, amount, account_id, target_account_id, description, timestamp, balance_after 
FROM transactions 
ORDER BY timestamp DESC;
```

**View recent transactions (last 10):**
```sql
SELECT * FROM transactions ORDER BY timestamp DESC LIMIT 10;
```

**Get account with transaction count:**
```sql
SELECT 
    a.id,
    a.account_number,
    a.account_holder_name,
    a.balance,
    COUNT(t.id) as transaction_count
FROM accounts a
LEFT JOIN transactions t ON t.account_id = a.id
GROUP BY a.id, a.account_number, a.account_holder_name, a.balance
ORDER BY a.id;
```

**View transaction details with account numbers:**
```sql
SELECT 
    t.id,
    t.type,
    t.amount,
    a1.account_number as from_account,
    a2.account_number as to_account,
    t.description,
    t.timestamp,
    t.balance_after
FROM transactions t
JOIN accounts a1 ON t.account_id = a1.id
LEFT JOIN accounts a2 ON t.target_account_id = a2.id
ORDER BY t.timestamp DESC;
```

**Get table row counts:**
```sql
SELECT 'Accounts' as table_name, COUNT(*) as count FROM accounts
UNION ALL
SELECT 'Transactions', COUNT(*) FROM transactions;
```

**Exit psql:**
```sql
\q
```

### Option 3: One-liner Commands (without entering psql)

**View accounts:**
```bash
psql -d transaction_db -c "SELECT id, account_number, account_holder_name, balance FROM accounts ORDER BY id;"
```

**View transactions:**
```bash
psql -d transaction_db -c "SELECT id, type, amount, account_id, description, timestamp FROM transactions ORDER BY timestamp DESC LIMIT 10;"
```

**Count records:**
```bash
psql -d transaction_db -c "SELECT 'Accounts' as table, COUNT(*) FROM accounts UNION ALL SELECT 'Transactions', COUNT(*) FROM transactions;"
```

## Common Issues

### If you get "database does not exist":
```bash
createdb transaction_db
```

### If you get "role does not exist":
Use your macOS username (rizw23) or create the postgres role:
```bash
createuser -s postgres
```

### If PostgreSQL is not running:
```bash
brew services start postgresql
# or
brew services start postgresql@14
```

