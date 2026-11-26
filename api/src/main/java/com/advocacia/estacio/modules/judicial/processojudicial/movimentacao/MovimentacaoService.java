package com.advocacia.estacio.modules.judicial.processojudicial.movimentacao;

import com.advocacia.estacio.modules.identidade.usuario.Usuario;
import com.advocacia.estacio.modules.judicial.processojudicial.ProcessoJudicial;
import com.advocacia.estacio.modules.judicial.processojudicial.ProcessoJudicialService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MovimentacaoService {

    private final MovimentacaoRepository repository;
    private final ProcessoJudicialService processoJudicialService;

    /** Transcrição, feita por uma pessoa, de um ato do tribunal visto no PJe ou em outro sistema. */
    @Transactional
    public MovimentacaoDTO.Response registrar(Long processoJudicialId, Usuario executor,
                                              MovimentacaoDTO.Request req) {

        ProcessoJudicial processo = processoJudicialService.obterEntidade(processoJudicialId);

        Movimentacao movimentacao = Movimentacao.doTribunal(
                processo, req.dataMovimentacao(), req.descricao(), req.prazoFinal(),
                req.exigeProvidencia());

        return MovimentacaoMapper.toResponse(repository.save(movimentacao));
    }
}
