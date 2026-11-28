-- SQL Server 2016 SP1+ | Execute em uma base DevTask nova, selecionada no SSMS.
CREATE TABLE dbo.Usuario (
 id INT IDENTITY(1000,10) PRIMARY KEY,
 nome NVARCHAR(100) NOT NULL,
 email NVARCHAR(254) NOT NULL UNIQUE,
 senha_hash NVARCHAR(255) NOT NULL
);
CREATE TABLE dbo.Categoria (
 id INT IDENTITY PRIMARY KEY, nome NVARCHAR(80) NOT NULL UNIQUE
);
CREATE TABLE dbo.Tecnologia (
 id INT IDENTITY PRIMARY KEY, nome NVARCHAR(80) NOT NULL UNIQUE
);
CREATE TABLE dbo.Meta (
 id INT IDENTITY PRIMARY KEY,
 usuario_id INT NOT NULL REFERENCES dbo.Usuario(id),
 categoria_id INT NOT NULL REFERENCES dbo.Categoria(id),
 titulo NVARCHAR(120) NOT NULL,
 prazo DATE NOT NULL,
 prioridade TINYINT NOT NULL CHECK (prioridade BETWEEN 1 AND 3),
 progresso DECIMAL(5,2) NOT NULL DEFAULT 0 CHECK (progresso BETWEEN 0 AND 100)
);
CREATE TABLE dbo.Tarefa (
 id INT IDENTITY PRIMARY KEY,
 meta_id INT NOT NULL REFERENCES dbo.Meta(id) ON DELETE CASCADE,
 titulo NVARCHAR(120) NOT NULL,
 prazo DATE NOT NULL,
 status VARCHAR(15) NOT NULL DEFAULT 'PENDENTE'
 CHECK (status IN ('PENDENTE','EM_ANDAMENTO','CONCLUIDA')),
 minutos INT NOT NULL DEFAULT 0 CHECK (minutos >= 0),
 criada_em DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);
CREATE TABLE dbo.MetaTecnologia (
 meta_id INT NOT NULL REFERENCES dbo.Meta(id) ON DELETE CASCADE,
 tecnologia_id INT NOT NULL REFERENCES dbo.Tecnologia(id),
 PRIMARY KEY (meta_id, tecnologia_id)
);
GO
CREATE OR ALTER FUNCTION dbo.fn_progresso(@meta_id INT)
RETURNS DECIMAL(5,2)
AS
BEGIN
 DECLARE @p DECIMAL(5,2);
 SELECT @p = COALESCE(100.0 * SUM(CASE WHEN status='CONCLUIDA' THEN 1 ELSE 0 END) / NULLIF(COUNT(*),0),0)
 FROM dbo.Tarefa WHERE meta_id=@meta_id;
 RETURN @p;
END;
GO
CREATE OR ALTER TRIGGER dbo.tr_progresso ON dbo.Tarefa
AFTER INSERT, UPDATE, DELETE AS
BEGIN
 SET NOCOUNT ON;
 UPDATE m SET progresso=dbo.fn_progresso(m.id)
 FROM dbo.Meta AS m JOIN (SELECT meta_id FROM inserted UNION SELECT meta_id FROM deleted) AS a ON a.meta_id=m.id;
END;
GO
CREATE OR ALTER PROCEDURE dbo.sp_relatorio @usuario_id INT AS
BEGIN
 SET NOCOUNT ON;
 SELECT m.id, m.titulo, m.progresso, COUNT(t.id) AS tarefas,
 COALESCE(SUM(t.minutos),0) AS minutos
 FROM dbo.Meta AS m LEFT JOIN dbo.Tarefa AS t ON t.meta_id=m.id
 WHERE m.usuario_id=@usuario_id GROUP BY m.id,m.titulo,m.progresso;
END;
GO
CREATE INDEX IX_Tarefa_Meta_Status ON dbo.Tarefa(meta_id,status) INCLUDE (prazo,minutos);
GO
-- Dados fictícios. Hashes marcadores: não permitem login real.
INSERT dbo.Usuario(nome,email,senha_hash) VALUES
(N'Ana','ana@example.test','HASH_TESTE_1'),(N'Bruno','bruno@example.test','HASH_TESTE_2'),(N'Clara','clara@example.test','HASH_TESTE_3');
INSERT dbo.Categoria(nome) VALUES (N'Backend'),(N'Frontend'),(N'Banco de dados');
INSERT dbo.Tecnologia(nome) VALUES (N'Java'),(N'Spring Boot'),(N'SQL Server');
INSERT dbo.Meta(usuario_id,categoria_id,titulo,prazo,prioridade) VALUES
(1000,1,N'Criar API','2027-01-30',3),(1010,3,N'Aprender SQL','2027-02-15',2),(1020,1,N'Estudar Java','2027-02-28',1);
INSERT dbo.MetaTecnologia VALUES (1,1),(1,2),(1,3),(2,3),(3,1);
INSERT dbo.Tarefa(meta_id,titulo,prazo,status,minutos) VALUES
(1,N'Criar entidades','2027-01-10','CONCLUIDA',60),(1,N'Criar endpoints','2027-01-20','PENDENTE',0),(2,N'Praticar joins','2027-02-01','EM_ANDAMENTO',30),(3,N'Estudar classes','2027-02-10','CONCLUIDA',45);
GO
-- Consultas simples e complexas
SELECT u.nome,m.titulo,t.titulo AS tarefa,t.status FROM dbo.Usuario AS u JOIN dbo.Meta AS m ON m.usuario_id=u.id JOIN dbo.Tarefa AS t ON t.meta_id=m.id;
SELECT u.nome,COUNT(t.id) AS quantidade,COALESCE(SUM(t.minutos),0) AS total_minutos,AVG(CAST(t.minutos AS DECIMAL(10,2))) AS media,MAX(t.minutos) AS maior,MIN(t.minutos) AS menor FROM dbo.Usuario AS u LEFT JOIN dbo.Meta AS m ON m.usuario_id=u.id LEFT JOIN dbo.Tarefa AS t ON t.meta_id=m.id GROUP BY u.id,u.nome;
SELECT AVG(progresso) AS media_progresso FROM dbo.Meta;
SELECT * FROM dbo.Tarefa WHERE prazo < CAST(GETDATE() AS DATE) AND status <> 'CONCLUIDA';
SELECT dbo.fn_progresso(1) AS progresso_esperado_50;
EXEC dbo.sp_relatorio @usuario_id=1000;
GO
-- Teste reversível do trigger: esperado 100, depois 50 após rollback.
BEGIN TRAN;
UPDATE dbo.Tarefa SET status='CONCLUIDA' WHERE meta_id=1;
SELECT progresso FROM dbo.Meta WHERE id=1;
ROLLBACK;
SELECT progresso FROM dbo.Meta WHERE id=1;
