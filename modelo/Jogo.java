package modelo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

import arquivos.ArquivoInvalidoException;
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
    /** Arquivo texto que define o mapa (paredes e letreiros) e os ambientes da casa. */
    private static final String ARQUIVO_CASA = "recursos/casa.txt";
    /** Arquivo texto onde o gabarito sorteado de cada partida e gravado. */
    private static final String ARQUIVO_GABARITO = "gabarito.txt";
    /** Ambiente onde o jogador sempre comeca a partida. */
    private static final String AMBIENTE_INICIAL = "Sala de TV";
    /** Quantidade minima de ambientes para posicionar tesouro, duas dicas e a chave mestra. */
    private static final int MINIMO_AMBIENTES = 4;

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
     * @throws ArquivoInvalidoException Caso o conteudo de "recursos/casa.txt" seja invalido.
     */
    public Jogo() throws IOException, ArquivoInvalidoException {
        this.analisador = new Analisador();
        this.gerador = new Random();
        this.dicasEncontradas = new ArrayList<String>();

        GerenciadorArquivos gerenciador = carregarArquivoCasa();

        this.mapa = new Mapa(
            gerenciador.getNumLinhas(),
            gerenciador.getNumColunas(),
            gerenciador.getElementosMapa(),
            gerenciador.getAmbientes().get(AMBIENTE_INICIAL).getPosicaoMapa()
        );

        prepararNovaPartida(gerenciador);
    }

    /**
     * Le e valida o arquivo da casa, retornando o gerenciador com ambientes,
     * portas e elementos do mapa carregados.
     *
     * @return Gerenciador com o conteudo do arquivo carregado.
     * @throws IOException Caso o arquivo nao possa ser lido.
     * @throws ArquivoInvalidoException Caso o conteudo do arquivo seja invalido para o jogo.
     */
    private GerenciadorArquivos carregarArquivoCasa() throws IOException, ArquivoInvalidoException {
        GerenciadorArquivos gerenciador = new GerenciadorArquivos();
        gerenciador.carregarMapaEAmbientes(ARQUIVO_CASA);

        if (gerenciador.getAmbientes().get(AMBIENTE_INICIAL) == null) {
            throw new ArquivoInvalidoException(
                "Ambiente inicial '" + AMBIENTE_INICIAL + "' nao encontrado em " + ARQUIVO_CASA + ".");
        }
        if (gerenciador.getAmbientes().size() < MINIMO_AMBIENTES) {
            throw new ArquivoInvalidoException(
                "O arquivo " + ARQUIVO_CASA + " deve ter pelo menos " + MINIMO_AMBIENTES
                + " ambientes para posicionar o tesouro, as dicas e a chave mestra.");
        }
        return gerenciador;
    }

    /**
     * Coloca o jogo no estado inicial de uma partida: ambientes recem-carregados,
     * jogador na Sala de TV, sem chave e sem dicas, com novos sorteios e novo gabarito.
     *
     * @param gerenciador Gerenciador com os ambientes e portas recem-carregados do arquivo.
     * @throws IOException Caso falhe a gravacao do gabarito.
     */
    private void prepararNovaPartida(GerenciadorArquivos gerenciador) throws IOException {
        this.ambientes = gerenciador.getAmbientes();
        this.todasPortas = gerenciador.getPortas();
        this.ambienteAtual = ambientes.get(AMBIENTE_INICIAL);
        this.chaveMestra = null;
        this.dicasEncontradas.clear();
        this.jogoEncerrado = false;

        redefinirEstadoTodasPortas();
        inicializarSorteiosEGabarito(gerenciador);
    }

    /**
     * Pedido de reinicio feito pelo jogador (comando 'reiniciar' ou botao Reiniciar).
     * Se a partida ainda estiver em andamento, pede confirmacao na GUI, pois o
     * progresso atual sera perdido; se a partida ja terminou, reinicia direto.
     */
    public void solicitarReinicio() {
        if (!jogoEncerrado && !janela.confirmarReinicio()) {
            janela.exibirMensagem("Reinicio cancelado. A partida continua.");
            return;
        }
        reiniciar();
    }

    /**
     * Inicia uma nova partida sem fechar a aplicacao: recarrega os ambientes,
     * refaz todos os sorteios, grava um novo gabarito e reposiciona o jogador.
     * Se o arquivo da casa nao puder ser carregado, a partida atual e mantida
     * e o erro e exibido na GUI.
     */
    private void reiniciar() {
        GerenciadorArquivos gerenciador;
        try {
            gerenciador = carregarArquivoCasa();
        } catch (IOException e) {
            janela.exibirMensagem("\nNao foi possivel reiniciar: erro ao ler " + ARQUIVO_CASA + " (" + e.getMessage() + ").");
            return;
        } catch (ArquivoInvalidoException e) {
            janela.exibirMensagem("\nNao foi possivel reiniciar: " + ARQUIVO_CASA + " invalido. " + e.getMessage());
            return;
        }

        janela.limparMensagens();
        try {
            prepararNovaPartida(gerenciador);
        } catch (IOException e) {
            // A partida pode ser jogada, mas o gabarito nao foi gravado: o jogador e avisado.
            janela.exibirMensagem("Atencao: nao foi possivel gravar " + ARQUIVO_GABARITO + " (" + e.getMessage() + ").\n");
        }
        mapa.reposicionarJogador(ambienteAtual.getPosicaoMapa());
        atualizarInterfaceGrafica();
        janela.exibirMensagem(getMensagemBoasVindas());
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
            if (!amb.getNome().equalsIgnoreCase(AMBIENTE_INICIAL)) {
                candidatosPosicao.add(amb);
            }
        }
        Collections.shuffle(candidatosPosicao, gerador);

        // Candidatos falsos X para o texto das dicas ("O tesouro nao esta no(a) X")
        List<Ambiente> ambientesSemTesouro = new ArrayList<Ambiente>();
        for (Ambiente amb : listaAmbientes) {
            if (amb != ambienteTesouro && !amb.getNome().equalsIgnoreCase(AMBIENTE_INICIAL)) {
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
            ARQUIVO_GABARITO,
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
        janela.exibirMensagem("> " + linhaTexto);
        Comando comando = analisador.pegarComando(linhaTexto);

        if (comando.ehDesconhecido()) {
            janela.exibirMensagem("Nao entendi o que voce disse... Digite 'ajuda' para ver os comandos.");
            return;
        }

        String acao = comando.getPalavraDeComando();
        if (acao.equals("reiniciar")) {
            solicitarReinicio();
            return;
        }
        if (jogoEncerrado) {
            janela.exibirMensagem("A partida terminou. Digite 'reiniciar' ou clique em Reiniciar para jogar novamente.");
            return;
        }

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
                     + "Use 'reiniciar' a qualquer momento para comecar uma nova partida.\n"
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
     * Finaliza a partida. A partir dai apenas o comando 'reiniciar'
     * (ou o botao Reiniciar da GUI) e aceito.
     *
     * @param mensagemFinal Mensagem de vitoria, derrota ou saida.
     */
    private void encerrarJogo(String mensagemFinal) {
        jogoEncerrado = true;
        janela.exibirMensagem("\n" + mensagemFinal);
        janela.exibirMensagem("Digite 'reiniciar' ou clique em Reiniciar para jogar novamente.");
    }
}
