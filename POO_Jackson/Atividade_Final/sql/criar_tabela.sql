-- Script para MySQL Workbench
-- Banco usado em Conexao.java: atividadeRobo

CREATE DATABASE IF NOT EXISTS atividadeRobo
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE atividadeRobo;

-- Recria a tabela do zero (remova esta linha se não quiser apagar dados existentes)
DROP TABLE IF EXISTS robo;

CREATE TABLE robo (
    codigo   INT         NOT NULL,
    nome     VARCHAR(50) NOT NULL,
    ataque   INT         NOT NULL,
    defesa   INT         NOT NULL,
    energia  INT         NOT NULL DEFAULT 100,
    vitorias INT         NOT NULL DEFAULT 0,
    derrotas INT         NOT NULL DEFAULT 0,
    empates  INT         NOT NULL DEFAULT 0,
    pontos   INT         NOT NULL DEFAULT 0,
    tipo     VARCHAR(11) NOT NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT ck_robo_codigo   CHECK (codigo > 0),
    CONSTRAINT ck_robo_nome     CHECK (CHAR_LENGTH(TRIM(nome)) > 0),
    CONSTRAINT ck_robo_ataque   CHECK (ataque  BETWEEN 10 AND 30),
    CONSTRAINT ck_robo_defesa   CHECK (defesa  BETWEEN 0 AND 20),
    CONSTRAINT ck_robo_energia  CHECK (energia BETWEEN 0 AND 100),
    CONSTRAINT ck_robo_vitorias CHECK (vitorias >= 0),
    CONSTRAINT ck_robo_derrotas CHECK (derrotas >= 0),
    CONSTRAINT ck_robo_empates  CHECK (empates  >= 0),
    CONSTRAINT ck_robo_pontos   CHECK (pontos   >= 0),
    CONSTRAINT ck_robo_tipo     CHECK (tipo IN ('Ofensivo', 'Defensivo', 'Equilibrado'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Conferir os dados
SELECT * FROM robo;
