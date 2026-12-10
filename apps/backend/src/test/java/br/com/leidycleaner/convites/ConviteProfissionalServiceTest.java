package br.com.leidycleaner.convites;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.leidycleaner.atendimentos.repository.AtendimentoFaxinaRepository;
import br.com.leidycleaner.atendimentos.entity.AtendimentoFaxina;
import br.com.leidycleaner.atendimentos.entity.StatusAtendimento;
import br.com.leidycleaner.convites.entity.ConviteProfissional;
import br.com.leidycleaner.convites.repository.ConviteProfissionalRepository;
import br.com.leidycleaner.convites.service.ConviteProfissionalService;
import br.com.leidycleaner.convites.service.ConviteSolicitacaoPagaService;
import br.com.leidycleaner.core.exception.BusinessException;
import br.com.leidycleaner.creditos.service.CreditoSolicitacaoService;
import br.com.leidycleaner.pagamentos.repository.PagamentoRepository;
import br.com.leidycleaner.profissionais.entity.PerfilProfissional;
import br.com.leidycleaner.profissionais.repository.PerfilProfissionalRepository;
import br.com.leidycleaner.solicitacoes.entity.SolicitacaoFaxina;
import br.com.leidycleaner.solicitacoes.entity.SolicitacaoProfissionalSelecionado;
import br.com.leidycleaner.solicitacoes.entity.StatusSolicitacao;
import br.com.leidycleaner.solicitacoes.repository.SolicitacaoFaxinaRepository;
import br.com.leidycleaner.solicitacoes.repository.SolicitacaoProfissionalSelecionadoRepository;

@ExtendWith(MockitoExtension.class)
class ConviteProfissionalServiceTest {

    @Mock
    private ConviteProfissionalRepository conviteProfissionalRepository;

    @Mock
    private PerfilProfissionalRepository perfilProfissionalRepository;

    @Mock
    private SolicitacaoFaxinaRepository solicitacaoFaxinaRepository;

    @Mock
    private SolicitacaoProfissionalSelecionadoRepository solicitacaoProfissionalSelecionadoRepository;

    @Mock
    private AtendimentoFaxinaRepository atendimentoFaxinaRepository;

    @Mock
    private PagamentoRepository pagamentoRepository;

    @Mock
    private CreditoSolicitacaoService creditoSolicitacaoService;

    @Test
    void criarConviteParaSolicitacaoPagaRejeitaMaisDeUmaProfissionalSelecionada() {
        ConviteSolicitacaoPagaService service = new ConviteSolicitacaoPagaService(
                conviteProfissionalRepository,
                solicitacaoProfissionalSelecionadoRepository,
                org.mockito.Mockito.mock(br.com.leidycleaner.notificacoes.repository.DispositivoPushRepository.class),
                org.mockito.Mockito.mock(br.com.leidycleaner.notificacoes.provider.PushNotificationProvider.class)
        );
        SolicitacaoFaxina solicitacao = mock(SolicitacaoFaxina.class);
        given(solicitacao.getId()).willReturn(10L);
        given(solicitacao.getStatus()).willReturn(StatusSolicitacao.AGUARDANDO_PAGAMENTO);
        given(solicitacaoProfissionalSelecionadoRepository.findBySolicitacaoIdOrderByOrdemEscolhaAsc(10L))
                .willReturn(List.of(
                        mock(SolicitacaoProfissionalSelecionado.class),
                        mock(SolicitacaoProfissionalSelecionado.class)
                ));

        assertThatThrownBy(() -> service.criarConviteParaSolicitacaoPaga(solicitacao))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getCode()).isEqualTo("SOLICITACAO_PROFISSIONAL_SELECIONADA_INVALIDA")
                );

        then(conviteProfissionalRepository).should(never()).save(any(ConviteProfissional.class));
    }

    @Test
    void aceitarConviteRejeitaProfissionalComAtendimentoSobreposto() {
        Long usuarioId = 30L;
        Long conviteId = 20L;
        Long solicitacaoId = 10L;
        Long profissionalId = 40L;
        OffsetDateTime inicio = OffsetDateTime.now().plusDays(2);

        PerfilProfissional profissional = mock(PerfilProfissional.class);
        SolicitacaoFaxina solicitacao = mock(SolicitacaoFaxina.class);
        ConviteProfissional convite = mock(ConviteProfissional.class);
        AtendimentoFaxina atendimentoExistente = mock(AtendimentoFaxina.class);
        SolicitacaoFaxina solicitacaoExistente = mock(SolicitacaoFaxina.class);

        given(perfilProfissionalRepository.findByUsuarioId(usuarioId)).willReturn(Optional.of(profissional));
        given(perfilProfissionalRepository.findByIdForUpdate(profissionalId)).willReturn(Optional.of(profissional));
        given(conviteProfissionalRepository.findSolicitacaoIdByIdAndProfissionalUsuarioId(conviteId, usuarioId))
                .willReturn(Optional.of(solicitacaoId));
        given(solicitacaoFaxinaRepository.findByIdForUpdate(solicitacaoId)).willReturn(Optional.of(solicitacao));
        given(conviteProfissionalRepository.findByIdAndProfissionalUsuarioIdForUpdate(conviteId, usuarioId))
                .willReturn(Optional.of(convite));
        given(convite.getSolicitacao()).willReturn(solicitacao);
        given(convite.getProfissional()).willReturn(profissional);
        given(convite.podeResponder()).willReturn(true);
        given(convite.expiradoEm(any())).willReturn(false);
        given(profissional.getId()).willReturn(profissionalId);
        given(solicitacao.getId()).willReturn(solicitacaoId);
        given(solicitacao.getDataHoraDesejada()).willReturn(inicio);
        given(solicitacao.getDuracaoEstimadaHoras()).willReturn(2);
        given(atendimentoFaxinaRepository.findActiveForProfessionalsStartingBefore(
                List.of(profissionalId),
                List.of(
                        StatusAtendimento.AGUARDANDO_PAGAMENTO,
                        StatusAtendimento.CONFIRMADO,
                        StatusAtendimento.EM_EXECUCAO
                ),
                inicio.plusHours(2)
        )).willReturn(List.of(atendimentoExistente));
        given(atendimentoExistente.getInicioPrevistoEm()).willReturn(inicio.plusMinutes(30));
        given(atendimentoExistente.getSolicitacao()).willReturn(solicitacaoExistente);
        given(solicitacaoExistente.getDuracaoEstimadaHoras()).willReturn(1);

        ConviteProfissionalService service = new ConviteProfissionalService(
                conviteProfissionalRepository,
                perfilProfissionalRepository,
                solicitacaoFaxinaRepository,
                atendimentoFaxinaRepository,
                pagamentoRepository,
                creditoSolicitacaoService,
                org.mockito.Mockito.mock(ConviteSolicitacaoPagaService.class)
        );

        assertThatThrownBy(() -> service.aceitar(usuarioId, conviteId))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getCode()).isEqualTo("PROFISSIONAL_CONFLITO_ATENDIMENTO")
                );

        then(atendimentoFaxinaRepository).should(never()).save(any(AtendimentoFaxina.class));
    }
}
