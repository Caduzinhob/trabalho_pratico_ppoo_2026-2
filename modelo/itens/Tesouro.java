package modelo.itens;

import modelo.Jogo;

/**
 * Representa o tesouro enterrado sob um dos ambientes da casa.
 * Nao e revelado ao entrar no ambiente; exige o uso da carga explosiva.
 *
 * @author Grupo
 * @version 1.0
 */
public class Tesouro extends Item {

    /**
     * Construtor da classe Tesouro.
     */
    public Tesouro() {
        super("Tesouro");
    }

    /**
     * Ao apenas entrar no ambiente, o tesouro permanece enterrado e oculto.
     *
     * @param jogo Referencia para o controlador do jogo.
     * @return null, pois o tesouro nao e visivel sem explodir o solo.
     */
    @Override
    public String aoEntrarNoAmbiente(Jogo jogo) {
        return null;
    }
}
