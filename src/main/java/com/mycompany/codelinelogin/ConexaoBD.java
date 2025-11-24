package com.mycompany.codelinelogin;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoBD {

    private static final String URL = "jdbc:h2:./codeline_db"; // 6URL de conexão com o banco
    private static final String USER = "italoBD";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        //Carrega o driver do H2
        try {
            Class.forName("org.h2.Driver");

        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver H2 não encontrado!", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Em ConexaoBD.java, dentro de public static void inicializarBanco()

public static void inicializarBanco() {
    // SQL para a tabela de usuários (você já tem)
    String sqlCreateTableUsuarios =
            "CREATE TABLE IF NOT EXISTS usuarios("
            + " id INT AUTO_INCREMENT PRIMARY KEY,"
            + " usuario VARCHAR(100) UNIQUE NOT NULL,"
            + " senha_hash VARCHAR(100) NOT NULL,"
            + " role VARCHAR(20) NOT NULL DEFAULT 'USUARIO'"
            + ")";

    // === ADICIONE OS NOVOS SQLS ABAIXO ===

    // 1. Tabela de Categorias
    String sqlCreateTableCategorias =
            "CREATE TABLE IF NOT EXISTS categorias("
            + " id INT AUTO_INCREMENT PRIMARY KEY,"
            + " nome VARCHAR(100) UNIQUE NOT NULL"
            + ")";

    // 2. Tabela de Produtos (com Chave Estrangeira para categorias)
    String sqlCreateTableProdutos =
            "CREATE TABLE IF NOT EXISTS produtos("
            + " id INT AUTO_INCREMENT PRIMARY KEY,"
            + " descricao VARCHAR(255) NOT NULL,"
            + " quantidade_estoque INT NOT NULL DEFAULT 0,"
            + " preco_venda DECIMAL(10, 2) NOT NULL DEFAULT 0.00,"
            // Esta é a Chave Estrangeira (FK)
            + " id_categoria INT," 
            + " FOREIGN KEY (id_categoria) REFERENCES categorias(id)"
            + ")";

    try (Connection conn = getConnection();
         Statement stmt = conn.createStatement()) {
        
        // Executa a criação de CADA tabela
        stmt.execute(sqlCreateTableUsuarios);
        System.out.println("Tabela 'usuarios' verificada/criada com sucesso.");
        
        stmt.execute(sqlCreateTableCategorias); // <-- ADICIONADO
        System.out.println("Tabela 'categorias' verificada/criada com sucesso.");

        stmt.execute(sqlCreateTableProdutos); // <-- ADICIONADO
        System.out.println("Tabela 'produtos' verificada/criada com sucesso.");

    } catch (SQLException e) {
        System.err.println("Erro ao inicializar o banco de dados:");
        e.printStackTrace();
    }
}
}