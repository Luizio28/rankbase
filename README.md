# RankBase — Sistema Orientado a Objetos de Ligas, Ranks e Matchmaking

Plataforma web desenvolvida em **Java 21 + Spring Boot + H2 SQL + HTML/CSS/JS** para gerenciamento de ligas competitivas de qualquer jogo, com suporte a pontuação estilo ELO, ranks customizáveis, temporadas, equipes e resolução de partidas via interface ou API externa (inspirada no Fightcade).

## Como Executar o Projeto

### Pré-requisitos (Linux / Debian 13 ou Windows)
- **Java JDK 21** (ou 17+)
- **Apache Maven 3.9+**

### Passos para Execução
1. Extraia o arquivo `rankbase-project.zip` e entre na pasta do projeto:
   ```bash
   unzip rankbase-project.zip
   cd rankbase
   ```
2. Compile e inicie a aplicação com Maven:
   ```bash
   mvn spring-boot:run
   ```
3. Acesse no navegador:
   - **Sistema RankBase:** `http://localhost:8080`
   - **Console SQL H2:** `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/rankbasedb`, Usuário: `sa`, Senha em branco)
