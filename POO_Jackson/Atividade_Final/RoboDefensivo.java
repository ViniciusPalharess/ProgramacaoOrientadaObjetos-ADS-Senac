package POO_Jackson.Atividade_Final;

public class RoboDefensivo extends Robo {
    public final int reducaoDano = 3;
    public final int danoFinalMinimo = 2;

    public RoboDefensivo(int codigo, String nome, int ataque, int defesa) {
        super(codigo, nome, ataque, defesa);
    }

    public RoboDefensivo(int codigo, String nome, int ataque, int defesa,
            int energiaAtual, int vitorias, int derrotas, int empate, int pontos) {
        super(codigo, nome, ataque, defesa, energiaAtual, vitorias, derrotas, empate, pontos);
    }

    @Override
    public String getTipo() {
        return "Defensivo";
    }

    @Override
    public int reduzirDanoRecebido(int dano) {
        int danoReduzido = dano - reducaoDano;

        if (danoReduzido < danoFinalMinimo) {
            danoReduzido = danoFinalMinimo;
        }

        return danoReduzido;
    }
}
