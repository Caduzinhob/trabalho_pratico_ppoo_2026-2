package modelo.itens;

import modelo.Jogo;

/**
 * Representa a chave mestra capaz de abrir portas emperradas sem gastar tentativas.
 *
 * @author Grupo
 * @version 1.0
 */
public class ChaveMestra extends Item {
    private int durabilidade;

    /**
     * Construtor da classe ChaveMestra.
     *
     * @param durabilidade Quantidade inicial de portas que a chave pode abrir (1 a 10).
     */
    public ChaveMestra(int durabilidade) {
        super("Chave Mestra");
        this.durabilidade = durabilidade;
    }

    /**
     * Retorna a durabilidade restante da chave mestra.
     *
     * @return Numero de usos restantes.
     */
    public int getDurabilidade() {
        return durabilidade;
    }

    /**
     * Verifica se a chave mestra ainda possui usos disponiveis.
     *
     * @return true se a durabilidade for maior que zero.
     */
    public boolean temDurabilidade() {
        return durabilidade > 0;
    }

    /**
     * Consome uma unidade de durabilidade ao abrir uma porta emperrada.
     */
    public void usar() {
        if (durabilidade > 0) {
            durabilidade--;
        }
    }

    /**
     * Entrega a chave mestra ao jogador na primeira vez em que ele entra no ambiente.
     *
     * @param jogo Referencia para o controlador do jogo.
     * @return Mensagem informando a coleta e durabilidade da chave, ou null se ja coletada.
     */
    @Override
    public String aoEntrarNoAmbiente(Jogo jogo) {
        if (!isColetado()) {
            setColetado(true);
            jogo.coletarChaveMestra(this);
            return "Voce encontrou a Chave Mestra! Durabilidade: " + durabilidade + ".";
        }
        return null;
    }
}
