package br.com.leidycleaner.solicitacoes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.leidycleaner.atendimentos.entity.AtendimentoFaxina;
import br.com.leidycleaner.atendimentos.entity.StatusAtendimento;
import br.com.leidycleaner.atendimentos.repository.AtendimentoFaxinaRepository;
import br.com.leidycleaner.clientes.entity.PerfilCliente;
import br.com.leidycleaner.clientes.repository.PerfilClienteRepository;
import br.com.leidycleaner.configuracoes.service.ConfiguracaoPrecoService;
import br.com.leidycleaner.enderecos.repository.EnderecoRepository;
import br.com.leidycleaner.profissionais.entity.DiaSemana;
import br.com.leidycleaner.profissionais.entity.PerfilProfissional;
import br.com.leidycleaner.profissionais.entity.StatusAprovacaoProfissional;
import br.com.leidycleaner.profissionais.repository.PerfilProfissionalRepository;
import br.com.leidycleaner.regioes.entity.RegiaoAtendimento;
import br.com.leidycleaner.regioes.repository.RegiaoAtendimentoRepository;
import br.com.leidycleaner.solicitacoes.entity.SolicitacaoFaxina;
import br.com.leidycleaner.solicitacoes.entity.StatusSolicitacao;
import br.com.leidycleaner.solicitacoes.service.SolicitacaoFaxinaService;
import br.com.leidycleaner.solicitacoes.repository.SolicitacaoFaxinaRepository;
import br.com.leidycleaner.solicitacoes.repository.SolicitacaoProfissionalSelecionadoRepository;
import br.com.leidycleaner.usuarios.entity.StatusConta;
import br.com.leidycleaner.usuarios.repository.UsuarioRepository;
import br.com.leidycleaner.verificacao.entity.StatusVerificacao;

@ExtendWith(MockitoExtension.class)
class SolicitacaoFaxinaElegibilidadeTest {

    @Mock
    private SolicitacaoFaxinaRepository solicitacaoFaxinaRepository;

    @Mock
    private AtendimentoFaxinaRepository atendimentoFaxinaRepository;

    @Mock
    private PerfilClienteRepository perfilClienteRepository;

    @Mock
    private EnderecoRepository enderecoRepository;

    @Mock
    private RegiaoAtendimentoRepository regiaoAtendimentoRepository;

    @Mock
    private PerfilProfissionalRepository perfilProfissionalRepository;

    @Mock
    private SolicitacaoProfissionalSelecionadoRepository selecionadoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ConfiguracaoPrecoService configuracaoPrecoService;

    @Test
    void naoListaProfissionalComOutroAtendimentoSobreposto() {
        Long usuarioId = 10L;
        Long solicitacaoId = 20L;
        Long profissionalId = 30L;
        OffsetDateTime inicio = OffsetDateTime.parse("2026-12-11T10:00:00-03:00");

        PerfilCliente cliente = org.mockito.Mockito.mock(PerfilCliente.class);
        SolicitacaoFaxina solicitacao = org.mockito.Mockito.mock(SolicitacaoFaxina.class);
        RegiaoAtendimento regiao = org.mockito.Mockito.mock(RegiaoAtendimento.class);
        PerfilProfissional profissional = org.mockito.Mockito.mock(PerfilProfissional.class);
        AtendimentoFaxina atendimentoExistente = org.mockito.Mockito.mock(AtendimentoFaxina.class);
        SolicitacaoFaxina solicitacaoExistente = org.mockito.Mockito.mock(SolicitacaoFaxina.class);

        given(perfilClienteRepository.findByUsuarioId(usuarioId)).willReturn(Optional.of(cliente));
        given(solicitacaoFaxinaRepository.findByIdAndClienteUsuarioId(solicitacaoId, usuarioId))
                .willReturn(Optional.of(solicitacao));
        given(solicitacao.getStatus()).willReturn(StatusSolicitacao.CRIADA);
        given(solicitacao.getDataHoraDesejada()).willReturn(inicio);
        given(solicitacao.getDuracaoEstimadaHoras()).willReturn(2);
        given(solicitacao.getRegiao()).willReturn(regiao);
        given(regiao.getId()).willReturn(40L);
        given(perfilProfissionalRepository.findElegiveisParaSolicitacao(
                eq(40L),
                any(DiaSemana.class),
                any(),
                any(),
                eq(StatusConta.ATIVA),
                eq(StatusAprovacaoProfissional.APROVADO),
                eq(StatusVerificacao.APROVADO)
        )).willReturn(List.of(profissional));
        given(profissional.getId()).willReturn(profissionalId);
        given(atendimentoFaxinaRepository.findActiveForProfessionalsStartingBefore(
                List.of(profissionalId),
                List.of(
                        StatusAtendimento.AGUARDANDO_PAGAMENTO,
                        StatusAtendimento.CONFIRMADO,
                        StatusAtendimento.EM_EXECUCAO
                ),
                inicio.plusHours(2)
        )).willReturn(List.of(atendimentoExistente));
        given(atendimentoExistente.getInicioPrevistoEm()).willReturn(inicio.plusMinutes(90));
        given(atendimentoExistente.getProfissional()).willReturn(profissional);
        given(atendimentoExistente.getSolicitacao()).willReturn(solicitacaoExistente);
        given(solicitacaoExistente.getDuracaoEstimadaHoras()).willReturn(1);

        SolicitacaoFaxinaService service = new SolicitacaoFaxinaService(
                solicitacaoFaxinaRepository,
                atendimentoFaxinaRepository,
                perfilClienteRepository,
                enderecoRepository,
                regiaoAtendimentoRepository,
                perfilProfissionalRepository,
                selecionadoRepository,
                usuarioRepository,
                configuracaoPrecoService
        );

        assertThat(service.listarProfissionaisDisponiveis(usuarioId, solicitacaoId)).isEmpty();
    }
}
