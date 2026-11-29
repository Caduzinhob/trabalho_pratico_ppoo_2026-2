package modelo;

/**
 * Representa uma coordenada (linha, coluna) no grid do mapa.
 *
 * @author Grupo
 * @version 1.0
 */
public class Posicao {
    private int linha;
    private int coluna;

    /**
     * Construtor da classe Posicao.
     *
     * @param linha Indice da linha no grid.
     * @param coluna Indice da coluna no grid.
     */
    public Posicao(int linha, int coluna) {
        this.linha = linha;
        this.coluna = coluna;
    }

    /**
     * Retorna a linha da posicao.
     *
     * @return Indice da linha.
     */
    public int getLinha() {
        return linha;
    }

    /**
     * Retorna a coluna da posicao.
     *
     * @return Indice da coluna.
     */
    public int getColuna() {
        return coluna;
    }

    /**
     * Atualiza a linha da posicao.
     *
     * @param linha Novo indice de linha.
     */
    public void setLinha(int linha) {
        this.linha = linha;
    }

    /**
     * Atualiza a coluna da posicao.
     *
     * @param coluna Novo indice de coluna.
     */
    public void setColuna(int coluna) {
        this.coluna = coluna;
    }

    /**
     * Compara duas posicoes pelo valor de linha e coluna. Necessario para que
     * Posicao funcione corretamente como chave em HashSet e HashMap (usados no A*).
     *
     * @param obj Objeto a ser comparado.
     * @return true se obj for uma Posicao com a mesma linha e coluna.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Posicao outra = (Posicao) obj;
        return this.linha == outra.linha && this.coluna == outra.coluna;
    }

    /**
     * Calcula o codigo hash a partir da linha e da coluna, de forma
     * consistente com {@link #equals(Object)}.
     *
     * @return Codigo hash da posicao.
     */
    @Override
    public int hashCode() {
        return 31 * linha + coluna;
    }
}
