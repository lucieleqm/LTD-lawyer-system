package com.advocacia.estacio.modules.membros.professor;

import com.advocacia.estacio.modules.identidade.pessoa.Pessoa;
import com.advocacia.estacio.shared.entity.EntidadeBase;
import com.advocacia.estacio.shared.entity.EntidadeInativavel;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;


@Entity
@Getter
@Table(name = "tbl_professor")
public class Professor {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, optional = false)
	@MapsId
	@JoinColumn(name = "pessoa_id", unique = true, nullable = false)
	private Pessoa pessoa;

	protected Professor() {
	}

	public void atualizarDados(String nome, String telefone) {
		this.pessoa.atualizarDados(nome, telefone, null);
	}

	// TODO: falta hashCode() e equals

	@Builder
	public Professor(Pessoa pessoa) {
		this.pessoa = pessoa;
	}
}
