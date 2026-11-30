# Ordem de execução dos scripts SQL

Rode os scripts nesta ordem, conectado como **`neondb_owner`** (dono das tabelas). Cada passo depende do anterior.

| Ordem | Arquivo | O que faz |
| --- | --- | --- |
| 0 | *(arquivo de roles, fora do Git)* | Cria os logins `admin` e `normal_user` com senha. Os comandos estão no README com `<senha-forte>`;
| 1 | `sql/schema/criacao_schema_e_tabelas.sql` | Cria o schema `jardda_league` e as 12 tabelas do modelo, com índices e constraints. |
| 2 | `sql/security/politicas_grant.sql` | Dá os privilégios aos dois logins (`admin` completo, `normal_user` só leitura) e define os privilégios padrão para tabelas futuras. |
| 3 | `object_storage/sql/criacao_tabelas_object_storage.sql` | Cria `midia` e `clube_imagem`. Roda depois do GRANT, para herdar os privilégios padrão do passo 2. |
| 4 | `sql/security/rls/revoke_grants.sql` | Retira do `normal_user` a leitura de `clube_liga`, `clube_jogador` e `clube_tecnico`. |
| 5 | `sql/seed/dados_jardda_league.sql` | Carga de dados de exemplo (opcional). |
| 6 | `sql/security/rls/politicas_rls.sql` | Cria as policies de RLS (25). Ainda não ativam nada. |
| 7 | `sql/security/rls/enable_rls.sql` | **Interruptor da RLS.** Só rodar quando o Spring Security estiver pronto. |

## Observações

- **Passo 7 (enable):** com a RLS ligada, uma tabela sem policy para um cargo fica sem acesso para ele. Confira que o passo 6 rodou inteiro antes. O Spring deve conectar com o `admin`, nunca com o `neondb_owner` (o dono ignora RLS).
- **Reexecução:** o `politicas_rls.sql` pode ser rodado de novo sem erro (cada policy é apagada antes de ser criada). Os scripts de criação de tabelas não: para recriar, apague o schema antes e recomece do passo 1.
