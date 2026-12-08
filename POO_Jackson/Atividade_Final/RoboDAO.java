import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Locale;

public class RoboDAO {
    private static final int ERRO_CHAVE_DUPLICADA = 1062;

    private static final String COLUNAS = "codigo, nome, ataque, defesa, energia, "
            + "vitorias, derrotas, empates, pontos, tipo";

    private static final String SQL_INSERIR = "INSERT INTO robo (" + COLUNAS + ") "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ATUALIZAR = "UPDATE robo "
            + "SET energia = ?, vitorias = ?, derrotas = ?, empates = ?, pontos = ? "
            + "WHERE codigo = ?";

    private static final String SQL_BUSCAR = "SELECT " + COLUNAS + " FROM robo WHERE codigo = ?";

    private static final String SQL_LISTAR = "SELECT " + COLUNAS + " FROM robo ORDER BY codigo";

    private static final String SQL_EXISTE = "SELECT 1 FROM robo WHERE codigo = ?";

    private static final String SQL_EXCLUIR = "DELETE FROM robo WHERE codigo = ?";

    private static final String SQL_PROXIMO_CODIGO = "SELECT COALESCE(MAX(codigo), 0) + 1 FROM robo";

    public void verificarConexao() throws PersistenciaException {
        try {
            abrirConexao().isValid(2);
        } catch (SQLException e) {
            throw erro("Não foi possível conectar ao banco de dados", e);
        } finally {
            Conexao.closeConnect();
        }
    }

    public void inserir(Robo robo) throws PersistenciaException {
        try {
            Connection conexao = abrirConexao();

            try (PreparedStatement comando = conexao.prepareStatement(SQL_INSERIR)) {
                comando.setInt(1, robo.getCodigo());
                comando.setString(2, robo.getNome());
                comando.setInt(3, robo.getAtaque());
                comando.setInt(4, robo.getDefesa());
                comando.setInt(5, robo.getEnergiaAtual());
                comando.setInt(6, robo.getVitorias());
                comando.setInt(7, robo.getDerrotas());
                comando.setInt(8, robo.getEmpate());
                comando.setInt(9, robo.getPontos());
                comando.setString(10, robo.getTipo());

                comando.executeUpdate();
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ERRO_CHAVE_DUPLICADA) {
                throw new CodigoDuplicadoException(robo.getCodigo(), e);
            }
            throw erro("Não foi possível gravar o robô", e);
        } finally {
            Conexao.closeConnect();
        }
    }

    public boolean existe(int codigo) throws PersistenciaException {
        try {
            Connection conexao = abrirConexao();

            try (PreparedStatement comando = conexao.prepareStatement(SQL_EXISTE)) {
                comando.setInt(1, codigo);

                try (ResultSet resultado = comando.executeQuery()) {
                    return resultado.next();
                }
            }
        } catch (SQLException e) {
            throw erro("Não foi possível consultar o código", e);
        } finally {
            Conexao.closeConnect();
        }
    }

    public Robo buscarPorCodigo(int codigo) throws PersistenciaException {
        try {
            Connection conexao = abrirConexao();

            try (PreparedStatement comando = conexao.prepareStatement(SQL_BUSCAR)) {
                comando.setInt(1, codigo);

                try (ResultSet resultado = comando.executeQuery()) {
                    if (resultado.next()) {
                        return reconstruir(resultado);
                    }
                    return null;
                }
            }
        } catch (SQLException e) {
            throw erro("Não foi possível consultar o robô", e);
        } finally {
            Conexao.closeConnect();
        }
    }

    public ArrayList<Robo> listarTodos() throws PersistenciaException {
        ArrayList<Robo> robos = new ArrayList<>();

        try {
            Connection conexao = abrirConexao();

            try (PreparedStatement comando = conexao.prepareStatement(SQL_LISTAR);
                    ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    robos.add(reconstruir(resultado));
                }
            }
        } catch (SQLException e) {
            throw erro("Não foi possível listar os robôs", e);
        } finally {
            Conexao.closeConnect();
        }

        return robos;
    }

    public int proximoCodigo() throws PersistenciaException {
        try {
            Connection conexao = abrirConexao();

            try (PreparedStatement comando = conexao.prepareStatement(SQL_PROXIMO_CODIGO);
                    ResultSet resultado = comando.executeQuery()) {
                resultado.next();
                return resultado.getInt(1);
            }
        } catch (SQLException e) {
            throw erro("Não foi possível obter o próximo código", e);
        } finally {
            Conexao.closeConnect();
        }
    }

    public void atualizar(Robo robo) throws PersistenciaException {
        Connection conexao = null;

        try {
            conexao = abrirConexao();
            conexao.setAutoCommit(false);

            atualizar(conexao, robo);
            conexao.commit();
        } catch (SQLException e) {
            desfazer(conexao, e);
            throw erro("Não foi possível atualizar o robô " + robo.getCodigo(), e);
        } finally {
            Conexao.closeConnect();
        }
    }

    public void atualizarCombate(Robo roboUm, Robo roboDois) throws PersistenciaException {
        Connection conexao = null;

        try {
            conexao = abrirConexao();
            conexao.setAutoCommit(false);

            atualizar(conexao, roboUm);
            atualizar(conexao, roboDois);
            conexao.commit();
        } catch (SQLException e) {
            desfazer(conexao, e);
            throw erro("Não foi possível gravar o combate", e);
        } finally {
            Conexao.closeConnect();
        }
    }

    public boolean excluir(int codigo) throws PersistenciaException {
        try {
            Connection conexao = abrirConexao();

            try (PreparedStatement comando = conexao.prepareStatement(SQL_EXCLUIR)) {
                comando.setInt(1, codigo);
                return comando.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw erro("Não foi possível excluir o robô", e);
        } finally {
            Conexao.closeConnect();
        }
    }

    private void atualizar(Connection conexao, Robo robo) throws SQLException {
        try (PreparedStatement comando = conexao.prepareStatement(SQL_ATUALIZAR)) {
            comando.setInt(1, robo.getEnergiaAtual());
            comando.setInt(2, robo.getVitorias());
            comando.setInt(3, robo.getDerrotas());
            comando.setInt(4, robo.getEmpate());
            comando.setInt(5, robo.getPontos());
            comando.setInt(6, robo.getCodigo());

            if (comando.executeUpdate() != 1) {
                throw new SQLException("Robô " + robo.getCodigo() + " não encontrado para atualização.");
            }
        }
    }

    private void desfazer(Connection conexao, SQLException causa) {
        if (conexao == null) {
            return;
        }

        try {
            conexao.rollback();
        } catch (SQLException e) {
            causa.addSuppressed(e);
        }
    }

    private Robo reconstruir(ResultSet r) throws SQLException, PersistenciaException {
        int codigo = r.getInt("codigo");
        String nome = r.getString("nome");
        int ataque = r.getInt("ataque");
        int defesa = r.getInt("defesa");
        int energia = r.getInt("energia");
        int vitorias = r.getInt("vitorias");
        int derrotas = r.getInt("derrotas");
        int empates = r.getInt("empates");
        int pontos = r.getInt("pontos");
        String tipo = r.getString("tipo");

        try {
            switch (tipo.toUpperCase(Locale.ROOT)) {
                case "OFENSIVO":
                    return new RoboOfensivo(codigo, nome, ataque, defesa,
                            energia, vitorias, derrotas, empates, pontos);
                case "DEFENSIVO":
                    return new RoboDefensivo(codigo, nome, ataque, defesa,
                            energia, vitorias, derrotas, empates, pontos);
                case "EQUILIBRADO":
                    return new RoboEquilibrado(codigo, nome, ataque, defesa,
                            energia, vitorias, derrotas, empates, pontos);
                default:
                    throw new PersistenciaException(
                            "Tipo de robô desconhecido no banco (código " + codigo + "): " + tipo);
            }
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException(
                    "Registro inconsistente no banco (código " + codigo + "): " + e.getMessage(), e);
        }
    }

    private Connection abrirConexao() throws PersistenciaException {
        try {
            return Conexao.getConnection();
        } catch (Exception e) {
            throw new PersistenciaException("Não foi possível conectar ao banco de dados: " + e.getMessage(), e);
        }
    }

    private PersistenciaException erro(String mensagem, SQLException causa) {
        return new PersistenciaException(mensagem + ": " + causa.getMessage(), causa);
    }
}
