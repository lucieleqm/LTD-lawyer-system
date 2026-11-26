CREATE TABLE tbl_alocacao_equipe
(
    id                         BIGINT       NOT NULL AUTO_INCREMENT,
    processo_administrativo_id BIGINT       NOT NULL,
    papel                      VARCHAR(20)  NOT NULL,
    professor_id               BIGINT       NULL,
    advogado_id                BIGINT       NULL,
    motivo_troca               VARCHAR(500) NULL,

    -- o início da alocação é criado_em; encerrado_em nulo = vigente
    encerrado_em               DATETIME(6)  NULL,

    -- auditoria (EntidadeBase)
    criado_em                  DATETIME(6),
    criado_por                 VARCHAR(255),
    atualizado_em              DATETIME(6),
    atualizado_por             VARCHAR(255),

    -- "chave" que só existe enquanto a alocação está vigente.
    -- UNIQUE aceita vários NULL, então encerradas não colidem.
    vigente_chave              VARCHAR(20)
        GENERATED ALWAYS AS (IF(encerrado_em IS NULL, papel, NULL)) STORED,

    PRIMARY KEY (id),

    CONSTRAINT fk_alocacao_processo
        FOREIGN KEY (processo_administrativo_id) REFERENCES tbl_processo_administrativo (id),
    CONSTRAINT fk_alocacao_professor
        FOREIGN KEY (professor_id) REFERENCES tbl_professor (pessoa_id),
    CONSTRAINT fk_alocacao_advogado
        FOREIGN KEY (advogado_id) REFERENCES tbl_advogado (pessoa_id),

    -- uma alocação vigente por processo e papel
    CONSTRAINT uk_alocacao_vigente UNIQUE (processo_administrativo_id, vigente_chave),

    -- exatamente um responsável, coerente com o papel
    CONSTRAINT ck_alocacao_responsavel CHECK (
        (papel = 'PROFESSOR' AND professor_id IS NOT NULL AND advogado_id IS NULL) OR
        (papel = 'ADVOGADO' AND advogado_id IS NOT NULL AND professor_id IS NULL)
        ),

    INDEX idx_alocacao_processo_papel_encerrado (processo_administrativo_id, papel, encerrado_em),
    INDEX idx_alocacao_professor (professor_id),
    INDEX idx_alocacao_advogado (advogado_id)
) ENGINE = InnoDB;