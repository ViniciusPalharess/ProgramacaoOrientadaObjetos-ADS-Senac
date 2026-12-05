package POO_Jackson.Atividade_Final;

public class RoboOfensivo extends Robo {
    public final int bonusDeAtaque = 5;

    public RoboOfensivo(int codigo, String nome, int ataque, int defesa) {
        super(codigo, nome, ataque, defesa);
    }

    public RoboOfensivo(int codigo, String nome, int ataque, int defesa,
            int energiaAtual, int vitorias, int derrotas, int empate, int pontos) {
        super(codigo, nome, ataque, defesa, energiaAtual, vitorias, derrotas, empate, pontos);
    }

    @Override
    public String getTipo() {
        return "Ofensivo";
    }

    @Override
    public int calcularAtaqueEfetivo() {
        return getAtaque() + bonusDeAtaque;
    }
}
