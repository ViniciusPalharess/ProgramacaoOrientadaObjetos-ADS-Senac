package POO_Jackson.Atividade_Final;

public class CodigoDuplicadoException extends PersistenciaException {
    private static final long serialVersionUID = 1L;

    public CodigoDuplicadoException(int codigo, Throwable causa) {
        super("Já existe um robô cadastrado com o código " + codigo + ".", causa);
    }
}
