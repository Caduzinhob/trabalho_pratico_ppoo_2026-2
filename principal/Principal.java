package principal;

import java.io.IOException;
import javax.swing.JOptionPane;

import arquivos.ArquivoInvalidoException;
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
     * Construtor privado: Principal serve apenas como ponto de entrada
     * (metodo main) e nao deve ser instanciada.
     */
    private Principal() {
    }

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
        } catch (ArquivoInvalidoException e) {
            JOptionPane.showMessageDialog(
                null,
                "O arquivo de configuracao da casa esta invalido.\n" + e.getMessage(),
                "Arquivo invalido",
                JOptionPane.ERROR_MESSAGE
            );
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                null,
                "Erro ao ler ou gravar os arquivos do jogo: " + e.getMessage(),
                "Erro de Entrada/Saida",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
