/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.dominio;

import campuslab.excecao.EquipamentoIndisponivelException;
import campuslab.excecao.OperacaoInvalidaException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Solicitação de empréstimo. A mesma classe acompanha o pedido até virar
 * empréstimo e ser finalizado (decisão 1 do TP2). Cada transição muda
 * também a situação do equipamento (RN17).
 */
public class Solicitacao {

    public static final int PRAZO_DIAS = 7;

    private final int id;
    private final Solicitante solicitante;
    private final Equipamento equipamento;
    private final LocalDateTime dataHoraSolicitacao;
    private SituacaoSolicitacao situacao;
    private LocalDate dataRetirada;
    private LocalDate prazoDevolucao;
    private LocalDate dataDevolucao;

    private Solicitacao(int id, Solicitante solicitante, Equipamento equipamento,
                        LocalDateTime dataHoraSolicitacao) {
        this.id = id;
        this.solicitante = solicitante;
        this.equipamento = equipamento;
        this.dataHoraSolicitacao = dataHoraSolicitacao;
        this.situacao = SituacaoSolicitacao.AGUARDANDO_ANALISE;
    }

    /**
     * UC02, passos 4 e 5: reserva o equipamento e só então cria a solicitação.
     * Se o equipamento não estiver disponível, nada é gravado (A4).
     */
    public static Solicitacao registrar(int id, Solicitante solicitante, Equipamento equipamento,
                                        LocalDateTime agora) throws EquipamentoIndisponivelException {
        equipamento.reservar();
        Solicitacao nova = new Solicitacao(id, solicitante, equipamento, agora);
        solicitante.adicionarSolicitacao(nova);
        return nova;
    }

    /** UC11, fluxo principal (RN11). */
    public void autorizar() throws OperacaoInvalidaException {
        exigirSituacao(SituacaoSolicitacao.AGUARDANDO_ANALISE, "autorizar");
        situacao = SituacaoSolicitacao.AUTORIZADA;
    }

    /** UC11, fluxo A1: rejeição definitiva, equipamento liberado (RN11, RN17). */
    public void rejeitar() throws OperacaoInvalidaException {
        exigirSituacao(SituacaoSolicitacao.AGUARDANDO_ANALISE, "rejeitar");
        equipamento.liberar();
        situacao = SituacaoSolicitacao.REJEITADA;
    }

    /** UC03: cancelamento até a retirada (RN10). */
    public void cancelar() throws OperacaoInvalidaException {
        if (situacao != SituacaoSolicitacao.AGUARDANDO_ANALISE
                && situacao != SituacaoSolicitacao.AUTORIZADA) {
            throw new OperacaoInvalidaException("Cancelamento recusado: a solicitação " + id
                    + " está na situação \"" + situacao.getDescricao() + "\""
                    + ". Só é possível cancelar antes da retirada (RN10).");
        }
        equipamento.liberar();
        situacao = SituacaoSolicitacao.CANCELADA;
    }

    /** UC12: retirada registrada, prazo de 7 dias corridos (RN12). */
    public void confirmarRetirada(LocalDate hoje) throws OperacaoInvalidaException {
        exigirSituacao(SituacaoSolicitacao.AUTORIZADA, "confirmar a retirada de");
        equipamento.emprestar();
        dataRetirada = hoje;
        prazoDevolucao = hoje.plusDays(PRAZO_DIAS);
        situacao = SituacaoSolicitacao.EMPRESTIMO_ATIVO;
    }

    /** UC13: só empréstimo ativo pode ser devolvido (RN14). */
    public void registrarDevolucao(LocalDate hoje) throws OperacaoInvalidaException {
        if (situacao != SituacaoSolicitacao.EMPRESTIMO_ATIVO) {
            throw new OperacaoInvalidaException("Devolução recusada: a solicitação " + id
                    + " está na situação \"" + situacao.getDescricao() + "\""
                    + ", e só um empréstimo ativo pode ser devolvido (RN14).");
        }
        equipamento.devolver();
        dataDevolucao = hoje;
        situacao = SituacaoSolicitacao.FINALIZADA;
    }

    public boolean estaEmAndamento() {
        return situacao.estaEmAndamento();
    }

    /** Atraso calculado, nunca gravado (RN13): hoje depois do prazo. */
    public boolean estaEmAtraso(LocalDate hoje) {
        return situacao == SituacaoSolicitacao.EMPRESTIMO_ATIVO && hoje.isAfter(prazoDevolucao);
    }

    public long diasDeAtraso(LocalDate hoje) {
        return estaEmAtraso(hoje) ? ChronoUnit.DAYS.between(prazoDevolucao, hoje) : 0;
    }

    /** Para o histórico: devolução feita depois do prazo (UC13 A2). */
    public boolean foiDevolvidaComAtraso() {
        return dataDevolucao != null && dataDevolucao.isAfter(prazoDevolucao);
    }

    private void exigirSituacao(SituacaoSolicitacao esperada, String acao)
            throws OperacaoInvalidaException {
        if (situacao != esperada) {
            throw new OperacaoInvalidaException("Operação recusada: não é possível " + acao
                    + " a solicitação " + id + ", que está na situação \"" + situacao.getDescricao() + "\".");
        }
    }

    public int getId() {
        return id;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public LocalDateTime getDataHoraSolicitacao() {
        return dataHoraSolicitacao;
    }

    public SituacaoSolicitacao getSituacao() {
        return situacao;
    }

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }

    public LocalDate getPrazoDevolucao() {
        return prazoDevolucao;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }
}
