/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.excecao;

/** UC02, fluxo A3: limite de solicitações em andamento atingido (RN06). */
public class LimiteSolicitacoesException extends SolicitacaoRecusadaException {
    public LimiteSolicitacoesException(int limite) {
        super("Solicitação recusada: você já tem " + limite
                + " solicitações em andamento, o limite permitido (RN06).");
    }
}
