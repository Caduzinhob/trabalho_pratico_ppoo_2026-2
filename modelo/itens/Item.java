package modelo.itens;

import modelo.Jogo;

/**
 * Classe abstrata que representa um item escondido em um ambiente da casa.
 * Aplica polimorfismo para o tratamento de descoberta de itens pelo jogador.
 *
 * @author Grupo
 * @version 1.0
 */
public abstract class Item {
    private String descricao;
    private boolean coletado;

    /**
     * Construtor da classe Item.
     *
     * @param descricao Descricao textual do item.
     */
    public Item(String descricao) {
        this.descricao = descricao;
        this.coletado = false;
    }

    /**
     * Retorna a descricao do item.
     *
     * @return Descricao do item.
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * Indica se o item ja foi descoberto/coletado.
     *
     * @return true se ja foi coletado, false caso contrario.
     */
    public boolean isColetado() {
        return coletado;
    }

    /**
     * Marca o item como coletado.
     *
     * @param coletado Novo estado de coleta.
     */
    protected void setColetado(boolean coletado) {
        this.coletado = coletado;
    }

    /**
     * Metodo polimorfico executado quando o jogador entra no ambiente onde o item esta.
     *
     * @param jogo Referencia para o controlador do jogo.
     * @return Mensagem informativa sobre a descoberta, ou null se nada deve ser exibido.
     */
    public abstract String aoEntrarNoAmbiente(Jogo jogo);
}
