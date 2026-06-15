import java.util.ArrayList;
import java.util.Scanner;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;

public class Main {
    static Connection conectar() throws SQLException {
        Connection conn = DriverManager.getConnection("jdbc:sqlite:gastos.db");
        Statement st = conn.createStatement();
        st.execute("CREATE TABLE IF NOT EXISTS gastos (id INTEGER PRIMARY KEY, nome TEXT, categoria TEXT, valor REAL)");
        return conn;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<Gasto> lista = new ArrayList<>();
        double limite = 1000.0;
        int opcao = 0;

        // Carregar gastos do banco
        try {
            Connection conn = conectar();
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM gastos");
            while (rs.next()) {
                lista.add(new Gasto(rs.getString("nome"), rs.getString("categoria"), rs.getDouble("valor")));
            }
            conn.close();
            System.out.println("Gastos carregados do banco de dados!");
        } catch (SQLException e) {
            System.out.println("Erro ao carregar: " + e.getMessage());
        }

        while (opcao != 5) {
            System.out.println("\n=== Controle de Gastos ===");
            System.out.println("1 - Adicionar gasto");
            System.out.println("2 - Listar gastos");
            System.out.println("3 - Ver total");
            System.out.println("4 - Remover gasto");
            System.out.println("5 - Salvar e sair");
            System.out.print("Escolha: ");
            opcao = sc.nextInt();

            if (opcao == 1) {
                System.out.print("Nome do gasto: ");
                String nome = sc.next();

                System.out.println("Categoria: 1-Alimentacao 2-Transporte 3-Lazer 4-Outros");
                int cat = sc.nextInt();
                String categoria = cat == 1 ? "Alimentacao" : cat == 2 ? "Transporte" : cat == 3 ? "Lazer" : "Outros";

                System.out.print("Valor: R$ ");
                double valor = sc.nextDouble();

                Gasto g = new Gasto(nome, categoria, valor);
                lista.add(g);

                // Salvar no banco
                try {
                    Connection conn = conectar();
                    PreparedStatement ps = conn.prepareStatement("INSERT INTO gastos (nome, categoria, valor) VALUES (?, ?, ?)");
                    ps.setString(1, nome);
                    ps.setString(2, categoria);
                    ps.setDouble(3, valor);
                    ps.executeUpdate();
                    conn.close();
                } catch (SQLException e) {
                    System.out.println("Erro ao salvar: " + e.getMessage());
                }
                System.out.println("Gasto adicionado!");

            } else if (opcao == 2) {
                if (lista.isEmpty()) {
                    System.out.println("Nenhum gasto cadastrado!");
                } else {
                    for (int i = 0; i < lista.size(); i++) {
                        System.out.println((i + 1) + ". " + lista.get(i));
                    }
                }

            } else if (opcao == 3) {
                double total = 0;
                for (Gasto g : lista) total += g.getValor();
                System.out.printf("Total: R$ %.2f%n", total);
                if (total > limite) {
                    System.out.println("ATENCAO! Passou do limite de R$ " + limite);
                } else {
                    System.out.printf("Disponivel: R$ %.2f%n", limite - total);
                }

            } else if (opcao == 4) {
                if (lista.isEmpty()) {
                    System.out.println("Nenhum gasto para remover!");
                } else {
                    for (int i = 0; i < lista.size(); i++) {
                        System.out.println((i + 1) + ". " + lista.get(i));
                    }
                    System.out.print("Numero para remover: ");
                    int num = sc.nextInt();
                    if (num >= 1 && num <= lista.size()) {
                        System.out.println("Removido: " + lista.get(num - 1).getNome());
                        lista.remove(num - 1);

                        // Atualizar banco
                        try {
                            Connection conn = conectar();
                            conn.createStatement().execute("DELETE FROM gastos");
                            PreparedStatement ps = conn.prepareStatement("INSERT INTO gastos (nome, categoria, valor) VALUES (?, ?, ?)");
                            for (Gasto g : lista) {
                                ps.setString(1, g.getNome());
                                ps.setString(2, g.getCategoria());
                                ps.setDouble(3, g.getValor());
                                ps.executeUpdate();
                            }
                            conn.close();
                        } catch (SQLException e) {
                            System.out.println("Erro ao atualizar banco: " + e.getMessage());
                        }
                    }
                }
            }
        }

        // Salvar relatório em .txt
        try {
            FileWriter fw = new FileWriter("relatorio.txt");
            fw.write("=== Relatorio de Gastos ===\n");
            double total = 0;
            for (Gasto g : lista) {
                fw.write(g.toString() + "\n");
                total += g.getValor();
            }
            fw.write("\nTotal: R$ " + String.format("%.2f", total) + "\n");
            fw.close();
            System.out.println("Relatorio salvo em relatorio.txt!");
        } catch (IOException e) {
            System.out.println("Erro ao salvar relatorio!");
        }

        sc.close();
        System.out.println("Ate logo!");
    }
}