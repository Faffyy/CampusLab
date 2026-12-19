/*
 * CampusLab - TP2
 * Autor: <seu nome> | Disciplina: <código da disciplina>
 */
package campuslab.ui;

import campuslab.dominio.Funcao;
import campuslab.dominio.Solicitacao;
import campuslab.dominio.Usuario;
import campuslab.excecao.CampusLabException;
import campuslab.servico.CampusLab;

/**
 * Carrega dados de exemplo ao iniciar, porque o sistema ainda não guarda dados
 * em arquivo (RNF05 fica para a etapa de persistência) e o primeiro Responsável
 * precisa existir. Tudo passa pelos mesmos métodos que a interface usa.
 */
public final class DadosDemonstracao {

    private DadosDemonstracao() {
    }

    public static void carregar(CampusLab campusLab) throws CampusLabException {
        Usuario ana = campusLab.cadastrarResponsavelInicial(
                "R001", "Ana Souza", "ana.souza@campus.edu");

        campusLab.cadastrarUsuario(ana, "S001", "Bruno Lima", "bruno.lima@campus.edu", Funcao.SOLICITANTE);
        Usuario carla = campusLab.cadastrarUsuario(ana, "S002", "Carla Mendes",
                "carla.mendes@campus.edu", Funcao.SOLICITANTE);
        campusLab.cadastrarUsuario(ana, "S003", "Diego Rocha", "diego.rocha@campus.edu", Funcao.SOLICITANTE);
        campusLab.alterarSituacaoUsuario(ana, "S003", false);

        campusLab.cadastrarEquipamento(ana, "NB-001", "Notebook Dell Latitude 5440",
                "Intel i5, 16 GB de RAM", "Notebook");
        campusLab.cadastrarEquipamento(ana, "NB-002", "Notebook Dell Latitude 5440",
                "Intel i5, 16 GB de RAM", "Notebook");
        campusLab.cadastrarEquipamento(ana, "NB-003", "Notebook Lenovo ThinkPad E14",
                "Intel i7, 16 GB de RAM", "Notebook");
        campusLab.cadastrarEquipamento(ana, "PJ-001", "Projetor Epson PowerLite",
                "3.300 lumens, HDMI", "Projetor");
        campusLab.cadastrarEquipamento(ana, "CM-001", "Câmera Canon EOS Rebel T7",
                "Lente 18-55 mm", "Câmera");
        campusLab.cadastrarEquipamento(ana, "MC-001", "Microfone Rode NT-USB",
                "Condensador, USB", "Microfone");

        campusLab.encaminharParaManutencao(ana, "NB-003");

        // Carla: um empréstimo ativo (PJ-001) e uma solicitação aguardando análise (CM-001),
        // ou seja, ela já está no limite de 2 (RN06).
        Solicitacao projetor = campusLab.solicitarEmprestimo(carla, "PJ-001");
        campusLab.autorizarSolicitacao(ana, projetor.getId());
        campusLab.confirmarRetirada(ana, projetor.getId());
        campusLab.solicitarEmprestimo(carla, "CM-001");
    }
}
