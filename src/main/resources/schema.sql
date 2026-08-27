-- Schema do Paperfly (SQLite).
--
-- Uma pessoa e sempre uma linha em `user`. A coluna `role` distingue o usuario
-- comum do empregado, e `employee` guarda so os atributos que o empregado
-- acrescenta -- por isso sua PK e tambem a FK para `user`.
--
-- Duas observacoes sobre desvios da especificacao original:
--
--  * `salary` referencia `user(id)`, nao `employee`. Registrar salario e uma
--    operacao do UserForm, disponivel para usuario comum; prender salario a
--    `employee` descartaria silenciosamente esses registros. Como todo
--    empregado tambem e um `user`, a FK para `user(id)` e um superconjunto e
--    preserva a intencao.
--
--  * `employee.bank_of_hours` nao estava na especificacao, mas o saldo passou
--    a existir no modelo quando o Strategy de bonus deixou de ser fixo.

CREATE TABLE IF NOT EXISTS user (
  id            INTEGER PRIMARY KEY AUTOINCREMENT,
  login         TEXT    NOT NULL UNIQUE,
  password_hash TEXT    NOT NULL,
  birth_date    TEXT    NOT NULL,
  kind_vacation TEXT,
  role          TEXT    NOT NULL CHECK (role IN ('USER', 'EMPLOYEE'))
);

CREATE TABLE IF NOT EXISTS employee (
  user_id       INTEGER PRIMARY KEY REFERENCES user(id) ON DELETE CASCADE,
  fullname      TEXT    NOT NULL,
  address       TEXT,
  email         TEXT,
  phone         TEXT,
  bank_of_hours INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS salary (
  id             INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id        INTEGER NOT NULL REFERENCES user(id) ON DELETE CASCADE,
  price          REAL    NOT NULL,
  years_of_work  INTEGER NOT NULL,
  effective_date TEXT    NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_user_role    ON user(role);
CREATE INDEX IF NOT EXISTS idx_salary_user  ON salary(user_id);
