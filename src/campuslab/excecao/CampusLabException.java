/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.excecao;

/**
 * Base de todas as exceções de negócio do CampusLab.
 * É uma exceção verificada (checked): quem chama a operação é obrigado
 * a tratar a recusa, e a interface mostra a mensagem ao usuário (RNF04).
 */
public class CampusLabException extends Exception {
    public CampusLabException(String mensagem) {
        super(mensagem);
    }
}
