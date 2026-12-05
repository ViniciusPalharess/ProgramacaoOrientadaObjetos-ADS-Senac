// Exemplo:
// db.url=jdbc:mysql:
// db.user=
// db.password=

package POO_Jackson.Atividade_Final;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Conexao {
    private static final String[] CAMINHOS_PADRAO = {
            "banco.properties",
            "config/banco.properties",
            "POO_Jackson/Atividade_Final/config/banco.properties"
    };

    private static Properties configuracao;

    private Conexao() {
    }

    public static Connection abrir() throws SQLException {
        Properties cfg = carregarConfiguracao();

        String url = valor("ROBO_DB_URL", cfg, "db.url");
        String usuario = valor("ROBO_DB_USER", cfg, "db.user");
        String senha = valor("ROBO_DB_PASSWORD", cfg, "db.password");

        if (url == null || url.isBlank()) {
            throw new SQLException("A URL do banco (db.url) não foi configurada.");
        }

        return DriverManager.getConnection(url, usuario, senha == null ? "" : senha);
    }

    private static String valor(String variavelAmbiente, Properties cfg, String chave) {
        String doAmbiente = System.getenv(variavelAmbiente);
        if (doAmbiente != null) {
            return doAmbiente;
        }
        return cfg.getProperty(chave);
    }

    private static synchronized Properties carregarConfiguracao() throws SQLException {
        if (configuracao != null) {
            return configuracao;
        }

        Properties lida = new Properties();
        Path arquivo = localizarArquivo();

        if (arquivo != null) {
            try (InputStream in = Files.newInputStream(arquivo)) {
                lida.load(in);
            } catch (IOException e) {
                throw new SQLException("Não foi possível ler o arquivo de configuração " + arquivo + ".", e);
            }
        } else if (System.getenv("ROBO_DB_URL") == null) {
            throw new SQLException(
                    "Arquivo de configuração não encontrado. Copie config/banco.properties.example "
                            + "para config/banco.properties e informe seus dados de acesso.");
        }

        configuracao = lida;
        return configuracao;
    }

    private static Path localizarArquivo() {
        String informado = System.getProperty("robo.config");
        if (informado == null) {
            informado = System.getenv("ROBO_CONFIG");
        }

        if (informado != null) {
            Path caminho = Paths.get(informado);
            return Files.isRegularFile(caminho) ? caminho : null;
        }

        for (String candidato : CAMINHOS_PADRAO) {
            Path caminho = Paths.get(candidato);
            if (Files.isRegularFile(caminho)) {
                return caminho;
            }
        }

        return null;
    }
}
