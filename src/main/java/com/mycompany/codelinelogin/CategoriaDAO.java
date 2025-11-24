package com.mycompany.codelinelogin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para gerenciar a entidade Categoria.
 */
public class CategoriaDAO {

    /**
     * [CREATE] Insere uma nova categoria no banco.
     * @param nome O nome da nova categoria.
     * @return true se a inserção foi bem-sucedida, false caso contrário.
     */
    public boolean criarCategoria(String nome) {
        String sql = "INSERT INTO categorias (nome) VALUES (?)";
        
        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, nome);
            int linhasAfetadas = pstmt.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao criar categoria: " + e.getMessage());
            return false;
        }
    }

    /**
     * [READ] Lista todas as categorias cadastradas, ordenadas por nome.
     * @return Uma lista de objetos Categoria.
     */
    public List<Categoria> listarCategorias() {
        List<Categoria> categorias = new ArrayList<>();
        String sql = "SELECT id, nome FROM categorias ORDER BY nome";

        try (Connection conn = ConexaoBD.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                categorias.add(new Categoria(
                    rs.getInt("id"),
                    rs.getString("nome")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar categorias: " + e.getMessage());
            e.printStackTrace();
        }
        return categorias;
    }

    /**
     * [UPDATE] Atualiza o nome de uma categoria existente.
     * @param id O ID da categoria a ser atualizada.
     * @param novoNome O novo nome para a categoria.
     * @return true se a atualização foi bem-sucedida, false caso contrário.
     */
    public boolean atualizarCategoria(int id, String novoNome) {
        String sql = "UPDATE categorias SET nome = ? WHERE id = ?";
        
        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, novoNome);
            pstmt.setInt(2, id);
            int linhasAfetadas = pstmt.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar categoria: " + e.getMessage());
            return false;
        }
    }

    /**
     * [DELETE] Exclui uma categoria do banco.
     * @param id O ID da categoria a ser excluída.
     * @return true se a exclusão foi bem-sucedida, false caso contrário.
     */
    public boolean excluirCategoria(int id) {
        String sql = "DELETE FROM categorias WHERE id = ?";
        
        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int linhasAfetadas = pstmt.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException e) {
            // Este erro é comum se tentar excluir categoria com produtos nela
            System.err.println("Erro ao excluir categoria: " + e.getMessage());
            return false;
        }
    }
}