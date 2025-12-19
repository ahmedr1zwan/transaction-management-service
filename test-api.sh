#!/bin/bash

# API Testing Script for Transaction Management Service
BASE_URL="http://localhost:8080"

echo "=========================================="
echo "Transaction Management Service API Tests"
echo "=========================================="
echo ""

# Check if server is running
echo "1. Checking if server is running..."
if curl -s -f "$BASE_URL/" > /dev/null 2>&1; then
    echo "✓ Server is running"
else
    echo "✗ Server is not running. Please start it with: mvn spring-boot:run"
    exit 1
fi
echo ""

# Test root endpoint
echo "2. Testing root endpoint (GET /)..."
curl -s "$BASE_URL/" | python3 -m json.tool 2>/dev/null || curl -s "$BASE_URL/"
echo ""
echo ""

# Create an account
echo "3. Creating account ACC001..."
ACCOUNT_RESPONSE=$(curl -s -X POST "$BASE_URL/api/accounts" \
  -H "Content-Type: application/json" \
  -d '{
    "accountNumber": "ACC001",
    "accountHolderName": "John Doe",
    "initialBalance": 1000.00
  }')

echo "$ACCOUNT_RESPONSE" | python3 -m json.tool 2>/dev/null || echo "$ACCOUNT_RESPONSE"
echo ""

# Get account by number
echo "4. Getting account ACC001..."
curl -s "$BASE_URL/api/accounts/number/ACC001" | python3 -m json.tool 2>/dev/null || curl -s "$BASE_URL/api/accounts/number/ACC001"
echo ""
echo ""

# Make a deposit
echo "5. Making a deposit of 500.00 to ACC001..."
DEPOSIT_RESPONSE=$(curl -s -X POST "$BASE_URL/api/transactions" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "DEPOSIT",
    "amount": 500.00,
    "accountNumber": "ACC001",
    "description": "Test deposit"
  }')

echo "$DEPOSIT_RESPONSE" | python3 -m json.tool 2>/dev/null || echo "$DEPOSIT_RESPONSE"
echo ""

# Check account balance after deposit
echo "6. Checking account balance after deposit..."
curl -s "$BASE_URL/api/accounts/number/ACC001" | python3 -m json.tool 2>/dev/null || curl -s "$BASE_URL/api/accounts/number/ACC001"
echo ""
echo ""

# Make a withdrawal
echo "7. Making a withdrawal of 200.00 from ACC001..."
WITHDRAWAL_RESPONSE=$(curl -s -X POST "$BASE_URL/api/transactions" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "WITHDRAWAL",
    "amount": 200.00,
    "accountNumber": "ACC001",
    "description": "Test withdrawal"
  }')

echo "$WITHDRAWAL_RESPONSE" | python3 -m json.tool 2>/dev/null || echo "$WITHDRAWAL_RESPONSE"
echo ""

# Get transaction history
echo "8. Getting transaction history for ACC001..."
curl -s "$BASE_URL/api/transactions/history/ACC001" | python3 -m json.tool 2>/dev/null || curl -s "$BASE_URL/api/transactions/history/ACC001"
echo ""
echo ""

# Create second account for transfer
echo "9. Creating account ACC002 for transfer test..."
curl -s -X POST "$BASE_URL/api/accounts" \
  -H "Content-Type: application/json" \
  -d '{
    "accountNumber": "ACC002",
    "accountHolderName": "Jane Smith",
    "initialBalance": 500.00
  }' | python3 -m json.tool 2>/dev/null || echo "Account created"
echo ""
echo ""

# Make a transfer
echo "10. Transferring 300.00 from ACC001 to ACC002..."
TRANSFER_RESPONSE=$(curl -s -X POST "$BASE_URL/api/transactions" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "TRANSFER",
    "amount": 300.00,
    "accountNumber": "ACC001",
    "targetAccountNumber": "ACC002",
    "description": "Test transfer"
  }')

echo "$TRANSFER_RESPONSE" | python3 -m json.tool 2>/dev/null || echo "$TRANSFER_RESPONSE"
echo ""

# Check both account balances
echo "11. Checking ACC001 balance after transfer..."
curl -s "$BASE_URL/api/accounts/number/ACC001" | python3 -m json.tool 2>/dev/null || curl -s "$BASE_URL/api/accounts/number/ACC001"
echo ""

echo "12. Checking ACC002 balance after transfer..."
curl -s "$BASE_URL/api/accounts/number/ACC002" | python3 -m json.tool 2>/dev/null || curl -s "$BASE_URL/api/accounts/number/ACC002"
echo ""
echo ""

# Test error handling - insufficient funds
echo "13. Testing error handling - attempting withdrawal with insufficient funds..."
ERROR_RESPONSE=$(curl -s -X POST "$BASE_URL/api/transactions" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "WITHDRAWAL",
    "amount": 10000.00,
    "accountNumber": "ACC001",
    "description": "Should fail"
  }')

echo "$ERROR_RESPONSE" | python3 -m json.tool 2>/dev/null || echo "$ERROR_RESPONSE"
echo ""
echo ""

echo "=========================================="
echo "Testing Complete!"
echo "=========================================="

