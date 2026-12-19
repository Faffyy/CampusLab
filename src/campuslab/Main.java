/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 * Programa standalone orientado a objetos (modelo de classes do TP2).
 * Desenvolvido com apoio da IA da Anthropic (agente Claude), revisado pelo autor.
 */
package campuslab;

import campuslab.excecao.CampusLabException;
import campuslab.servico.CampusLab;
import campuslab.ui.DadosDemonstracao;
import campuslab.ui.MenuConsole;

import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        CampusLab campusLab = new CampusLab();
        try (Scanner entrada = new Scanner(System.in)) {
            DadosDemonstracao.carregar(campusLab);
            new MenuConsole(campusLab, entrada).executar();
        } catch (CampusLabException e) {
            // Só ocorre se os dados de demonstração forem inconsistentes.
            System.out.println("Falha ao carregar os dados iniciais: " + e.getMessage());
        } catch (NoSuchElementException e) {
            System.out.println();
            System.out.println("Entrada encerrada. Programa finalizado.");
        } catch (RuntimeException e) {
            // Último recurso: o programa não termina com um rastro de pilha na tela.
            System.out.println("Erro inesperado: " + e.getMessage());
        }
    }
}
