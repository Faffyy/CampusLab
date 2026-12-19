/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.dominio;

import campuslab.excecao.EquipamentoIndisponivelException;
import campuslab.excecao.OperacaoInvalidaException;

/**
 * Unidade física identificada pelo código de patrimônio (RF03).
 * Controla as próprias mudanças de situação (RN16, RN17): de fora só é
 * possível pedir uma transição, e uma transição inválida lança exceção.
 */
public class Equipamento {

    private final String patrimonio;
    private final String nome;
    private final String descricao;
    private final String categoria;
    private SituacaoEquipamento situacao;

    public Equipamento(String patrimonio, String nome, String descricao, String categoria) {
        if (patrimonio == null || patrimonio.isBlank()) {
            throw new IllegalArgumentException("O código de patrimônio é obrigatório.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do equipamento é obrigatório.");
        }
        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("A categoria é obrigatória.");
        }
        this.patrimonio = patrimonio.trim().toUpperCase();
        this.nome = nome.trim();
        this.descricao = descricao == null ? "" : descricao.trim();
        this.categoria = categoria.trim();
        this.situacao = SituacaoEquipamento.DISPONIVEL; // nasce disponível (RF03)
    }

    public String getPatrimonio() {
        return patrimonio;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCategoria() {
        return categoria;
    }

    public SituacaoEquipamento getSituacao() {
        return situacao;
    }

    public boolean estaDisponivel() {
        return situacao == SituacaoEquipamento.DISPONIVEL;
    }

    /** Disponível para reservado, ao registrar a solicitação (UC02, RN08). */
    public void reservar() throws EquipamentoIndisponivelException {
        if (!estaDisponivel()) {
            throw new EquipamentoIndisponivelException(patrimonio, situacao.getDescricao());
        }
        situacao = SituacaoEquipamento.RESERVADO;
    }

    /** Reservado para disponível, ao rejeitar ou cancelar (RN17). */
    public void liberar() throws OperacaoInvalidaException {
        mudarSituacao(SituacaoEquipamento.RESERVADO, SituacaoEquipamento.DISPONIVEL);
    }

    /** Reservado para emprestado, ao confirmar a retirada (RN17). */
    public void emprestar() throws OperacaoInvalidaException {
        mudarSituacao(SituacaoEquipamento.RESERVADO, SituacaoEquipamento.EMPRESTADO);
    }

    /** Emprestado para disponível, ao registrar a devolução (RN17). */
    public void devolver() throws OperacaoInvalidaException {
        mudarSituacao(SituacaoEquipamento.EMPRESTADO, SituacaoEquipamento.DISPONIVEL);
    }

    /** Só equipamento disponível vai para manutenção (RN16). */
    public void enviarParaManutencao() throws OperacaoInvalidaException {
        mudarSituacao(SituacaoEquipamento.DISPONIVEL, SituacaoEquipamento.EM_MANUTENCAO);
    }

    public void concluirManutencao() throws OperacaoInvalidaException {
        mudarSituacao(SituacaoEquipamento.EM_MANUTENCAO, SituacaoEquipamento.DISPONIVEL);
    }

    private void mudarSituacao(SituacaoEquipamento esperada, SituacaoEquipamento nova)
            throws OperacaoInvalidaException {
        if (situacao != esperada) {
            throw new OperacaoInvalidaException("Operação recusada: o equipamento " + patrimonio
                    + " está " + situacao.getDescricao() + ", e esta operação exige que esteja "
                    + esperada.getDescricao() + ".");
        }
        situacao = nova;
    }

    @Override
    public String toString() {
        return patrimonio + " - " + nome + " [" + categoria + "] - " + situacao.getDescricao();
    }
}
