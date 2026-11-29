package gui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JPanel;
import javax.swing.Timer;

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
    /** Intervalo, em milissegundos, entre cada passo da animacao do jogador. */
    private static final int INTERVALO_PASSO_MS = 80;

    private int numLinhas;
    private int numColunas;
    private List<ElementoMapa> elementos;
    private Set<Posicao> posicoesParedes;
    private Jogador jogador;
    private HeuristicaAEstrela buscador;

    /** Temporizador Swing que avanca o jogador uma celula por vez ao longo do caminho. */
    private Timer temporizadorAnimacao;
    /** Caminho calculado pelo A* que esta sendo percorrido na animacao atual. */
    private List<Posicao> caminhoAnimacao;
    /** Indice da proxima posicao do caminho a ser ocupada pelo jogador. */
    private int indiceProximoPasso;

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
        this.caminhoAnimacao = new ArrayList<Posicao>();
        this.indiceProximoPasso = 0;
        this.temporizadorAnimacao = new Timer(INTERVALO_PASSO_MS, new ActionListener() {
            /**
             * Executado a cada disparo do temporizador: move o jogador uma celula.
             *
             * @param e Evento de acao gerado pelo temporizador.
             */
            @Override
            public void actionPerformed(ActionEvent e) {
                avancarUmPasso();
            }
        });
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
     * Move o jogador ate o destino calculando a rota pelo algoritmo A* e
     * exibindo a movimentacao passo a passo (uma celula por vez) no mapa.
     * Se uma animacao anterior ainda estiver em andamento, ela e concluida
     * imediatamente para que a nova rota parta do ambiente correto.
     *
     * @param destino Posicao central do ambiente de destino.
     */
    public void moverJogadorPara(Posicao destino) {
        concluirAnimacaoPendente();
        iniciarAnimacaoAte(destino);
    }

    /**
     * Coloca o jogador diretamente em uma posicao, sem animacao,
     * interrompendo qualquer movimentacao em andamento (usado ao reiniciar a partida).
     *
     * @param posicao Nova posicao do jogador.
     */
    public void reposicionarJogador(Posicao posicao) {
        temporizadorAnimacao.stop();
        jogador.setPosicao(posicao);
        repaint();
    }

    /**
     * Calcula a rota ate o destino pelo A* e inicia o temporizador que a percorre.
     *
     * @param destino Posicao central do ambiente de destino.
     */
    private void iniciarAnimacaoAte(Posicao destino) {
        List<Posicao> caminho = buscador.encontrarCaminho(this, jogador.getPosicao(), destino);
        if (caminho.isEmpty()) {
            // Nao ha rota livre de paredes (casa.txt inconsistente): posiciona direto no destino.
            jogador.setPosicao(destino);
            repaint();
            return;
        }

        caminhoAnimacao = caminho;
        // O primeiro elemento do caminho e a propria posicao atual do jogador.
        indiceProximoPasso = 1;
        temporizadorAnimacao.start();
    }

    /**
     * Avanca o jogador para a proxima posicao do caminho em animacao.
     * Chamado periodicamente pelo temporizador; encerra-o ao chegar ao destino.
     */
    private void avancarUmPasso() {
        if (indiceProximoPasso >= caminhoAnimacao.size()) {
            temporizadorAnimacao.stop();
            return;
        }
        jogador.setPosicao(caminhoAnimacao.get(indiceProximoPasso));
        indiceProximoPasso++;
        repaint();
        if (indiceProximoPasso >= caminhoAnimacao.size()) {
            temporizadorAnimacao.stop();
        }
    }

    /**
     * Interrompe a animacao em andamento (se houver) e posiciona o jogador
     * diretamente no fim do caminho que estava sendo percorrido.
     */
    private void concluirAnimacaoPendente() {
        if (temporizadorAnimacao.isRunning()) {
            temporizadorAnimacao.stop();
            jogador.setPosicao(caminhoAnimacao.get(caminhoAnimacao.size() - 1));
            repaint();
        }
    }

    /**
     * Desenha o mapa: primeiro as linhas do grid e depois, polimorficamente,
     * cada elemento (paredes, letras e jogador) chamando seu metodo desenhar.
     *
     * @param g Contexto grafico Swing fornecido pelo sistema de pintura.
     */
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
