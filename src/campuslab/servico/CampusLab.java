/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.servico;

import campuslab.dominio.Equipamento;
import campuslab.dominio.Funcao;
import campuslab.dominio.Responsavel;
import campuslab.dominio.Solicitacao;
import campuslab.dominio.Solicitante;
import campuslab.dominio.Usuario;
import campuslab.excecao.AcessoNegadoException;
import campuslab.excecao.CampusLabException;
import campuslab.excecao.DuplicidadeException;
import campuslab.excecao.NaoEncontradoException;
import campuslab.excecao.OperacaoInvalidaException;
import campuslab.excecao.SolicitacaoRecusadaException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Fachada do sistema: guarda as coleções e oferece um método por caso de uso.
 * A interface (MenuConsole) só conversa com esta classe.
 *
 * Coleções:
 *  - Map por matrícula e por patrimônio: busca direta e unicidade (RN01, RN02);
 *    LinkedHashMap mantém a ordem de cadastro nas listagens.
 *  - List de solicitações em ordem de registro, que é a ordem de data e hora (RF09).
 */
public class CampusLab {

    private final Map<String, Usuario> usuarios = new LinkedHashMap<>();
    private final Map<String, Equipamento> equipamentos = new LinkedHashMap<>();
    private final List<Solicitacao> solicitacoes = new ArrayList<>();
    private final RelogioSistema relogio = new RelogioSistema();
    private int proximoIdSolicitacao = 1;

    // ------------------------------------------------------------ identificação

    /** Identifica o usuário pela matrícula (decisão 2 do TP2, sem senha). */
    public Usuario identificar(String matricula) throws NaoEncontradoException {
        Usuario usuario = usuarios.get(normalizar(matricula));
        if (usuario == null) {
            throw new NaoEncontradoException("Matrícula " + matricula + " não cadastrada.");
        }
        return usuario;
    }

    // ------------------------------------------------------------ Solicitante e compartilhado

    /** UC01: todos os equipamentos com a situação atual (RF04). */
    public List<Equipamento> consultarEquipamentos() {
        return new ArrayList<>(equipamentos.values());
    }

    /**
     * UC02: solicitar empréstimo.
     * synchronized: verificar e reservar acontecem como uma única operação,
     * então duas pessoas não reservam a mesma unidade (RNF06).
     */
    public synchronized Solicitacao solicitarEmprestimo(Usuario usuario, String patrimonio)
            throws CampusLabException {
        usuario.verificarPodeSolicitar(relogio.hoje());   // passo 3, polimórfico (A1 a A3)
        Solicitante solicitante = exigirSolicitante(usuario);
        Equipamento equipamento = buscarEquipamento(patrimonio);
        Solicitacao nova = Solicitacao.registrar(proximoIdSolicitacao, solicitante,
                equipamento, relogio.agora());             // passos 4 e 5 (A4)
        proximoIdSolicitacao++;
        solicitacoes.add(nova);
        return nova;
    }

    /** UC03: o Solicitante cancela uma solicitação sua antes da retirada (RN10). */
    public synchronized Solicitacao cancelarSolicitacao(Usuario usuario, int id)
            throws CampusLabException {
        Solicitante solicitante = exigirSolicitante(usuario);
        Solicitacao solicitacao = buscarSolicitacao(id);
        if (solicitacao.getSolicitante() != solicitante) {
            throw new AcessoNegadoException("A solicitação " + id + " não é sua (RNF07).");
        }
        solicitacao.cancelar();
        return solicitacao;
    }

    /** UC04: solicitações em andamento do próprio usuário (RF15). */
    public List<Solicitacao> consultarMinhasSolicitacoes(Usuario usuario) throws AcessoNegadoException {
        return exigirSolicitante(usuario).getSolicitacoesEmAndamento();
    }

    /** UC04: equipamentos sob responsabilidade do usuário (RF16). */
    public List<Equipamento> consultarMeusEquipamentos(Usuario usuario) throws AcessoNegadoException {
        return exigirSolicitante(usuario).getEquipamentosSobResponsabilidade();
    }

    /** UC05: histórico completo do próprio usuário (RF17, RF20). */
    public List<Solicitacao> consultarHistorico(Usuario usuario) throws AcessoNegadoException {
        return exigirSolicitante(usuario).getSolicitacoes();
    }

    // ------------------------------------------------------------ Responsável: cadastros

    /** Cria o primeiro Responsável, que não tem quem o cadastre. Só funciona uma vez. */
    public Responsavel cadastrarResponsavelInicial(String matricula, String nome, String email)
            throws CampusLabException {
        for (Usuario u : usuarios.values()) {
            if (u.podeAdministrar()) {
                throw new AcessoNegadoException("Já existe um Responsável cadastrado.");
            }
        }
        Responsavel responsavel = new Responsavel(matricula, nome, email);
        adicionarUsuario(responsavel);
        return responsavel;
    }

    /** UC06: cadastrar usuário (RF01, RN01). Usa o enum para escolher a subclasse. */
    public Usuario cadastrarUsuario(Usuario executor, String matricula, String nome,
                                    String email, Funcao funcao) throws CampusLabException {
        exigirResponsavelAtivo(executor);
        Usuario novo;
        switch (funcao) {
            case SOLICITANTE:
                novo = new Solicitante(matricula, nome, email);
                break;
            case RESPONSAVEL:
                novo = new Responsavel(matricula, nome, email);
                break;
            default:
                throw new OperacaoInvalidaException("Função desconhecida: " + funcao);
        }
        adicionarUsuario(novo);
        return novo;
    }

    /** UC07: ativar ou inativar um usuário (RF02, RN05). */
    public Usuario alterarSituacaoUsuario(Usuario executor, String matricula, boolean ativo)
            throws CampusLabException {
        exigirResponsavelAtivo(executor);
        Usuario usuario = identificar(matricula);
        if (usuario == executor && !ativo) {
            throw new OperacaoInvalidaException("Você não pode inativar o próprio cadastro.");
        }
        if (ativo) {
            usuario.ativar();
        } else {
            usuario.inativar();
        }
        return usuario;
    }

    /** UC08: cadastrar equipamento, que nasce disponível (RF03, RN02). */
    public Equipamento cadastrarEquipamento(Usuario executor, String patrimonio, String nome,
                                            String descricao, String categoria) throws CampusLabException {
        exigirResponsavelAtivo(executor);
        Equipamento novo = new Equipamento(patrimonio, nome, descricao, categoria);
        if (equipamentos.containsKey(novo.getPatrimonio())) {
            throw new DuplicidadeException("Já existe um equipamento com o patrimônio "
                    + novo.getPatrimonio() + " (RN02).");
        }
        equipamentos.put(novo.getPatrimonio(), novo);
        return novo;
    }

    /** UC09: encaminhar para manutenção, só se disponível (RN16). */
    public synchronized Equipamento encaminharParaManutencao(Usuario executor, String patrimonio)
            throws CampusLabException {
        exigirResponsavelAtivo(executor);
        Equipamento equipamento = buscarEquipamento(patrimonio);
        equipamento.enviarParaManutencao();
        return equipamento;
    }

    /** UC10: concluir a manutenção (RF06). */
    public synchronized Equipamento concluirManutencao(Usuario executor, String patrimonio)
            throws CampusLabException {
        exigirResponsavelAtivo(executor);
        Equipamento equipamento = buscarEquipamento(patrimonio);
        equipamento.concluirManutencao();
        return equipamento;
    }

    // ------------------------------------------------------------ Responsável: empréstimos

    /** UC11, passo 2: solicitações em aberto, da mais antiga para a mais nova (RF09). */
    public List<Solicitacao> listarSolicitacoesEmAberto(Usuario executor) throws AcessoNegadoException {
        exigirResponsavelAtivo(executor);
        List<Solicitacao> emAberto = new ArrayList<>();
        for (Solicitacao s : solicitacoes) {
            switch (s.getSituacao()) {
                case AGUARDANDO_ANALISE:
                case AUTORIZADA:
                    emAberto.add(s);
                    break;
                default:
                    break;
            }
        }
        emAberto.sort(Comparator.comparing(Solicitacao::getDataHoraSolicitacao));
        return emAberto;
    }

    /** UC11, fluxo principal: autorizar. */
    public synchronized Solicitacao autorizarSolicitacao(Usuario executor, int id)
            throws CampusLabException {
        exigirResponsavelAtivo(executor);
        Solicitacao solicitacao = buscarSolicitacao(id);
        solicitacao.autorizar();
        return solicitacao;
    }

    /** UC11, fluxo A1: rejeitar. */
    public synchronized Solicitacao rejeitarSolicitacao(Usuario executor, int id)
            throws CampusLabException {
        exigirResponsavelAtivo(executor);
        Solicitacao solicitacao = buscarSolicitacao(id);
        solicitacao.rejeitar();
        return solicitacao;
    }

    /** UC12: confirmar a retirada. */
    public synchronized Solicitacao confirmarRetirada(Usuario executor, int id)
            throws CampusLabException {
        exigirResponsavelAtivo(executor);
        Solicitacao solicitacao = buscarSolicitacao(id);
        solicitacao.confirmarRetirada(relogio.hoje());
        return solicitacao;
    }

    /** UC13, passos 1 e 2: localizar o empréstimo e exibir seus dados antes da confirmação. */
    public Solicitacao consultarSolicitacao(Usuario executor, int id) throws CampusLabException {
        exigirResponsavelAtivo(executor);
        return buscarSolicitacao(id);
    }

    /** UC13: registrar a devolução com a data do relógio do sistema (RN15). */
    public synchronized Solicitacao registrarDevolucao(Usuario executor, int id)
            throws CampusLabException {
        exigirResponsavelAtivo(executor);
        Solicitacao solicitacao = buscarSolicitacao(id);
        solicitacao.registrarDevolucao(relogio.hoje());
        return solicitacao;
    }

    /** UC14: todas as solicitações e movimentações, de qualquer usuário (RF18). */
    public List<Solicitacao> consultarMovimentacoes(Usuario executor) throws AcessoNegadoException {
        exigirResponsavelAtivo(executor);
        return Collections.unmodifiableList(solicitacoes);
    }

    /** Demonstração: adianta o relógio para mostrar atrasos (decisão 4 do TP2). */
    public LocalDate avancarRelogio(Usuario executor, int dias) throws AcessoNegadoException {
        exigirResponsavelAtivo(executor);
        relogio.avancarDias(dias);
        return relogio.hoje();
    }

    public LocalDate hoje() {
        return relogio.hoje();
    }

    // ------------------------------------------------------------ apoio

    private void exigirResponsavelAtivo(Usuario usuario) throws AcessoNegadoException {
        if (usuario == null || !usuario.podeAdministrar()) {          // polimórfico
            throw new AcessoNegadoException("Operação permitida só ao Responsável (RNF07).");
        }
        if (!usuario.isAtivo()) {
            throw new AcessoNegadoException("Operação negada: o seu cadastro está inativo.");
        }
    }

    private Solicitante exigirSolicitante(Usuario usuario) throws AcessoNegadoException {
        if (usuario instanceof Solicitante solicitante) {
            return solicitante;
        }
        throw new AcessoNegadoException("Operação permitida só ao Solicitante (RNF07).");
    }

    private void adicionarUsuario(Usuario usuario) throws DuplicidadeException {
        String chave = normalizar(usuario.getMatricula());
        if (usuarios.containsKey(chave)) {
            throw new DuplicidadeException("Já existe um usuário com a matrícula "
                    + usuario.getMatricula() + " (RN01).");
        }
        usuarios.put(chave, usuario);
    }

    private Equipamento buscarEquipamento(String patrimonio) throws NaoEncontradoException {
        Equipamento equipamento = equipamentos.get(normalizar(patrimonio));
        if (equipamento == null) {
            throw new NaoEncontradoException("Equipamento " + patrimonio + " não encontrado.");
        }
        return equipamento;
    }

    private Solicitacao buscarSolicitacao(int id) throws NaoEncontradoException {
        for (Solicitacao s : solicitacoes) {
            if (s.getId() == id) {
                return s;
            }
        }
        throw new NaoEncontradoException("Solicitação " + id + " não encontrada.");
    }

    private static String normalizar(String chave) {
        return chave == null ? "" : chave.trim().toUpperCase();
    }
}
