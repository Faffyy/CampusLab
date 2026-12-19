/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.excecao;

/**
 * Transição de situação não permitida, por exemplo autorizar uma solicitação
 * que já foi decidida (UC11 A2) ou devolver o que não é empréstimo ativo (UC13 A1).
 */
public class OperacaoInvalidaException extends CampusLabException {
    public OperacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
