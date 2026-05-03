#!/bin/bash
set -e

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
    CREATE DATABASE user_db OWNER postgres;
    CREATE DATABASE order_db OWNER postgres;
    CREATE DATABASE product_db OWNER postgres;
    CREATE DATABASE stock_db OWNER postgres;
    CREATE DATABASE payment_db OWNER postgres;
EOSQL

echo "Databases created: user_db, order_db, product_db, stock_db, payment_db"