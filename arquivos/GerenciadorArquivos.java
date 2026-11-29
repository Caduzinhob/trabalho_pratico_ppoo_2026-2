package arquivos;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import gui.elementos.ElementoMapa;
import gui.elementos.Letra;
import gui.elementos.Parede;
import modelo.Ambiente;
import modelo.Porta;
import modelo.Posicao;

/**
 * Responsavel pela leitura do arquivo de configuracao do mapa/ambientes
 * e pela gravacao do arquivo texto de gabarito do jogo.
 *
 * @author Grupo
 * @version 1.0
 */
public class GerenciadorArquivos {
    private int numLinhas;
    private int numColunas;
    private List<ElementoMapa> elementosMapa;
    private Map<String, Ambiente> ambientes;
    private List<Porta> portas;

    /**
     * Construtor da classe GerenciadorArquivos.
     */
    public GerenciadorArquivos() {
        this.elementosMapa = new ArrayList<ElementoMapa>();
        this.ambientes = new HashMap<String, Ambiente>();
        this.portas = new ArrayList<Porta>();
    }

    /**
     * Le o arquivo texto unico que define o mapa (paredes e letreiros) e os ambientes.
     * Cada linha e validada; ao encontrar um problema, a leitura e interrompida e uma
     * {@link ArquivoInvalidoException} indica a linha e o motivo do erro.
     *
     * @param caminhoArquivo Caminho do arquivo de configuracao (ex: "recursos/casa.txt").
     * @throws IOException Caso o arquivo nao exista ou ocorra erro de leitura.
     * @throws ArquivoInvalidoException Caso o conteudo do arquivo esteja mal formatado ou inconsistente.
     */
    public void carregarMapaEAmbientes(String caminhoArquivo) throws IOException, ArquivoInvalidoException {
        BufferedReader leitor = null;
        try {
            leitor = new BufferedReader(new InputStreamReader(new FileInputStream(caminhoArquivo), "UTF-8"));
            String linha = leitor.readLine();
            int numeroLinha = 1;

            while (linha != null) {
                linha = linha.trim();
                if (!linha.isEmpty() && !linha.startsWith("#")) {
                    try {
                        interpretarLinha(linha.split(";"), numeroLinha, linha);
                    } catch (NumberFormatException e) {
                        throw new ArquivoInvalidoException("valor numerico invalido", numeroLinha, linha);
                    }
                }
                linha = leitor.readLine();
                numeroLinha++;
            }
        } finally {
            if (leitor != null) {
                leitor.close();
            }
        }

        if (numLinhas == 0 || numColunas == 0) {
            throw new ArquivoInvalidoException("O arquivo nao define as DIMENSOES do mapa.");
        }
        if (ambientes.isEmpty()) {
            throw new ArquivoInvalidoException("O arquivo nao define nenhum AMBIENTE.");
        }
    }

    /**
     * Interpreta uma linha (ja separada por ';') do arquivo de configuracao,
     * criando o ambiente, porta, parede ou letra correspondente.
     *
     * @param partes Campos da linha.
     * @param numeroLinha Numero da linha no arquivo (para mensagens de erro).
     * @param linha Texto original da linha (para mensagens de erro).
     * @throws ArquivoInvalidoException Caso a linha seja invalida.
     */
    private void interpretarLinha(String[] partes, int numeroLinha, String linha) throws ArquivoInvalidoException {
        String tipo = partes[0].trim();

        if (tipo.equalsIgnoreCase("DIMENSOES")) {
            exigirCampos(partes, 3, numeroLinha, linha);
            numLinhas = Integer.parseInt(partes[1].trim());
            numColunas = Integer.parseInt(partes[2].trim());
            if (numLinhas <= 0 || numColunas <= 0) {
                throw new ArquivoInvalidoException("as dimensoes devem ser positivas", numeroLinha, linha);
            }
        } else if (tipo.equalsIgnoreCase("AMBIENTE")) {
            exigirCampos(partes, 4, numeroLinha, linha);
            String nome = partes[1].trim();
            if (ambientes.containsKey(nome)) {
                throw new ArquivoInvalidoException("ambiente '" + nome + "' definido mais de uma vez", numeroLinha, linha);
            }
            Posicao posicao = lerPosicao(partes[2], partes[3], numeroLinha, linha);
            ambientes.put(nome, new Ambiente(nome, posicao));
        } else if (tipo.equalsIgnoreCase("PORTA")) {
            exigirCampos(partes, 3, numeroLinha, linha);
            Ambiente origem = buscarAmbiente(partes[1].trim(), numeroLinha, linha);
            Ambiente destino = buscarAmbiente(partes[2].trim(), numeroLinha, linha);
            Porta porta = new Porta(origem, destino);
            origem.adicionarPorta(destino.getNome(), porta);
            destino.adicionarPorta(origem.getNome(), porta);
            portas.add(porta);
        } else if (tipo.equalsIgnoreCase("PAREDE")) {
            exigirCampos(partes, 3, numeroLinha, linha);
            elementosMapa.add(new Parede(lerPosicao(partes[1], partes[2], numeroLinha, linha)));
        } else if (tipo.equalsIgnoreCase("LETRA")) {
            exigirCampos(partes, 4, numeroLinha, linha);
            Posicao posicao = lerPosicao(partes[1], partes[2], numeroLinha, linha);
            String texto = partes[3].trim();
            if (texto.isEmpty()) {
                throw new ArquivoInvalidoException("LETRA sem caractere", numeroLinha, linha);
            }
            elementosMapa.add(new Letra(posicao, texto.charAt(0)));
        } else {
            throw new ArquivoInvalidoException("tipo de linha desconhecido '" + tipo + "'", numeroLinha, linha);
        }
    }

    /**
     * Garante que a linha possui a quantidade minima de campos esperada.
     *
     * @param partes Campos da linha.
     * @param quantidade Quantidade minima de campos (incluindo o tipo).
     * @param numeroLinha Numero da linha no arquivo.
     * @param linha Texto original da linha.
     * @throws ArquivoInvalidoException Caso faltem campos.
     */
    private void exigirCampos(String[] partes, int quantidade, int numeroLinha, String linha)
            throws ArquivoInvalidoException {
        if (partes.length < quantidade) {
            throw new ArquivoInvalidoException(
                "esperados " + quantidade + " campos separados por ';', encontrados " + partes.length,
                numeroLinha, linha);
        }
    }

    /**
     * Converte os campos de linha e coluna em uma Posicao, validando se ela esta dentro do mapa.
     *
     * @param textoLinha Campo com o indice da linha.
     * @param textoColuna Campo com o indice da coluna.
     * @param numeroLinha Numero da linha no arquivo.
     * @param linha Texto original da linha.
     * @return Posicao lida.
     * @throws ArquivoInvalidoException Caso as DIMENSOES ainda nao tenham sido definidas
     *         ou a posicao esteja fora do mapa.
     */
    private Posicao lerPosicao(String textoLinha, String textoColuna, int numeroLinha, String linha)
            throws ArquivoInvalidoException {
        if (numLinhas == 0 || numColunas == 0) {
            throw new ArquivoInvalidoException("DIMENSOES deve ser definida antes desta linha", numeroLinha, linha);
        }
        int l = Integer.parseInt(textoLinha.trim());
        int c = Integer.parseInt(textoColuna.trim());
        if (l < 0 || l >= numLinhas || c < 0 || c >= numColunas) {
            throw new ArquivoInvalidoException(
                "posicao (" + l + "," + c + ") fora do mapa " + numLinhas + "x" + numColunas,
                numeroLinha, linha);
        }
        return new Posicao(l, c);
    }

    /**
     * Busca um ambiente ja declarado pelo nome.
     *
     * @param nome Nome do ambiente.
     * @param numeroLinha Numero da linha no arquivo.
     * @param linha Texto original da linha.
     * @return Ambiente encontrado.
     * @throws ArquivoInvalidoException Caso o ambiente nao tenha sido declarado antes.
     */
    private Ambiente buscarAmbiente(String nome, int numeroLinha, String linha) throws ArquivoInvalidoException {
        Ambiente ambiente = ambientes.get(nome);
        if (ambiente == null) {
            throw new ArquivoInvalidoException(
                "PORTA referencia o ambiente '" + nome + "', que nao foi declarado antes", numeroLinha, linha);
        }
        return ambiente;
    }

    /**
     * Grava o gabarito gerado aleatoriamente no inicio da partida em arquivo texto.
     *
     * @param caminhoArquivo Caminho do arquivo de gabarito (ex: "gabarito.txt").
     * @param ambienteTesouro Nome do ambiente onde o tesouro foi enterrado.
     * @param infoDicas Lista descritiva da localizacao e conteudo das dicas.
     * @param ambienteChave Nome do ambiente onde a chave mestra foi colocada.
     * @param durabilidadeChave Durabilidade inicial sorteada da chave mestra.
     * @throws IOException Caso ocorra erro de escrita no arquivo.
     */
    public void salvarGabarito(String caminhoArquivo, String ambienteTesouro,
                               List<String> infoDicas, String ambienteChave,
                               int durabilidadeChave) throws IOException {
        FileWriter escritor = null;
        try {
            escritor = new FileWriter(caminhoArquivo);
            escritor.write("=== GABARITO DO JOGO - WORLD OF ZUUL ===\n");
            escritor.write("Tesouro enterrado em: " + ambienteTesouro + "\n");
            for (String dica : infoDicas) {
                escritor.write(dica + "\n");
            }
            escritor.write("Chave Mestra em: " + ambienteChave + " (Durabilidade: " + durabilidadeChave + ")\n");
        } finally {
            if (escritor != null) {
                escritor.close();
            }
        }
    }

    /**
     * Retorna a quantidade de linhas do mapa definida na linha DIMENSOES do arquivo.
     *
     * @return Numero de linhas do grid do mapa.
     */
    public int getNumLinhas() {
        return numLinhas;
    }

    /**
     * Retorna a quantidade de colunas do mapa definida na linha DIMENSOES do arquivo.
     *
     * @return Numero de colunas do grid do mapa.
     */
    public int getNumColunas() {
        return numColunas;
    }

    /**
     * Retorna os elementos fixos do mapa (paredes e letras) lidos do arquivo.
     *
     * @return Lista de elementos do mapa.
     */
    public List<ElementoMapa> getElementosMapa() {
        return elementosMapa;
    }

    /**
     * Retorna os ambientes lidos do arquivo, indexados pelo nome.
     *
     * @return Mapa de nome do ambiente para o objeto Ambiente.
     */
    public Map<String, Ambiente> getAmbientes() {
        return ambientes;
    }

    /**
     * Retorna todas as portas lidas do arquivo (cada porta aparece uma unica vez).
     *
     * @return Lista de portas da casa.
     */
    public List<Porta> getPortas() {
        return portas;
    }
}
