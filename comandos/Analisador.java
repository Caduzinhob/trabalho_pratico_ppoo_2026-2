package comandos;

/**
 * Interpreta uma linha de texto inserida na interface grafica e a converte em um Comando.
 *
 * @author Grupo
 * @version 1.0
 */
public class Analisador {
    private PalavrasComando palavrasComando;

    /**
     * Construtor da classe Analisador.
     */
    public Analisador() {
        this.palavrasComando = new PalavrasComando();
    }

    /**
     * Analisa a linha de entrada e separa a primeira palavra do restante do argumento
     * (permitindo nomes de ambientes compostos como "Sala de Jantar").
     *
     * @param linhaEntrada Texto digitado pelo jogador.
     * @return Objeto Comando correspondente.
     */
    public Comando pegarComando(String linhaEntrada) {
        if (linhaEntrada == null || linhaEntrada.trim().isEmpty()) {
            return new Comando(null, null);
        }

        String textoLimpo = linhaEntrada.trim();
        int espaco = textoLimpo.indexOf(' ');
        String palavra1;
        String palavra2 = null;

        if (espaco == -1) {
            palavra1 = textoLimpo;
        } else {
            palavra1 = textoLimpo.substring(0, espaco).trim();
            palavra2 = textoLimpo.substring(espaco + 1).trim();
        }

        if (palavrasComando.ehComando(palavra1)) {
            return new Comando(palavra1.toLowerCase(), palavra2);
        } else {
            return new Comando(null, palavra2);
        }
    }

    /**
     * Retorna a lista de comandos validos disponiveis no jogo.
     *
     * @return String com os comandos validos.
     */
    public String getComandosDisponiveis() {
        return palavrasComando.getComandosValidos();
    }
}
