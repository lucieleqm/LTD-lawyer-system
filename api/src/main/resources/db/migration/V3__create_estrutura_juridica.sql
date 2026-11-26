CREATE TABLE tbl_area_direito
(
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    nome           VARCHAR(180) NOT NULL,
    ativo          BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em      DATETIME(6)  NULL,
    criado_por     VARCHAR(120) NULL,
    atualizado_em  DATETIME(6)  NULL,
    atualizado_por VARCHAR(120) NULL,

    PRIMARY KEY (id),
    INDEX idx_area_direito_nome (nome)
) ENGINE = InnoDB;


CREATE TABLE tbl_tribunal
(
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    sigla          VARCHAR(20)  NULL,
    nome           VARCHAR(180) NULL,
    esfera         VARCHAR(30)  NULL,
    ativo          BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em      DATETIME(6)  NULL,
    criado_por     VARCHAR(120) NULL,
    atualizado_em  DATETIME(6)  NULL,
    atualizado_por VARCHAR(120) NULL,

    PRIMARY KEY (id)
) ENGINE = InnoDB;


CREATE TABLE tbl_orgao_julgador
(
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    nome           VARCHAR(180) NULL,
    tribunal_id    BIGINT       NULL,
    instancia      INT          NULL,
    ativo          BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em      DATETIME(6)  NULL,
    criado_por     VARCHAR(120) NULL,
    atualizado_em  DATETIME(6)  NULL,
    atualizado_por VARCHAR(120) NULL,

    PRIMARY KEY (id),
    CONSTRAINT fk_orgao_julgador_tribunal FOREIGN KEY (tribunal_id) REFERENCES tbl_tribunal (id)
) ENGINE = InnoDB;