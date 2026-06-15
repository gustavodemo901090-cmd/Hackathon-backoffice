# Portal de Estágios — UniALFA

Sistema desktop de back office para gestão de estágios universitários, desenvolvido em Java Swing com arquitetura em camadas (Model / DAO / Service / GUI) e banco de dados MySQL.

---

## Tecnologias

| Item | Versão |
|------|--------|
| Java | 21 |
| Maven | 3.x |
| MySQL Connector/J | 8.3.0 |
| MySQL | 8.x |

---

## Arquitetura

```
br.edu.unialfa
├── Main.java                        ← ponto de entrada (abre LoginGui)
├── model/
│   ├── EntidadeBase.java            ← classe abstrata base
│   ├── Pessoa.java                  ← classe abstrata base
│   ├── Aluno.java
│   ├── Empresa.java
│   ├── Vaga.java
│   ├── Candidatura.java
│   ├── Usuario.java                 ← usuário do back office
│   ├── PerfilAcesso.java            ← enum: ADMIN, COORDENADOR, OPERADOR
│   ├── StatusEmpresa.java           ← enum: PENDENTE, APROVADA, REJEITADA, BLOQUEADA
│   ├── StatusVaga.java
│   └── StatusCandidatura.java       ← enum: PENDENTE, EM_ANALISE, APROVADO, REPROVADO
├── dao/
│   ├── Dao.java                     ← classe base com getConnection()
│   ├── IAlunoDAO.java               ← interface (SOLID DIP)
│   ├── IEmpresaDAO.java
│   ├── IVagaDAO.java
│   ├── ICandidaturaDAO.java
│   ├── IUsuarioDAO.java
│   ├── AlunoDAO.java
│   ├── EmpresaDAO.java
│   ├── VagaDAO.java
│   ├── CandidaturaDAO.java
│   └── UsuarioDAO.java
├── service/                         ← regras de negócio e validações
│   ├── AlunoService.java
│   ├── EmpresaService.java
│   ├── VagaService.java
│   ├── CandidaturaService.java
│   └── UsuarioService.java
├── gui/
│   ├── PainelDefault.java           ← interface com helper painelAdd()
│   ├── LoginGui.java                ← tela de autenticação
│   ├── PrincipalGui.java            ← janela principal com menu
│   ├── AlunoGui.java
│   ├── EmpresaGui.java
│   ├── VagaGui.java
│   └── CandidaturaGui.java
├── util/
│   ├── ConnectionFactory.java       ← singleton; lê db.properties
│   ├── ImportadorAlunoTXT.java      ← importação em lote via arquivo .txt
│   ├── Relatorio.java               ← interface (SOLID OCP)
│   ├── RelatorioBase.java           ← classe abstrata com helpers de formatação
│   ├── RelatorioAlunos.java
│   ├── RelatorioEmpresas.java
│   ├── RelatorioVagas.java
│   └── RelatorioCandidaturas.java
└── exception/
    ├── PortalException.java
    └── ValidacaoException.java
```

### Princípios SOLID aplicados

| Princípio | Onde |
|-----------|------|
| **SRP** — responsabilidade única | Cada classe `Relatorio*` gera apenas seu tipo de relatório |
| **OCP** — aberto para extensão | Novo relatório = nova classe que implementa `Relatorio`; nenhuma classe existente é alterada |
| **DIP** — inversão de dependência | Services dependem de interfaces `IDAO`, não das implementações concretas |

---

## Pré-requisitos

- JDK 21+
- Maven 3.6+
- MySQL 8.x rodando localmente

---

## Configuração do Banco de Dados

O schema do banco é gerenciado pelas **migrations do módulo Node.js** (`Hackathon-api`).
Execute-as antes de iniciar o Back Office:

```bash
# No diretório Hackathon-api:
npm run migration:run
```

Em seguida, popule com os dados iniciais (usuários institucionais + dados de teste):

```bash
# No MySQL, após as migrations:
source src/main/resources/sql/setup_completo.sql
```

**Configurar a conexão** em `src/main/resources/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/portal_estagios?useSSL=false&serverTimezone=America/Sao_Paulo&allowPublicKeyRetrieval=true
db.username=root
db.password=
```

---

## Como Executar

**Pelo Maven:**
```bash
mvn clean package
java -jar target/portal-estagios.jar
```

**Pela IDE (IntelliJ / Eclipse):**

Execute a classe `br.edu.unialfa.Main`.

---

## Usuários padrão

| Login | Senha | Perfil |
|-------|-------|--------|
| admin | admin123 | Administrador |
| coord | coord123 | Coordenador |
| operador | op123 | Operador |

---

## Funcionalidades

### Autenticação
- Tela de login com validação de usuário e senha
- Perfis de acesso: Administrador, Coordenador, Operador
- Nome e perfil do usuário exibidos na barra inferior após login

### Alunos
- Cadastro, edição e exclusão de alunos
- Pesquisa por nome ou matrícula
- Marcar aluno como **Apto** ou **Inapto** para estágio
- Importação em lote via arquivo `.txt`
- Geração de arquivo de exemplo para importação

### Empresas
- Cadastro, edição e exclusão de empresas
- Pesquisa por razão social, nome fantasia ou CNPJ
- Fluxo de status:
  ```
  PENDENTE → APROVADA
  PENDENTE → REJEITADA
  APROVADA → BLOQUEADA
  BLOQUEADA → APROVADA  (reativar)
  ```

### Vagas
- Cadastro, edição e exclusão de vagas
- Vinculação à empresa cadastrada
- Controle de status e valor de bolsa

### Candidaturas
- Registro de candidatura (aluno + vaga)
- Fluxo de status:
  ```
  PENDENTE → EM_ANALISE → APROVADO
                        → REPROVADO
  ```

### Relatórios
Gerados em arquivo `.txt` via menu **Relatórios**:
- Relatório de Alunos
- Relatório de Empresas
- Relatório de Vagas
- Relatório de Candidaturas

---

## Importação de Alunos via TXT

O arquivo deve seguir o formato CSV com ponto e vírgula. A primeira linha é o cabeçalho e é ignorada:

```
matricula;nome;email;curso;periodo
20240099;Joao Silva;joao.silva@aluno.unialfa.com.br;Ciencia da Computacao;5
20240100;Maria Santos;maria.santos@aluno.unialfa.com.br;Sistemas de Informacao;3
```

Use o botão **"Exemplo de Importacao"** na tela de Alunos para gerar um arquivo modelo.

---

## Regras de Integridade

O sistema impede exclusões que violariam chaves estrangeiras e exibe mensagens amigáveis:

| Ação bloqueada | Motivo |
|----------------|--------|
| Excluir aluno | Existem candidaturas vinculadas |
| Excluir empresa | Existem vagas vinculadas |
| Excluir vaga | Existem candidaturas vinculadas |
| Cadastrar aluno duplicado | Matrícula ou CPF já existente |
| Cadastrar empresa duplicada | CNPJ já existente |
