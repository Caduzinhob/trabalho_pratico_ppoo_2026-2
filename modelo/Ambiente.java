package modelo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import modelo.itens.Item;
import modelo.itens.Tesouro;

/**
 * Representa um comodo/ambiente da casa mal-assombrada.
 * Encapsula suas saidas (portas), sua posicao no mapa e os itens contidos nele.
 *
 * @author Grupo
 * @version 1.0
 */
public class Ambiente {
    private String nome;
    private Posicao posicaoMapa;
    private Map<String, Porta> portas;
    private List<Item> itens;

    /**
     * Construtor da classe Ambiente.
     *
     * @param nome Nome do ambiente (ex: "Sala de TV").
     * @param posicaoMapa Coordenada central do ambiente no grid do mapa.
     */
    public Ambiente(String nome, Posicao posicaoMapa) {
        this.nome = nome;
        this.posicaoMapa = posicaoMapa;
        this.portas = new HashMap<String, Porta>();
        this.itens = new ArrayList<Item>();
    }

    /**
     * Retorna o nome do ambiente.
     *
     * @return Nome do ambiente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * Retorna a posicao central do ambiente no mapa grafico.
     *
     * @return Objeto Posicao correspondente ao centro do ambiente.
     */
    public Posicao getPosicaoMapa() {
        return posicaoMapa;
    }

    /**
     * Registra uma porta de saida para um ambiente vizinho.
     *
     * @param nomeDestino Nome do ambiente vizinho.
     * @param porta Objeto Porta que conecta os dois ambientes.
     */
    public void adicionarPorta(String nomeDestino, Porta porta) {
        portas.put(nomeDestino, porta);
    }

    /**
     * Busca a porta que leva ao ambiente destino informado (ignorando maiusculas/minusculas).
     *
     * @param nomeDestino Nome do ambiente para onde o jogador deseja ir.
     * @return A Porta correspondente, ou null se nao houver ligacao direta.
     */
    public Porta getPortaPara(String nomeDestino) {
        for (String chave : portas.keySet()) {
            if (chave.equalsIgnoreCase(nomeDestino.trim())) {
                return portas.get(chave);
            }
        }
        return null;
    }

    /**
     * Adiciona um item ao ambiente.
     *
     * @param item Item a ser posicionado no ambiente.
     */
    public void adicionarItem(Item item) {
        itens.add(item);
    }

    /**
     * Verifica se o tesouro esta enterrado neste ambiente.
     *
     * @return true se houver um item do tipo Tesouro no ambiente.
     */
    public boolean contemTesouro() {
        for (Item item : itens) {
            if (item instanceof Tesouro) {
                return true;
            }
        }
        return false;
    }

    /**
     * Aciona polimorficamente todos os itens do ambiente quando o jogador entra nele.
     *
     * @param jogo Referencia para o controlador do jogo.
     * @return Lista de mensagens geradas pelos itens descobertos.
     */
    public List<String> processarEntradaJogador(Jogo jogo) {
        List<String> mensagens = new ArrayList<String>();
        for (Item item : itens) {
            String msg = item.aoEntrarNoAmbiente(jogo);
            if (msg != null) {
                mensagens.add(msg);
            }
        }
        return mensagens;
    }

    /**
     * Retorna uma string formatada com todas as saidas possiveis a partir deste ambiente.
     *
     * @return Texto listando as saidas disponiveis.
     */
    public String getStringDeSaidas() {
        StringBuilder sb = new StringBuilder("Saidas: ");
        int contador = 0;
        for (String destino : portas.keySet()) {
            if (contador > 0) {
                sb.append(" | ");
            }
            sb.append(destino);
            contador++;
        }
        return sb.toString();
    }

    /**
     * Retorna a descricao completa do ambiente atual e suas saidas.
     *
     * @return Texto descritivo do ambiente.
     */
    public String getDescricaoLonga() {
        return "Voce esta no(a) " + nome + " da casa mal assombrada.\n" + getStringDeSaidas();
    }
}
