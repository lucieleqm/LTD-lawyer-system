CREATE TABLE tbl_usuario
(
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    pessoa_id            BIGINT       NULL,
    login                VARCHAR(100) NOT NULL,
    password             VARCHAR(255) NOT NULL,
    role                 VARCHAR(50)  NOT NULL,
    status               VARCHAR(50)  NOT NULL,
    precisa_trocar_senha BOOLEAN      NOT NULL,
    criado_em            DATETIME(6)  NULL,
    desativado_em        DATETIME(6)  NULL,
    bloqueado_em         DATETIME(6)  NULL,

    PRIMARY KEY (id),
    CONSTRAINT uk_usuario_pessoa UNIQUE (pessoa_id),
    CONSTRAINT uk_usuario_login UNIQUE (login),
    CONSTRAINT fk_usuario_pessoa FOREIGN KEY (pessoa_id) REFERENCES tbl_pessoa (id)
) ENGINE = InnoDB;


CREATE TABLE tbl_advogado
(
    pessoa_id BIGINT NOT NULL,

    PRIMARY KEY (pessoa_id),
    CONSTRAINT fk_advogado_pessoa FOREIGN KEY (pessoa_id) REFERENCES tbl_pessoa (id)
) ENGINE = InnoDB;


CREATE TABLE tbl_estagiario
(
    pessoa_id BIGINT      NOT NULL,
    matricula VARCHAR(50) NOT NULL,
    periodo   VARCHAR(50) NULL,

    PRIMARY KEY (pessoa_id),
    CONSTRAINT uk_estagiario_matricula UNIQUE (matricula),
    CONSTRAINT fk_estagiario_pessoa FOREIGN KEY (pessoa_id) REFERENCES tbl_pessoa (id)
) ENGINE = InnoDB;


CREATE TABLE tbl_professor
(
    pessoa_id BIGINT NOT NULL,

    PRIMARY KEY (pessoa_id),
    CONSTRAINT fk_professor_pessoa FOREIGN KEY (pessoa_id) REFERENCES tbl_pessoa (id)
) ENGINE = InnoDB;