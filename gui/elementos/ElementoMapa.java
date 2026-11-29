package gui.elementos;

import java.awt.Graphics;

import modelo.Posicao;

/**
 * Superclasse abstrata para qualquer elemento visual desenhado no grid do mapa.
 * Aplica heranca e polimorfismo para renderizacao grafica.
 *
 * @author Grupo
 * @version 1.0
 */
public abstract class ElementoMapa {
    private Posicao posicao;

    /**
     * Construtor da classe ElementoMapa.
     *
     * @param posicao Posicao inicial do elemento no grid.
     */
    public ElementoMapa(Posicao posicao) {
        this.posicao = posicao;
    }

    /**
     * Retorna a posicao atual do elemento no mapa.
     *
     * @return Objeto Posicao.
     */
    public Posicao getPosicao() {
        return posicao;
    }

    /**
     * Atualiza a posicao do elemento no mapa.
     *
     * @param posicao Nova posicao.
     */
    public void setPosicao(Posicao posicao) {
        this.posicao = posicao;
    }

    /**
     * Metodo polimorfico responsavel por desenhar o elemento no componente grafico.
     *
     * @param g Contexto grafico Swing.
     * @param larguraCelula Largura em pixels de uma celula do grid.
     * @param alturaCelula Altura em pixels de uma celula do grid.
     */
    public abstract void desenhar(Graphics g, int larguraCelula, int alturaCelula);
}
