CREATE TABLE tbl_assistido
(
    pessoa_id      BIGINT       NOT NULL,
    matricula      VARCHAR(50)  NULL,
    nacionalidade  VARCHAR(60)  NULL,
    naturalidade   VARCHAR(80)  NULL,
    profissao      VARCHAR(100) NULL,
    estado_civil   VARCHAR(40)  NULL,
    ativo          BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em      DATETIME(6)  NULL,
    criado_por     VARCHAR(100) NULL,
    atualizado_em  DATETIME(6)  NULL,
    atualizado_por VARCHAR(100) NULL,

    PRIMARY KEY (pessoa_id),
    CONSTRAINT fk_assistido_pessoa FOREIGN KEY (pessoa_id) REFERENCES tbl_pessoa (id)
) ENGINE = InnoDB;

-- NOCACHE: o padrão do MariaDB reserva 1000 valores em memória e os perde numa
-- reinicialização do servidor, deixando buracos na numeração.
CREATE SEQUENCE seq_processo_administrativo START WITH 1 INCREMENT BY 1 NOCACHE;

CREATE TABLE tbl_processo_administrativo
(
    id                      BIGINT        NOT NULL AUTO_INCREMENT,
    numero                  VARCHAR(20)   NOT NULL,
    assistido_id            BIGINT        NOT NULL,
    area_direito_id         BIGINT        NOT NULL,
    titulo                  VARCHAR(200)  NOT NULL,
    descricao               TEXT          NULL,
    status                  VARCHAR(20)   NOT NULL,

    -- preenchidos apenas quando status = ENCERRADO
    encerrado_em            DATETIME(6)   NULL,
    motivo_encerramento     VARCHAR(30)   NULL,
    observacao_encerramento VARCHAR(1000) NULL,

    -- auditoria (EntidadeBase)
    criado_em               DATETIME(6),
    criado_por              VARCHAR(255),
    atualizado_em           DATETIME(6),
    atualizado_por          VARCHAR(255),

    PRIMARY KEY (id),

    CONSTRAINT uk_proc_adm_numero UNIQUE (numero),

    CONSTRAINT fk_proc_adm_assistido
        FOREIGN KEY (assistido_id) REFERENCES tbl_assistido (pessoa_id),
    CONSTRAINT fk_proc_adm_area
        FOREIGN KEY (area_direito_id) REFERENCES tbl_area_direito (id),

    -- os dados de encerramento só existem se o status for ENCERRADO
    CONSTRAINT ck_proc_adm_encerramento CHECK (
        (status = 'ENCERRADO' AND encerrado_em IS NOT NULL AND motivo_encerramento IS NOT NULL) OR
        (status <> 'ENCERRADO' AND encerrado_em IS NULL
            AND motivo_encerramento IS NULL AND observacao_encerramento IS NULL)
        ),

    INDEX idx_proc_adm_assistido (assistido_id),
    INDEX idx_proc_adm_area (area_direito_id),
    INDEX idx_proc_adm_status (status),
    INDEX idx_proc_adm_criado_em (criado_em)
) ENGINE = InnoDB;
