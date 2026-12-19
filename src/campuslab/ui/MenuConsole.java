/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.ui;

import campuslab.dominio.Equipamento;
import campuslab.dominio.Funcao;
import campuslab.dominio.Solicitacao;
import campuslab.dominio.Usuario;
import campuslab.excecao.CampusLabException;
import campuslab.excecao.OperacaoInvalidaException;
import campuslab.servico.CampusLab;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Interface de texto. Lê o teclado, chama a fachada CampusLab e mostra
 * o resultado ou o motivo da recusa (RNF03, RNF04).
 * Não contém regra de negócio: as regras ficam no domínio.
 */
public class MenuConsole {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final CampusLab campusLab;
    private final Scanner entrada;

    public MenuConsole(CampusLab campusLab, Scanner entrada) {
        this.campusLab = campusLab;
        this.entrada = entrada;
    }

    /** Laço principal: identifica o usuário e abre o menu do perfil dele (RNF07). */
    public void executar() {
        System.out.println("=== CampusLab - controle de empréstimos de equipamentos ===");
        boolean continuar = true;
        while (continuar) {
            System.out.println();
            System.out.println("Hoje (relógio do sistema): " + campusLab.hoje().format(DATA));
            String matricula = lerTexto("Informe sua matrícula (ou 0 para encerrar): ");
            if (matricula.equals("0")) {
                continuar = false;
                continue;
            }
            try {
                Usuario usuario = campusLab.identificar(matricula);
                System.out.println("Olá, " + usuario.getNomeCompleto() + " ("
                        + usuario.getFuncao().getDescricao() + ").");
                // Polimorfismo: o próprio objeto diz qual menu lhe cabe.
                if (usuario.podeAdministrar()) {
                    menuResponsavel(usuario);
                } else {
                    menuSolicitante(usuario);
                }
            } catch (CampusLabException e) {
                System.out.println(e.getMessage());
            }
        }
        System.out.println("Programa encerrado.");
    }

    // ================================================================ Solicitante

    private void menuSolicitante(Usuario usuario) {
        if (!usuario.isAtivo()) {
            System.out.println("Aviso: seu cadastro está inativo. Você pode consultar, mas não solicitar (RN05).");
        }
        int opcao;
        do {
            System.out.println();
            System.out.println("--- Menu do Solicitante ---");
            System.out.println("1 - Consultar equipamentos (UC01)");
            System.out.println("2 - Solicitar empréstimo (UC02)");
            System.out.println("3 - Cancelar solicitação (UC03)");
            System.out.println("4 - Minhas solicitações e equipamentos (UC04)");
            System.out.println("5 - Meu histórico (UC05)");
            System.out.println("0 - Sair");
            opcao = lerInteiro("Escolha: ");
            try {
                switch (opcao) {
                    case 1 -> mostrarEquipamentos();
                    case 2 -> solicitarEmprestimo(usuario);
                    case 3 -> cancelarSolicitacao(usuario);
                    case 4 -> mostrarMinhasSolicitacoes(usuario);
                    case 5 -> mostrarSolicitacoes("Seu histórico", campusLab.consultarHistorico(usuario));
                    case 0 -> System.out.println("Até logo.");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (CampusLabException e) {
                System.out.println(e.getMessage());
            }
        } while (opcao != 0);
    }

    private void solicitarEmprestimo(Usuario usuario) throws CampusLabException {
        mostrarEquipamentos();
        String patrimonio = lerTexto("Patrimônio do equipamento desejado: ");
        Solicitacao nova = campusLab.solicitarEmprestimo(usuario, patrimonio);
        System.out.println("Solicitação " + nova.getId() + " registrada para "
                + nova.getEquipamento().getPatrimonio() + ". Situação: "
                + nova.getSituacao().getDescricao() + ".");
    }

    private void cancelarSolicitacao(Usuario usuario) throws CampusLabException {
        mostrarSolicitacoes("Suas solicitações em andamento", campusLab.consultarMinhasSolicitacoes(usuario));
        int id = lerInteiro("Número da solicitação a cancelar: ");
        Solicitacao s = campusLab.cancelarSolicitacao(usuario, id);
        System.out.println("Solicitação " + s.getId() + " cancelada. O equipamento "
                + s.getEquipamento().getPatrimonio() + " voltou a ficar disponível.");
    }

    private void mostrarMinhasSolicitacoes(Usuario usuario) throws CampusLabException {
        mostrarSolicitacoes("Suas solicitações em andamento", campusLab.consultarMinhasSolicitacoes(usuario));
        List<Equipamento> meus = campusLab.consultarMeusEquipamentos(usuario);
        System.out.println("Equipamentos sob sua responsabilidade: " + meus.size());
        for (Equipamento e : meus) {
            System.out.println("  " + e);
        }
    }

    // ================================================================ Responsável

    private void menuResponsavel(Usuario usuario) {
        if (!usuario.isAtivo()) {
            System.out.println("Seu cadastro está inativo. Procure outro Responsável para reativá-lo.");
            return;
        }
        int opcao;
        do {
            System.out.println();
            System.out.println("--- Menu do Responsável ---");
            System.out.println(" 1 - Consultar equipamentos (UC01)");
            System.out.println(" 2 - Analisar solicitações (UC11)");
            System.out.println(" 3 - Confirmar retirada (UC12)");
            System.out.println(" 4 - Registrar devolução (UC13)");
            System.out.println(" 5 - Consultar movimentações (UC14)");
            System.out.println(" 6 - Cadastrar usuário (UC06)");
            System.out.println(" 7 - Ativar ou inativar usuário (UC07)");
            System.out.println(" 8 - Cadastrar equipamento (UC08)");
            System.out.println(" 9 - Encaminhar para manutenção (UC09)");
            System.out.println("10 - Concluir manutenção (UC10)");
            System.out.println("11 - Avançar o relógio (demonstração)");
            System.out.println(" 0 - Sair");
            opcao = lerInteiro("Escolha: ");
            try {
                switch (opcao) {
                    case 1 -> mostrarEquipamentos();
                    case 2 -> analisarSolicitacao(usuario);
                    case 3 -> confirmarRetirada(usuario);
                    case 4 -> registrarDevolucao(usuario);
                    case 5 -> mostrarSolicitacoes("Todas as movimentações", campusLab.consultarMovimentacoes(usuario));
                    case 6 -> cadastrarUsuario(usuario);
                    case 7 -> alterarSituacaoUsuario(usuario);
                    case 8 -> cadastrarEquipamento(usuario);
                    case 9 -> System.out.println("Encaminhado: " + campusLab.encaminharParaManutencao(
                            usuario, lerTexto("Patrimônio: ")));
                    case 10 -> System.out.println("Manutenção concluída: " + campusLab.concluirManutencao(
                            usuario, lerTexto("Patrimônio: ")));
                    case 11 -> avancarRelogio(usuario);
                    case 0 -> System.out.println("Até logo.");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (CampusLabException e) {
                System.out.println(e.getMessage());
            } catch (IllegalArgumentException e) {
                // dados de cadastro inválidos (campo vazio, e-mail sem @)
                System.out.println("Dados inválidos: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    private void analisarSolicitacao(Usuario executor) throws CampusLabException {
        List<Solicitacao> emAberto = campusLab.listarSolicitacoesEmAberto(executor);
        mostrarSolicitacoes("Solicitações em aberto (mais antiga primeiro)", emAberto);
        if (emAberto.isEmpty()) {
            return;
        }
        int id = lerInteiro("Número da solicitação a analisar (0 para voltar): ");
        if (id == 0) {
            return;
        }
        char decisao = lerOpcao("Autorizar ou rejeitar? (a/r): ", "ar");
        Solicitacao s;
        try {
            s = decisao == 'a'
                    ? campusLab.autorizarSolicitacao(executor, id)
                    : campusLab.rejeitarSolicitacao(executor, id);
        } catch (OperacaoInvalidaException e) {
            // UC11, fluxo A2: a solicitação já não aguarda análise; mostra a lista atualizada.
            System.out.println(e.getMessage());
            mostrarSolicitacoes("Lista atualizada", campusLab.listarSolicitacoesEmAberto(executor));
            return;
        }
        System.out.println("Solicitação " + s.getId() + " agora está " + s.getSituacao().getDescricao()
                + ". Equipamento " + s.getEquipamento().getPatrimonio() + ": "
                + s.getEquipamento().getSituacao().getDescricao() + ".");
    }

    private void confirmarRetirada(Usuario executor) throws CampusLabException {
        int id = lerInteiro("Número da solicitação autorizada: ");
        Solicitacao s = campusLab.confirmarRetirada(executor, id);
        System.out.println("Retirada confirmada. Devolução até " + s.getPrazoDevolucao().format(DATA) + ".");
    }

    private void registrarDevolucao(Usuario executor) throws CampusLabException {
        int id = lerInteiro("Número da solicitação (empréstimo ativo): ");
        // UC13, passo 2: exibe os dados e destaca o atraso (fluxo A2) antes de confirmar.
        Solicitacao dados = campusLab.consultarSolicitacao(executor, id);
        mostrarSolicitacoes("Dados do registro", List.of(dados));
        if (dados.estaEmAtraso(campusLab.hoje())) {
            System.out.println("Atenção: este empréstimo está em atraso. A devolução é aceita normalmente, sem multa.");
        }
        if (lerOpcao("Confirmar a devolução? (s/n): ", "sn") == 'n') {   // passo 3
            System.out.println("Devolução não registrada.");
            return;
        }
        Solicitacao s = campusLab.registrarDevolucao(executor, id);
        System.out.println("Devolução registrada em " + s.getDataDevolucao().format(DATA)
                + ". Empréstimo finalizado e equipamento " + s.getEquipamento().getPatrimonio()
                + " disponível.");
        if (s.foiDevolvidaComAtraso()) {   // UC13, fluxo A2: aceita, sem multa
            System.out.println("Atenção: devolução feita depois do prazo ("
                    + s.getPrazoDevolucao().format(DATA) + ").");
        }
    }

    private void cadastrarUsuario(Usuario executor) throws CampusLabException {
        String matricula = lerTexto("Matrícula: ");
        String nome = lerTexto("Nome completo: ");
        String email = lerTexto("E-mail: ");
        char f = lerOpcao("Função: (s) Solicitante ou (r) Responsável: ", "sr");
        Funcao funcao = f == 's' ? Funcao.SOLICITANTE : Funcao.RESPONSAVEL;
        System.out.println("Usuário cadastrado: " + campusLab.cadastrarUsuario(executor, matricula, nome, email, funcao));
    }

    private void alterarSituacaoUsuario(Usuario executor) throws CampusLabException {
        String matricula = lerTexto("Matrícula: ");
        char op = lerOpcao("(a) Ativar ou (i) Inativar: ", "ai");
        System.out.println("Situação atualizada: "
                + campusLab.alterarSituacaoUsuario(executor, matricula, op == 'a'));
    }

    private void cadastrarEquipamento(Usuario executor) throws CampusLabException {
        String patrimonio = lerTexto("Código de patrimônio: ");
        String nome = lerTexto("Nome: ");
        String descricao = lerLinha("Descrição (opcional): ");
        String categoria = lerTexto("Categoria: ");
        System.out.println("Equipamento cadastrado: "
                + campusLab.cadastrarEquipamento(executor, patrimonio, nome, descricao, categoria));
    }

    private void avancarRelogio(Usuario executor) throws CampusLabException {
        int dias = lerInteiro("Quantos dias avançar? ");
        if (dias <= 0) {
            System.out.println("Informe um número maior que zero.");
            return;
        }
        System.out.println("Relógio avançado. Hoje é " + campusLab.avancarRelogio(executor, dias).format(DATA) + ".");
    }

    // ================================================================ exibição

    private void mostrarEquipamentos() {
        List<Equipamento> lista = campusLab.consultarEquipamentos();
        System.out.println("Equipamentos (" + lista.size() + "):");
        for (Equipamento e : lista) {
            String marca = e.estaDisponivel() ? "[LIVRE]  " : "[OCUPADO]";
            System.out.println("  " + marca + " " + e);
        }
    }

    private void mostrarSolicitacoes(String titulo, List<Solicitacao> lista) {
        System.out.println(titulo + " (" + lista.size() + "):");
        LocalDate hoje = campusLab.hoje();
        for (Solicitacao s : lista) {
            StringBuilder linha = new StringBuilder();
            linha.append("  #").append(s.getId())
                    .append(" | ").append(s.getEquipamento().getPatrimonio())
                    .append(" | ").append(s.getSolicitante().getNomeCompleto())
                    .append(" | ").append(s.getSituacao().getDescricao())
                    .append(" | pedido ").append(s.getDataHoraSolicitacao().format(DATA_HORA));
            if (s.getDataRetirada() != null) {
                linha.append(" | retirada ").append(s.getDataRetirada().format(DATA))
                        .append(" | prazo ").append(s.getPrazoDevolucao().format(DATA));
            }
            if (s.getDataDevolucao() != null) {
                linha.append(" | devolução ").append(s.getDataDevolucao().format(DATA));
                if (s.foiDevolvidaComAtraso()) {
                    linha.append(" (com atraso)");
                }
            }
            if (s.estaEmAtraso(hoje)) {
                linha.append(" | EM ATRASO há ").append(s.diasDeAtraso(hoje)).append(" dia(s)");
            }
            System.out.println(linha);
        }
    }

    // ================================================================ leitura segura

    /** Lê uma linha; se a entrada acabar, NoSuchElementException sobe até o Main. */
    private String lerLinha(String mensagem) {
        System.out.print(mensagem);
        if (!entrada.hasNextLine()) {
            throw new NoSuchElementException("Entrada encerrada.");
        }
        return entrada.nextLine().trim();
    }

    private String lerTexto(String mensagem) {
        String texto = lerLinha(mensagem);
        while (texto.isEmpty()) {
            texto = lerLinha("Campo obrigatório. " + mensagem);
        }
        return texto;
    }

    /** Corrige a limitação do TP1: letra no lugar de número não derruba o programa. */
    private int lerInteiro(String mensagem) {
        while (true) {
            String texto = lerLinha(mensagem);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido: digite um número inteiro.");
            }
        }
    }

    private char lerOpcao(String mensagem, String validas) {
        while (true) {
            String texto = lerLinha(mensagem).toLowerCase();
            if (texto.length() == 1 && validas.indexOf(texto.charAt(0)) >= 0) {
                return texto.charAt(0);
            }
            System.out.println("Opção inválida. Use uma destas letras: " + validas);
        }
    }
}
