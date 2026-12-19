/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.excecao;

/**
 * Recusa de uma nova solicitação de empréstimo (UC02).
 * As subclasses representam os fluxos alternativos A1 a A4.
 */
public class SolicitacaoRecusadaException extends CampusLabException {
    public SolicitacaoRecusadaException(String mensagem) {
        super(mensagem);
    }
}
