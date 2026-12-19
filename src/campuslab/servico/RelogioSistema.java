/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.servico;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Fonte única de data e hora do sistema (RN15).
 * Permite adiantar dias para demonstrar o atraso sem esperar.
 */
public class RelogioSistema {

    private int diasAdiantados;

    public LocalDateTime agora() {
        return LocalDateTime.now().plusDays(diasAdiantados);
    }

    public LocalDate hoje() {
        return agora().toLocalDate();
    }

    public void avancarDias(int dias) {
        if (dias <= 0) {
            throw new IllegalArgumentException("Informe um número de dias maior que zero.");
        }
        diasAdiantados += dias;
    }
}
