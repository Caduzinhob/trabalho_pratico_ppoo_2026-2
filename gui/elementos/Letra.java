package gui.elementos;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

import modelo.Posicao;

/**
 * Representa um caractere de letreiro que identifica o nome de um ambiente no mapa.
 *
 * @author Grupo
 * @version 1.0
 */
public class Letra extends ElementoMapa {
    private char caractere;

    /**
     * Construtor da classe Letra.
     *
     * @param posicao Posicao da letra no grid.
     * @param caractere Caractere a ser exibido.
     */
    public Letra(Posicao posicao, char caractere) {
        super(posicao);
        this.caractere = caractere;
    }

    /**
     * Retorna o caractere armazenado.
     *
     * @return Caractere do letreiro.
     */
    public char getCaractere() {
        return caractere;
    }

    /**
     * Desenha o caractere do letreiro na sua celula, com fonte proporcional ao tamanho da celula.
     *
     * @param g Contexto grafico Swing.
     * @param larguraCelula Largura em pixels de uma celula do grid.
     * @param alturaCelula Altura em pixels de uma celula do grid.
     */
    @Override
    public void desenhar(Graphics g, int larguraCelula, int alturaCelula) {
        int x = getPosicao().getColuna() * larguraCelula;
        int y = getPosicao().getLinha() * alturaCelula;
        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, alturaCelula - 6)));
        g.drawString(String.valueOf(caractere), x + (larguraCelula / 3), y + (2 * alturaCelula) / 3);
    }
}
