package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import modelo.Jogo;

/**
 * Janela principal da interface grafica (GUI) do jogo World of Zuul.
 * Exibe o mapa, contadores de tentativas e chave mestra, dicas encontradas e terminal de comandos.
 *
 * @author Grupo
 * @version 1.0
 */
public class JanelaSimulacao {
    private JFrame janela;
    private JLabel labelValorTentativas;
    private JLabel labelValorChave;
    private JPanel painelListaDicas;
    private JTextArea areaSaida;
    private JTextField campoComando;
    private Jogo jogo;

    /**
     * Construtor da classe JanelaSimulacao.
     *
     * @param jogo Controlador principal do jogo.
     */
    public JanelaSimulacao(Jogo jogo) {
        this.jogo = jogo;
        montarJanela();
    }

    /**
     * Constroi e organiza todos os paineis e componentes Swing da janela.
     */
    private void montarJanela() {
        janela = new JFrame("World of Zuul - Casa Mal Assombrada");
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setSize(950, 680);
        janela.setLayout(new BorderLayout(2, 2));
        janela.getContentPane().setBackground(Color.BLACK);

        // Painel Superior (Esquerda: Status | Centro: Mapa | Direita: Dicas)
        JPanel painelSuperior = new JPanel(new BorderLayout(2, 2));
        painelSuperior.setBackground(Color.BLACK);

        // 1. Painel Esquerdo
        JPanel painelEsquerdo = new JPanel(new GridLayout(4, 1, 5, 10));
        painelEsquerdo.setPreferredSize(new Dimension(210, 420));
        painelEsquerdo.setBackground(Color.WHITE);

        Font fonteTitulo = new Font("SansSerif", Font.BOLD, 16);
        Font fonteNumero = new Font("SansSerif", Font.PLAIN, 28);

        JLabel tituloTentativas = new JLabel(
            "<html><center>N&ordm; de Tentativas<br>Restantes:</center></html>",
            JLabel.CENTER
        );
        tituloTentativas.setFont(fonteTitulo);
        labelValorTentativas = new JLabel("0", JLabel.CENTER);
        labelValorTentativas.setFont(fonteNumero);

        JLabel tituloChave = new JLabel(
            "<html><center>Durabilidade da<br>Chave Mestra:</center></html>",
            JLabel.CENTER
        );
        tituloChave.setFont(fonteTitulo);
        labelValorChave = new JLabel("0", JLabel.CENTER);
        labelValorChave.setFont(fonteNumero);

        painelEsquerdo.add(tituloTentativas);
        painelEsquerdo.add(labelValorTentativas);
        painelEsquerdo.add(tituloChave);
        painelEsquerdo.add(labelValorChave);

        // 2. Painel Central (Mapa)
        Mapa painelMapa = jogo.getMapa();
        painelMapa.setPreferredSize(new Dimension(480, 420));

        // 3. Painel Direito (Dicas Encontradas)
        JPanel painelDireito = new JPanel(new BorderLayout(5, 15));
        painelDireito.setPreferredSize(new Dimension(230, 420));
        painelDireito.setBackground(Color.WHITE);

        JLabel tituloDicas = new JLabel(
            "<html><center><br>Dicas<br>Encontradas:</center></html>",
            JLabel.CENTER
        );
        tituloDicas.setFont(fonteTitulo);
        painelDireito.add(tituloDicas, BorderLayout.NORTH);

        painelListaDicas = new JPanel(new GridLayout(4, 1, 5, 10));
        painelListaDicas.setBackground(Color.WHITE);
        painelDireito.add(painelListaDicas, BorderLayout.CENTER);

        painelSuperior.add(painelEsquerdo, BorderLayout.WEST);
        painelSuperior.add(painelMapa, BorderLayout.CENTER);
        painelSuperior.add(painelDireito, BorderLayout.EAST);

        // 4. Painel Inferior (Area de texto + Campo de comando)
        JPanel painelInferior = new JPanel(new BorderLayout(5, 5));
        painelInferior.setPreferredSize(new Dimension(950, 210));
        painelInferior.setBackground(Color.WHITE);

        areaSaida = new JTextArea();
        areaSaida.setEditable(false);
        areaSaida.setLineWrap(true);
        areaSaida.setWrapStyleWord(true);
        areaSaida.setFont(new Font("SansSerif", Font.PLAIN, 15));

        JScrollPane scrollTexto = new JScrollPane(areaSaida);

        JPanel painelEntrada = new JPanel(new BorderLayout(5, 0));
        painelEntrada.setBackground(Color.WHITE);

        JLabel labelPrompt = new JLabel(" > ");
        labelPrompt.setFont(new Font("SansSerif", Font.BOLD, 16));

        campoComando = new JTextField();
        campoComando.setFont(new Font("SansSerif", Font.PLAIN, 15));
        campoComando.addActionListener(new ActionListener() {
            /**
             * Envia ao jogo o comando digitado quando o jogador pressiona Enter
             * e limpa o campo para o proximo comando.
             *
             * @param e Evento de acao gerado pelo campo de texto.
             */
            @Override
            public void actionPerformed(ActionEvent e) {
                String comandoDigitado = campoComando.getText();
                campoComando.setText("");
                jogo.processarEntradaUsuario(comandoDigitado);
            }
        });

        JButton botaoReiniciar = new JButton("Reiniciar");
        botaoReiniciar.setFont(new Font("SansSerif", Font.BOLD, 13));
        botaoReiniciar.setFocusable(false);
        botaoReiniciar.addActionListener(new ActionListener() {
            /**
             * Solicita ao jogo o reinicio da partida quando o botao e clicado
             * e devolve o foco ao campo de comando.
             *
             * @param e Evento de acao gerado pelo botao.
             */
            @Override
            public void actionPerformed(ActionEvent e) {
                jogo.solicitarReinicio();
                campoComando.requestFocusInWindow();
            }
        });

        painelEntrada.add(labelPrompt, BorderLayout.WEST);
        painelEntrada.add(campoComando, BorderLayout.CENTER);
        painelEntrada.add(botaoReiniciar, BorderLayout.EAST);

        painelInferior.add(scrollTexto, BorderLayout.CENTER);
        painelInferior.add(painelEntrada, BorderLayout.SOUTH);

        janela.add(painelSuperior, BorderLayout.CENTER);
        janela.add(painelInferior, BorderLayout.SOUTH);
        janela.setLocationRelativeTo(null);
    }

    /**
     * Torna a janela visivel e coloca o foco no campo de digitacao.
     */
    public void exibir() {
        janela.setVisible(true);
        campoComando.requestFocusInWindow();
    }

    /**
     * Adiciona uma mensagem na area de texto inferior e rola automaticamente para o final.
     *
     * @param mensagem Texto a ser exibido.
     */
    public void exibirMensagem(String mensagem) {
        areaSaida.append(mensagem + "\n");
        areaSaida.setCaretPosition(areaSaida.getDocument().getLength());
    }

    /**
     * Atualiza os contadores laterais e a lista de dicas exibidas na GUI.
     *
     * @param tentativas Numero de tentativas de abertura de porta restantes.
     * @param durabilidadeChave Durabilidade atual da chave mestra (0 se ainda nao coletada ou esgotada).
     * @param dicas Lista de dicas ja descobertas pelo jogador.
     */
    public void atualizarStatus(int tentativas, int durabilidadeChave, List<String> dicas) {
        labelValorTentativas.setText(String.valueOf(tentativas));
        labelValorChave.setText(String.valueOf(durabilidadeChave));

        painelListaDicas.removeAll();
        for (String dica : dicas) {
            JLabel lblDica = new JLabel("<html><div style='width:180px; padding-left:12px;'>" + dica + "</div></html>");
            lblDica.setFont(new Font("SansSerif", Font.PLAIN, 15));
            painelListaDicas.add(lblDica);
        }
        painelListaDicas.revalidate();
        painelListaDicas.repaint();
    }

    /**
     * Pergunta ao jogador, em uma caixa de dialogo, se ele realmente deseja
     * reiniciar a partida em andamento.
     *
     * @return true se o jogador confirmar o reinicio, false se cancelar ou fechar o dialogo.
     */
    public boolean confirmarReinicio() {
        int resposta = JOptionPane.showConfirmDialog(
            janela,
            "Tem certeza que deseja reiniciar?\nO progresso da partida atual sera perdido.",
            "Reiniciar partida",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        return resposta == JOptionPane.YES_OPTION;
    }

    /**
     * Apaga todas as mensagens da area de texto (usado ao reiniciar a partida).
     */
    public void limparMensagens() {
        areaSaida.setText("");
    }
}
