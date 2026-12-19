/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.dominio;

import campuslab.excecao.SolicitacaoRecusadaException;

import java.time.LocalDate;

/** Responsável pelo laboratório: administra, mas não solicita (RN03). */
public class Responsavel extends Usuario {

    public Responsavel(String matricula, String nomeCompleto, String email) {
        super(matricula, nomeCompleto, email);
    }

    @Override
    public Funcao getFuncao() {
        return Funcao.RESPONSAVEL;
    }

    @Override
    public boolean podeAdministrar() {
        return true;
    }

    /** Um Responsável nunca solicita com o próprio cadastro (RN03). */
    @Override
    public void verificarPodeSolicitar(LocalDate hoje) throws SolicitacaoRecusadaException {
        throw new SolicitacaoRecusadaException(
                "Solicitação recusada: responsáveis não solicitam equipamentos (RN03).");
    }
}
