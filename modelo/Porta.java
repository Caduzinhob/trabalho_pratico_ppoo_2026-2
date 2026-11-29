package modelo;

import java.util.Random;

/**
 * Representa uma porta que conecta dois ambientes da casa mal-assombrada.
 * Seu estado alterna aleatoriamente entre funcionando corretamente e emperrada.
 *
 * @author Grupo
 * @version 1.0
 */
public class Porta {
    private Ambiente ambienteA;
    private Ambiente ambienteB;
    private boolean emperrada;

    /**
     * Construtor da classe Porta.
     *
     * @param ambienteA Primeiro ambiente conectado pela porta.
     * @param ambienteB Segundo ambiente conectado pela porta.
     */
    public Porta(Ambiente ambienteA, Ambiente ambienteB) {
        this.ambienteA = ambienteA;
        this.ambienteB = ambienteB;
        this.emperrada = false;
    }

    /**
     * Redefine aleatoriamente o estado da porta (emperrada ou funcionando).
     *
     * @param gerador Gerador de numeros pseudoaleatorios.
     */
    public void redefinirEstado(Random gerador) {
        this.emperrada = gerador.nextBoolean();
    }

    /**
     * Indica se a porta esta emperrada no momento.
     *
     * @return true se estiver emperrada, false se estiver funcionando corretamente.
     */
    public boolean isEmperrada() {
        return emperrada;
    }

    /**
     * Retorna o ambiente oposto ao ambiente de origem informado.
     *
     * @param origem Ambiente onde o jogador se encontra.
     * @return Ambiente de destino do outro lado da porta.
     * @throws IllegalArgumentException Caso o ambiente nao esteja conectado a esta porta.
     */
    public Ambiente getDestino(Ambiente origem) {
        if (origem == ambienteA) {
            return ambienteB;
        }
        if (origem == ambienteB) {
            return ambienteA;
        }
        throw new IllegalArgumentException("O ambiente informado nao esta conectado a esta porta.");
    }
}
