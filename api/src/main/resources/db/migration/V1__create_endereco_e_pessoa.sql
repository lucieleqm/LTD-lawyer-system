CREATE TABLE tbl_endereco
(
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    cep         VARCHAR(9)   NULL,
    numero      VARCHAR(12)  NULL,
    bairro      VARCHAR(100) NULL,
    cidade      VARCHAR(100) NULL,
    complemento VARCHAR(150) NULL,
    logradouro  VARCHAR(255) NOT NULL,

    PRIMARY KEY (id)
) ENGINE = InnoDB;

CREATE TABLE tbl_pessoa
(
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    endereco_id     BIGINT       NULL,
    nome            VARCHAR(255) NOT NULL,
    email           VARCHAR(255) NULL,
    telefone        VARCHAR(20)  NULL,
    data_nascimento DATE         NULL,
    criado_em       DATETIME(6)  NULL,

    PRIMARY KEY (id),
    CONSTRAINT uk_pessoa_email UNIQUE (email),
    CONSTRAINT fk_pessoa_endereco FOREIGN KEY (endereco_id) REFERENCES tbl_endereco (id),
    INDEX idx_pessoa_nome (nome)
) ENGINE = InnoDB;



-- create table tbl_demanda
-- (
--     prazo_documentos   date,
--     prazo_final        date   not null,
--     advogado_id        bigint,
--     data_abertura      datetime(6),
--     estagiario_id      bigint,
--     id                 bigint not null auto_increment,
--     professor_id       bigint,
--     ultima_atualizacao datetime(6),
--     descricao          TEXT   not null,
--     etapa_atual        varchar(50),
--     tempestividade     varchar(50),
--
--     primary key (id),
--     constraint fk_demanda_advogado foreign key (advogado_id) references tbl_advogado (pessoa_id),
--     constraint fk_demanda_estagiario foreign key (estagiario_id) references tbl_estagiario (pessoa_id),
--     constraint fk_demanda_professor foreign key (professor_id) references tbl_professor (pessoa_id)
-- ) engine=InnoDB;

-- create table tbl_demanda_tramitacao
-- (
--     criado_em       datetime(6),
--     demanda_id      bigint      not null,
--     id              bigint      not null auto_increment,
--     responsavel_id  bigint      not null,
--     link_anexo      varchar(255),
--     observacoes     TEXT,
--     tipo_tramitacao varchar(50) not null,
--     primary key (id),
--
--     constraint fk_tramitacao_demanda foreign key (demanda_id) references tbl_demanda (id),
--     constraint fk_tramitacao_responsavel foreign key (responsavel_id) references tbl_pessoa (id)
-- ) engine=InnoDB;

create table tbl_configuracao_sistema
(
    fim_ferias_coletivas    date,
    inicio_ferias_coletivas date,
    id                      bigint not null,
    primary key (id)
) engine = InnoDB;

-- CREATE SEQUENCE seq_numero_processo START WITH 1 INCREMENT BY 1;

-- create table tbl_processo
-- (
--     id                  bigint      not null auto_increment,
--     numero_processo     varchar(50) not null,
--     numero_processo_pje varchar(50),
--     area_direito        varchar(50),
--     tribunal            varchar(50),
--     assunto             varchar(255),
--     vara                varchar(100),
--     status              varchar(50),
--     prazo_final         date,
--     criado_em           datetime(6),
--     atualizado_em       datetime(6),
--     responsavel         varchar(100),
--     advogado_id         bigint,
--     estagiario_id       bigint,
--     assistido_id        bigint,
--
--     primary key (id),
--     constraint uk_processo_numero unique (numero_processo),
--     constraint uk_processo_numero_pje unique (numero_processo_pje),
--     constraint fk_processo_advogado foreign key (advogado_id) references tbl_advogado (pessoa_id),
--     constraint fk_processo_estagiario foreign key (estagiario_id) references tbl_estagiario (pessoa_id),
--     constraint fk_processo_assistido foreign key (assistido_id) references tbl_assistido (pessoa_id)
-- ) engine=InnoDB;

-- create table tbl_parte_envolvida
-- (
--     id                  bigint       not null auto_increment,
--     processo_id         bigint       not null,
--     nome                varchar(255) not null,
--     papel               varchar(50)  not null,
--     especificacao_papel varchar(50),
--
--     primary key (id),
--     constraint fk_parte_processo foreign key (processo_id) references tbl_processo (id)
-- ) engine=InnoDB;

--     create table tbl_movimento (
--         advogado_id bigint,
--         criacao datetime(6),
--         id bigint not null auto_increment,
--         processo_id bigint not null,
--         primary key (id),
--         constraint fk_movimento_advogado foreign key (advogado_id) references tbl_advogado (pessoa_id),
--         constraint fk_movimento_processo foreign key (processo_id) references tbl_processo (id)
--     ) engine=InnoDB;