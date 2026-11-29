package gui.busca;

import modelo.Posicao;

/**
 * Representa um no de busca utilizado pelo algoritmo A* para movimentacao no mapa.
 *
 * @author Grupo
 * @version 1.0
 */
public class No implements Comparable<No> {
    private Posicao posicao;
    private No pai;
    private int custoG;
    private int custoH;

    /**
     * Construtor da classe No.
     *
     * @param posicao Coordenada no grid.
     * @param pai No predecessor no caminho.
     * @param custoG Custo acumulado desde a origem.
     * @param custoH Estimativa heuristica ate o destino.
     */
    public No(Posicao posicao, No pai, int custoG, int custoH) {
        this.posicao = posicao;
        this.pai = pai;
        this.custoG = custoG;
        this.custoH = custoH;
    }

    public Posicao getPosicao() {
        return posicao;
    }

    public No getPai() {
        return pai;
    }

    public int getCustoG() {
        return custoG;
    }

    public int getCustoF() {
        return custoG + custoH;
    }

    @Override
    public int compareTo(No outro) {
        return Integer.compare(this.getCustoF(), outro.getCustoF());
    }
}
