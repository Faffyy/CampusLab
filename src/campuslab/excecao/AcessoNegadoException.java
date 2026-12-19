/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.excecao;

/** Operação fora do perfil do usuário (RNF07, RN03). */
public class AcessoNegadoException extends CampusLabException {
    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
