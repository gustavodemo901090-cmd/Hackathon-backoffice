# Portal de Estágios UniALFA — Back Office Desktop

Sistema de gerenciamento administrativo do Portal de Estágios da UniALFA, desenvolvido como aplicação desktop em Java Swing durante o Hackathon.

---

## Descrição do Problema e da Solução

A UniALFA precisava de uma ferramenta interna que permitisse à equipe administrativa controlar todo o ciclo de estágios: validação de alunos e empresas, acompanhamento de vagas publicadas pelo portal web e gestão do fluxo de candidaturas dos alunos.

A solução desenvolvida é um **back office desktop** que se conecta diretamente ao banco de dados MySQL compartilhado com a API Node.js do portal web. A aplicação oferece autenticação por perfil de acesso (Administrador, Coordenador e Operador), CRUD completo das entidades, importação em lote de alunos via arquivo TXT, gestão do fluxo de status das candidaturas e geração de relatórios em PDF e CSV.

---

## Objetivos do Projeto

- Oferecer interface gráfica desktop para a equipe administrativa gerenciar o Portal de Estágios UniALFA;
- Controlar o acesso por perfil de usuário, exibindo apenas as ações pertinentes a cada função;
- Automatizar a importação de alunos via arquivo TXT;
- Gerar relatórios em PDF e CSV de alunos, empresas, vagas e candidaturas;
- Compartilhar o banco de dados com o módulo web (API Node.js), mantendo consistência entre os sistemas.

---

## Tecnologias e Ferramentas Utilizadas

| Tecnologia | Versão | Finalidade |
|---|---|---|
| Java | 21 | Linguagem principal |
| Java Swing | (JDK built-in) | Interface gráfica desktop |
| Maven | 3.x | Gerenciamento de dependências e build |
| MySQL | 8.x | Banco de dados relacional |
| MySQL Connector/J | 8.3.0 | Driver JDBC para MySQL |
| OpenPDF | 1.3.30 | Geração de relatórios em PDF |
| IntelliJ IDEA | — | IDE de desenvolvimento |
| Git / GitHub | — | Controle de versão e colaboração |

---

## Instruções para Instalação e Execução Local

### Pré-requisitos

- JDK 21+ instalado e configurado no `PATH`
- Maven 3.6+ instalado
- MySQL 8+ em execução (XAMPP ou instalação nativa)

### 1. Banco de dados

O schema é criado pelas migrations do módulo Node.js (`Hackathon-api`). Execute na seguinte ordem:

```sql
-- 1. Criar o banco
CREATE DATABASE portal_estagios CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

```bash
# 2. No diretório Hackathon-api, rodar as migrations (cria todas as tabelas)
npm run migration:run
```

```bash
# 3. Popular com dados de seed (usuários, empresas, alunos, vagas e candidaturas de teste)
# No cliente MySQL, execute:
source src/main/resources/sql/setup_completo.sql
```

### 2. Configurar a conexão

Edite `src/main/resources/database.properties` conforme seu ambiente:

```properties
db.url=jdbc:mysql://localhost:3306/portal_estagios?useTimezone=true&serverTimezone=UTC
db.usuario=root
db.senha=
```

### 3. Compilar e executar

```bash
# Compilar e gerar o JAR com todas as dependências
mvn clean package

# Executar
java -jar target/portal-estagios.jar
```

Ou execute diretamente pela IDE apontando a classe `br.edu.unialfa.Main`.

### Credenciais padrão (seed)

| Login | Senha | Perfil |
|---|---|---|
| `admin` | `admin123` | Administrador |
| `coord` | `coord123` | Coordenador |
| `operador` | `op123` | Operador |

---

## Estrutura do Projeto

```
Hackathon-backoffice/
├── pom.xml                                  # Configuração Maven e dependências
├── src/
│   └── main/
│       ├── java/br/edu/unialfa/
│       │   ├── Main.java                    # Ponto de entrada (abre LoginGui)
│       │   ├── dao/                         # Camada de acesso a dados (padrão DAO)
│       │   │   ├── Dao.java                 # Classe base com gerenciamento de conexão
│       │   │   ├── I*DAO.java               # Interfaces de contrato (DIP)
│       │   │   ├── AlunoDAO.java
│       │   │   ├── EmpresaDAO.java
│       │   │   ├── VagaDAO.java
│       │   │   ├── CandidaturaDAO.java
│       │   │   └── UsuarioDAO.java
│       │   ├── service/                     # Regras de negócio e validações
│       │   │   ├── AlunoService.java
│       │   │   ├── VagaService.java
│       │   │   ├── CandidaturaService.java
│       │   │   └── UsuarioService.java
│       │   ├── model/                       # Entidades de domínio
│       │   │   ├── EntidadeBase.java        # ID comum a todas as entidades
│       │   │   ├── Pessoa.java
│       │   │   ├── Aluno.java
│       │   │   ├── Empresa.java
│       │   │   ├── Vaga.java
│       │   │   ├── Candidatura.java
│       │   │   ├── Usuario.java
│       │   │   ├── PerfilAcesso.java        # Enum: ADMIN, COORDENADOR, OPERADOR, ALUNO, EMPRESA
│       │   │   ├── StatusCandidatura.java   # Enum: PENDENTE, EM_ANALISE, APROVADA, REPROVADA
│       │   │   ├── StatusVaga.java          # Enum: ATIVA, ENCERRADA, SUSPENSA
│       │   │   └── ModalidadeVaga.java      # Enum: PRESENCIAL, REMOTO, HIBRIDO
│       │   ├── gui/                         # Telas Swing
│       │   │   ├── LoginGui.java
│       │   │   ├── PrincipalGui.java        # Janela principal com barra de menus
│       │   │   ├── AlunoGui.java
│       │   │   ├── VagaGui.java
│       │   │   ├── UsuarioGui.java
│       │   │   └── PainelDefault.java       # Interface com helpers de layout reutilizáveis
│       │   ├── util/                        # Utilitários
│       │   │   ├── ImportadorAlunoTXT.java  # Importação em lote de alunos via TXT
│       │   │   ├── SenhaUtil.java           # Hash SHA-256
│       │   │   ├── TelefoneUtil.java        # Formatação e sanitização de telefones
│       │   │   ├── Relatorio.java           # Interface base dos relatórios
│       │   │   ├── RelatorioBase*.java      # Classes abstratas com helpers de formatação
│       │   │   └── Relatorio*[CSV|PDF].java # Implementações concretas por entidade e formato
│       │   └── exception/
│       │       ├── PortalException.java
│       │       └── ValidacaoException.java
│       └── resources/
│           ├── database.properties          # Configuração de conexão com o MySQL
│           └── sql/
│               └── setup_completo.sql       # Seeds de dados iniciais
```

### Princípios de design aplicados

| Princípio | Aplicação |
|---|---|
| **SRP** | Cada classe `Relatorio*` é responsável por um único tipo de saída |
| **OCP** | Novo relatório = nova classe implementando `Relatorio`; nenhuma classe existente é alterada |
| **DIP** | Services dependem de interfaces `IDAO`, não das implementações concretas |

---

## Funcionalidades Implementadas

### Autenticação e controle de acesso
- Tela de login com autenticação por hash SHA-256;
- Menu e ações habilitados conforme o perfil do usuário logado (Admin, Coordenador, Operador);
- Nome e perfil do usuário exibidos na barra de status da janela principal.

### Cadastro de Alunos
- Listar, pesquisar, cadastrar, editar e excluir alunos;
- Marcar aluno como **Apto** ou **Inapto** para estágio;
- Importar alunos em lote a partir de arquivo `.txt` (formato: `nome;email;telefone;curso;periodo`);
- Gerar arquivo de exemplo de importação.

### Gestão de Empresas
- Listar e pesquisar empresas com exibição de dados cadastrais em modo leitura;
- Aprovar, bloquear e reativar empresas.

### Consulta de Vagas
- Listar e pesquisar vagas;
- Exibição de detalhes completos: título, empresa vinculada, bolsa, modalidade, área, local, carga horária, descrição, requisitos e atividades.

### Gestão de Candidaturas
- Listar candidaturas com informações de aluno, vaga e status atual;
- Fluxo de status controlado com transições válidas:
  ```
  PENDENTE → EM_ANALISE → APROVADA
                        → REPROVADA
  ```

### Relatórios
- Geração de relatórios em três formatos: **TXT**, **CSV** e **PDF**;
- Relatórios disponíveis: Alunos, Empresas, Vagas e Candidaturas;
- Acessíveis pelo menu **Relatorios** da janela principal.

### Administração de Usuários (somente Administrador)
- Criar, editar, ativar/desativar e excluir usuários do back office;
- Redefinir senha de qualquer usuário;
- Restrição: o administrador logado não pode excluir nem desativar a si mesmo.

---

## Integrantes da Equipe e Contribuições

| Integrante | GitHub | Contribuições |
|---|---|---|
| Gladson Coronado | [@gladson623](https://github.com/gladson623) | Arquitetura geral do projeto; implementação das camadas Model, DAO, Service e GUI (Login, Alunos, Empresas, Vagas, Usuários, PrincipalGui); importação de alunos via TXT; utilitários de senha e telefone |
| Gustavo Oliveira | [@gustavodemo901090-cmd](https://github.com/gustavodemo901090-cmd) | Implementação da geração de relatórios nos formatos TXT, CSV e PDF para todas as entidades (Alunos, Empresas, Vagas e Candidaturas) |
| Gustavo Francisco | [@gustavofrancisc0](https://github.com/gustavofrancisc0) | Ajustes e refatoração da tela de Candidaturas |

---

## Evidências de Testes e Funcionalidades

As capturas de tela abaixo demonstram as principais funcionalidades do sistema em execução.

### Tela de Cadastro de Alunos
Formulário de cadastro com lista de alunos, pesquisa por nome, seleção automática de dados ao clicar na tabela e ações de marcar apto/inapto, excluir e importar TXT.

![Cadastro de Alunos — aluno Carlos Santos selecionado, dados preenchidos automaticamente no formulário](src\main\resources\images\image3.png)

### Confirmação de Exclusão
Diálogo de confirmação exibido antes de excluir qualquer registro, prevenindo remoções acidentais.

![Diálogo de confirmação para excluir a aluna Maria Oliveira](src\main\resources\images\image2.png)

### Gestão de Empresas
Tela de leitura dos dados da empresa selecionada com ações de Aprovar, Bloquear e Reativar.

![Gestão de Empresas — empresa Inovação Digital S.A. selecionada](src\main\resources\images\image.png)

### Menu Principal — Cadastros
Menu com as opções Alunos, Empresas, Vagas e Candidaturas.

![Menu Cadastros aberto na janela principal do portal](src\main\resources\images\image4.png)

> As evidências demonstram: listagem tabular com ordenação, preenchimento automático do formulário ao selecionar um registro, confirmação antes de ações destrutivas e botões coloridos para distinção visual rápida das ações disponíveis.
