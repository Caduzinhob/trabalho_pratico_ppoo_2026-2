package arquivos;

/**
 * Excecao verificada lancada quando o arquivo de configuracao da casa
 * (mapa e ambientes) possui conteudo invalido ou inconsistente, como
 * campos faltando, numeros mal formatados, posicoes fora do mapa ou
 * portas que referenciam ambientes inexistentes.
 *
 * @author Grupo
 * @version 1.0
 */
public class ArquivoInvalidoException extends Exception {
    private static final long serialVersionUID = 1L;

    /** Numero da linha do arquivo onde o erro foi encontrado (0 se o erro nao for de uma linha especifica). */
    private int numeroLinha;

    /**
     * Cria a excecao para um erro geral do arquivo, nao associado a uma linha especifica.
     *
     * @param mensagem Descricao do problema encontrado.
     */
    public ArquivoInvalidoException(String mensagem) {
        super(mensagem);
        this.numeroLinha = 0;
    }

    /**
     * Cria a excecao para um erro encontrado em uma linha especifica do arquivo.
     *
     * @param mensagem Descricao do problema encontrado.
     * @param numeroLinha Numero da linha (iniciando em 1) onde o erro ocorreu.
     * @param conteudoLinha Texto da linha problematica, exibido para facilitar a correcao.
     */
    public ArquivoInvalidoException(String mensagem, int numeroLinha, String conteudoLinha) {
        super("Linha " + numeroLinha + ": " + mensagem + " -> \"" + conteudoLinha + "\"");
        this.numeroLinha = numeroLinha;
    }

    /**
     * Retorna o numero da linha onde o erro foi encontrado.
     *
     * @return Numero da linha, ou 0 se o erro nao for de uma linha especifica.
     */
    public int getNumeroLinha() {
        return numeroLinha;
    }
}
