-- =============================================================
-- PORTAL DE ESTÁGIOS UNIALFA — Script de instalação completo
-- =============================================================
-- Execute este arquivo UMA VEZ para criar o banco, as tabelas
-- e inserir os dados iniciais (usuários padrão + dados de teste).
--
-- Senhas armazenadas como hash SHA-256:
--   admin123    => 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
--   coord123    => 8c63a2fc2b14d8ae6f9d0bf2e2c4227ac2dc4bd84768e1259226b0c3d84f1c65
--   op123       => 6a3ef924cb19135103c1e5697a04a926209911a8cd45734773fac25454e691a0
--   aluno@123   => 4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24
--   empresa@123 => 4155fd5d166f6447b2cb103eba01a30aa5f3e3aac2f484634d7ac3c4634152ee
-- =============================================================

CREATE DATABASE IF NOT EXISTS portal_estagios
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE portal_estagios;

-- =============================================================
-- TABELAS
-- =============================================================

CREATE TABLE IF NOT EXISTS usuarios (
    id        INT          AUTO_INCREMENT PRIMARY KEY,
    nome      VARCHAR(100) NOT NULL,
    login     VARCHAR(100) NOT NULL UNIQUE,
    senha     VARCHAR(100) NOT NULL,
    perfil    VARCHAR(20)  NOT NULL DEFAULT 'OPERADOR',
    ativo     BOOLEAN      NOT NULL DEFAULT TRUE,
    createdAt TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS alunos (
    id          INT          AUTO_INCREMENT PRIMARY KEY,
    nome        VARCHAR(255) NOT NULL,
    email       VARCHAR(255) NOT NULL UNIQUE,
    telefone    VARCHAR(20)  NULL,
    curso       VARCHAR(100) NOT NULL,
    periodo     INT          NOT NULL,
    aptoEstagio BOOLEAN      NOT NULL DEFAULT FALSE,
    usuarioId   INT          NULL,
    createdAt   DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updatedAt   DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
);

CREATE TABLE IF NOT EXISTS empresas (
    id           INT          AUTO_INCREMENT PRIMARY KEY,
    razaoSocial  VARCHAR(255) NOT NULL,
    nomeFantasia VARCHAR(255) NOT NULL,
    cnpj         VARCHAR(18)  NOT NULL UNIQUE,
    email        VARCHAR(255) NOT NULL UNIQUE,
    telefone     VARCHAR(20)  NOT NULL,
    status       ENUM('PENDENTE','APROVADA','BLOQUEADA') NOT NULL DEFAULT 'PENDENTE',
    usuarioId    INT          NULL,
    createdAt    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updatedAt    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
);

CREATE TABLE IF NOT EXISTS vagas (
    id           INT            AUTO_INCREMENT PRIMARY KEY,
    titulo       VARCHAR(255)   NOT NULL,
    descricao    TEXT           NOT NULL,
    requisitos   TEXT           NOT NULL,
    area         VARCHAR(120)   NULL,
    local        VARCHAR(160)   NULL,
    cargaHoraria VARCHAR(60)    NULL,
    atividades   TEXT           NULL,
    bolsa        DECIMAL(10,2)  NOT NULL,
    modalidade   ENUM('PRESENCIAL','REMOTO','HIBRIDO') NOT NULL,
    status       ENUM('ATIVA','ENCERRADA')             NOT NULL DEFAULT 'ATIVA',
    empresaId    INT            NOT NULL,
    createdAt    DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updatedAt    DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_vaga_empresa FOREIGN KEY (empresaId) REFERENCES empresas (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS candidaturas (
    id              INT  AUTO_INCREMENT PRIMARY KEY,
    alunoId         INT  NOT NULL,
    vagaId          INT  NOT NULL,
    status          ENUM('PENDENTE','EM_ANALISE','APROVADA','REPROVADA') NOT NULL DEFAULT 'PENDENTE',
    observacao      TEXT NULL,
    dataCandidatura DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_cand_aluno FOREIGN KEY (alunoId) REFERENCES alunos (id) ON DELETE CASCADE,
    CONSTRAINT fk_cand_vaga  FOREIGN KEY (vagaId)  REFERENCES vagas  (id) ON DELETE CASCADE,
    INDEX idx_cand_aluno  (alunoId),
    INDEX idx_cand_vaga   (vagaId),
    INDEX idx_cand_status (status)
);

CREATE TABLE IF NOT EXISTS notificacoes (
    id        INT          AUTO_INCREMENT PRIMARY KEY,
    alunoId   INT          NOT NULL,
    titulo    VARCHAR(255) NOT NULL,
    mensagem  TEXT         NOT NULL,
    lida      BOOLEAN      NOT NULL DEFAULT FALSE,
    createdAt DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_notif_aluno FOREIGN KEY (alunoId) REFERENCES alunos (id) ON DELETE CASCADE,
    INDEX idx_notif_aluno (alunoId)
);

-- FKs de usuarioId (adicionadas após criação das tabelas)
ALTER TABLE alunos
    ADD CONSTRAINT fk_aluno_usuario
    FOREIGN KEY (usuarioId) REFERENCES usuarios (id) ON DELETE SET NULL;

ALTER TABLE empresas
    ADD CONSTRAINT fk_empresa_usuario
    FOREIGN KEY (usuarioId) REFERENCES usuarios (id) ON DELETE SET NULL;


-- =============================================================
-- USUÁRIOS DO BACK OFFICE (admin, coordenador, operador)
-- =============================================================

INSERT INTO usuarios (nome, login, senha, perfil, ativo)
SELECT 'Administrador', 'admin',
       '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
       'ADMIN', TRUE
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE login = 'admin');

INSERT INTO usuarios (nome, login, senha, perfil, ativo)
SELECT 'Coordenador', 'coord',
       '8c63a2fc2b14d8ae6f9d0bf2e2c4227ac2dc4bd84768e1259226b0c3d84f1c65',
       'COORDENADOR', TRUE
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE login = 'coord');

INSERT INTO usuarios (nome, login, senha, perfil, ativo)
SELECT 'Operador', 'operador',
       '6a3ef924cb19135103c1e5697a04a926209911a8cd45734773fac25454e691a0',
       'OPERADOR', TRUE
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE login = 'operador');


-- =============================================================
-- DADOS DE TESTE — EMPRESAS
-- Cada empresa tem um usuário vinculado (login = email, senha = empresa@123)
-- =============================================================

-- Usuários das empresas
INSERT INTO usuarios (nome, login, senha, perfil, ativo) VALUES
('Tech Solutions Ltda.',    'contato@techsol.com.br',      '4155fd5d166f6447b2cb103eba01a30aa5f3e3aac2f484634d7ac3c4634152ee', 'EMPRESA', TRUE),
('Inova Systems S.A.',      'rh@inovasys.com.br',          '4155fd5d166f6447b2cb103eba01a30aa5f3e3aac2f484634d7ac3c4634152ee', 'EMPRESA', TRUE),
('Startup Dev ME',          'vagas@startupdev.com.br',     '4155fd5d166f6447b2cb103eba01a30aa5f3e3aac2f484634d7ac3c4634152ee', 'EMPRESA', TRUE),
('Consultoria Alpha Ltda.', 'alpha@alpha.com.br',           '4155fd5d166f6447b2cb103eba01a30aa5f3e3aac2f484634d7ac3c4634152ee', 'EMPRESA', FALSE),
('Mega Corp S.A.',          'contato@megacorp.com.br',     '4155fd5d166f6447b2cb103eba01a30aa5f3e3aac2f484634d7ac3c4634152ee', 'EMPRESA', TRUE);

-- Empresas vinculadas aos usuários acima
-- Telefones armazenados somente com dígitos (mesmo padrão do portal/API)
INSERT INTO empresas (razaoSocial, nomeFantasia, cnpj, email, telefone, status, usuarioId) VALUES
('Tech Solutions Ltda.',    'TechSol',    '12.345.678/0001-90', 'contato@techsol.com.br',  '4130001111', 'APROVADA',  (SELECT id FROM usuarios WHERE login = 'contato@techsol.com.br')),
('Inova Systems S.A.',      'InovaSys',   '23.456.789/0001-01', 'rh@inovasys.com.br',       '4130002222', 'APROVADA',  (SELECT id FROM usuarios WHERE login = 'rh@inovasys.com.br')),
('Startup Dev ME',          'StartupDev', '34.567.890/0001-12', 'vagas@startupdev.com.br',  '4130003333', 'PENDENTE',  (SELECT id FROM usuarios WHERE login = 'vagas@startupdev.com.br')),
('Consultoria Alpha Ltda.', 'Alpha',      '45.678.901/0001-23', 'alpha@alpha.com.br',        '4130004444', 'BLOQUEADA', (SELECT id FROM usuarios WHERE login = 'alpha@alpha.com.br')),
('Mega Corp S.A.',          'MegaCorp',   '56.789.012/0001-34', 'contato@megacorp.com.br',  '4130005555', 'APROVADA',  (SELECT id FROM usuarios WHERE login = 'contato@megacorp.com.br'));


-- =============================================================
-- DADOS DE TESTE — ALUNOS
-- Cada aluno tem um usuário vinculado (login = email, senha = aluno@123)
-- =============================================================

-- Usuários dos alunos
INSERT INTO usuarios (nome, login, senha, perfil, ativo) VALUES
('Ana Paula Souza',   'ana.souza@aluno.unialfa.com.br',       '4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24', 'ALUNO', TRUE),
('Bruno Carvalho',    'bruno.carvalho@aluno.unialfa.com.br',  '4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24', 'ALUNO', TRUE),
('Camila Ferreira',   'camila.ferreira@aluno.unialfa.com.br', '4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24', 'ALUNO', TRUE),
('Daniel Martins',    'daniel.martins@aluno.unialfa.com.br',  '4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24', 'ALUNO', TRUE),
('Eduarda Lima',      'eduarda.lima@aluno.unialfa.com.br',    '4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24', 'ALUNO', TRUE),
('Felipe Santos',     'felipe.santos@aluno.unialfa.com.br',   '4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24', 'ALUNO', TRUE),
('Gabriela Oliveira', 'gabriela.oliveira@aluno.unialfa.com.br','4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24', 'ALUNO', TRUE),
('Henrique Costa',    'henrique.costa@aluno.unialfa.com.br',  '4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24', 'ALUNO', TRUE);

-- Alunos vinculados aos usuários acima
-- Telefones somente com dígitos
INSERT INTO alunos (nome, email, telefone, curso, periodo, aptoEstagio, usuarioId) VALUES
('Ana Paula Souza',   'ana.souza@aluno.unialfa.com.br',         '44991010001', 'Ciencia da Computacao',      7, TRUE,  (SELECT id FROM usuarios WHERE login = 'ana.souza@aluno.unialfa.com.br')),
('Bruno Carvalho',    'bruno.carvalho@aluno.unialfa.com.br',    '44991010002', 'Sistemas de Informacao',     6, TRUE,  (SELECT id FROM usuarios WHERE login = 'bruno.carvalho@aluno.unialfa.com.br')),
('Camila Ferreira',   'camila.ferreira@aluno.unialfa.com.br',   '44991010003', 'Engenharia de Software',     5, FALSE, (SELECT id FROM usuarios WHERE login = 'camila.ferreira@aluno.unialfa.com.br')),
('Daniel Martins',    'daniel.martins@aluno.unialfa.com.br',    '44991010004', 'Analise e Desenvolvimento',  8, TRUE,  (SELECT id FROM usuarios WHERE login = 'daniel.martins@aluno.unialfa.com.br')),
('Eduarda Lima',      'eduarda.lima@aluno.unialfa.com.br',      '44991010005', 'Ciencia da Computacao',      4, FALSE, (SELECT id FROM usuarios WHERE login = 'eduarda.lima@aluno.unialfa.com.br')),
('Felipe Santos',     'felipe.santos@aluno.unialfa.com.br',     '44991010006', 'Sistemas de Informacao',     7, TRUE,  (SELECT id FROM usuarios WHERE login = 'felipe.santos@aluno.unialfa.com.br')),
('Gabriela Oliveira', 'gabriela.oliveira@aluno.unialfa.com.br', '44991010007', 'Engenharia de Software',     6, TRUE,  (SELECT id FROM usuarios WHERE login = 'gabriela.oliveira@aluno.unialfa.com.br')),
('Henrique Costa',    'henrique.costa@aluno.unialfa.com.br',    '44991010008', 'Analise e Desenvolvimento',  3, FALSE, (SELECT id FROM usuarios WHERE login = 'henrique.costa@aluno.unialfa.com.br'));


-- =============================================================
-- DADOS DE TESTE — VAGAS
-- Referencia os IDs das empresas na ordem de inserção acima:
--   1 = TechSol, 2 = InovaSys, 3 = StartupDev, 4 = Alpha, 5 = MegaCorp
-- =============================================================

INSERT INTO vagas (titulo, descricao, requisitos, area, local, cargaHoraria, atividades, bolsa, modalidade, status, empresaId) VALUES
('Desenvolvedor Java Jr.',
 'Desenvolvimento de sistemas web com Java Spring.',
 'Java, Spring Boot, SQL',
 'Tecnologia da Informacao', 'Douradina, PR', '6h/dia',
 'Desenvolver e manter sistemas em Java.\nParticipar de revisoes de codigo.\nApoiar a equipe em correcoes e melhorias.',
 1500.00, 'HIBRIDO', 'ATIVA',
 (SELECT id FROM empresas WHERE cnpj = '12.345.678/0001-90')),

('Analista de Dados Jr.',
 'Analise e tratamento de dados para BI.',
 'Python, SQL, Power BI',
 'Dados & BI', 'Maringa, PR', '6h/dia',
 'Coletar e tratar dados.\nCriar dashboards no Power BI.\nApoiar relatorios para a gestao.',
 1200.00, 'REMOTO', 'ATIVA',
 (SELECT id FROM empresas WHERE cnpj = '23.456.789/0001-01')),

('Estagio Front-End',
 'Desenvolvimento de interfaces responsivas.',
 'HTML, CSS, JavaScript, React',
 'Tecnologia da Informacao', 'Remoto', '5h/dia',
 'Construir telas responsivas.\nIntegrar o front-end com APIs.\nGarantir acessibilidade.',
 1000.00, 'REMOTO', 'ATIVA',
 (SELECT id FROM empresas WHERE cnpj = '23.456.789/0001-01')),

('QA Tester Jr.',
 'Testes manuais e automatizados.',
 'Selenium, JUnit, Git',
 'Qualidade', 'Douradina, PR', '6h/dia',
 'Escrever e executar casos de teste.\nRegistrar e acompanhar defeitos.\nApoiar a automacao de testes.',
 900.00, 'PRESENCIAL', 'ENCERRADA',
 (SELECT id FROM empresas WHERE cnpj = '12.345.678/0001-90')),

('DevOps Trainee',
 'Suporte a pipeline de CI/CD.',
 'Docker, Linux, Git',
 'Infraestrutura', 'Maringa, PR', '6h/dia',
 'Apoiar pipelines de CI/CD.\nMonitorar ambientes.\nAutomatizar rotinas operacionais.',
 1300.00, 'HIBRIDO', 'ATIVA',
 (SELECT id FROM empresas WHERE cnpj = '56.789.012/0001-34')),

('Suporte TI',
 'Atendimento e suporte tecnico.',
 'Redes, Windows, Office',
 'Suporte', 'Douradina, PR', '6h/dia',
 'Atender chamados de suporte.\nConfigurar estacoes de trabalho.\nApoiar usuarios internos.',
 800.00, 'PRESENCIAL', 'ATIVA',
 (SELECT id FROM empresas WHERE cnpj = '56.789.012/0001-34'));


-- =============================================================
-- DADOS DE TESTE — CANDIDATURAS
-- Referencia alunos e vagas pelos emails/CNPJs para evitar IDs hardcoded
-- =============================================================

INSERT INTO candidaturas (alunoId, vagaId, dataCandidatura, status) VALUES
-- Ana → Dev Java Jr.        (APROVADA)
((SELECT id FROM alunos WHERE email = 'ana.souza@aluno.unialfa.com.br'),
 (SELECT id FROM vagas WHERE titulo = 'Desenvolvedor Java Jr.'),
 '2024-03-01', 'APROVADA'),

-- Bruno → Dev Java Jr.      (EM_ANALISE)
((SELECT id FROM alunos WHERE email = 'bruno.carvalho@aluno.unialfa.com.br'),
 (SELECT id FROM vagas WHERE titulo = 'Desenvolvedor Java Jr.'),
 '2024-03-02', 'EM_ANALISE'),

-- Ana → Analista Dados       (PENDENTE)
((SELECT id FROM alunos WHERE email = 'ana.souza@aluno.unialfa.com.br'),
 (SELECT id FROM vagas WHERE titulo = 'Analista de Dados Jr.'),
 '2024-03-03', 'PENDENTE'),

-- Daniel → Front-End         (APROVADA)
((SELECT id FROM alunos WHERE email = 'daniel.martins@aluno.unialfa.com.br'),
 (SELECT id FROM vagas WHERE titulo = 'Estagio Front-End'),
 '2024-03-04', 'APROVADA'),

-- Felipe → DevOps            (EM_ANALISE)
((SELECT id FROM alunos WHERE email = 'felipe.santos@aluno.unialfa.com.br'),
 (SELECT id FROM vagas WHERE titulo = 'DevOps Trainee'),
 '2024-03-05', 'EM_ANALISE'),

-- Gabriela → Front-End       (PENDENTE)
((SELECT id FROM alunos WHERE email = 'gabriela.oliveira@aluno.unialfa.com.br'),
 (SELECT id FROM vagas WHERE titulo = 'Estagio Front-End'),
 '2024-03-06', 'PENDENTE'),

-- Bruno → DevOps             (REPROVADA)
((SELECT id FROM alunos WHERE email = 'bruno.carvalho@aluno.unialfa.com.br'),
 (SELECT id FROM vagas WHERE titulo = 'DevOps Trainee'),
 '2024-03-07', 'REPROVADA'),

-- Daniel → Suporte TI        (PENDENTE)
((SELECT id FROM alunos WHERE email = 'daniel.martins@aluno.unialfa.com.br'),
 (SELECT id FROM vagas WHERE titulo = 'Suporte TI'),
 '2024-03-08', 'PENDENTE');
