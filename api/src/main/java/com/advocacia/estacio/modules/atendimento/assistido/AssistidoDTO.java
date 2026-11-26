package com.advocacia.estacio.modules.atendimento.assistido;

import com.advocacia.estacio.modules.identidade.pessoa.EstadoCivil;
import com.advocacia.estacio.modules.identidade.pessoa.Pessoa;
import com.advocacia.estacio.modules.identidade.pessoa.PessoaDTO;
import com.advocacia.estacio.modules.identidade.pessoa.enderecos.Endereco;
import com.advocacia.estacio.modules.identidade.pessoa.enderecos.EnderecoDTO;
import com.advocacia.estacio.modules.judicial.areadireito.AreaDireito;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface AssistidoDTO {
    @Schema(name = "AssistidoCreateRequest")
    record CreateRequest(
            @NotBlank(message = "O nome é obrigatório")
            @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres")
            String nome,

            @Email(message = "Informe um e-mail válido")
            @Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres")
            String email,

            @Pattern(regexp = "^\\d{8,11}$", message = "Informe um número de telefone válido") String telefone,
            @Size(max = 50, message = "A matrícula deve ter no máximo 50 caracteres")
            String matricula,

            @Size(max = 100, message = "A profissão deve ter no máximo 100 caracteres")
            String profissao,

            @Size(max = 50, message = "A nacionalidade deve ter no máximo 50 caracteres")
            String nacionalidade,

            @Size(max = 50, message = "A naturalidade deve ter no máximo 50 caracteres")
            String naturalidade,

            EstadoCivil estadoCivil,
            @Valid EnderecoDTO.Request endereco
    ) {
        public Assistido toEntity(Endereco endereco) {
            Pessoa pessoa = Pessoa.builder()
                    .nome(this.nome())
                    .email(this.email())
                    .telefone(this.telefone())
                    .endereco(endereco)
                    .build();

            return Assistido.builder()
                    .pessoa(pessoa)
                    .matricula(this.matricula())
                    .estadoCivil(this.estadoCivil())
                    .nacionalidade(this.nacionalidade())
                    .naturalidade(this.naturalidade())
                    .profissao(this.profissao())
                    .build();
        }
    }

    @Schema(name = "AssistidoResponse")
    record Response(
            Long id,
            String matricula,
            String profissao,
            String nacionalidade,
            String naturalidade,
            EstadoCivil estadoCivil,
            LocalDateTime criadoEm,
            EnderecoDTO.Response endereco,
            PessoaDTO.Response pessoa
    ) {
        public Response(Assistido assistido) {
            this(
                    assistido.getId(),
                    assistido.getMatricula(),
                    assistido.getProfissao(),
                    assistido.getNacionalidade(),
                    assistido.getNaturalidade(),
                    assistido.getEstadoCivil(),
                    assistido.getPessoa().getCriadoEm(),
                    EnderecoDTO.Response.from(assistido.getPessoa().getEndereco()),
                    new PessoaDTO.Response(assistido.getPessoa())
            );
        }
    }

    @Schema(name = "AssistidoListResponse")
    record ListResponse(
            Long id,
            String matricula,
            String nome,
            String telefone
    ) {
        public ListResponse (Assistido assistido){
            this(
                    assistido.getId(),
                    assistido.getMatricula(),
                    assistido.getPessoa().getNome(),
                    assistido.getPessoa().getTelefone()
            );
        }
    }

    @Schema(name = "AssistidoSearchFilter")
    record SearchFilter(
            String termo
    ){}

    @Schema(name = "AssistidoSummary")
    record Summary(
            Long id,
            String nome
    ) {
        public Summary(Assistido assistido) {
        this(assistido.getId(), assistido.getPessoa().getNome());}
    }

    @Schema(name = "AssistidoUpdateRequest")
    record UpdateRequest(
            String nome,
            @Email(message = "Informe um formato de email válido") String email,
            @Pattern(regexp = "^\\d{8,11}$", message = "Informe um número de telefone válido") String telefone,
            LocalDate dataNascimento,
            String matricula,
            String profissao,
            String nacionalidade,
            String naturalidade,
            EstadoCivil estadoCivil,
            @Valid EnderecoDTO.Request endereco
    ) {}
}
