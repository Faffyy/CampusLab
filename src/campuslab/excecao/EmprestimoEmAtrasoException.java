/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.excecao;

import java.util.List;

/** UC02, fluxo A2: o solicitante tem empréstimo com devolução em atraso (RN07). */
public class EmprestimoEmAtrasoException extends SolicitacaoRecusadaException {
    public EmprestimoEmAtrasoException(List<String> patrimonios) {
        super("Solicitação recusada: há devolução em atraso dos equipamentos "
                + String.join(", ", patrimonios) + " (RN07).");
    }
}
