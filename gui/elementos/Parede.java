package gui.elementos;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.io.File;
import javax.swing.ImageIcon;

import modelo.Posicao;

/**
 * Representa um bloco de parede intransponivel no mapa da casa.
 *
 * @author Grupo
 * @version 1.0
 */
public class Parede extends ElementoMapa {
    private static Image imagemTijolo;

    /**
     * Construtor da classe Parede.
     *
     * @param posicao Posicao da parede no grid.
     */
    public Parede(Posicao posicao) {
        super(posicao);
        carregarImagem();
    }

    /**
     * Carrega a imagem do tijolo uma unica vez para otimizar memoria.
     */
    private void carregarImagem() {
        if (imagemTijolo == null) {
            File arquivo1 = new File("recursos/imagens/tijolo.png");
            File arquivo2 = new File("../recursos/imagens/tijolo.png");
            if (arquivo1.exists()) {
                imagemTijolo = new ImageIcon(arquivo1.getPath()).getImage();
            } else if (arquivo2.exists()) {
                imagemTijolo = new ImageIcon(arquivo2.getPath()).getImage();
            }
        }
    }

    /**
     * Desenha a parede na sua celula: usa a imagem do tijolo ou,
     * se ela nao estiver disponivel, um retangulo cor de tijolo.
     *
     * @param g Contexto grafico Swing.
     * @param larguraCelula Largura em pixels de uma celula do grid.
     * @param alturaCelula Altura em pixels de uma celula do grid.
     */
    @Override
    public void desenhar(Graphics g, int larguraCelula, int alturaCelula) {
        int x = getPosicao().getColuna() * larguraCelula;
        int y = getPosicao().getLinha() * alturaCelula;
        if (imagemTijolo != null) {
            g.drawImage(imagemTijolo, x, y, larguraCelula, alturaCelula, null);
        } else {
            g.setColor(new Color(178, 89, 45));
            g.fillRect(x, y, larguraCelula, alturaCelula);
        }
    }
}
