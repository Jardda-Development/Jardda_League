# Jardda League

Banco de dados relacional de futebol (clubes, ligas, estádios, jogadores, técnicos, contratos e partidas), modelado em PostgreSQL, com API em Spring Boot, controle de acesso por roles e Row Level Security, cache em Redis e imagens em um object store. O modelo também foi convertido para MongoDB, por pedido do professor da disciplina, apenas como exercício acadêmico.

> **Aviso sobre os dados:** os nomes de **clubes, ligas e estádios** são reais. **Jogadores, técnicos, contratos, salários, partidas e estatísticas são fictícios**, criados apenas para testar o modelo. Nenhum dado deste repositório representa fatos reais sobre pessoas ou eventos reais.

## Problema

O projeto nasceu de um trabalho acadêmico de banco de dados. Eu e meu companheiro de equipe reescrevemos o modelo do zero para praticar modelagem relacional de ponta a ponta: integridade referencial, regras de negócio no próprio banco, modelagem temporal (contratos e participação em ligas) e controle de acesso. O objetivo é portfólio na área de Engenharia e Arquitetura de Dados, com custo zero de infraestrutura.

## Dados

O schema `jardda_league` tem 14 tabelas:

- **Localização:** `pais`, `cidade`
- **Entidades:** `clube`, `liga`, `estadio`, `jogador`, `tecnico`
- **Vínculos com período:** `clube_liga`, `clube_jogador`, `clube_tecnico`
- **Jogos:** `partida`, `estatistica_partida`
- **Mídia:** `midia`, `clube_imagem` (o arquivo fica no object store; o banco guarda a chave)

O diagrama entidade-relacionamento e o minimundo estão em [`docs/`](docs/).

## Arquitetura

```mermaid
flowchart LR
    C[Postman / cliente] --> API[API Spring Boot]
    API -->|api_user| PG[(PostgreSQL - Neon)]
    API <-->|cache| R[(Redis)]
    API -->|upload via S3| OS[(Supabase Storage)]
    C -->|URL pública da imagem| OS
    PG -. modelo convertido .-> MG[(MongoDB - Atlas)]
```

- **PostgreSQL (Neon):** banco principal.
- **API Spring Boot:** consultas e duas operações de escrita.
- **Redis:** cache de uma das consultas.
- **Supabase Storage:** object store dos escudos, com envio pelo protocolo S3.
- **MongoDB (Atlas):** modelo convertido por requisição do professor, apenas para fins de aprendizado acadêmico. Não é usado pela API nem no dia a dia do banco.

## Stack

- **PostgreSQL** no **Neon** (plano gratuito). Migrei do Supabase por limitações do plano gratuito, além de maior grau de aprendizado através do Neon.
- **Java** e **Spring Boot** (Web, Data JPA, Data Redis) na API.
- **Redis** (em container Docker local).
- **Supabase Storage** com o AWS SDK para S3.
- **MongoDB** no **Atlas** (plano gratuito), usado só para a conversão do modelo pedida pelo professor.
- **JUnit**, **Mockito** e **Testcontainers** nos testes.
- **Postman** para testar as requisições.

## Como rodar o banco

Pré-requisitos: uma conta no Neon, um cliente SQL (ou o editor SQL do próprio Neon) e, para a parte do Mongo, uma conta no Atlas.

Crie um projeto no Neon e, conectado como `neondb_owner`, execute em ordem (detalhes em [`sql/ordem_sql.md`](sql/ordem_sql.md)):

1. `sql/schema/criacao_schema_e_tabelas.sql`
2. `sql/object_storage/criacao_tabelas_object_storage.sql`
3. `sql/security/criacao_roles.sql`
4. `sql/security/politicas_grant.sql` (troque `<SENHA>` só na cópia executada)
5. `sql/security/rls/politicas_rls.sql`
6. `sql/security/rls/enable_rls.sql`
7. `sql/seed/dados_jardda_league.sql` (opcional). Usa ids fixos, então deve rodar **uma única vez**, em um schema recém-criado. Para repetir, use `TRUNCATE ... RESTART IDENTITY CASCADE` antes.

(Opcional) Mongo: crie as coleções com os arquivos em `mongodb/collections` (pelo `mongosh` ou pelo Compass).

## API (Spring Boot)

API sobre o schema `jardda_league`, em camadas (controller, service, repository, entity), com DTOs nas respostas. O código fica em [`backend/`](backend/).

### Requisitos

- Java 21 ou superior (use o wrapper `./mvnw`)
- O banco criado conforme a seção anterior
- Redis (opcional: sem ele, a API responde direto pelo banco)
- Um bucket público no object store, com credenciais S3
- Docker, para o Redis local e para os testes

### Variáveis de ambiente

Copie `backend/.env.example` para `backend/.env` e preencha. O `.env` fica **fora do controle de versão**.

| Variável | Conteúdo |
|----------|----------|
| `DB_HOST`, `DB_PORT`, `DB_NAME` | dados da conexão do Neon |
| `DB_USER`, `DB_PASS` | `api_user` e a senha definida no grant |
| `REDIS_HOST`, `REDIS_PORT` | opcionais (padrão `localhost` e `6379`) |
| `S3_ENDPOINT`, `S3_REGION` | endpoint S3 (`.../storage/v1/s3`) e região |
| `S3_ACCESS_KEY`, `S3_SECRET_KEY` | chaves S3 do storage |
| `S3_BUCKET` | nome do bucket (`midia`) |
| `S3_PUBLIC_URL` | URL pública base do bucket |

O Spring não lê o `.env` sozinho: carregue as variáveis no terminal ou em *Run > Edit Configurations* no IntelliJ.

Se a conexão com o Neon falhar, confira se o banco exige SSL e, se for o caso, acrescente `?sslmode=require` ao nome do banco na URL.

### Como rodar

```bash
docker run -d --name redis-jardda -p 6379:6379 redis:8
cd backend
set -a; source .env; set +a
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`.

### Rotas

Todos os filtros são opcionais e combinados com `AND`. Texto em `nome` e `estadio` é "contém", sem diferenciar maiúsculas. `pais`, `clube`, `clubeCasa` e `clubeFora` comparam o nome exato. Rotas marcadas com `[paginada]` devolvem páginas (veja abaixo).

```
GET /cidades                      nome, pais, paisId
GET /cidades/{id}
GET /cidades/{id}/estadios        nome, clube, clubeId
GET /cidades/{id}/clubes          nome

GET /clubes                       nome, pais, cidadeId, paisId
GET /clubes/{id}
GET /clubes/{id}/estadios         nome
GET /clubes/{id}/partidas         rodada, ligaId, estadio, estadioId   [paginada]
GET /clubes/{id}/elenco           apenasAtivos
GET /clubes/{id}/tecnicos         apenasAtivos
GET /clubes/{id}/ligas            apenasAtivos

GET /estadios                     nome, clube, cidadeId, clubeId
GET /estadios/{id}
GET /estadios/{id}/partidas       clubeCasa, clubeFora, rodada, ligaId   [paginada]

GET /jogadores                    nome, pais, paisId   [paginada]
GET /jogadores/{id}
GET /jogadores/{id}/contratos     apenasAtivos
GET /jogadores/{id}/clube-atual

GET /ligas                        nome, pais, paisId
GET /ligas/{id}
GET /ligas/{id}/partidas          clubeCasa, clubeFora, rodada, estadio, estadioId   [paginada]
GET /ligas/{id}/clubes            apenasAtivos   [com cache]

GET /paises
GET /paises/{id}
GET /paises/{id}/cidades          nome
GET /paises/{id}/ligas            nome
GET /paises/{id}/clubes           nome, cidadeId
GET /paises/{id}/jogadores        nome   [paginada]
GET /paises/{id}/tecnicos         nome   [paginada]

GET /partidas                     clubeCasa, clubeFora, rodada, ligaId, estadio, estadioId   [paginada]
GET /partidas/{id}
GET /partidas/{id}/estatisticas

GET /tecnicos                     nome, pais, paisId   [paginada]
GET /tecnicos/{id}
GET /tecnicos/{id}/contratos      apenasAtivos

PATCH /jogadores/{id}             corpo JSON: lesionado, versao
POST  /clubes/{id}/imagem         form-data: arquivo (PNG, JPEG ou WEBP, até 2 MB)
```

`apenasAtivos=true` devolve só os vínculos sem data de término (contrato ou participação em liga em andamento).

### Paginação

As rotas de partidas, jogadores e técnicos aceitam `?page=0&size=10`. O padrão é 10 itens por página e o máximo é 30. A ordem é fixa (partidas por data, jogadores e técnicos por nome) e o parâmetro `sort` é ignorado.

```json
{
  "itens": [ { "id": 1, "clubeCasa": "...", "clubeFora": "...", "rodada": 1 } ],
  "pagina": 0,
  "tamanho": 10,
  "totalElementos": 12,
  "totalPaginas": 2
}
```

Uma página além do fim devolve `itens` vazio com status 200.

### Bloqueio otimista

O `PATCH /jogadores/{id}` exige a `versao` que o cliente leu:

```json
{ "lesionado": true, "versao": 0 }
```

Se outra requisição alterou o jogador antes, a resposta é **409** e o cliente deve ler o recurso novamente. Isso evita a atualização perdida.

### Cache

`GET /ligas/{id}/clubes` usa *cache-aside* no Redis, com validade de 10 minutos. Se o Redis estiver fora do ar, a rota continua respondendo pelo banco. A troca assumida: o dado pode ficar até 10 minutos desatualizado.

### Escudos dos clubes

O `POST /clubes/{id}/imagem` envia o arquivo ao bucket pelo protocolo S3, registra em `midia` e `clube_imagem` e marca o escudo anterior como fora de uso. A resposta é o clube com a nova `imagemUrl`.

### Erros

Os erros saem no mesmo formato:

```json
{
  "title": "Recurso não encontrado",
  "status": 404,
  "details": "Clube com id 99 não encontrado.",
  "timestamp": "2026-11-15T23:10:00"
}
```

- **400:** parâmetro ou corpo inválido, ou tipo de arquivo não aceito.
- **404:** o id não existe, o id de um filtro não existe ou nenhum resultado bate com os filtros.
- **409:** conflito de versão.
- **413:** arquivo acima do limite.
- **500:** erro inesperado, com mensagem genérica. O detalhe fica só no log do servidor.

### Testando com o Postman

A coleção [`postman/jardda-league.postman_collection.json`](postman/jardda-league.postman_collection.json) reúne as requisições. Confira as variáveis `baseUrl` e `id` antes de rodar.

### Testes automatizados

```bash
cd backend
./mvnw test
```

Cobrem services (Mockito), repositories (PostgreSQL real com Testcontainers), controllers, formato dos erros, troca de role e a subida da aplicação. O Docker precisa estar ativo.

### Limitações e próximos passos

- **Não há autenticação:** qualquer pessoa com acesso à API pode usar as rotas de escrita. O próximo passo é o Spring Security.
- O tipo do arquivo enviado é conferido pelo `Content-Type`, não pelo conteúdo.
- Se a gravação no banco falhar depois do upload, o arquivo fica órfão no bucket.

## Políticas de acesso

| Role | Login | Permissão |
|------|-------|-----------|
| `neondb_owner` | sim | dono das tabelas, usado só para manter a estrutura (ignora o RLS) |
| `api_user` | sim | usado pela API; sem privilégios próprios (`NOINHERIT`) |
| `normal_user` | não | somente leitura em todas as tabelas |
| `admin` | não | todos os privilégios nas tabelas e sequences |

A cada transação, a API executa `SET LOCAL ROLE`: transações de leitura assumem `normal_user` e as de escrita assumem `admin`. Isso fica centralizado no `RoleTransactionManager`.

Pontos importantes:

- `GRANT` define **o que** a role pode fazer; a política de RLS define **em quais linhas**. Os dois precisam liberar.
- `SET LOCAL` vale só até o fim da transação, então a role não vaza para outra requisição pelo pool.
- Fora de uma transação, o `api_user` não acessa nada.
- É preciso `USAGE` no schema, e o `admin` precisa de permissão nas **sequences** para inserir.
- Tabela nova herda os privilégios padrão, mas precisa da própria política de RLS.

**Por que troca de role por transação:** a API mantém uma única conexão configurada e ainda aplica o menor privilégio em cada operação. A escolha da role depende do tipo da transação, não de quem fez a requisição.

### Testes

| Cenário (conectado como `api_user`) | Esperado |
|----------|----------|
| transação de leitura | assume `normal_user` |
| transação de escrita | assume `admin` |
| `INSERT` como `normal_user` | negado |
| `INSERT` como `admin` | permitido |
| acesso fora de transação | negado |

## Decisões de modelagem

- **Mandante:** `time_1` é sempre o mandante, e `time_2` o visitante, com `CHECK` para que sejam clubes diferentes.
- **País derivado via cidade:** clube e estádio não têm coluna de país. Ele vem da cidade, para ter uma única fonte de verdade.
- **Contrato com previsão e término:** a previsão (expectativa na assinatura) é separada do término real, que só é preenchido quando acontece. Contrato ativo é o que não tem término.
- **Contratos ativos:** índices únicos parciais garantem um contrato ativo por técnico e, para o jogador, um não-empréstimo e um empréstimo ativos.
- **Controle de versão:** a coluna `versao` permite o bloqueio otimista.
- **Clube e liga com período:** `clube_liga` tem entrada e saída, para guardar o histórico.
- **Lesão como booleano:** em vez de um departamento médico, `lesionado` fica no jogador (existem jogadores lesionados sem clube).
- **Estatística em tabela separada:** `estatistica_partida` é 1:1 com `partida`. Escolhi separar para manter `partida` enxuta, aceitando o custo de um `JOIN`.
- **`CHECK` com lista fixa em vez de `ENUM`:** mais simples de alterar.
- **Estádio com clube opcional:** estádios podem ser compartilhados.
- **Datas validadas no banco:** `CHECK` entre 1900-01-01 e a data atual.
- **Salário:** `NUMERIC(10,2)`, valor anual em dólares.

## PostgreSQL x MongoDB

A conversão para MongoDB foi uma requisição do professor da disciplina e foi feita somente para aprendizado acadêmico: ela não tem efeito real sobre o banco nem é usada no dia a dia do projeto, que roda inteiramente em PostgreSQL. As 12 tabelas viraram 6 coleções (`clubes`, `ligas`, `estadios`, `tecnicos`, `jogadores`, `partidas`). A descrição campo a campo está no arquivo `modelo_mongodb.md`.

**O que foi embutido**
- País e cidade viram subdocumentos.
- Contratos ficam como um array dentro de jogador e técnico.
- O histórico de ligas fica como um array dentro do clube.
- A estatística vira um subdocumento da partida (era 1:1).

**O que ficou como referência:** onde um documento aponta para outro (por exemplo, partida para clube), guardo o id e uma cópia do nome. Isso evita junções nas leituras comuns, ao custo de a cópia poder ficar desatualizada.

**O que o MongoDB não garante e o PostgreSQL garantia**
- Chaves estrangeiras (integridade entre coleções).
- `CHECK` de intervalo de datas, `termino > inicio` e `time_1 <> time_2`.
- Um único contrato ativo por pessoa (o índice parcial não se aplica a arrays embutidos).

Essas regras passam a ser responsabilidade da aplicação.

**Minha avaliação:** o domínio de futebol é fortemente relacional (vínculos N:N com período, partidas que referenciam dois clubes, classificação calculada por agregação). Por isso, o PostgreSQL é a escolha principal e a única base realmente usada. A conversão serviu só para comparar, na prática acadêmica, as duas formas de modelar. Não há carga real no Mongo: apenas as coleções e, opcionalmente, dados de exemplo fictícios.

## Aprendizados

- **Erros recorrentes de DDL:** vírgulas faltando, `FOREIGN KEY` sem parênteses, `CHECK` sem o nome da coluna, datas sem aspas. O hábito que ajuda é rodar o script do zero num schema de teste a cada mudança.
- **Transações:** depois de um erro dentro de uma transação, o Postgres ignora tudo até o `ROLLBACK` (erro 25P02).
- **Cargas e ids:** a sequência do `SERIAL` não volta atrás quando uma transação falha, então ids digitados à mão na carga só funcionam em um schema recém-criado. Para repetir uma carga, é preciso esvaziar as tabelas e reiniciar as sequências.
- **Permissões em camadas:** `USAGE` no schema, permissão na tabela e permissão na sequence são coisas distintas.
- **Object store:** o bucket não participa da transação do banco, então a ordem das operações importa.
- **Modelagem em documentos:** escolher o que embutir e o que referenciar é uma decisão sobre como os dados serão lidos.

## Uso de IA

Usei o Claude (Anthropic) e o ChatGPT (OpenIA) como ferramentas de **consulta e de melhoria da arquitetura**: revisão do schema, apoio no código e nos testes da API, discussão das alternativas de políticas de acesso e dos trade-offs entre PostgreSQL e MongoDB, montagem deste README e explicação de erros. A IA também gerou os dados utilizados no banco, devido ao tamanho do escopo do banco, além de auxiliar na construção dos scripts do MongoDB. As decisões de escopo e de modelagem, a execução dos scripts e os testes foram feitos pela equipe.
