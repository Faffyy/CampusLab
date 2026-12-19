/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.excecao;

/** UC02, fluxo A4: o equipamento não está disponível (RN08). */
public class EquipamentoIndisponivelException extends SolicitacaoRecusadaException {
    public EquipamentoIndisponivelException(String patrimonio, String situacao) {
        super("Solicitação recusada: o equipamento " + patrimonio
                + " está " + situacao + " (RN08).");
    }
}
