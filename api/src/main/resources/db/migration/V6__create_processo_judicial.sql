CREATE TABLE tbl_processo_judicial
(
    id                         BIGINT       NOT NULL AUTO_INCREMENT,
    numero_pje                 VARCHAR(25)  NOT NULL,
    processo_administrativo_id BIGINT       NOT NULL,
    area_direito_id            BIGINT       NOT NULL,
    orgao_julgador_id          BIGINT       NOT NULL,
    data_distribuicao          DATE         NULL,
    assunto                    VARCHAR(255) NULL,
    status                     VARCHAR(20)  NOT NULL,

    -- auditoria (EntidadeBase)
    criado_em                  DATETIME(6),
    criado_por                 VARCHAR(255),
    atualizado_em              DATETIME(6),
    atualizado_por             VARCHAR(255),

    PRIMARY KEY (id),

    CONSTRAINT uk_proc_jud_numero_pje UNIQUE (numero_pje),

    CONSTRAINT fk_proc_jud_proc_adm
        FOREIGN KEY (processo_administrativo_id) REFERENCES tbl_processo_administrativo (id),
    CONSTRAINT fk_proc_jud_area
        FOREIGN KEY (area_direito_id) REFERENCES tbl_area_direito (id),
    CONSTRAINT fk_proc_jud_orgao
        FOREIGN KEY (orgao_julgador_id) REFERENCES tbl_orgao_julgador (id),

    INDEX idx_proc_jud_proc_adm (processo_administrativo_id),
    INDEX idx_proc_jud_orgao (orgao_julgador_id),
    INDEX idx_proc_jud_area (area_direito_id),
    INDEX idx_proc_jud_status (status)
) ENGINE = InnoDB;

CREATE TABLE tbl_parte_envolvida
(
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    processo_judicial_id BIGINT       NOT NULL,
    nome                 VARCHAR(255) NOT NULL,
    papel                VARCHAR(50)  NOT NULL,
    especificacao_papel  VARCHAR(50)  NULL,

    PRIMARY KEY (id),
    CONSTRAINT fk_parte_processo_judicial
        FOREIGN KEY (processo_judicial_id) REFERENCES tbl_processo_judicial (id),
    INDEX idx_parte_processo_judicial (processo_judicial_id)
) ENGINE = InnoDB;