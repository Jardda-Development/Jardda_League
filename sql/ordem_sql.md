# Ordem de execução dos scripts SQL

Rode nesta ordem, conectado como **`neondb_owner`** (dono das tabelas).

| Ordem | Arquivo | O que faz |
| --- | --- | --- |
| 1 | `sql/schema/criacao_schema_e_tabelas.sql` | Cria o schema `jardda_league`, as tabelas principais, índices e constraints. |
| 2 | `sql/object_storage/criacao_tabelas_object_storage.sql` | Cria `midia` e `clube_imagem`. |
| 3 | `sql/security/criacao_roles.sql` | Cria `normal_user` e `admin` (sem login). Pule se já existirem. |
| 4 | `sql/security/politicas_grant.sql` | Cria o `api_user` e concede os privilégios. |
| 5 | `sql/security/rls/politicas_rls.sql` | Cria as políticas de RLS. Ainda não ativa nada. |
| 6 | `sql/security/rls/enable_rls.sql` | Ativa o RLS. |
| 7 | `sql/seed/dados_jardda_league.sql` | Carga de dados de exemplo (opcional). |

## Observações

- **Senha:** troque `<SENHA>` só na cópia executada. Nunca faça commit da senha real.
- **API:** conecta como `api_user`, nunca como `neondb_owner` (o dono ignora o RLS).
- **Reexecução:** `politicas_rls.sql` pode rodar de novo sem erro. Os scripts de criação de tabelas e roles não.
