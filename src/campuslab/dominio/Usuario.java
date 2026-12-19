/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.dominio;

import campuslab.excecao.SolicitacaoRecusadaException;

import java.time.LocalDate;

/**
 * Pessoa cadastrada no laboratório (RF01, RF02).
 * Classe abstrata: todo usuário é um Solicitante ou um Responsável (RN03).
 * Os métodos abstratos são o ponto de polimorfismo do modelo.
 */
public abstract class Usuario {

    private final String matricula;
    private final String nomeCompleto;
    private final String email;
    private boolean ativo;

    protected Usuario(String matricula, String nomeCompleto, String email) {
        this.matricula = exigirTexto(matricula, "matrícula");
        this.nomeCompleto = exigirTexto(nomeCompleto, "nome completo");
        this.email = exigirTexto(email, "e-mail");
        if (!this.email.contains("@")) {
            throw new IllegalArgumentException("E-mail inválido: " + email);
        }
        this.ativo = true; // o usuário nasce ativo (suposição do TP1)
    }

    private static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("O campo " + campo + " é obrigatório.");
        }
        return valor.trim();
    }

    public String getMatricula() {
        return matricula;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getEmail() {
        return email;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void ativar() {
        this.ativo = true;
    }

    /** Inativar bloqueia só novas solicitações; nada é excluído (RN04, RN05). */
    public void inativar() {
        this.ativo = false;
    }

    /** Função do usuário no sistema. */
    public abstract Funcao getFuncao();

    /** Indica se o perfil pode executar as operações do Responsável (RNF07). */
    public abstract boolean podeAdministrar();

    /**
     * Verifica se este usuário pode registrar uma nova solicitação (UC02, passo 3).
     * Cada subclasse responde de um jeito: polimorfismo.
     */
    public abstract void verificarPodeSolicitar(LocalDate hoje) throws SolicitacaoRecusadaException;

    @Override
    public String toString() {
        return matricula + " - " + nomeCompleto + " (" + getFuncao().getDescricao()
                + (ativo ? "" : ", inativo") + ")";
    }
}
