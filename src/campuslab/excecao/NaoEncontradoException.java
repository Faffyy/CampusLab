/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.excecao;

/** Usuário, equipamento ou solicitação inexistente. */
public class NaoEncontradoException extends CampusLabException {
    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
