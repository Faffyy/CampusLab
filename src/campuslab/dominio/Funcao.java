/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.dominio;

/** Função do usuário no sistema. Cada usuário tem uma só função (RN03). */
public enum Funcao {
    SOLICITANTE("Solicitante"),
    RESPONSAVEL("Responsável");

    private final String descricao;

    Funcao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
