package gui.elementos;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.io.File;
import javax.swing.ImageIcon;

import modelo.Posicao;

/**
 * Representa o cacador de tesouros no mapa grafico.
 *
 * @author Grupo
 * @version 1.0
 */
public class Jogador extends ElementoMapa {
    private Image imagemJogador;

    /**
     * Construtor da classe Jogador.
     *
     * @param posicaoInicial Posicao inicial do jogador no grid.
     */
    public Jogador(Posicao posicaoInicial) {
        super(posicaoInicial);
        carregarImagem();
    }

    /**
     * Carrega a imagem do personagem a partir da pasta recursos/imagens.
     */
    private void carregarImagem() {
        File arquivo1 = new File("recursos/imagens/pessoa.png");
        File arquivo2 = new File("../recursos/imagens/pessoa.png");
        if (arquivo1.exists()) {
            imagemJogador = new ImageIcon(arquivo1.getPath()).getImage();
        } else if (arquivo2.exists()) {
            imagemJogador = new ImageIcon(arquivo2.getPath()).getImage();
        }
    }

    /**
     * Desenha o jogador na sua celula: usa a imagem do personagem ou,
     * se ela nao estiver disponivel, um circulo azul.
     *
     * @param g Contexto grafico Swing.
     * @param larguraCelula Largura em pixels de uma celula do grid.
     * @param alturaCelula Altura em pixels de uma celula do grid.
     */
    @Override
    public void desenhar(Graphics g, int larguraCelula, int alturaCelula) {
        int x = getPosicao().getColuna() * larguraCelula;
        int y = getPosicao().getLinha() * alturaCelula;
        if (imagemJogador != null) {
            g.drawImage(imagemJogador, x, y, larguraCelula, alturaCelula, null);
        } else {
            g.setColor(Color.BLUE);
            g.fillOval(x + 2, y + 2, larguraCelula - 4, alturaCelula - 4);
        }
    }
}
