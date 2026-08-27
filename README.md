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

### Diagrama de Classes

![uml](images/class-diagram.png)
