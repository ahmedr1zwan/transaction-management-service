#!/bin/bash

# Setup script for PostgreSQL database
echo "Setting up PostgreSQL database for Transaction Management Service..."

# Check if PostgreSQL is running
if ! pg_isready -q; then
    echo "PostgreSQL is not running. Starting PostgreSQL..."
    brew services start postgresql@14 2>/dev/null || brew services start postgresql 2>/dev/null || echo "Please start PostgreSQL manually"
    sleep 2
fi

# Create database if it doesn't exist
echo "Creating database 'transaction_db' if it doesn't exist..."
createdb transaction_db 2>/dev/null && echo "Database 'transaction_db' created successfully!" || echo "Database 'transaction_db' already exists or error occurred."

echo ""
echo "Database setup complete!"
echo "You can now run: mvn spring-boot:run"

