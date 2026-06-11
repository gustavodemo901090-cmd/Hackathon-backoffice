# 🚀 TODO - API Node.js (Portal de Estágios UniALFA)

## 📌 Objetivo

Desenvolver uma API RESTful em Node.js responsável por centralizar todas as regras de negócio do Portal de Estágios, servindo como camada intermediária entre:

* Front-end PHP
* Back Office Java
* Banco de Dados MySQL

---

# ✅ Stack Tecnológica

## Obrigatórias

* [x] Node.js
* [x] TypeScript
* [x] Express
* [x] MySQL
* [x] TypeORM
* [x] Zod
* [x] CORS
* [x] Dotenv
* [x] UUID
* [x] ts-node-dev

## Recomendadas

* [x] bcryptjs
* [x] jsonwebtoken
* [x] helmet
* [x] morgan
* [ ] swagger-ui-express
* [ ] swagger-jsdoc

---

# ✅ Estrutura do Projeto

```txt
src/
│
├── config/
│   └── data-source.ts
│
├── controllers/
│
├── services/
│
├── repositories/
│
├── entities/
│
├── routes/
│
├── middlewares/
│
├── schemas/
│
├── errors/
│
├── migrations/
│
├── seeds/
│
├── utils/
│
└── server.ts
```

---

# ✅ Configuração Inicial

## Projeto

* [x] Criar projeto TypeScript
* [x] Configurar tsconfig.json
* [x] Configurar scripts npm
* [ ] Configurar ESLint
* [ ] Configurar Prettier

## Banco

* [x] Configurar MySQL
* [x] Configurar TypeORM
* [x] Configurar DataSource
* [x] Configurar migrations
* [x] Configurar seeds

---

# ✅ Entidades

## Aluno

* [x] id
* [x] nome
* [x] email
* [x] curso
* [x] periodo
* [x] aptoEstagio
* [x] createdAt
* [x] updatedAt

---

## Empresa

* [x] id
* [x] razaoSocial
* [x] nomeFantasia
* [x] cnpj
* [x] email
* [x] telefone
* [x] status

Status:

* [x] PENDENTE
* [x] APROVADA
* [x] BLOQUEADA

---

## Vaga

* [x] id
* [x] titulo
* [x] descricao
* [x] requisitos
* [x] bolsa
* [x] modalidade
* [x] status
* [x] empresaId

Status:

* [x] ATIVA
* [x] ENCERRADA

---

## Candidatura

* [x] id
* [x] alunoId
* [x] vagaId
* [x] status
* [x] observacao
* [x] dataCandidatura

Status:

* [x] PENDENTE
* [x] EM_ANALISE
* [x] APROVADA
* [x] REPROVADA

---

## Notificação

* [x] id
* [x] alunoId
* [x] titulo
* [x] mensagem
* [x] lida
* [x] createdAt

---

# ✅ Relacionamentos

## Empresa

* [x] 1:N Vagas

## Vaga

* [x] N:1 Empresa
* [x] 1:N Candidaturas

## Aluno

* [x] 1:N Candidaturas
* [x] 1:N Notificações

## Candidatura

* [x] N:1 Aluno
* [x] N:1 Vaga

---

# ✅ Migrations

* [x] CreateAlunosTable
* [x] CreateEmpresasTable
* [x] CreateVagasTable
* [x] CreateCandidaturasTable
* [x] CreateNotificacoesTable

---

# ✅ Seeds

## Empresas

* [x] Empresas de teste

## Alunos

* [x] Alunos de teste

## Vagas

* [x] Vagas de teste

## Candidaturas

* [x] Candidaturas de teste

---

# ✅ Validações (Zod)

## Aluno

* [x] CreateAlunoSchema
* [x] UpdateAlunoSchema

## Empresa

* [x] CreateEmpresaSchema
* [x] UpdateEmpresaSchema

## Vaga

* [x] CreateVagaSchema
* [x] UpdateVagaSchema

## Candidatura

* [x] CreateCandidaturaSchema
* [x] UpdateCandidaturaSchema

---

# ✅ Middleware

## Error Handler

* [x] Middleware global de erros

## Validation

* [x] Middleware para Zod

## CORS

* [x] Liberar acesso Front PHP

## Logs

* [x] Morgan

## Segurança

* [x] Helmet

---

# ✅ CRUD Alunos

## Endpoints

* [x] POST /alunos
* [x] GET /alunos
* [x] GET /alunos/:id
* [x] PUT /alunos/:id
* [x] DELETE /alunos/:id

---

# ✅ CRUD Empresas

## Endpoints

* [x] POST /empresas
* [x] GET /empresas
* [x] GET /empresas/:id
* [x] PUT /empresas/:id
* [x] DELETE /empresas/:id

## Administração

* [x] Aprovar empresa
* [x] Bloquear empresa

---

# ✅ CRUD Vagas

## Endpoints

* [x] POST /vagas
* [x] GET /vagas
* [x] GET /vagas/:id
* [x] PUT /vagas/:id
* [x] DELETE /vagas/:id

## Extras

* [x] Buscar vagas por empresa
* [x] Buscar vagas ativas

---

# ✅ CRUD Candidaturas

## Endpoints

* [x] POST /candidaturas
* [x] GET /candidaturas
* [x] GET /candidaturas/:id
* [x] PUT /candidaturas/:id
* [x] DELETE /candidaturas/:id

---

# ✅ Regras de Negócio

## Empresa

* [x] Empresa bloqueada não pode criar vaga
* [x] Empresa pendente não pode criar vaga

## Vaga

* [x] Não aceitar candidatura em vaga encerrada

## Candidatura

* [x] Aluno não pode se candidatar duas vezes na mesma vaga
* [x] Aluno deve estar apto para estágio

## Notificações

* [x] Criar notificação ao realizar candidatura
* [x] Criar notificação ao alterar status
* [x] Marcar notificação como lida

---

# ✅ Sistema de Notificações

## Endpoints

* [x] GET /notificacoes
* [x] PATCH /notificacoes/:id/lida

---

# ✅ Padronização JSON

## Sucesso

```json
{
  "success": true,
  "data": {}
}
```

## Erro

```json
{
  "success": false,
  "message": "Mensagem de erro"
}
```

---

# ✅ HTTP Status

* [x] 200 OK
* [x] 201 CREATED
* [x] 204 NO CONTENT
* [x] 400 BAD REQUEST
* [x] 401 UNAUTHORIZED
* [x] 403 FORBIDDEN
* [x] 404 NOT FOUND
* [x] 409 CONFLICT
* [x] 500 INTERNAL SERVER ERROR

---

# ✅ Documentação

* [x] README.md
* [x] Instalação
* [x] Variáveis de ambiente
* [x] Migrations
* [x] Seeds
* [x] Estrutura do projeto
* [x] Endpoints

---

# ⭐ Diferenciais

* [ ] JWT Authentication
* [ ] Swagger
* [ ] Paginação
* [ ] Filtros
* [ ] Busca textual
* [ ] Docker
* [ ] Testes unitários
* [ ] Testes de integração

---

# 🎯 MVP Mínimo para Nota

* [x] TypeScript
* [x] Express
* [x] MySQL
* [x] TypeORM
* [x] Migrations
* [x] Seeds
* [x] Zod
* [x] CRUD Empresas
* [x] CRUD Vagas
* [x] CRUD Candidaturas
* [x] Notificações
* [x] JSON Padronizado
* [x] CORS
* [x] Tratamento Global de Erros
* [x] README
