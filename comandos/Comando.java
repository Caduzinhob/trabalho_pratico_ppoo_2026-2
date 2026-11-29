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

    public String getPalavraDeComando() {
        return palavraDeComando;
    }

    public String getSegundaPalavra() {
        return segundaPalavra;
    }

    public boolean ehDesconhecido() {
        return (palavraDeComando == null);
    }

    public boolean temSegundaPalavra() {
        return (segundaPalavra != null && !segundaPalavra.isEmpty());
    }
}
