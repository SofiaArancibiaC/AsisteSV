-- ============================================================================
-- AsisteSV - Creacion de bases de datos
-- ----------------------------------------------------------------------------
-- Este script se ejecuta con psql dentro del contenedor de PostgreSQL.
-- Aqui se declaran las bases de datos de cada microservicio.
--
-- Para agregar una nueva base de datos, duplica el bloque SELECT/\gexec
-- cambiando el nombre por el del nuevo microservicio.
-- ============================================================================

\set ON_ERROR_STOP on

-- Base de datos del microservicio ms-asiste-api.
-- El nombre debe coincidir con el de application.yml:
--   jdbc:postgresql://localhost:5433/asiste-api
SELECT 'CREATE DATABASE "asiste-api" ENCODING ''UTF8'' TEMPLATE template0'
WHERE NOT EXISTS (
    SELECT 1 FROM pg_database WHERE datname = 'asiste-api'
)
\gexec
