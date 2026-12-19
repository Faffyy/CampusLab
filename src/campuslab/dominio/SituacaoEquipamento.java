/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.dominio;

/** Situação atual de um equipamento (RF04, RN17). */
public enum SituacaoEquipamento {
    DISPONIVEL("disponível"),
    RESERVADO("reservado"),
    EMPRESTADO("emprestado"),
    EM_MANUTENCAO("em manutenção");

    private final String descricao;

    SituacaoEquipamento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
