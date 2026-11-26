package com.advocacia.estacio.modules.atendimento.processoadministrativo;

import com.advocacia.estacio.modules.atendimento.processoadministrativo.alocacao.AlocacaoEquipe;
import com.advocacia.estacio.modules.atendimento.processoadministrativo.alocacao.PapelCaso;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

/**
 * Filtros reutilizáveis de {@link ProcessoAdministrativo}.
 *
 * <p>Convenções:</p>
 * <ul>
 *   <li>Cada método devolve {@code null} quando o filtro não foi informado.
 *       {@link Specification#allOf} ignora {@code null}, então só entram na query
 *       as condições realmente usadas.</li>
 *   <li>Nenhum método usa {@code fetch}: a carga de associações é feita pelo
 *       {@code @EntityGraph} do repositório, para a query de contagem da paginação
 *       não receber joins desnecessários.</li>
 *   <li>Filtros por id usam {@code root.get("x").get("id")}, que o Hibernate resolve
 *       pela coluna de FK, sem join.</li>
 * </ul>
 */
public final class ProcessoAdministrativoSpecs {

    private static final char ESCAPE = '\\';

    private ProcessoAdministrativoSpecs() {}

    /** Combina todos os filtros informados com AND. */
    public static Specification<ProcessoAdministrativo> de(ProcessoAdministrativoDTO.Filtro f) {
        return Specification.allOf(
                numeroComecaCom(f.numero()),
                tituloContem(f.titulo()),
                comStatus(f.status()),
                doAssistido(f.assistidoId()),
                assistidoNomeContem(f.assistidoNome()),
                daArea(f.areaDireitoId()),
                criadoDesde(f.criadoDe()),
                criadoAte(f.criadoAte()),
                professorAlocado(f.professorId()),
                advogadoAlocado(f.advogadoId()),
                Boolean.TRUE.equals(f.semProfessor()) ? semAlocacaoVigente(PapelCaso.PROFESSOR) : null
        );
    }

    // ------------------------------------------------------------------
    // Campos do próprio processo
    // ------------------------------------------------------------------

    /**
     * Prefixo, e não "contém": {@code like 'termo%'} aproveita o índice único de
     * {@code numero}, enquanto {@code like '%termo%'} força varredura da tabela.
     * Sem {@code lower()} de propósito: no MariaDB a collation padrão já ignora
     * maiúsculas/minúsculas, e envolver a coluna em função desabilita o índice.
     */
    public static Specification<ProcessoAdministrativo> numeroComecaCom(String numero) {
        if (vazio(numero)) {
            return null;
        }
        String padrao = escapar(numero.strip()) + "%";
        return (root, query, cb) -> cb.like(root.get("numero"), padrao, ESCAPE);
    }

    /** Busca livre no título. Sem índice possível, por isso só entra se informada. */
    public static Specification<ProcessoAdministrativo> tituloContem(String titulo) {
        if (vazio(titulo)) {
            return null;
        }
        String padrao = "%" + escapar(titulo.strip()) + "%";
        return (root, query, cb) -> cb.like(root.get("titulo"), padrao, ESCAPE);
    }

    public static Specification<ProcessoAdministrativo> comStatus(StatusProcessoAdministrativo status) {
        if (status == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    // ------------------------------------------------------------------
    // Relacionamentos
    // ------------------------------------------------------------------

    public static Specification<ProcessoAdministrativo> doAssistido(Long assistidoId) {
        if (assistidoId == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("assistido").get("id"), assistidoId);
    }

    /**
     * Único filtro que exige join (assistido, pessoa). Como ambos são ManyToOne,
     * o join não duplica linhas. Se o EntityGraph também carregar esses caminhos,
     * o Hibernate faz um join para o filtro e outro para o fetch: aceitável, mas
     * se a tela de listagem for muito usada com este filtro, vale uma query própria.
     */
    public static Specification<ProcessoAdministrativo> assistidoNomeContem(String nome) {
        if (vazio(nome)) {
            return null;
        }
        String padrao = "%" + escapar(nome.strip()) + "%";
        return (root, query, cb) -> cb.like(
                root.join("assistido").join("pessoa").get("nome"), padrao, ESCAPE);
    }

    public static Specification<ProcessoAdministrativo> daArea(Long areaDireitoId) {
        if (areaDireitoId == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("areaDireito").get("id"), areaDireitoId);
    }

    // ------------------------------------------------------------------
    // Período de criação
    // ------------------------------------------------------------------

    /** {@code criadoEm >= início do dia}. Compara a coluna crua, então usa índice. */
    public static Specification<ProcessoAdministrativo> criadoDesde(LocalDate data) {
        if (data == null) {
            return null;
        }
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("criadoEm"), data.atStartOfDay());
    }

    /**
     * {@code criadoEm < início do dia seguinte}: inclui o dia inteiro sem precisar de
     * {@code date(criadoEm)}, que impediria o uso do índice.
     */
    public static Specification<ProcessoAdministrativo> criadoAte(LocalDate data) {
        if (data == null) {
            return null;
        }
        return (root, query, cb) -> cb.lessThan(root.get("criadoEm"), data.plusDays(1).atStartOfDay());
    }

    // ------------------------------------------------------------------
    // Equipe do caso (alocação vigente), via EXISTS em vez de join
    // ------------------------------------------------------------------

    public static Specification<ProcessoAdministrativo> professorAlocado(Long professorId) {
        return professorId == null ? null : alocadoComo(PapelCaso.PROFESSOR, "professor", professorId);
    }

    public static Specification<ProcessoAdministrativo> advogadoAlocado(Long advogadoId) {
        return advogadoId == null ? null : alocadoComo(PapelCaso.ADVOGADO, "advogado", advogadoId);
    }

    /** Casos sem responsável do papel informado (útil na triagem). */
    public static Specification<ProcessoAdministrativo> semAlocacaoVigente(PapelCaso papel) {
        return (root, query, cb) -> cb.not(cb.exists(alocacaoVigente(root, query, cb, papel, null, null)));
    }

    private static Specification<ProcessoAdministrativo> alocadoComo(
            PapelCaso papel, String campo, Long pessoaId) {
        return (root, query, cb) -> cb.exists(alocacaoVigente(root, query, cb, papel, campo, pessoaId));
    }

    /**
     * EXISTS não multiplica linhas (um join com a tabela de alocação multiplicaria,
     * exigindo {@code distinct} e atrapalhando a paginação) e permite ao banco parar
     * na primeira correspondência. Depende do índice
     * {@code (processo_administrativo_id, papel, fim)} em tbl_alocacao_equipe.
     */
    private static Subquery<Long> alocacaoVigente(
            Root<ProcessoAdministrativo> root,
            jakarta.persistence.criteria.CriteriaQuery<?> query,
            CriteriaBuilder cb,
            PapelCaso papel,
            String campo,
            Long pessoaId) {

        Subquery<Long> sub = query.subquery(Long.class);
        Root<AlocacaoEquipe> alocacao = sub.from(AlocacaoEquipe.class);

        Expression<Long> selecionado = alocacao.get("id");
        sub.select(selecionado).where(
                cb.equal(alocacao.get("processoAdministrativo"), root),
                cb.equal(alocacao.get("papel"), papel),
                cb.isNull(alocacao.get("fim")),
                campo == null
                        ? cb.conjunction()
                        : cb.equal(alocacao.get(campo).get("id"), pessoaId)
        );
        return sub;
    }

    // ------------------------------------------------------------------
    // Utilitários
    // ------------------------------------------------------------------

    private static boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }

    /** Impede que '%' e '_' digitados pelo usuário virem curinga do LIKE. */
    private static String escapar(String texto) {
        return texto
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}