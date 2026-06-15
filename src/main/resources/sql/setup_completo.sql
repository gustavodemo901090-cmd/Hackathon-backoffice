-- =============================================================
-- PORTAL DE ESTÁGIOS UNIALFA — Seed de dados iniciais
-- =============================================================
-- IMPORTANTE: Este arquivo contém APENAS dados de seed (INSERTs).
-- A criação do schema (tabelas, FKs, índices) é responsabilidade
-- das migrations do módulo Node.js (Hackathon-api).
--
-- Ordem correta de execução:
--   1. Criar o banco:  CREATE DATABASE portal_estagios CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
--   2. Rodar migrations Node: npm run migration:run   (cria todas as tabelas)
--   3. Rodar este arquivo:    fonte única de seeds compatíveis com o back office Java
--
-- Senhas armazenadas como hash SHA-256 puro (sem salt) — formato legado
-- suportado pelo módulo Node e pelo SenhaUtil.java (verificação retrocompatível):
--   admin123    => 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
--   coord123    => 8c63a2fc2b14d8ae6f9d0bf2e2c4227ac2dc4bd84768e1259226b0c3d84f1c65
--   op123       => 6a3ef924cb19135103c1e5697a04a926209911a8cd45734773fac25454e691a0
--   aluno@123   => 4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24
--   empresa@123 => 4155fd5d166f6447b2cb103eba01a30aa5f3e3aac2f484634d7ac3c4634152ee
-- =============================================================

USE portal_estagios;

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

INSERT INTO usuarios (nome, login, senha, perfil, ativo) VALUES
('Tech Solutions Ltda.',    'contato@techsol.com.br',      '4155fd5d166f6447b2cb103eba01a30aa5f3e3aac2f484634d7ac3c4634152ee', 'EMPRESA', TRUE),
('Inova Systems S.A.',      'rh@inovasys.com.br',          '4155fd5d166f6447b2cb103eba01a30aa5f3e3aac2f484634d7ac3c4634152ee', 'EMPRESA', TRUE),
('Startup Dev ME',          'vagas@startupdev.com.br',     '4155fd5d166f6447b2cb103eba01a30aa5f3e3aac2f484634d7ac3c4634152ee', 'EMPRESA', TRUE),
('Consultoria Alpha Ltda.', 'alpha@alpha.com.br',           '4155fd5d166f6447b2cb103eba01a30aa5f3e3aac2f484634d7ac3c4634152ee', 'EMPRESA', FALSE),
('Mega Corp S.A.',          'contato@megacorp.com.br',     '4155fd5d166f6447b2cb103eba01a30aa5f3e3aac2f484634d7ac3c4634152ee', 'EMPRESA', TRUE);

-- Empresas vinculadas aos usuários acima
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

INSERT INTO usuarios (nome, login, senha, perfil, ativo) VALUES
('Ana Paula Souza',   'ana.souza@aluno.unialfa.com.br',       '4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24', 'ALUNO', TRUE),
('Bruno Carvalho',    'bruno.carvalho@aluno.unialfa.com.br',  '4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24', 'ALUNO', TRUE),
('Camila Ferreira',   'camila.ferreira@aluno.unialfa.com.br', '4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24', 'ALUNO', TRUE),
('Daniel Martins',    'daniel.martins@aluno.unialfa.com.br',  '4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24', 'ALUNO', TRUE),
('Eduarda Lima',      'eduarda.lima@aluno.unialfa.com.br',    '4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24', 'ALUNO', TRUE),
('Felipe Santos',     'felipe.santos@aluno.unialfa.com.br',   '4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24', 'ALUNO', TRUE),
('Gabriela Oliveira', 'gabriela.oliveira@aluno.unialfa.com.br','4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24', 'ALUNO', TRUE),
('Henrique Costa',    'henrique.costa@aluno.unialfa.com.br',  '4dfef90f3bb5a68acaa234f9963bfef9199080219cb571147579a38e194dae24', 'ALUNO', TRUE);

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
-- =============================================================

INSERT INTO candidaturas (alunoId, vagaId, dataCandidatura, status) VALUES
((SELECT id FROM alunos WHERE email = 'ana.souza@aluno.unialfa.com.br'),
 (SELECT id FROM vagas WHERE titulo = 'Desenvolvedor Java Jr.'),
 '2024-03-01', 'APROVADA'),

((SELECT id FROM alunos WHERE email = 'bruno.carvalho@aluno.unialfa.com.br'),
 (SELECT id FROM vagas WHERE titulo = 'Desenvolvedor Java Jr.'),
 '2024-03-02', 'EM_ANALISE'),

((SELECT id FROM alunos WHERE email = 'ana.souza@aluno.unialfa.com.br'),
 (SELECT id FROM vagas WHERE titulo = 'Analista de Dados Jr.'),
 '2024-03-03', 'PENDENTE'),

((SELECT id FROM alunos WHERE email = 'daniel.martins@aluno.unialfa.com.br'),
 (SELECT id FROM vagas WHERE titulo = 'Estagio Front-End'),
 '2024-03-04', 'APROVADA'),

((SELECT id FROM alunos WHERE email = 'felipe.santos@aluno.unialfa.com.br'),
 (SELECT id FROM vagas WHERE titulo = 'DevOps Trainee'),
 '2024-03-05', 'EM_ANALISE'),

((SELECT id FROM alunos WHERE email = 'gabriela.oliveira@aluno.unialfa.com.br'),
 (SELECT id FROM vagas WHERE titulo = 'Estagio Front-End'),
 '2024-03-06', 'PENDENTE'),

((SELECT id FROM alunos WHERE email = 'bruno.carvalho@aluno.unialfa.com.br'),
 (SELECT id FROM vagas WHERE titulo = 'DevOps Trainee'),
 '2024-03-07', 'REPROVADA'),

((SELECT id FROM alunos WHERE email = 'daniel.martins@aluno.unialfa.com.br'),
 (SELECT id FROM vagas WHERE titulo = 'Suporte TI'),
 '2024-03-08', 'PENDENTE');
