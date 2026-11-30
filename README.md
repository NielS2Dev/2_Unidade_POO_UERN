# NGameCritics (JavaFX + MySQL)

## Configurar a conexão
Edite **`src/main/java/app/db/Conexao.java`** (HOST, PORTA, BANCO, USUARIO, SENHA).
Padrão: `localhost:3306`, banco `ngamecritics`, usuário `root`, senha `12345678`.

## Rodar
1. Execute o script SQL original (ele recria o banco do zero: `DROP DATABASE IF EXISTS`):
   `mysql -u root -p < ngamecritics.sql`
2. Na raiz do projeto (pasta do pom.xml): `mvn javafx:run`
   (rode da raiz: a pasta `capas/` é lida a partir do diretório atual)

## Capas
Coloque as imagens em `capas/` com os nomes que estão em JOGO.capa (veja `capas/LEIAME.txt`).
Sem o arquivo, aparece a imagem padrão `src/main/resources/fxml/capa_padrao.png`.

## Logins do script
`Niel` / `admin@uern.br` (ADMIN) e `GuiLacerda`, `Geovane26`, `SayanBr`, `MariClara`, `JoaoV` (USER); senha de todos: `1234`.


<h1>COMO INSTALAR O MAVEN NO LINUX E NO WINDOWS </h1>  
