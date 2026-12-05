package POO_Jackson.Atividade_Final;

public class RoboEquilibrado extends Robo {
    public RoboEquilibrado(int codigo, String nome, int ataque, int defesa) {
        super(codigo, nome, ataque, defesa);
    }

    public RoboEquilibrado(int codigo, String nome, int ataque, int defesa,
            int energiaAtual, int vitorias, int derrotas, int empate, int pontos) {
        super(codigo, nome, ataque, defesa, energiaAtual, vitorias, derrotas, empate, pontos);
    }

    @Override
    public String getTipo() {
        return "Equilibrado";
    }
}
