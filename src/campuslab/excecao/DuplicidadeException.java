/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.excecao;

/** Matrícula ou código de patrimônio repetido (RN01, RN02). */
public class DuplicidadeException extends CampusLabException {
    public DuplicidadeException(String mensagem) {
        super(mensagem);
    }
}
