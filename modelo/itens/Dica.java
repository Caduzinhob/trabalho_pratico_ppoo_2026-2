package modelo.itens;

import modelo.Jogo;

/**
 * Representa uma dica que informa um ambiente onde o tesouro nao esta localizado.
 *
 * @author Grupo
 * @version 1.0
 */
public class Dica extends Item {

    /**
     * Construtor da classe Dica.
     *
     * @param nomeAmbienteFalso Nome do ambiente onde o tesouro nao esta.
     */
    public Dica(String nomeAmbienteFalso) {
        super("O tesouro nao esta no(a) " + nomeAmbienteFalso);
    }

    /**
     * Revela a dica na primeira vez em que o jogador entra no ambiente.
     *
     * @param jogo Referencia para o controlador do jogo.
     * @return Mensagem indicando que uma dica foi encontrada, ou null se ja foi coletada.
     */
    @Override
    public String aoEntrarNoAmbiente(Jogo jogo) {
        if (!isColetado()) {
            setColetado(true);
            jogo.registrarDicaEncontrada(getDescricao());
            return "Voce encontrou uma dica: \"" + getDescricao() + "\"";
        }
        return null;
    }
}
