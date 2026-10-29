#!/bin/bash
set -e

echo "========================================="
echo "Initializing multiple databases..."
echo "========================================="

declare -A DB_CONFIG
DB_CONFIG["${SURVEY_DB_NAME}"]="${SURVEY_DB_USERNAME}:${SURVEY_DB_PASSWORD}"

# Define databases and their credentials
for DB_NAME in "${!DB_CONFIG[@]}"; do
    IFS=':' read -r USERNAME PASSWORD <<< "${DB_CONFIG[$DB_NAME]}"
    
    echo "Creating database: $DB_NAME with user: $USERNAME"
    
    psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
        CREATE USER ${USERNAME} WITH PASSWORD '${PASSWORD}';
        CREATE DATABASE ${DB_NAME} OWNER ${USERNAME};
        GRANT ALL PRIVILEGES ON DATABASE ${DB_NAME} TO ${USERNAME};
EOSQL
    psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$DB_NAME" <<-EOSQL
        GRANT ALL ON SCHEMA public TO ${USERNAME};
        ALTER SCHEMA public OWNER TO ${USERNAME};
EOSQL
done

echo "========================================="
echo "Databases created successfully!"
echo "========================================="
