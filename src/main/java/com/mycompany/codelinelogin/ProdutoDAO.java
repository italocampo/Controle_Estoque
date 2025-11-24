package com.mycompany.codelinelogin;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para gerenciar a entidade Produto.
 */
public class ProdutoDAO {

    /**
     * [CREATE] Insere um novo produto no banco.
     * @param produto O objeto Produto (completo) a ser salvo.
     * @return true se a inserção foi bem-sucedida, false caso contrário.
     */
    public boolean criarProduto(Produto produto) {
        String sql = "INSERT INTO produtos (descricao, quantidade_estoque, preco_venda, id_categoria) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, produto.getDescricao());
            pstmt.setInt(2, produto.getQuantidadeEstoque());
            pstmt.setBigDecimal(3, produto.getPrecoVenda());
            pstmt.setInt(4, produto.getCategoria().getId()); // Pega o ID do objeto Categoria
            
            int linhasAfetadas = pstmt.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao criar produto: " + e.getMessage());
            return false;
        }
    }

    /**
     * [READ] Lista todos os produtos, já buscando os dados da categoria (JOIN).
     * @return Uma lista de objetos Produto.
     */
    public List<Produto> listarProdutos() {
        List<Produto> produtos = new ArrayList<>();
        // SQL com JOIN para buscar o nome da categoria junto com o produto
        String sql = "SELECT p.id, p.descricao, p.quantidade_estoque, p.preco_venda, "
                   + "c.id AS id_categoria, c.nome AS nome_categoria "
                   + "FROM produtos p "
                   + "LEFT JOIN categorias c ON p.id_categoria = c.id "
                   + "ORDER BY p.descricao";

        try (Connection conn = ConexaoBD.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                // 1. Monta o objeto Categoria
                Categoria categoria = new Categoria(
                    rs.getInt("id_categoria"),
                    rs.getString("nome_categoria")
                );

                // 2. Monta o objeto Produto, já com a Categoria aninhada
                Produto produto = new Produto(
                    rs.getInt("id"),
                    rs.getString("descricao"),
                    rs.getInt("quantidade_estoque"),
                    rs.getBigDecimal("preco_venda"),
                    categoria // Passa o objeto categoria
                );
                
                produtos.add(produto);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar produtos: " + e.getMessage());
            e.printStackTrace();
        }
        return produtos;
    }

    /**
     * [UPDATE] Atualiza os dados de um produto existente.
     * @param produto O objeto Produto com os dados (e ID) a serem atualizados.
     * @return true se a atualização foi bem-sucedida, false caso contrário.
     */
    public boolean atualizarProduto(Produto produto) {
        String sql = "UPDATE produtos SET descricao = ?, quantidade_estoque = ?, preco_venda = ?, id_categoria = ? "
                   + "WHERE id = ?";
        
        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, produto.getDescricao());
            pstmt.setInt(2, produto.getQuantidadeEstoque());
            pstmt.setBigDecimal(3, produto.getPrecoVenda());
            pstmt.setInt(4, produto.getCategoria().getId());
            pstmt.setInt(5, produto.getId()); // O ID vai no WHERE
            
            int linhasAfetadas = pstmt.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar produto: " + e.getMessage());
            return false;
        }
    }

    /**
     * [DELETE] Exclui um produto do banco.
     * @param id O ID do produto a ser excluído.
     * @return true se a exclusão foi bem-sucedida, false caso contrário.
     */
    public boolean excluirProduto(int id) {
        String sql = "DELETE FROM produtos WHERE id = ?";
        
        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int linhasAfetadas = pstmt.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao excluir produto: " + e.getMessage());
            return false;
        }
    }
}