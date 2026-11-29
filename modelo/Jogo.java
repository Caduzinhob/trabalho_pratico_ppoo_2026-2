package modelo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

import arquivos.GerenciadorArquivos;
import comandos.Analisador;
import comandos.Comando;
import gui.JanelaSimulacao;
import gui.Mapa;
import modelo.itens.ChaveMestra;
import modelo.itens.Dica;
import modelo.itens.Tesouro;

/**
 * Classe principal de controle da logica do jogo World of Zuul (Casa Mal-Assombrada).
 * Gerencia tentativas, chave mestra, dicas, movimentacao e condicoes de vitoria/derrota.
 *
 * @author Grupo
 * @version 1.0
 */
public class Jogo {
    private Analisador analisador;
    private Map<String, Ambiente> ambientes;
    private List<Porta> todasPortas;
    private Ambiente ambienteAtual;
    private Mapa mapa;
    private JanelaSimulacao janela;
    private Random gerador;

    private int tentativasRestantes;
    private ChaveMestra chaveMestra;
    private List<String> dicasEncontradas;
    private boolean jogoEncerrado;

    /**
     * Construtor da classe Jogo. Inicializa mapa, ambientes, sorteios e gabarito.
     *
     * @throws IOException Caso haja falha na leitura de "recursos/casa.txt" ou gravacao de "gabarito.txt".
     */
    public Jogo() throws IOException {
        this.analisador = new Analisador();
        this.gerador = new Random();
        this.dicasEncontradas = new ArrayList<String>();
        this.jogoEncerrado = false;

        GerenciadorArquivos gerenciador = new GerenciadorArquivos();
        gerenciador.carregarMapaEAmbientes("recursos/casa.txt");

        this.ambientes = gerenciador.getAmbientes();
        this.todasPortas = gerenciador.getPortas();
        this.ambienteAtual = ambientes.get("Sala de TV");

        if (this.ambienteAtual == null) {
            throw new IOException("Ambiente inicial 'Sala de TV' nao encontrado no arquivo casa.txt.");
        }

        this.mapa = new Mapa(
            gerenciador.getNumLinhas(),
            gerenciador.getNumColunas(),
            gerenciador.getElementosMapa(),
            ambienteAtual.getPosicaoMapa()
        );

        inicializarSorteiosEGabarito(gerenciador);
        redefinirEstadoTodasPortas();
    }

    /**
     * Sorteia tentativas (10 a 30), durabilidade da chave (1 a 10), localizacao do tesouro,
     * duas dicas e chave mestra, salvando tudo em gabarito.txt.
     *
     * @param gerenciador Instancia usada para gravar o arquivo de gabarito.
     * @throws IOException Caso falhe a escrita do gabarito.
     */
    private void inicializarSorteiosEGabarito(GerenciadorArquivos gerenciador) throws IOException {
        this.tentativasRestantes = 10 + gerador.nextInt(21);
        int durabilidadeZ = 1 + gerador.nextInt(10);

        List<Ambiente> listaAmbientes = new ArrayList<Ambiente>(ambientes.values());
        Collections.shuffle(listaAmbientes, gerador);

        // Sorteia ambiente do tesouro
        Ambiente ambienteTesouro = listaAmbientes.get(0);
        ambienteTesouro.adicionarItem(new Tesouro());

        // Candidatos para posicionar itens (evitando a Sala de TV onde o jogador ja nasce)
        List<Ambiente> candidatosPosicao = new ArrayList<Ambiente>();
        for (Ambiente amb : listaAmbientes) {
            if (!amb.getNome().equalsIgnoreCase("Sala de TV")) {
                candidatosPosicao.add(amb);
            }
        }
        Collections.shuffle(candidatosPosicao, gerador);

        // Candidatos falsos X para o texto das dicas ("O tesouro nao esta no(a) X")
        List<Ambiente> ambientesSemTesouro = new ArrayList<Ambiente>();
        for (Ambiente amb : listaAmbientes) {
            if (amb != ambienteTesouro && !amb.getNome().equalsIgnoreCase("Sala de TV")) {
                ambientesSemTesouro.add(amb);
            }
        }
        Collections.shuffle(ambientesSemTesouro, gerador);

        List<String> infoDicasGabarito = new ArrayList<String>();
        for (int i = 0; i < 2; i++) {
            Ambiente ambFalso = ambientesSemTesouro.get(i);
            Ambiente ambOndeDicaEsta = candidatosPosicao.get(i);
            Dica dica = new Dica(ambFalso.getNome());
            ambOndeDicaEsta.adicionarItem(dica);
            infoDicasGabarito.add("Dica " + (i + 1) + " em [" + ambOndeDicaEsta.getNome() + "]: " + dica.getDescricao());
        }

        // Posiciona a chave mestra
        Ambiente ambienteChave = candidatosPosicao.get(2);
        ambienteChave.adicionarItem(new ChaveMestra(durabilidadeZ));

        gerenciador.salvarGabarito(
            "gabarito.txt",
            ambienteTesouro.getNome(),
            infoDicasGabarito,
            ambienteChave.getNome(),
            durabilidadeZ
        );
    }

    /**
     * Redefine aleatoriamente o estado de todas as portas da casa.
     */
    private void redefinirEstadoTodasPortas() {
        for (Porta porta : todasPortas) {
            porta.redefinirEstado(gerador);
        }
    }

    /**
     * Associa a janela grafica ao controlador do jogo e exibe o estado inicial.
     *
     * @param janela Instancia de JanelaSimulacao.
     */
    public void setJanela(JanelaSimulacao janela) {
        this.janela = janela;
        atualizarInterfaceGrafica();
        janela.exibirMensagem(getMensagemBoasVindas());
    }

    /**
     * Retorna o componente visual do mapa.
     *
     * @return Objeto Mapa.
     */
    public Mapa getMapa() {
        return mapa;
    }

    /**
     * Gera a mensagem inicial exibida na GUI.
     *
     * @return Texto de boas-vindas.
     */
    private String getMensagemBoasVindas() {
        return "Bem vindo ao jogo World of Zuul! Esse e um jogo de aventura incrivelmente legal!\n"
             + "Digite 'ajuda' se voce precisar de ajuda.\n\n"
             + ambienteAtual.getDescricaoLonga();
    }

    /**
     * Processa uma linha de comando digitada pelo jogador na GUI.
     *
     * @param linhaTexto Comando textual inserido.
     */
    public void processarEntradaUsuario(String linhaTexto) {
        if (jogoEncerrado) {
            janela.exibirMensagem("O jogo ja terminou! Feche e abra novamente para jogar outra partida.");
            return;
        }

        janela.exibirMensagem("> " + linhaTexto);
        Comando comando = analisador.pegarComando(linhaTexto);

        if (comando.ehDesconhecido()) {
            janela.exibirMensagem("Nao entendi o que voce disse... Digite 'ajuda' para ver os comandos.");
            return;
        }

        String acao = comando.getPalavraDeComando();
        if (acao.equals("ajuda")) {
            imprimirAjuda();
        } else if (acao.equals("ir")) {
            irParaAmbiente(comando);
        } else if (acao.equals("observar")) {
            janela.exibirMensagem(ambienteAtual.getDescricaoLonga());
        } else if (acao.equals("explodir")) {
            usarCargaExplosiva();
        } else if (acao.equals("sair")) {
            encerrarJogo("Obrigado por jogar. Ate mais!");
        }
    }

    /**
     * Exibe as instrucoes e comandos validos na area de texto da GUI.
     */
    private void imprimirAjuda() {
        String texto = "Voce e um cacador de tesouros em uma casa mal assombrada.\n"
                     + "Use 'ir <nome do ambiente>' para atravessar portas e 'explodir' quando achar o local do tesouro.\n"
                     + "Comandos validos: " + analisador.getComandosDisponiveis();
        janela.exibirMensagem(texto);
    }

    /**
     * Executa a tentativa de abrir a porta e deslocar o jogador para outro ambiente.
     *
     * @param comando Comando contendo o nome do ambiente destino.
     */
    private void irParaAmbiente(Comando comando) {
        if (!comando.temSegundaPalavra()) {
            janela.exibirMensagem("Ir para onde? Informe o nome do ambiente (ex: ir Sala de Jantar).");
            return;
        }

        String destinoNome = comando.getSegundaPalavra();
        Porta porta = ambienteAtual.getPortaPara(destinoNome);

        if (porta == null) {
            janela.exibirMensagem("Nao ha passagem direta para '" + destinoNome + "' a partir daqui!");
            return;
        }

        boolean conseguiuPassar = false;

        if (!porta.isEmperrada()) {
            tentativasRestantes--;
            conseguiuPassar = true;
        } else {
            if (chaveMestra != null && chaveMestra.temDurabilidade()) {
                chaveMestra.usar();
                conseguiuPassar = true;
                janela.exibirMensagem("A porta estava emperrada, mas voce usou a Chave Mestra! (Tentativas nao foram gastas).");
            } else {
                tentativasRestantes--;
                janela.exibirMensagem("A porta esta emperrada e nao abriu! Voce gastou uma tentativa.");
            }
        }

        // Redefine aleatoriamente o estado de todas as portas apos cada tentativa
        redefinirEstadoTodasPortas();

        if (conseguiuPassar) {
            ambienteAtual = porta.getDestino(ambienteAtual);
            mapa.moverJogadorPara(ambienteAtual.getPosicaoMapa());

            List<String> descobertas = ambienteAtual.processarEntradaJogador(this);
            for (String msg : descobertas) {
                janela.exibirMensagem(msg);
            }
            janela.exibirMensagem(ambienteAtual.getDescricaoLonga());
        }

        atualizarInterfaceGrafica();

        if (!jogoEncerrado && tentativasRestantes <= 0) {
            encerrarJogo("DERROTA! Suas tentativas de abertura de porta acabaram antes de recuperar o tesouro.");
        }
    }

    /**
     * Detona a unica carga explosiva do jogador no ambiente atual.
     */
    private void usarCargaExplosiva() {
        if (ambienteAtual.contemTesouro()) {
            encerrarJogo("VITORIA! Voce detonou a carga explosiva no local exato e recuperou o tesouro!");
        } else {
            encerrarJogo("DERROTA! Voce usou sua unica carga explosiva no ambiente errado e o tesouro nao estava aqui.");
        }
    }

    /**
     * Registra uma nova dica descoberta e atualiza a GUI.
     *
     * @param textoDica Texto da dica encontrada.
     */
    public void registrarDicaEncontrada(String textoDica) {
        dicasEncontradas.add(textoDica);
        atualizarInterfaceGrafica();
    }

    /**
     * Registra a coleta da chave mestra pelo jogador e atualiza a GUI.
     *
     * @param chave Objeto ChaveMestra coletado.
     */
    public void coletarChaveMestra(ChaveMestra chave) {
        this.chaveMestra = chave;
        atualizarInterfaceGrafica();
    }

    /**
     * Sincroniza os paineis laterais da interface grafica com o estado atual do jogo.
     */
    private void atualizarInterfaceGrafica() {
        if (janela != null) {
            int durabilidade = 0;
            if (chaveMestra != null) {
                durabilidade = chaveMestra.getDurabilidade();
            }
            janela.atualizarStatus(tentativasRestantes, durabilidade, dicasEncontradas);
        }
    }

    /**
     * Finaliza a partida e bloqueia novos comandos.
     *
     * @param mensagemFinal Mensagem de vitoria, derrota ou saida.
     */
    private void encerrarJogo(String mensagemFinal) {
        jogoEncerrado = true;
        janela.exibirMensagem("\n" + mensagemFinal);
        janela.desabilitarEntrada();
    }
}
