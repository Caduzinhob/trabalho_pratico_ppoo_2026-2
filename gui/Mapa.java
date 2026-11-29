package gui;

import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JPanel;

import gui.busca.HeuristicaAEstrela;
import gui.elementos.ElementoMapa;
import gui.elementos.Jogador;
import gui.elementos.Parede;
import modelo.Posicao;

/**
 * Painel grafico que representa o mapa da casa mal-assombrada.
 * Armazena polimorficamente os elementos do mapa (paredes, letras e jogador).
 *
 * @author Grupo
 * @version 1.0
 */
public class Mapa extends JPanel {
    private int numLinhas;
    private int numColunas;
    private List<ElementoMapa> elementos;
    private Set<Posicao> posicoesParedes;
    private Jogador jogador;
    private HeuristicaAEstrela buscador;

    /**
     * Construtor da classe Mapa.
     *
     * @param numLinhas Quantidade de linhas do grid.
     * @param numColunas Quantidade de colunas do grid.
     * @param elementosFixos Lista de paredes e letras carregadas do arquivo texto.
     * @param posicaoInicialJogador Posicao inicial do jogador (Sala de TV).
     */
    public Mapa(int numLinhas, int numColunas, List<ElementoMapa> elementosFixos, Posicao posicaoInicialJogador) {
        this.numLinhas = numLinhas;
        this.numColunas = numColunas;
        this.elementos = new ArrayList<ElementoMapa>(elementosFixos);
        this.posicoesParedes = new HashSet<Posicao>();
        for (ElementoMapa elem : elementosFixos) {
            if (elem instanceof Parede) {
                posicoesParedes.add(elem.getPosicao());
            }
        }
        this.jogador = new Jogador(posicaoInicialJogador);
        this.elementos.add(this.jogador);
        this.buscador = new HeuristicaAEstrela();
        setBackground(Color.WHITE);
    }

    /**
     * Verifica se uma posicao esta dentro dos limites do mapa e livre de paredes.
     *
     * @param pos Posicao a ser verificada.
     * @return true se a celula estiver livre para caminhar.
     */
    public boolean ehPosicaoValida(Posicao pos) {
        if (pos.getLinha() < 0 || pos.getLinha() >= numLinhas) {
            return false;
        }
        if (pos.getColuna() < 0 || pos.getColuna() >= numColunas) {
            return false;
        }
        return !posicoesParedes.contains(pos);
    }

    /**
     * Move o jogador ate o destino calculando a rota pelo algoritmo A*.
     *
     * @param destino Posicao central do ambiente de destino.
     */
    public void moverJogadorPara(Posicao destino) {
        List<Posicao> caminho = buscador.encontrarCaminho(this, jogador.getPosicao(), destino);
        if (!caminho.isEmpty()) {
            jogador.setPosicao(caminho.get(caminho.size() - 1));
        } else {
            jogador.setPosicao(destino);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int larguraCelula = getWidth() / numColunas;
        int alturaCelula = getHeight() / numLinhas;

        g.setColor(new Color(220, 220, 220));
        for (int i = 0; i <= numLinhas; i++) {
            g.drawLine(0, i * alturaCelula, numColunas * larguraCelula, i * alturaCelula);
        }
        for (int j = 0; j <= numColunas; j++) {
            g.drawLine(j * larguraCelula, 0, j * larguraCelula, numLinhas * alturaCelula);
        }

        for (ElementoMapa elemento : elementos) {
            elemento.desenhar(g, larguraCelula, alturaCelula);
        }
    }
}
