package arquivos;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileReader;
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
     *
     * @param caminhoArquivo Caminho do arquivo de configuracao (ex: "recursos/casa.txt").
     * @throws IOException Caso ocorra erro na leitura ou formato invalido do arquivo.
     */
    public void carregarMapaEAmbientes(String caminhoArquivo) throws IOException {
        BufferedReader leitor = null;
        try {
            leitor = new BufferedReader(new InputStreamReader(new FileInputStream(caminhoArquivo), "UTF-8"));
            //leitor = new BufferedReader(new FileReader(caminhoArquivo));
            String linha = leitor.readLine();

            while (linha != null) {
                linha = linha.trim();
                if (!linha.isEmpty() && !linha.startsWith("#")) {
                    String[] partes = linha.split(";");
                    String tipo = partes[0].trim();

                    if (tipo.equalsIgnoreCase("DIMENSOES")) {
                        numLinhas = Integer.parseInt(partes[1].trim());
                        numColunas = Integer.parseInt(partes[2].trim());
                    } else if (tipo.equalsIgnoreCase("AMBIENTE")) {
                        String nome = partes[1].trim();
                        int l = Integer.parseInt(partes[2].trim());
                        int c = Integer.parseInt(partes[3].trim());
                        ambientes.put(nome, new Ambiente(nome, new Posicao(l, c)));
                    } else if (tipo.equalsIgnoreCase("PORTA")) {
                        Ambiente origem = ambientes.get(partes[1].trim());
                        Ambiente destino = ambientes.get(partes[2].trim());
                        if (origem != null && destino != null) {
                            Porta porta = new Porta(origem, destino);
                            origem.adicionarPorta(destino.getNome(), porta);
                            destino.adicionarPorta(origem.getNome(), porta);
                            portas.add(porta);
                        }
                    } else if (tipo.equalsIgnoreCase("PAREDE")) {
                        int l = Integer.parseInt(partes[1].trim());
                        int c = Integer.parseInt(partes[2].trim());
                        elementosMapa.add(new Parede(new Posicao(l, c)));
                    } else if (tipo.equalsIgnoreCase("LETRA")) {
                        int l = Integer.parseInt(partes[1].trim());
                        int c = Integer.parseInt(partes[2].trim());
                        char ch = partes[3].trim().charAt(0);
                        elementosMapa.add(new Letra(new Posicao(l, c), ch));
                    }
                }
                linha = leitor.readLine();
            }
        } finally {
            if (leitor != null) {
                leitor.close();
            }
        }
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

    public int getNumLinhas() {
        return numLinhas;
    }

    public int getNumColunas() {
        return numColunas;
    }

    public List<ElementoMapa> getElementosMapa() {
        return elementosMapa;
    }

    public Map<String, Ambiente> getAmbientes() {
        return ambientes;
    }

    public List<Porta> getPortas() {
        return portas;
    }
}
