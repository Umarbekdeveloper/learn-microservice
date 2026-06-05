SELECT 'CREATE DATABASE auth_service_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'auth_service_db')\gexec
SELECT 'CREATE DATABASE order_service_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'order_service_db')\gexec
SELECT 'CREATE DATABASE inventory_service_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'inventory_service_db')\gexec