CREATE TABLE tbl_movimentacao_judicial
(
    id                   BIGINT        NOT NULL AUTO_INCREMENT,
    processo_judicial_id BIGINT        NOT NULL,
    data_movimentacao    DATETIME(6)   NOT NULL,
    descricao            VARCHAR(1000) NOT NULL,
    origem               VARCHAR(20)   NOT NULL,
    prazo_final          DATE          NULL,
    exige_providencia    BIT           NOT NULL DEFAULT 0,

    -- auditoria (EntidadeBase): criado_em é quando alguém registrou no sistema
    criado_em            DATETIME(6),
    criado_por           VARCHAR(255),
    atualizado_em        DATETIME(6),
    atualizado_por       VARCHAR(255),

    PRIMARY KEY (id),

    CONSTRAINT fk_mov_processo_judicial
        FOREIGN KEY (processo_judicial_id) REFERENCES tbl_processo_judicial (id),

    -- ato do núcleo nunca cria prazo nem exige providência de ninguém
    CONSTRAINT ck_mov_nucleo CHECK (origem <> 'NUCLEO' OR (prazo_final IS NULL AND exige_providencia = 0)),

    INDEX idx_mov_processo_data (processo_judicial_id, data_movimentacao),
    INDEX idx_mov_prazo (prazo_final)
) ENGINE = InnoDB;