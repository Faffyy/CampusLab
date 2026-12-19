/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.dominio;

import campuslab.excecao.CadastroInativoException;
import campuslab.excecao.EmprestimoEmAtrasoException;
import campuslab.excecao.LimiteSolicitacoesException;
import campuslab.excecao.SolicitacaoRecusadaException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Aluno ou professor que solicita equipamentos.
 * Guarda as próprias solicitações, o que dá o histórico (UC04, UC05),
 * o limite de 2 (RN06) e o bloqueio por atraso (RN07).
 */
public class Solicitante extends Usuario {

    public static final int LIMITE_SOLICITACOES = 2;

    private final List<Solicitacao> solicitacoes = new ArrayList<>();

    public Solicitante(String matricula, String nomeCompleto, String email) {
        super(matricula, nomeCompleto, email);
    }

    @Override
    public Funcao getFuncao() {
        return Funcao.SOLICITANTE;
    }

    @Override
    public boolean podeAdministrar() {
        return false;
    }

    /**
     * UC02, passo 3: verificações do solicitante, sempre nesta ordem,
     * informando só o primeiro motivo (suposição do TP1).
     */
    @Override
    public void verificarPodeSolicitar(LocalDate hoje) throws SolicitacaoRecusadaException {
        if (!isAtivo()) {                                            // A1 (RN05)
            throw new CadastroInativoException();
        }
        List<Solicitacao> atrasados = getEmprestimosEmAtraso(hoje);
        if (!atrasados.isEmpty()) {                                  // A2 (RN07)
            List<String> patrimonios = new ArrayList<>();
            for (Solicitacao s : atrasados) {
                patrimonios.add(s.getEquipamento().getPatrimonio());
            }
            throw new EmprestimoEmAtrasoException(patrimonios);
        }
        if (getSolicitacoesEmAndamento().size() >= LIMITE_SOLICITACOES) { // A3 (RN06)
            throw new LimiteSolicitacoesException(LIMITE_SOLICITACOES);
        }
    }

    /** Chamado só por Solicitacao.registrar, por isso a visibilidade de pacote. */
    void adicionarSolicitacao(Solicitacao solicitacao) {
        solicitacoes.add(solicitacao);
    }

    /** Histórico completo, sem permitir alteração por fora (encapsulamento). */
    public List<Solicitacao> getSolicitacoes() {
        return Collections.unmodifiableList(solicitacoes);
    }

    public List<Solicitacao> getSolicitacoesEmAndamento() {
        List<Solicitacao> resultado = new ArrayList<>();
        for (Solicitacao s : solicitacoes) {
            if (s.estaEmAndamento()) {
                resultado.add(s);
            }
        }
        return resultado;
    }

    public List<Solicitacao> getEmprestimosEmAtraso(LocalDate hoje) {
        List<Solicitacao> resultado = new ArrayList<>();
        for (Solicitacao s : solicitacoes) {
            if (s.estaEmAtraso(hoje)) {
                resultado.add(s);
            }
        }
        return resultado;
    }

    /** Equipamentos retirados e ainda não devolvidos (RF16). */
    public List<Equipamento> getEquipamentosSobResponsabilidade() {
        List<Equipamento> resultado = new ArrayList<>();
        for (Solicitacao s : solicitacoes) {
            if (s.getSituacao() == SituacaoSolicitacao.EMPRESTIMO_ATIVO) {
                resultado.add(s.getEquipamento());
            }
        }
        return resultado;
    }
}
