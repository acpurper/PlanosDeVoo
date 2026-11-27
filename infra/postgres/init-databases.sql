-- Bancos isolados por microsserviço no mesmo servidor PostgreSQL (propriedade exclusiva por usuário).

CREATE USER cadastromalha WITH PASSWORD 'cadastromalha';
CREATE DATABASE cadastromalha OWNER cadastromalha;
REVOKE ALL ON DATABASE cadastromalha FROM PUBLIC;
GRANT ALL PRIVILEGES ON DATABASE cadastromalha TO cadastromalha;

REVOKE ALL ON DATABASE planosvoo FROM PUBLIC;
GRANT ALL PRIVILEGES ON DATABASE planosvoo TO planosvoo;

