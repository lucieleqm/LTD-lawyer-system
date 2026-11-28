package com.advocacia.estacio.modules.membros.professor;

import com.advocacia.estacio.modules.identidade.pessoa.Pessoa;
import com.advocacia.estacio.modules.identidade.pessoa.PessoaDTO;
import com.advocacia.estacio.modules.identidade.usuario.Usuario;
import com.advocacia.estacio.modules.identidade.usuario.UsuarioDTO;
import com.advocacia.estacio.modules.identidade.usuario.UsuarioStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public interface ProfessorDTO {
    @Schema(name = "ProfessorCreateRequest")
    record CreateRequest(
            @NotBlank(message = "O nome é obrigatório") String nome,
            @NotBlank(message = "O email é obrigatório")
            @Email(message = "Informe um formato de email válido") String email,
            @NotBlank(message = "A senha é obrigatória") String senha,
            @Pattern(regexp = "^\\d{8,11}$", message = "Informe um número de telefone válido") String telefone
    ) {
        public Professor toEntity(Usuario usuario) {
            Pessoa pessoa = Pessoa.builder()
                    .nome(nome)
                    .email(email)
                    .telefone(telefone)
                    .build();

            pessoa.vincularUsuario(usuario);

            return Professor.builder()
                    .pessoa(pessoa)
                    .build();
        }
    }

    @Schema(name = "ProfessorResponse")
    record Response(
            Long id,
            PessoaDTO.Response pessoa,
            UsuarioDTO.Response usuario
    ) {
        public Response(Professor professor) {
            this(
                    professor.getId(),
                    new PessoaDTO.Response(professor.getPessoa()),
                    new UsuarioDTO.Response(professor.getPessoa().getUsuario())
            );
        }
    }

    @Schema(name = "ProfessorListResponse")
    record ListResponse(
            Long id,
            String nome,
            String email,
            String telefone,
            UsuarioStatus usuarioStatus
    ) {
        public ListResponse(Professor professor) {
            this(
                    professor.getId(),
                    professor.getPessoa().getNome(),
                    professor.getPessoa().getEmail(),
                    professor.getPessoa().getTelefone(),
                    professor.getPessoa().getUsuario().getStatus()
            );
        }
    }

    @Schema(name = "ProfessorSearchFilter")
    record SearchFilter(
            String nome,
            UsuarioStatus usuarioStatus) {
    }

    @Schema(name = "ProfessorSummary")
    record Summary(
            Long id,
            String nome
    ) {

        public Summary(Professor p) {
            this(p.getId(), p.getPessoa().getNome());
        }
    }

    @Schema(name = "ProfessorUpdateRequest")
    record UpdateRequest(
            String nome,
            @Pattern(regexp = "^\\d{8,11}$", message = "Informe um número de telefone válido") String telefone
    ) {
    }
}
