-- Bancos isolados por microsserviço no mesmo servidor PostgreSQL (propriedade exclusiva por usuário).

CREATE USER cadastromalha WITH PASSWORD 'cadastromalha';
CREATE DATABASE cadastromalha OWNER cadastromalha;
REVOKE ALL ON DATABASE cadastromalha FROM PUBLIC;
GRANT ALL PRIVILEGES ON DATABASE cadastromalha TO cadastromalha;

CREATE USER registroaprovacoes WITH PASSWORD 'registroaprovacoes';
CREATE DATABASE registroaprovacoes OWNER registroaprovacoes;
REVOKE ALL ON DATABASE registroaprovacoes FROM PUBLIC;
GRANT ALL PRIVILEGES ON DATABASE registroaprovacoes TO registroaprovacoes;

REVOKE ALL ON DATABASE planosvoo FROM PUBLIC;
GRANT ALL PRIVILEGES ON DATABASE planosvoo TO planosvoo;
