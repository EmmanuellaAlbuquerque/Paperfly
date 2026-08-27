# Paperfly

### How to compile?

```sh
# In paperfly root/folder:
~$ mvn clean package
```

### How to run?

```sh
# In paperfly root/folder:
~$ java -jar target/paperfly-1.0-SNAPSHOT.jar
```

### Distribuição

`mvn package` também gera `target/paperfly-1.0-SNAPSHOT-all.jar`, um único
arquivo com o driver JDBC embutido. É o artefato que se entrega: basta ele e
um JRE 21.

```sh
~$ java -jar paperfly-1.0-SNAPSHOT-all.jar
```

O banco `paperfly.db` é criado na pasta de onde o comando roda, junto com os
relatórios `user_acess_report.txt` e `.html`. Na primeira execução, sem nenhum
usuário cadastrado, o acesso é liberado para o cadastro inicial.

### How to test?

```sh
~$ mvn test
```

Requer JDK 21. As fontes ficam em `src/main/java` e os testes em `src/test/java`.

### development environment

- Visual Studio Code

##### Extensions:

- vscjava.vscode-java-debug
- youmaycallmev.vscode-java-saber
- redhat.java

### UML

![uml](images/crosscut.png)

### Patterns Used (Padrões de Projeto)

Quantidade de padrões: 9

|      Padrão      |                                Onde foi utilizado                                 |
| :--------------: | :-------------------------------------------------------------------------------: |
|      Facade      |                       Abstrai as funcionalidades do sistema                       |
|    Singleton     |                Obter apenas uma instância da classe CompanyFacade                 |
|     Adapter      |             Autenticação em plataformas externas (Google e Linkedin)              |
| Template Methods |                        Geração de relatórios (TXT e HTML)                         |
|     Builder      |                          Utilizado nos Models de Férias                           |
|     Command      |                     Atualizar, buscar e adicionar empregados                      |
|     Memento      | Armazenar o estado de um empregado, possibilitando desfazer uma atualização feita |
|     Strategy     |       Estratégia que define os bônus no salário, baseado no banco de horas        |
|  Factory Method  |     Criação da persistência de usuários e de empregados (PersistenceFactory)      |

### Banco de dados

SQLite via JDBC. O schema é versionado em `src/main/resources/schema.sql` e
aplicado na abertura da conexão — todos os comandos são `CREATE ... IF NOT
EXISTS`. O arquivo `paperfly.db` é criado na pasta de execução e não é
versionado.

| Tabela     | Conteúdo                                                                 |
| :--------- | :----------------------------------------------------------------------- |
| `user`     | Uma linha por pessoa. `role` distingue `USER` de `EMPLOYEE`.              |
| `employee` | Atributos que o empregado acrescenta. PK é também FK para `user(id)`.     |
| `salary`   | Histórico salarial, com `effective_date`. FK para `user(id)`.             |

Senhas são guardadas como hash PBKDF2-HMAC-SHA256 com salt por usuário, no
formato `pbkdf2_sha256$iterações$salt$hash`. Nenhuma senha aparece em
`toString()` nem nos relatórios gerados.

A troca da serialização binária por SQLite não exigiu nenhuma alteração em
`business.control`: as implementações entram pelas fábricas em `infra`, por
trás de `IPersistence<E>`.

### API REST

O mesmo `CompanyFacade` do console é exposto por HTTP com [Javalin](https://javalin.io).
As rotas são finas: validam a entrada, chamam o Facade e traduzem para DTO —
nenhuma regra de negócio mora nelas.

```sh
# porta padrão 7070, ou a variável PORT, ou o primeiro argumento
~$ java -cp target/paperfly-1.0-SNAPSHOT-all.jar api.PaperflyApi 7070
```

Autenticação por token: `POST /api/login` devolve um token opaco que vai em
`Authorization: Bearer <token>`. Enquanto não houver nenhum usuário cadastrado,
o acesso é liberado para o cadastro inicial — mesma regra do console.

| Método   | Rota                              | O que faz                                              |
| :------- | :-------------------------------- | :----------------------------------------------------- |
| `GET`    | `/api/health`                     | Público                                                 |
| `POST`   | `/api/login`                      | Troca login e senha por um token                        |
| `POST`   | `/api/logout`                     | Invalida o token                                        |
| `GET`    | `/api/users`                      | Lista usuários                                          |
| `POST`   | `/api/users`                      | Cadastra usuário                                        |
| `DELETE` | `/api/users/{login}`              | Remove usuário                                          |
| `POST`   | `/api/users/{login}/salaries`     | Registra salário                                        |
| `GET`    | `/api/employees`                  | Lista empregados; `?fullname=` filtra                   |
| `POST`   | `/api/employees`                  | Cadastra empregado, com o tipo de férias pelo Builder   |
| `GET`    | `/api/employees/{id}`             | Consulta empregado                                      |
| `POST`   | `/api/employees/{id}/salaries`    | Registra o salário base                                 |
| `PUT`    | `/api/employees/{id}`             | Atualiza; com `bankOfHours` aplica a Strategy de bônus  |
| `PUT`    | `/api/employees/{id}/vacation`    | Define férias pelo Builder                              |

Nenhuma resposta carrega senha ou hash: as rotas devolvem DTOs, não as
entidades. O caminho do banco sai da propriedade `paperfly.database` ou da
variável `PAPERFLY_DATABASE`, o que permite apontar para um volume montado.

Duas limitações assumidas: as sessões vivem em memória e morrem com o
processo, e toda chamada passa por um lock, porque os controllers guardam
`TreeSet` mutáveis que não são thread-safe. As duas coisas precisariam mudar
antes de rodar mais de uma instância.

`POST /api/employees/undo` não existe de propósito — ver o bug conhecido em
`undoEmployeesUpdate`, que apaga empregados em vez de reverter a alteração.

### Diagrama de Classes

![uml](images/class-diagram.png)
