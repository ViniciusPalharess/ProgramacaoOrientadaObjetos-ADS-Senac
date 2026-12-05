package POO_Jackson.Atividade_Final;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner entrada = new Scanner(System.in);
        RoboDAO dao = new RoboDAO();

        try {
            dao.verificarConexao();
        } catch (PersistenciaException e) {
            System.out.println(e.getMessage());
            entrada.close();
            return;
        }

        int opcao = -1;

        do {
            System.out.println("=== Robô ===");
            System.out.println("(0)- Sair.");
            System.out.println("(1)- Cadastrar Robô: ");
            System.out.println("(2)- Consultar Robôs: ");
            System.out.println("(3)- Listar Todos Robôs: ");
            System.out.println("(4)- Realizar um Combate: ");
            System.out.println("(5)- Recuperar Energia: ");
            System.out.println("(6)- Executar uma Rodada Gera: ");
            System.out.println("(7)- Exibir a Classificação: ");
            System.out.println("(8)- Emitir Estatísticas: ");
            System.out.println("(9)- Excluir Participante: ");

            opcao = buscarOperacao(entrada);

            try {
                switch (opcao) {
                    case 1:
                        cadastrarRobo(entrada, dao);
                        break;
                    case 2:
                        buscarRobo(entrada, dao);
                        break;
                    case 3:
                        listarRobos(dao.listarTodos());
                        break;
                    case 4:
                        iniciarCombate(entrada, dao);
                        break;
                    case 5:
                        recuperarEnergia(entrada, dao);
                        break;
                    case 6:
                        executarRodadaGeral(dao);
                        break;
                    case 7:
                        exibirClassificacao(dao.listarTodos());
                        break;
                    case 8:
                        emitirEstatisticas(dao.listarTodos());
                        break;
                    case 9:
                        excluirParticipante(entrada, dao);
                        break;
                    case 0:
                        System.out.println("Saindo...");
                        break;
                    default:
                        System.out.println("Operação inválida.");
                        break;
                }
            } catch (PersistenciaException e) {
                System.out.println("Erro de acesso ao banco de dados: " + e.getMessage());
            }
        } while (opcao != 0);

        entrada.close();
    }

    public static int buscarOperacao(Scanner entrada) {
        int opcao = -1;

        do {
            try {
                opcao = entrada.nextInt();
            } catch (InputMismatchException e) {
                entrada.next();
                System.out.println("Operação inválida");
                System.out.println("Digite novamente a informação!");
                opcao = -1;
            }
        } while (opcao < 0);

        return opcao;
    }

    public static void cadastrarRobo(Scanner entrada, RoboDAO dao) throws PersistenciaException {
        System.out.println("Próximo código disponível: " + dao.proximoCodigo() + "\n");
        System.out.println("Informe o código do robô: ");
        int codigoRobo;

        try {
            codigoRobo = entrada.nextInt();
        } catch (InputMismatchException e) {
            entrada.next();
            System.out.println("Informe um número.");
            return;
        }

        if (codigoRobo > 0 && dao.existe(codigoRobo)) {
            System.out.println("Já existe um robô cadastrado com o código " + codigoRobo + ".");
            return;
        }

        System.out.println("Informe o nome do robô: ");
        String nomeRobo = entrada.next();

        System.out.println("Informe o ataque do robô (10 à 30): ");
        int ataqueRobo;

        try {
            ataqueRobo = entrada.nextInt();
        } catch (InputMismatchException e) {
            entrada.next();
            System.out.println("Informe um número.");
            return;
        }

        System.out.println("Informe a defesa do robô (0 à 20): ");
        int defesaRobo;

        try {
            defesaRobo = entrada.nextInt();
        } catch (InputMismatchException e) {
            entrada.next();
            System.out.println("Informe um número.");
            return;
        }

        System.out.println("Informe o tipo do robô (1 - Ofensivo, 2 - Defensivo, 3 - Equilibrado): ");
        int tipoRobo;

        try {
            tipoRobo = entrada.nextInt();
        } catch (InputMismatchException e) {
            entrada.next();
            System.out.println("Informe um número.");
            return;
        }

        Robo novoRobo;

        try {
            switch (tipoRobo) {
                case 1:
                    novoRobo = new RoboOfensivo(codigoRobo, nomeRobo, ataqueRobo, defesaRobo);
                    break;
                case 2:
                    novoRobo = new RoboDefensivo(codigoRobo, nomeRobo, ataqueRobo, defesaRobo);
                    break;
                case 3:
                    novoRobo = new RoboEquilibrado(codigoRobo, nomeRobo, ataqueRobo, defesaRobo);
                    break;
                default:
                    System.out.println("Tipo de robô inválido.");
                    return;
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return;
        }

        try {
            dao.inserir(novoRobo);
        } catch (CodigoDuplicadoException e) {
            System.out.println(e.getMessage());
            return;
        }

        System.out.println("Robô cadastrado com sucesso!");
    }

    public static void buscarRobo(Scanner entrada, RoboDAO dao) throws PersistenciaException {
        System.out.println("Informe o código do robô: ");

        int codigoRobo;

        try {
            codigoRobo = entrada.nextInt();
        } catch (InputMismatchException e) {
            entrada.next();
            System.out.println("Informe um número.");
            return;
        }

        Robo roboConsultado = dao.buscarPorCodigo(codigoRobo);

        if (roboConsultado == null) {
            System.out.println("Robô não encontrado.");
            return;
        }

        System.out.println("Codigo: " + roboConsultado.getCodigo());
        System.out.println("Nome: " + roboConsultado.getNome());
        System.out.println("Tipo: " + roboConsultado.getTipo());
        System.out.println("Ataque: " + roboConsultado.getAtaque());
        System.out.println("Defesa: " + roboConsultado.getDefesa());
        System.out.println("Energia: " + roboConsultado.getEnergiaAtual());
        System.out.println("Vitorias: " + roboConsultado.getVitorias());
        System.out.println("Derrotas: " + roboConsultado.getDerrotas());
        System.out.println("Empates: " + roboConsultado.getEmpate());
        System.out.println("Pontos: " + roboConsultado.getPontos());
        System.out.println("Situacao: " + roboConsultado.getSituacao());
    }

    public static void listarRobos(ArrayList<Robo> robo) {
        if (robo.isEmpty()) {
            System.out.println("Nenhum robô cadastrado.");
            return;
        }

        for (Robo roboConsultado : robo) {
            System.out.println("\n\n\n ------------------------");
            System.out.println("Nome: " + roboConsultado.getNome());
            System.out.println("Codigo: " + roboConsultado.getCodigo());
            System.out.println("Tipo: " + roboConsultado.getTipo());
            System.out.println("Ataque: " + roboConsultado.getAtaque());
            System.out.println("Defesa: " + roboConsultado.getDefesa());
            System.out.println("Energia: " + roboConsultado.getEnergiaAtual());
            System.out.println("Vitorias: " + roboConsultado.getVitorias());
            System.out.println("Derrotas: " + roboConsultado.getDerrotas());
            System.out.println("Empates: " + roboConsultado.getEmpate());
            System.out.println("Pontos: " + roboConsultado.getPontos());
            System.out.println("Situacao: " + roboConsultado.getSituacao());
        }
    }

    public static Robo buscarRoboPorCodigo(Scanner entrada, RoboDAO dao) throws PersistenciaException {
        System.out.println("Informe o código do robô: ");

        int codigoRobo;

        try {
            codigoRobo = entrada.nextInt();
        } catch (InputMismatchException e) {
            entrada.next();
            System.out.println("Informe um número.");
            return null;
        }

        Robo roboCadastrado = dao.buscarPorCodigo(codigoRobo);

        if (roboCadastrado == null) {
            System.out.println("Robô não encontrado.");
        }

        return roboCadastrado;
    }

    public static void iniciarCombate(Scanner entrada, RoboDAO dao) throws PersistenciaException {
        Robo roboUm = null;
        Robo roboDois = null;

        if (dao.listarTodos().size() < 2) {
            System.out.println("É necessário possuir pelo menos dois robôs cadastrados.");
            return;
        }

        do {
            roboUm = buscarRoboPorCodigo(entrada, dao);
        } while (roboUm == null);

        do {
            roboDois = buscarRoboPorCodigo(entrada, dao);

            if (roboDois != null && roboDois.getCodigo() == roboUm.getCodigo()) {
                System.out.println("Os robôs devem ser diferentes.");
                roboDois = null;
            }
        } while (roboDois == null);

        if (!roboUm.isDisponivel() || !roboDois.isDisponivel()) {
            System.out.println(
                    "Os dois robôs precisam possuir pelo menos "
                            + roboUm.energiaMinima + " de energia.");
            return;
        }

        System.out.println("Combate!");

        realizarCombate(roboUm, roboDois, dao);
    }

    public static Robo definirAtacante(Robo roboUm, Robo roboDois) {
        if (roboUm.getPontos() < roboDois.getPontos()) {
            return roboUm;
        }

        if (roboDois.getPontos() < roboUm.getPontos()) {
            return roboDois;
        }

        if (roboUm.getCodigo() < roboDois.getCodigo()) {
            return roboUm;
        }

        return roboDois;
    }

    public static void realizarAtaque(Robo atacante, Robo defensor, int rodada) {
        int dano = atacante.atacar(defensor, rodada);

        System.out.println(
                atacante.getNome() + " atacou " + defensor.getNome() +
                        " causando " + dano + " de dano.");

        System.out.println(
                "Energia de " + defensor.getNome() + ": " +
                        defensor.getEnergiaAtual());
    }

    public static String registrarResultado(Robo roboUm, Robo roboDois) {
        if (roboUm.getEnergiaAtual() > roboDois.getEnergiaAtual()) {
            roboUm.registrarVitoria();
            roboDois.registrarDerrota();

            return "\nVencedor: " + roboUm.getNome();
        } else if (roboDois.getEnergiaAtual() > roboUm.getEnergiaAtual()) {
            roboDois.registrarVitoria();
            roboUm.registrarDerrota();

            return "\nVencedor: " + roboDois.getNome();
        } else {
            roboUm.registrarEmpate();
            roboDois.registrarEmpate();

            return "\nCombate terminou em empate.";
        }
    }

    public static void recuperarEnergia(Scanner entrada, RoboDAO dao) throws PersistenciaException {
        Robo roboRecuperar = buscarRoboPorCodigo(entrada, dao);

        if (roboRecuperar == null) {
            return;
        }

        System.out.println("Informe a quantidade de energia desejada: ");

        int quantidadeEnergia;

        try {
            quantidadeEnergia = entrada.nextInt();
        } catch (InputMismatchException e) {
            entrada.next();
            System.out.println("Informe um número.");
            return;
        }

        String problema = roboRecuperar.validarRecuperacao(quantidadeEnergia);

        if (problema != null) {
            System.out.println(problema);
            return;
        }

        roboRecuperar.recuperarEnergia(quantidadeEnergia);

        try {
            dao.atualizar(roboRecuperar);
        } catch (PersistenciaException e) {
            System.out.println(e.getMessage());
            System.out.println("Nenhuma alteração foi mantida.");
            recarregarDoBanco(dao, roboRecuperar);
            return;
        }

        System.out.println("Energia recuperada com sucesso!");
        System.out.println("Energia atual: " + roboRecuperar.getEnergiaAtual());
        System.out.println("Pontos restantes: " + roboRecuperar.getPontos());
    }

    public static void ordenarPorClassificacao(ArrayList<Robo> lista) {
        for (int i = 0; i < lista.size() - 1; i++) {
            for (int j = i + 1; j < lista.size(); j++) {
                Robo roboUm = lista.get(i);
                Robo roboDois = lista.get(j);

                boolean deveTrocar = false;

                if (roboDois.getPontos() > roboUm.getPontos()) {
                    deveTrocar = true;
                } else if (roboDois.getPontos() == roboUm.getPontos()) {
                    if (roboDois.getVitorias() > roboUm.getVitorias()) {
                        deveTrocar = true;
                    } else if (roboDois.getVitorias() == roboUm.getVitorias()) {
                        if (roboDois.getEnergiaAtual() > roboUm.getEnergiaAtual()) {
                            deveTrocar = true;
                        } else if (roboDois.getEnergiaAtual() == roboUm.getEnergiaAtual()) {
                            if (roboDois.getCodigo() < roboUm.getCodigo()) {
                                deveTrocar = true;
                            }
                        }
                    }
                }

                if (deveTrocar) {
                    lista.set(i, roboDois);
                    lista.set(j, roboUm);
                }
            }
        }
    }

    public static void exibirClassificacao(ArrayList<Robo> robo) {
        ArrayList<Robo> classificacao = new ArrayList<>();

        for (Robo r : robo) {
            classificacao.add(r);
        }

        ordenarPorClassificacao(classificacao);

        System.out.println("\n Classificacao: ");

        for (int i = 0; i < classificacao.size(); i++) {
            Robo r = classificacao.get(i);

            System.out.println(
                    (i + 1) + "º - " +
                            r.getNome() +
                            " \n Código: " + r.getCodigo() +
                            " \n Pontos: " + r.getPontos() +
                            " \n Vitórias: " + r.getVitorias() +
                            " \n Energia: " + r.getEnergiaAtual());
        }
    }

    public static boolean realizarCombate(Robo roboUm, Robo roboDois, RoboDAO dao) {
        Robo atacante = definirAtacante(roboUm, roboDois);

        Robo defensor;

        if (atacante == roboUm) {
            defensor = roboDois;
        } else {
            defensor = roboUm;
        }

        System.out.println("Primeiro a atacar: " + atacante.getNome());

        for (int rodada = 1; rodada <= 5; rodada++) {
            System.out.println("Rodada: " + rodada);

            realizarAtaque(atacante, defensor, rodada);

            if (defensor.getEnergiaAtual() == 0) {
                System.out.println(defensor.getNome() + " chegou a 0 de energia.");

                break;
            }

            realizarAtaque(defensor, atacante, rodada);

            if (atacante.getEnergiaAtual() == 0) {
                System.out.println(atacante.getNome() + " chegou a 0 de energia.");

                break;
            }
        }

        String resultado = registrarResultado(roboUm, roboDois);

        try {
            dao.atualizarCombate(roboUm, roboDois);
        } catch (PersistenciaException e) {
            System.out.println("\n" + e.getMessage());
            System.out.println("Nenhuma das alterações foi mantida no banco.");
            recarregarDoBanco(dao, roboUm, roboDois);
            return false;
        }

        System.out.println(resultado);
        System.out.println("Combate gravado com sucesso.");
        return true;
    }

    private static void recarregarDoBanco(RoboDAO dao, Robo... alterados) {
        System.out.println("Objetos em memória descartados. Estado atual no banco:");

        for (Robo descartado : alterados) {
            try {
                Robo gravado = dao.buscarPorCodigo(descartado.getCodigo());

                if (gravado == null) {
                    System.out.println("Código " + descartado.getCodigo() + ": não encontrado no banco.");
                } else {
                    System.out.println(gravado.getNome() + " (código " + gravado.getCodigo() + ")"
                            + " - Energia: " + gravado.getEnergiaAtual()
                            + " - Pontos: " + gravado.getPontos()
                            + " - Vitórias: " + gravado.getVitorias()
                            + " - Derrotas: " + gravado.getDerrotas()
                            + " - Empates: " + gravado.getEmpate());
                }
            } catch (PersistenciaException e) {
                System.out.println("Não foi possível recarregar o código "
                        + descartado.getCodigo() + ": " + e.getMessage());
            }
        }
    }

    public static void executarRodadaGeral(RoboDAO dao) throws PersistenciaException {
        ArrayList<Robo> robo = dao.listarTodos();
        ArrayList<Robo> disponiveis = new ArrayList<>();

        for (Robo r : robo) {
            if (r.isDisponivel()) {
                disponiveis.add(r);
            }
        }

        if (disponiveis.size() < 2) {
            System.out.println("É necessário possuir pelo menos dois robôs disponíveis.");

            return;
        }

        exibirClassificacao(disponiveis);

        ArrayList<Robo> confrontos = new ArrayList<>();

        for (Robo r : disponiveis) {
            confrontos.add(r);
        }

        ordenarPorClassificacao(confrontos);

        System.out.println("\n=== RODADA GERAL ===");

        for (int i = 0; i < confrontos.size() - 1; i += 2) {
            Robo roboUm = confrontos.get(i);
            Robo roboDois = confrontos.get(i + 1);

            System.out.println("\nConfronto:");
            System.out.println(roboUm.getNome() + " x " + roboDois.getNome());

            if (!realizarCombate(roboUm, roboDois, dao)) {
                System.out.println("\nRodada geral interrompida por falha de persistência.");
                System.out.println("Os combates anteriores já confirmados permanecem registrados.");
                System.out.println("O ponto de folga não foi concedido.");
                return;
            }
        }

        if (confrontos.size() % 2 != 0) {
            Robo roboFolga = confrontos.get(confrontos.size() - 1);

            roboFolga.registrarFolga();

            try {
                dao.atualizar(roboFolga);
            } catch (PersistenciaException e) {
                System.out.println("\nNão foi possível gravar o ponto de folga. " + e.getMessage());
                recarregarDoBanco(dao, roboFolga);
                return;
            }

            System.out.println("\nRobô com folga: " + roboFolga.getNome());
            System.out.println("Recebeu " + roboFolga.pontosFolga + " ponto de folga.");
        }
    }

    public static void emitirEstatisticas(ArrayList<Robo> robo) {
        if (robo.isEmpty()) {
            System.out.println("Nenhum robô cadastrado.");
            return;
        }

        int somaEnergia = 0;

        for (Robo roboEnergia : robo) {
            somaEnergia += roboEnergia.getEnergiaAtual();
        }

        double mediaEnergia = (double) somaEnergia / robo.size();

        System.out.println("Quantidade de robôs: " + robo.size());
        System.out.println("Média de energia: " + mediaEnergia);

        System.out.println("\nRobôs em recuperação:");

        boolean possuiRecuperacao = false;

        for (Robo roboCadastrado : robo) {
            if (!roboCadastrado.isDisponivel()) {
                System.out.println("Código: " + roboCadastrado.getCodigo() + " \n Nome: " + roboCadastrado.getNome()
                        + " \n Energia: " + roboCadastrado.getEnergiaAtual());
                possuiRecuperacao = true;
            }
        }

        if (!possuiRecuperacao) {
            System.out.println("Nenhum robô em recuperação.");
        }

        double maiorAproveitamento = -1;

        for (Robo roboCadastrado : robo) {
            if (roboCadastrado.getCombatesRealizados() > 0) {
                double aproveitamento = roboCadastrado.getAproveitamento();

                if (aproveitamento > maiorAproveitamento) {
                    maiorAproveitamento = aproveitamento;
                }
            }
        }

        System.out.println("\nMaior aproveitamento:");

        if (maiorAproveitamento == -1) {
            System.out.println("Nenhum robô realizou combates.");
        } else {
            for (Robo roboCadastrado : robo) {
                if (roboCadastrado.getCombatesRealizados() > 0) {
                    double aproveitamento = roboCadastrado.getAproveitamento();

                    if (aproveitamento == maiorAproveitamento) {
                        System.out.println("Código: " + roboCadastrado.getCodigo() + " \n Nome: "
                                + roboCadastrado.getNome()
                                + " \n Aproveitamento: " + aproveitamento + "%");
                    }
                }
            }
        }
    }

    public static void excluirParticipante(Scanner entrada, RoboDAO dao) throws PersistenciaException {
        System.out.println("Informe o código do robô que deseja excluir: ");
        int codigoRobo;

        try {
            codigoRobo = entrada.nextInt();
        } catch (InputMismatchException e) {
            entrada.next();
            System.out.println("Informe um número.");
            return;
        }

        Robo roboExcluir = dao.buscarPorCodigo(codigoRobo);

        if (roboExcluir == null) {
            System.out.println("Robô não encontrado.");

            return;
        }

        if (!roboExcluir.podeSerExcluido()) {
            System.out.println(
                    "O robô não pode ser excluído porque já participou de um combate.");

            return;
        }

        if (!dao.excluir(roboExcluir.getCodigo())) {
            System.out.println("Robô não encontrado.");
            return;
        }

        System.out.println("Robô excluído com sucesso!");
    }
}
