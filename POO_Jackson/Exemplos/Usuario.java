import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class Usuario {
    private int id;
    private String name;
    private String email;
    private String password;

    public Usuario(int id, String name, String email, String password) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
    }

    public Usuario(String name, String email, String password) throws Exception {
        this.name = name;
        this.email = email;
        this.password = password;

        Connection conn = Conexao.getConnection();
        PreparedStatement pstm = conn.prepareStatement("INSERT INTO usuario (nome, email, senha) VALUES (?,?,?);");
        pstm.setString(1, name);
        pstm.setString(2, email);
        pstm.setString(3, password);
        pstm.execute();
        Conexao.closeConnect();
    }

    public static ArrayList<Usuario> getUsuarios() {
        ArrayList<Usuario> usuarios = new ArrayList<>();

        try {
            Connection conn = Conexao.getConnection();
            PreparedStatement pstm = conn.prepareStatement("SELECT * FROM usuario;");
            ResultSet rs = pstm.executeQuery();
            while (rs.next()) {
                usuarios.add(new Usuario(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("email"),
                    rs.getString("senha")
                ));
            }
            Conexao.closeConnect();
        } catch (Exception e) {
            System.out.println("[LOG] Busca de usuários falhou.");
        }

        return usuarios;
    }

    public static Usuario getUsuario(int id) throws Exception {
        ArrayList<Usuario> usuarios = getUsuarios();

        for(Usuario usuario : usuarios) {
            if (usuario.id == id) {
                return usuario;
            }
        }

        throw new Exception("Usuário não identificado");
    }

    public static void deletarUsuario(int id) {
        try {
            Connection conn = Conexao.getConnection();
            PreparedStatement pstm = conn.prepareStatement("DELETE FROM usuario WHERE id = ?;");
            pstm.setInt(1, id);
            pstm.execute();
            Conexao.closeConnect();
        } catch (Exception e) {
            System.out.println("[LOG] Ocorreu um erro ao excluir o usuário");
        }
    }

    public static Usuario alterarUsuario(Usuario usuario) {
        try {
            Connection conn = Conexao.getConnection();
            PreparedStatement pstm = conn.prepareStatement("UPDATE usuario SET nome = ?, email = ?, senha = ? WHERE id = ?;");
            pstm.setString(1, usuario.name);
            pstm.setString(2, usuario.email);
            pstm.setString(3, usuario.password);
            pstm.setInt(4, usuario.id);
            pstm.execute();
            Conexao.closeConnect();
        } catch (Exception e) {
            System.out.println("[LOG] Ocorreu um erro ao alterar o usuário");
        }
        return usuario;
    }
    
    public String getEmail() {
        return email;
    }
    public int getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public String getPassword() {
        return password;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setId(int id) {
        this.id = id;
    }
    public void setName(String name) {
        this.name = name;
    }
    public void setPassword(String password) {
        this.password = password;
    }


    @Override 
    public String toString() {
        return "Id: " + this.getId() + "\n"
            + "Nome: " + this.getName() + "\n"
            + "Email: " + this.getEmail() + "\n"
            + "Senha: " + this.getPassword();
    }
}