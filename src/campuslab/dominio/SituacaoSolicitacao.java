/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.dominio;

/**
 * Ciclo de vida de uma solicitação, do registro à devolução.
 * Não existe "atrasado": o atraso é calculado na hora (RN13).
 */
public enum SituacaoSolicitacao {
    AGUARDANDO_ANALISE("aguardando análise"),
    AUTORIZADA("autorizada"),
    REJEITADA("rejeitada"),
    CANCELADA("cancelada"),
    EMPRESTIMO_ATIVO("empréstimo ativo"),
    FINALIZADA("finalizada");

    private final String descricao;

    SituacaoSolicitacao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    /** Situações que ocupam uma das 2 vagas do solicitante (RN06). */
    public boolean estaEmAndamento() {
        return this == AGUARDANDO_ANALISE || this == AUTORIZADA || this == EMPRESTIMO_ATIVO;
    }
}
