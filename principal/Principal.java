package principal;

import java.io.IOException;
import javax.swing.JOptionPane;

import modelo.Jogo;
import gui.JanelaSimulacao;

/**
 * Classe responsavel por iniciar a aplicacao grafica do jogo World of Zuul.
 *
 * @author Grupo
 * @version 1.0
 */
public class Principal {

    /**
     * Ponto de entrada principal do programa.
     *
     * @param args Argumentos de linha de comando (nao utilizados).
     */
    public static void main(String[] args) {
        try {
            Jogo jogo = new Jogo();
            JanelaSimulacao janela = new JanelaSimulacao(jogo);
            jogo.setJanela(janela);
            janela.exibir();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                null,
                "Erro ao inicializar os arquivos do jogo: " + e.getMessage(),
                "Erro de Entrada/Saida",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
