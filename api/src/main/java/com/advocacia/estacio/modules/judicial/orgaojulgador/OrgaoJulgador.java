package com.advocacia.estacio.modules.judicial.orgaojulgador;

import com.advocacia.estacio.modules.judicial.tribunal.Tribunal;
import com.advocacia.estacio.shared.entity.EntidadeBase;
import com.advocacia.estacio.shared.entity.EntidadeInativavel;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;

@Entity
@Getter
@Table(name = "tbl_orgao_julgador")
public class OrgaoJulgador extends EntidadeInativavel {

    private String nome;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tribunal_id")
    private Tribunal tribunal;

    private Integer instancia;

    protected OrgaoJulgador() {
    }

    public void atualizar(String nome, Tribunal tribunal, Integer instancia) {
        this.nome = nome;
        this.tribunal = tribunal;
        this.instancia = instancia;
    }

    @Builder
    public OrgaoJulgador(String nome, Tribunal tribunal, Integer instancia) {
        this.nome = nome;
        this.tribunal = tribunal;
        this.instancia = instancia;
    }
}
