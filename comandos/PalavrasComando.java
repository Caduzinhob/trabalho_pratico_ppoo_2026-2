package comandos;

/**
 * Mantem o vocabulario de comandos validos reconhecidos pelo jogo.
 *
 * @author Grupo
 * @version 1.0
 */
public class PalavrasComando {
    private static final String[] comandosValidos = {
        "ir", "explodir", "observar", "ajuda", "reiniciar", "sair"
    };

    /**
     * Construtor da classe PalavrasComando. O vocabulario e fixo,
     * definido na constante de comandos validos.
     */
    public PalavrasComando() {
    }

    /**
     * Verifica se uma string corresponde a um comando valido.
     *
     * @param umaString Palavra digitada pelo usuario.
     * @return true se for um comando reconhecido.
     */
    public boolean ehComando(String umaString) {
        if (umaString == null) {
            return false;
        }
        for (int i = 0; i < comandosValidos.length; i++) {
            if (comandosValidos[i].equalsIgnoreCase(umaString)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Retorna uma string contendo todos os comandos validos separados por espaco.
     *
     * @return Lista textual dos comandos disponiveis.
     */
    public String getComandosValidos() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < comandosValidos.length; i++) {
            sb.append(comandosValidos[i]).append("  ");
        }
        return sb.toString().trim();
    }
}
