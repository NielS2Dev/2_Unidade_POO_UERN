<img width="1671" height="969" alt="image" src="https://github.com/user-attachments/assets/0ea4dce9-c95d-4df2-870a-4dd267835c26" /># NGameCritics

<p align="center">
  <a href="https://youtu.be/tYEIHUvww9M"><img src="https://img.shields.io/badge/%E2%96%B6%20Assistir%20o%20v%C3%ADdeo-YouTube-FF0000?style=for-the-badge&logo=youtube&logoColor=white" alt="Assistir o vídeo no YouTube"></a>
  <a href="#instalação-das-ferramentas"><img src="https://img.shields.io/badge/%E2%AC%87%20Baixar%20o%20necess%C3%A1rio-Instala%C3%A7%C3%A3o-2E7D32?style=for-the-badge" alt="Ir para a instalação das ferramentas"></a>
  <a href="#como-executar"><img src="https://img.shields.io/badge/%F0%9F%9A%80%20Executar%20o%20projeto-Como%20executar-1565C0?style=for-the-badge" alt="Ir direto para Como executar"></a>
</p>

> **Quer pular direto para a prática?** Use os botões acima: o vermelho abre o vídeo no YouTube, o verde leva para **o que instalar** (JDK, Maven e MySQL) e o azul leva para **como executar o código**.

Sistema desktop para catalogar jogos e reunir avaliações e reviews da comunidade. Trabalho interdisciplinar da Unidade 3 de Programação Orientada a Objetos (UERN – Natal), integrado com Banco de Dados.

Interface em **JavaFX (FXML + CSS)**, back-end em **Java puro** com **JDBC** e banco **MySQL**. Não usa JPA/Hibernate nem `@Entity`: todo acesso aos dados é feito com SQL escrito à mão, em `PreparedStatement`.

## Vídeo de demonstração

<p align="center">
  <a href="https://youtu.be/tYEIHUvww9M">
    <img src="https://img.youtube.com/vi/tYEIHUvww9M/maxresdefault.jpg" alt="Assistir ao vídeo de demonstração" width="640">
  </a>
  <br>
  ▶️ <b>Clique na imagem para assistir no YouTube</b>
</p>

## Telas do sistema

### Login
![Login](https://i.ibb.co/KzLkJF8T/Captura-de-tela-de-2026-11-30-13-11-05.png)

### Cadastro de usuário
![Cadastro](https://i.ibb.co/bjcSVHjg/Captura-de-tela-de-2026-11-30-13-11-12.png)

### Catálogo de jogos (busca e filtros)
![Catálogo](https://i.ibb.co/gbn1tzts/Captura-de-tela-de-2026-11-30-13-11-22.png)

## O que o sistema faz

- **Login e cadastro** de usuários (por e-mail ou nick). Também dá para entrar como **visitante**, deixando os campos vazios: só navega, não avalia nem escreve.
- **Catálogo de jogos** em cards, com busca por nome e filtros por gênero, plataforma e promoção.
- **Detalhes do jogo**: capa, preço, gêneros, plataformas, nota média, reviews da comunidade e comentários.
- **Avaliação** de 0 a 10. Cada usuário avalia um jogo uma vez (se avaliar de novo, a nota é atualizada) e a nota média do jogo é recalculada na mesma transação.
- **Reviews e comentários**: publicar review num jogo e comentar reviews de outros usuários.
- **Minhas reviews** e **Minhas avaliações**: telas com tabela para listar, editar e excluir só o que é do próprio usuário.
- **Área do ADMIN**: cadastrar jogo (com capa, gêneros e plataformas) e listar usuários com busca.

### CRUD completo e consulta

- **CRUD completo:** reviews (`ReviewDAO`) e avaliações (`AvaliacaoDAO`). Inserção na tela do jogo, listagem/edição/exclusão em "Minhas reviews" e "Minhas avaliações".
- **Consulta ao banco:** a tela do catálogo (`JogoDAO.listar`) monta a consulta de acordo com os filtros escolhidos, usando `JOIN`, `EXISTS` e uma subconsulta com `GROUP_CONCAT` para trazer as plataformas de cada jogo já formatadas.

## Estrutura do projeto

```
src/main/java/app
├── Main.java            ponto de entrada (splash -> login)
├── Navegador.java       troca de telas (carrega os FXML)
├── Sessao.java          usuário logado e jogo selecionado
├── Ui.java              alertas, formatação e mensagens de erro do SQL
├── Capas.java           leitura/cópia das imagens de capa
├── db/Conexao.java      conexão JDBC
├── modelo/              classes que representam as tabelas
├── dao/                 SQL e acesso ao banco
└── controller/          lógica das telas

src/main/resources/fxml  telas (.fxml), style.css e imagens
```

### Como as camadas se dividem

**Modelo** (`app.modelo`): classes simples (`Usuario`, `Jogo`, `Genero`, `Plataforma`, `Avaliacao`, `Review`, `Comentario`) com atributos, getters e setters. Algumas têm campos extras só para exibição, como `nomeJogo` e `nickAutor`, preenchidos por `JOIN`.

**DAO** (`app.dao`): uma classe por tabela principal. É onde ficam todos os comandos SQL. Todos os valores vão por parâmetro (`?`), nunca concatenados. Cada método abre a conexão com `try-with-resources`. Operações que mexem em mais de uma tabela rodam em **transação** (`setAutoCommit(false)`, `commit` e `rollback` em caso de erro):
- `JogoDAO.inserir` grava `JOGO`, `JOGO_GENERO` e `JOGO_PLATAFORMA` juntos.
- `AvaliacaoDAO` grava/altera/remove a avaliação e chama `JogoDAO.recalcularNotaMedia` com a mesma conexão.
- Os métodos de alterar e excluir de reviews e avaliações incluem `idUsuario` no `WHERE`, então um usuário não mexe no que é de outro.

**Conexão** (`app.db.Conexao`): guarda host, porta, banco, usuário e senha e devolve uma `Connection` via `DriverManager`. É o único lugar que precisa ser alterado para trocar as configurações do banco.

**Controller** (`app.controller`): cada tela tem um controller ligado ao seu FXML com `@FXML`. Eles validam os campos, chamam os DAOs e atualizam a tela. `TelaBase` concentra o que se repete (cabeçalho com nick e nível, barra lateral, logout e esconder botões de admin).

**Interface**: as telas são arquivos FXML estilizados por um único `style.css`. O `Navegador` carrega o FXML da tela pedida e troca a cena da janela.

## Tecnologias

- Java 17
- JavaFX 21.0.5
- MySQL + `mysql-connector-j` 8.4.0 (driver JDBC)
- Maven

## Instalação das ferramentas

Você precisa de **JDK 17 ou superior**, **Maven** e **MySQL**. O JavaFX não precisa ser instalado: o Maven baixa sozinho.

### Windows

**1. JDK 17.** Pelo terminal (PowerShell):
```powershell
winget install EclipseAdoptium.Temurin.17.JDK
```
Ou baixe o instalador em https://adoptium.net e marque a opção de configurar o `JAVA_HOME` e o `PATH` durante a instalação.

**2. Maven.**
1. Baixe o arquivo `Binary zip archive` em https://maven.apache.org/download.cgi
2. Extraia em uma pasta fixa, por exemplo `C:\apache-maven-3.9.9`
3. Abra *Editar as variáveis de ambiente do sistema* → *Variáveis de Ambiente*
4. Em *Variáveis do sistema*, clique em *Novo*: nome `MAVEN_HOME`, valor `C:\apache-maven-3.9.9`
5. Edite a variável `Path` e adicione `%MAVEN_HOME%\bin`
6. Confirme que o `JAVA_HOME` também existe e aponta para a pasta do JDK (ex.: `C:\Program Files\Eclipse Adoptium\jdk-17...`)

**3. MySQL.**
1. Baixe o *MySQL Installer* em https://dev.mysql.com/downloads/installer/
2. Escolha *Server only* (ou *Developer Default*, se quiser o Workbench)
3. Quando pedir a senha do `root`, use `12345678` (a mesma que está em `Conexao.java`) ou outra, e depois altere o `Conexao.java`
4. Deixe o MySQL como serviço do Windows para iniciar sozinho

**4. Teste.** Feche e abra o terminal de novo e rode:
```powershell
java -version
mvn -version
mysql --version
```
Se o `mysql` não for reconhecido, adicione `C:\Program Files\MySQL\MySQL Server 8.0\bin` ao `Path`.

### Linux (Ubuntu / Debian)

**1. JDK, Maven e MySQL:**
```bash
sudo apt update
sudo apt install openjdk-17-jdk maven mysql-server
```

**2. Subir o MySQL:**
```bash
sudo systemctl start mysql
sudo systemctl enable mysql
```

**3. Senha do root.** No Ubuntu o `root` do MySQL vem sem senha e autentica pelo sistema, o que impede o JDBC de conectar. Defina a senha:
```bash
sudo mysql
```
```sql
ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY '12345678';
FLUSH PRIVILEGES;
EXIT;
```
(Se preferir outra senha, altere também em `Conexao.java`.)

**4. Teste:**
```bash
java -version
mvn -version
mysql --version
```

Em outras distribuições, troque o `apt` pelo gerenciador da sua (`dnf`, `pacman`...). Os nomes dos pacotes são parecidos.

## Como executar

1. Clone o repositório:
   ```bash
   git clone https://github.com/NielS2Dev/2_Unidade_POO_UERN.git
   cd 2_Unidade_POO_UERN
   ```

2. Crie o banco rodando o script SQL (ele recria o banco do zero, com `DROP DATABASE IF EXISTS`):
   ```bash
   mysql -u root -p < ngamecritics.sql
   ```

3. Confira a conexão em `src/main/java/app/db/Conexao.java`. O padrão é:

   | Campo   | Valor          |
   |---------|----------------|
   | Host    | `localhost`    |
   | Porta   | `3306`         |
   | Banco   | `ngamecritics` |
   | Usuário | `root`         |
   | Senha   | `12345678`     |

4. Na raiz do projeto (onde está o `pom.xml`), execute:
   ```bash
   mvn javafx:run
   ```
   Rode sempre da raiz, porque a pasta `capas/` é lida a partir do diretório atual. Na primeira vez o Maven baixa as dependências, então pode demorar um pouco.

### Vídeo do programa executando

Veja o passo a passo acima na prática, com o sistema rodando:

<p align="center">
  <a href="https://youtu.be/ID_DO_SEGUNDO_VIDEO">
    <img src="https://img.youtube.com/vi/ID_DO_SEGUNDO_VIDEO/hqdefault.jpg" alt="Como executar o projeto no Linux" width="640">
  </a>
  <br>
  ▶️ <b>Clique na imagem para ver como executar o projeto no Linux</b>
</p>

](https://youtu.be/yfhIvN_zrb8)
### Problemas comuns

| Mensagem / sintoma | O que fazer |
|---|---|
| `mvn` não é reconhecido | Maven fora do `Path`. Refaça o passo do Maven e abra um terminal novo |
| `JAVA_HOME` não definido | Aponte o `JAVA_HOME` para a pasta do JDK 17 |
| "Não foi possível conectar ao banco" | MySQL desligado ou host/porta errados em `Conexao.java` |
| "Usuário ou senha do MySQL incorretos" | Ajuste `USUARIO` e `SENHA` em `Conexao.java` |
| "O banco 'ngamecritics' não existe" | Rode o script `ngamecritics.sql` |

### Capas dos jogos

O banco guarda só o nome do arquivo (coluna `JOGO.capa`). As imagens ficam na pasta `capas/`, na raiz do projeto. Se o arquivo não existir, aparece uma imagem padrão. Ao cadastrar um jogo pela tela, a capa escolhida é copiada para essa pasta.

### Logins de teste

Vêm do script SQL. A senha de todos é `1234`.

| Usuário                    | Nível |
|----------------------------|-------|
| `Niel` ou `admin@uern.br`  | ADMIN |
| `GuiLacerda`               | USER  |
| `Geovane26`                | USER  |
| `SayanBr`                  | USER  |
| `MariClara`                | USER  |
| `JoaoV`                    | USER  |

## Observações

- As senhas ficam em texto puro no banco, como já era no script original da disciplina de Banco de Dados.
- O cadastro tem um botão de foto de perfil desativado, porque o banco não possui coluna para isso.
- "Esqueci a senha" ainda não foi implementado.

## Equipe

- COLOCAR_NOMES_DOS_INTEGRANTES_AQUI

Diagrama de sequência do sistema: `src/main/resources/fxml/Diagrama_de_Sequncia.pdf`.
