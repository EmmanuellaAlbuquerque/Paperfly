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

### Diagrama de Classes

![uml](images/class-diagram.png)
