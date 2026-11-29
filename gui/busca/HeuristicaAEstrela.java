package gui.busca;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

import gui.Mapa;
import modelo.Posicao;

/**
 * Implementa a busca de caminho minimo A* (A-Estrela) entre duas posicoes no mapa.
 *
 * @author Grupo
 * @version 1.0
 */
public class HeuristicaAEstrela {

    /**
     * Construtor da classe HeuristicaAEstrela. O buscador nao guarda estado:
     * cada chamada a encontrarCaminho realiza uma busca independente.
     */
    public HeuristicaAEstrela() {
    }

    /**
     * Calcula a distancia de Manhattan entre duas posicoes.
     *
     * @param a Posicao inicial.
     * @param b Posicao final.
     * @return Distancia heuristica.
     */
    private int calcularHeuristica(Posicao a, Posicao b) {
        return Math.abs(a.getLinha() - b.getLinha()) + Math.abs(a.getColuna() - b.getColuna());
    }

    /**
     * Encontra a sequencia de posicoes entre origem e destino desviando de paredes.
     *
     * @param mapa Referencia para o mapa do jogo.
     * @param origem Posicao inicial.
     * @param destino Posicao alvo.
     * @return Lista ordenada de posicoes ate o destino.
     */
    public List<Posicao> encontrarCaminho(Mapa mapa, Posicao origem, Posicao destino) {
        PriorityQueue<No> abertos = new PriorityQueue<No>();
        Set<Posicao> fechados = new HashSet<Posicao>();
        Map<Posicao, Integer> melhoresCustos = new HashMap<Posicao, Integer>();

        No noInicial = new No(origem, null, 0, calcularHeuristica(origem, destino));
        abertos.add(noInicial);
        melhoresCustos.put(origem, 0);

        int[] dLinha = {-1, 1, 0, 0};
        int[] dColuna = {0, 0, -1, 1};

        while (!abertos.isEmpty()) {
            No atual = abertos.poll();

            if (fechados.contains(atual.getPosicao())) {
                continue;
            }

            if (atual.getPosicao().equals(destino)) {
                return reconstruirCaminho(atual);
            }

            fechados.add(atual.getPosicao());

            for (int i = 0; i < 4; i++) {
                int novaLinha = atual.getPosicao().getLinha() + dLinha[i];
                int novaColuna = atual.getPosicao().getColuna() + dColuna[i];
                Posicao vizinha = new Posicao(novaLinha, novaColuna);

                if (mapa.ehPosicaoValida(vizinha) && !fechados.contains(vizinha)) {
                    int novoG = atual.getCustoG() + 1;
                    Integer melhorCusto = melhoresCustos.get(vizinha);

                    if (melhorCusto == null || novoG < melhorCusto) {
                        melhoresCustos.put(vizinha, novoG);
                        int novoH = calcularHeuristica(vizinha, destino);
                        abertos.add(new No(vizinha, atual, novoG, novoH));
                    }
                }
            }
        }
        return new ArrayList<Posicao>();
    }

    /**
     * Reconstroi o caminho percorrido a partir do no destino ate a origem.
     *
     * @param noDestino No final encontrado.
     * @return Lista sequencial de posicoes.
     */
    private List<Posicao> reconstruirCaminho(No noDestino) {
        List<Posicao> caminho = new ArrayList<Posicao>();
        No atual = noDestino;
        while (atual != null) {
            caminho.add(atual.getPosicao());
            atual = atual.getPai();
        }
        Collections.reverse(caminho);
        return caminho;
    }
}
