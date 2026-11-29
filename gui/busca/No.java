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

    /**
     * Retorna a posicao do grid representada por este no.
     *
     * @return Posicao do no.
     */
    public Posicao getPosicao() {
        return posicao;
    }

    /**
     * Retorna o no predecessor, usado para reconstruir o caminho ao final da busca.
     *
     * @return No pai, ou null se este for o no inicial.
     */
    public No getPai() {
        return pai;
    }

    /**
     * Retorna o custo acumulado desde a origem ate este no (g).
     *
     * @return Custo g.
     */
    public int getCustoG() {
        return custoG;
    }

    /**
     * Retorna o custo total estimado do caminho passando por este no (f = g + h).
     *
     * @return Custo f.
     */
    public int getCustoF() {
        return custoG + custoH;
    }

    /**
     * Compara dois nos pelo custo f, permitindo que a fila de prioridade
     * do A* retire sempre o no mais promissor primeiro.
     *
     * @param outro No a ser comparado.
     * @return Valor negativo, zero ou positivo se o custo f deste no for menor, igual ou maior.
     */
    @Override
    public int compareTo(No outro) {
        return Integer.compare(this.getCustoF(), outro.getCustoF());
    }
}
