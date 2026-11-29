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

    @Override
    public int hashCode() {
        return 31 * linha + coluna;
    }
}
