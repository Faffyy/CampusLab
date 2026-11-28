// Importa Scanner, a ferramenta pronta da biblioteca Java usada para ler o teclado.
import java.util.Scanner;

// Esta é a única classe criada pelo programa; não há classes de domínio.
public class Main {
    // O método main é o ponto em que a execução do programa começa.
    public static void main(String[] args) {
        // Prepara a leitura das respostas digitadas no console.
        Scanner teclado = new Scanner(System.in);

        // Começa com -1 para que o menu apareça ao menos uma vez.
        int opcao = -1;

        // Repete o menu enquanto a pessoa não escolher 0.
        while (opcao != 0) {
            // \n deixa uma linha em branco antes do menu.
            System.out.println("\nMENU CAMPUSLAB");
            // Apresenta a opção que simula as verificações do UC02.
            System.out.println("1 - Verificar uma solicitação (UC02)");
            // Apresenta a opção que demonstra as regras de prazo e atraso.
            System.out.println("2 - Calcular prazo e atraso (RN12/RN13)");
            // A opção 0 encerra a repetição.
            System.out.println("0 - Sair");
            // Solicita a opção do menu.
            System.out.print("Escolha: ");
            // Lê a opção como um número inteiro.
            opcao = teclado.nextInt();

            // Direciona a execução para a opção escolhida.
            switch (opcao) {
                // A opção 1 verifica as condições para uma solicitação.
                case 1: {
                    // Guarda a resposta 's' ou 'n' sobre o cadastro.
                    char respostaCadastro;

                    // Pergunta novamente até receber 's' ou 'n'.
                    do {
                        System.out.print("Cadastro ativo? (s/n): ");
                        // Lê a primeira letra e converte para minúscula.
                        respostaCadastro = Character.toLowerCase(teclado.next().charAt(0));
                        // Se não for 's' nem 'n', avisa que a resposta é inválida.
                        if (respostaCadastro != 's' && respostaCadastro != 'n') {
                            System.out.println("Resposta inválida. Digite s ou n.");
                        }
                    // '&&' exige que a resposta seja diferente das duas opções válidas.
                    } while (respostaCadastro != 's' && respostaCadastro != 'n');

                    // Converte a letra em um valor booleano: 's' vira true; 'n', false.
                    boolean cadastroAtivo = respostaCadastro == 's';

                    // Guarda a resposta 's' ou 'n' sobre a existência de atraso.
                    char respostaAtraso;

                    // Repete a pergunta enquanto a resposta não for válida.
                    do {
                        System.out.print("Há empréstimo em atraso? (s/n): ");
                        // Lê a primeira letra e evita diferença entre maiúscula e minúscula.
                        respostaAtraso = Character.toLowerCase(teclado.next().charAt(0));
                        // Informa como corrigir uma resposta diferente de 's' ou 'n'.
                        if (respostaAtraso != 's' && respostaAtraso != 'n') {
                            System.out.println("Resposta inválida. Digite s ou n.");
                        }
                    // Continua perguntando se a resposta não for 's' e também não for 'n'.
                    } while (respostaAtraso != 's' && respostaAtraso != 'n');

                    // Guarda como booleano se há empréstimo em atraso.
                    boolean temAtraso = respostaAtraso == 's';

                    // Pergunta quantas solicitações ou empréstimos contam no limite.
                    System.out.print("Solicitações em andamento: ");
                    // Lê a quantidade como int.
                    int solicitacoesEmAndamento = teclado.nextInt();

                    // Explica os códigos usados para cada situação do equipamento.
                    System.out.print("Situação do equipamento (1 disponível, 2 reservado, 3 emprestado, 4 manutenção): ");
                    // Lê o código numérico informado.
                    int situacaoEquipamento = teclado.nextInt();

                    // Define um texto inicial para o caso de o código ser inválido.
                    String nomeSituacao = "inválida";

                    // Traduz o número da situação para um texto que possa ser exibido.
                    switch (situacaoEquipamento) {
                        // O código 1 representa equipamento disponível.
                        case 1: nomeSituacao = "disponível"; break;
                        // O código 2 representa equipamento reservado.
                        case 2: nomeSituacao = "reservado"; break;
                        // O código 3 representa equipamento emprestado.
                        case 3: nomeSituacao = "emprestado"; break;
                        // O código 4 representa equipamento em manutenção.
                        case 4: nomeSituacao = "em manutenção"; break;
                    }

                    // A cadeia if/else if testa as regras em ordem e mostra só a primeira recusa.
                    // RN05: cadastro inativo impede uma nova solicitação.
                    if (!cadastroAtivo) {
                        System.out.println("Resultado: recusada — cadastro inativo.");
                    // RN07: atraso impede uma nova solicitação.
                    } else if (temAtraso) {
                        System.out.println("Resultado: recusada — há empréstimo em atraso.");
                    // Validação adicional: uma quantidade negativa não faz sentido.
                    } else if (solicitacoesEmAndamento < 0) {
                        System.out.println("Resultado: quantidade de solicitações inválida.");
                    // RN06: quem já tem duas operações em andamento não pode pedir outra.
                    } else if (solicitacoesEmAndamento >= 2) {
                        System.out.println("Resultado: recusada — limite de 2 solicitações atingido.");
                    // Confere se o código da situação está entre 1 e 4.
                    } else if (situacaoEquipamento < 1 || situacaoEquipamento > 4) {
                        System.out.println("Resultado: situação de equipamento inválida.");
                    // RN08: qualquer situação válida diferente de 1 significa indisponível.
                    } else if (situacaoEquipamento != 1) {
                        System.out.println("Resultado: recusada — equipamento " + nomeSituacao + ".");
                    // Se nenhuma regra recusou, a solicitação seria aceita.
                    } else {
                        System.out.println("Resultado: aceita — aguardando análise.");
                    }
                    // Sai do bloco da opção 1 e volta ao menu.
                    break;
                }
                // A opção 2 demonstra o cálculo de prazo e atraso.
                case 2: {
                    // Informa a simplificação: os meses não são considerados.
                    System.out.println("Use dias de 1 a 31; a virada do mês é ignorada.");
                    System.out.print("Dia da retirada: ");
                    // Lê o dia da retirada.
                    int diaRetirada = teclado.nextInt();

                    // Garante que o número informado represente um dia entre 1 e 31.
                    while (diaRetirada < 1 || diaRetirada > 31) {
                        System.out.print("Dia inválido. Informe um número de 1 a 31: ");
                        diaRetirada = teclado.nextInt();
                    }

                    System.out.print("Dia de hoje: ");
                    // Lê o dia atual usado na comparação.
                    int diaHoje = teclado.nextInt();

                    // Também valida o dia atual entre 1 e 31.
                    while (diaHoje < 1 || diaHoje > 31) {
                        System.out.print("Dia inválido. Informe um número de 1 a 31: ");
                        diaHoje = teclado.nextInt();
                    }

                    // RN12: soma sete dias corridos ao dia da retirada.
                    int prazo = diaRetirada + 7;
                    // Se o resultado for positivo, esse é o número de dias de atraso.
                    int diasAtraso = diaHoje - prazo;
                    // Exibe o dia limite calculado.
                    System.out.println("Prazo de devolução: dia " + prazo + ".");

                    // RN13: só existe atraso quando hoje é posterior ao prazo.
                    if (diasAtraso > 0) {
                        // Escolhe 'dia' no singular e 'dias' no plural.
                        System.out.println("Resultado: atraso de " + diasAtraso
                                + (diasAtraso == 1 ? " dia." : " dias."));
                    // No prazo final ou antes dele, o empréstimo não está atrasado.
                    } else {
                        System.out.println("Resultado: dentro do prazo.");
                    }
                    // Volta ao menu principal.
                    break;
                }
                // Escolher 0 exibe uma mensagem e permite encerrar o while.
                case 0:
                    System.out.println("Programa encerrado.");
                    break;
                // Trata qualquer número que não corresponda a uma opção do menu.
                default:
                    System.out.println("Opção inválida.");
            }
        }

        // Fecha o Scanner quando o programa termina.
        teclado.close();
    }
}
