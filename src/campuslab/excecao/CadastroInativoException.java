/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.excecao;

/** UC02, fluxo A1: usuário com cadastro inativo (RN05). */
public class CadastroInativoException extends SolicitacaoRecusadaException {
    public CadastroInativoException() {
        super("Solicitação recusada: o seu cadastro está inativo (RN05).");
    }
}
