# Minimundo — Jardda League

O **Jardda League** é um sistema destinado ao gerenciamento e à consulta de informações relacionadas ao futebol, abrangendo clubes, jogadores, treinadores, ligas, estádios e partidas.

O sistema permite cadastrar países e suas respectivas cidades, nas quais estão localizados os clubes e estádios. Cada clube pode participar de diferentes ligas ao longo do tempo, possuir jogadores em seu elenco e manter contratos com treinadores. Essas relações possuem informações sobre períodos de vínculo, previsão de encerramento e valores salariais, permitindo acompanhar o histórico profissional dos envolvidos.

As ligas são classificadas por abrangência (municipal, estadual, regional, nacional ou internacional) e por estilo de disputa (mata-mata, pontos corridos, amistoso, tira-teima, misto ou grupos).

Os contratos possuem um tipo. Os de jogadores podem ser **definitivos**, de **empréstimo** (identificando o clube dono do atleta) ou de **formação**; os de treinadores podem ser **definitivos** ou **interinos**. Um jogador possui no máximo um contrato ativo e, além dele, um empréstimo ativo; um treinador só pode ter um contrato ativo, e cada clube só pode ter um treinador ativo por vez. Um contrato só é considerado encerrado quando a data de término real é registrada, o que permite diferenciar a previsão inicial do que de fato aconteceu.

As partidas são registradas com informações sobre os clubes mandante e visitante, a liga, o estádio, a data, a rodada e o público presente. Não podem existir duas partidas entre os mesmos clubes na mesma data. Cada partida também possui um conjunto de estatísticas, incluindo gols, cartões e finalizações de ambas as equipes.

O sistema também prevê o armazenamento de imagens, inicialmente os escudos dos clubes. Os arquivos ficam em um serviço de **object storage** compatível com **S3**, em um bucket público, e o banco guarda apenas a referência ao arquivo (a chave) e seus metadados, como tamanho e data de upload. Cada clube pode ter várias imagens ao longo do tempo, mas apenas uma em uso.

Para evitar que atualizações simultâneas se sobreponham, as tabelas que sofrem alteração possuem um controle de versão (**bloqueio otimista**). O acesso ao banco é separado em dois perfis: o **administrador**, com todos os privilégios, e o **usuário comum**, apenas com leitura e sem acesso aos dados de contratos e salários. A segurança em nível de linha (**RLS**) está preparada e será ativada junto à autenticação da API.

O projeto utiliza o **PostgreSQL** como banco de dados principal, com uma estrutura relacional voltada à integridade e à consistência das informações. Também apresenta uma modelagem alternativa utilizando **MongoDB**, explorando as possibilidades de armazenamento documental.

Além disso, o sistema conta com uma API desenvolvida em Java e Spring Boot, responsável por disponibilizar consultas sobre os dados armazenados e imagens guardadas.

O objetivo do Jardda League é centralizar informações do universo futebolístico, permitindo consultas organizadas e relacionamentos entre diferentes entidades do domínio.
