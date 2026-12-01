import java.util.ArrayList;
import java.util.Scanner;

public class CadastrarUsuarios {
    public static void main(String[] args) {
        System.out.println("CADASTRO DE USUÁRIOS");
        System.err.println("0 - Sair");
        System.out.println("1 - Criar usuário");
        System.out.println("2 - Listar usuário");
        System.out.println("3 - Alterar usuário");
        System.out.println("4 - Deletar usuário");

        Scanner s = new Scanner(System.in);
        int opt = -1;
        do {
            try {
                System.out.println("Digite a operação");
                opt = s.nextInt();
            } catch (Exception e) {
                opt = -1;
            }
            switch (opt) {
                case 0:
                    System.out.println("Adeus");
                    break;
                case 1:
                    try {
                        System.out.println("Digite o nome do usuário");
                        String nome = s.next();
                        System.out.println("Digite o email do usuário");
                        String email = s.next();
                        System.out.println("Digite a senha do usuário");
                        String senha = s.next();
                        new Usuario(nome, email, senha);
                    } catch (Exception e) {
                        System.out.println("Erro ao cadastrar usuário: " + e.getMessage());
                    }
                    break;
                case 2:
                    ArrayList<Usuario> usuarios = Usuario.getUsuarios();
                    for (Usuario usuario : usuarios) {
                        System.out.println(usuario);
                    }
                    break;
                case 3:
                    try {
                        System.out.println("Digite o id do usuário");
                        int id = s.nextInt();
                        Usuario.getUsuario(id);
                        System.out.println("Digite o nome do usuário");
                        String nome = s.next();
                        System.out.println("Digite o email do usuário");
                        String email = s.next();
                        System.out.println("Digite a senha do usuário");
                        String senha = s.next();
                        Usuario usuario = new Usuario(id, nome, email, senha);
                        Usuario.alterarUsuario(usuario);
                    } catch (Exception e) {
                        System.out.println("Erro ao alterar usuário: " + e.getMessage());
                    }
                    break;
                case 4:
                    try {
                        System.out.println("Digite o id do usuário");
                        int id = s.nextInt();
                        Usuario.getUsuario(id);
                        Usuario.deletarUsuario(id);
                    } catch (Exception e) {
                        System.out.println("Erro ao deletar usuário: " + e.getMessage());
                    }
                    break;
                default:
                    System.out.println("Operação inválida");
                    break;
            }
        } while (opt != 0);

        s.close();
    }
}
