package comandos;

/**
 * Armazena um comando digitado pelo usuario, dividido em palavra de acao e complemento.
 *
 * @author Grupo
 * @version 1.0
 */
public class Comando {
    private String palavraDeComando;
    private String segundaPalavra;

    /**
     * Construtor da classe Comando.
     *
     * @param primeiraPalavra Palavra principal do comando (ex: "ir").
     * @param segundaPalavra Complemento do comando (ex: "Sala de Jantar").
     */
    public Comando(String primeiraPalavra, String segundaPalavra) {
        this.palavraDeComando = primeiraPalavra;
        this.segundaPalavra = segundaPalavra;
    }

    /**
     * Retorna a palavra de acao do comando (ex: "ir", "explodir").
     *
     * @return Palavra de comando, ou null se o comando nao foi reconhecido.
     */
    public String getPalavraDeComando() {
        return palavraDeComando;
    }

    /**
     * Retorna o complemento do comando (ex: o nome do ambiente em "ir Sala de Jantar").
     *
     * @return Segunda palavra do comando, ou null se nao houver.
     */
    public String getSegundaPalavra() {
        return segundaPalavra;
    }

    /**
     * Indica se o comando digitado nao corresponde a nenhum comando valido.
     *
     * @return true se a palavra de comando for desconhecida.
     */
    public boolean ehDesconhecido() {
        return (palavraDeComando == null);
    }

    /**
     * Indica se o comando possui um complemento nao vazio.
     *
     * @return true se houver segunda palavra.
     */
    public boolean temSegundaPalavra() {
        return (segundaPalavra != null && !segundaPalavra.isEmpty());
    }
}
