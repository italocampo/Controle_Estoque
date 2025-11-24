package com.mycompany.codelinelogin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
// Imports adicionados
import java.sql.ResultSet; 
import java.util.ArrayList;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

public class UsuarioDAO {

    /**
     * (MÉTODO EXISTENTE - SEM MUDANÇAS)
     * Cria um novo usuário no banco de dados com senha criptografada.
     */
    public boolean criarUsuario(String usuario, String senha) {
        // ... (seu código existente) ...
        String senhaHash = BCrypt.hashpw(senha, BCrypt.gensalt());
        String sqlInsert = "INSERT INTO usuarios (usuario, senha_hash) VALUES (?, ?)";

        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {

            pstmt.setString(1, usuario);
            pstmt.setString(2, senhaHash);
            
            int linhasAfetadas = pstmt.executeUpdate();
            
            return linhasAfetadas > 0; 

        } catch (SQLException e) {
            System.err.println("Erro ao criar usuário: " + e.getMessage());
            return false;
        }
    }
    
    // ==================================================================
    // === NOVOS MÉTODOS (R-U-D) ========================================
    // ==================================================================

    /**
     * [READ] Lista todos os usuários do banco (ID e Nome).
     * @return Uma lista de objetos Usuario.
     */
    public List<Usuario> listarUsuarios() {
        List<Usuario> usuarios = new ArrayList<>();
        // Nunca selecione a senha_hash para uma lista
        String sqlSelect = "SELECT id, usuario FROM usuarios ORDER BY usuario"; 
        
        try (Connection conn = ConexaoBD.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlSelect)) {
            
            while (rs.next()) {
                usuarios.add(new Usuario(
                    rs.getInt("id"),
                    rs.getString("usuario")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar usuários: " + e.getMessage());
            e.printStackTrace();
        }
        return usuarios;
    }

    /**
     * [UPDATE] Atualiza o nome de um usuário.
     * @param id O ID do usuário a ser atualizado.
     * @param novoNome O novo nome de usuário.
     * @return true se bem-sucedido.
     */
    public boolean atualizarUsuario(int id, String novoNome) {
        String sqlUpdate = "UPDATE usuarios SET usuario = ? WHERE id = ?";
        
        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlUpdate)) {
            
            pstmt.setString(1, novoNome);
            pstmt.setInt(2, id);
            
            int linhasAfetadas = pstmt.executeUpdate();
            return linhasAfetadas > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar usuário: " + e.getMessage());
            return false;
        }
    }

    /**
     * [UPDATE] Reseta a senha de um usuário.
     * @param id O ID do usuário.
     * @param novaSenha A nova senha (texto puro).
     * @return true se bem-sucedido.
     */
    public boolean resetarSenha(int id, String novaSenha) {
        String novoHash = BCrypt.hashpw(novaSenha, BCrypt.gensalt());
        String sqlUpdate = "UPDATE usuarios SET senha_hash = ? WHERE id = ?";
        
        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlUpdate)) {
            
            pstmt.setString(1, novoHash);
            pstmt.setInt(2, id);
            
            int linhasAfetadas = pstmt.executeUpdate();
            return linhasAfetadas > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao resetar senha: " + e.getMessage());
            return false;
        }
    }

    /**
     * [DELETE] Exclui um usuário do banco.
     * @param id O ID do usuário a ser excluído.
     * @return true se bem-sucedido.
     */
    public boolean excluirUsuario(int id) {
        String sqlDelete = "DELETE FROM usuarios WHERE id = ?";
        
        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlDelete)) {
            
            pstmt.setInt(1, id);
            
            int linhasAfetadas = pstmt.executeUpdate();
            return linhasAfetadas > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao excluir usuário: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * (MÉTODO EXISTENTE - SEM MUDANÇAS)
     * Verifica se a tabela de usuários está vazia e, se estiver,
     * cria um usuário 'admin' padrão com senha 'admin'.
     */
    public static void verificarECriarAdminPadrao() {
        // ... (seu código existente) ...
        String sqlCount = "SELECT COUNT(*) FROM usuarios";

        try (Connection conn = ConexaoBD.getConnection();
             Statement stmt = conn.createStatement();
             var rs = stmt.executeQuery(sqlCount)) {

            if (rs.next()) {
                int count = rs.getInt(1);
                if (count == 0) {
                    System.out.println("Tabela de usuários vazia. Criando usuário 'admin' padrão...");
                    UsuarioDAO dao = new UsuarioDAO();
                    boolean sucesso = dao.criarUsuario("admin", "admin");
                    if (sucesso) {
                        System.out.println("Usuário 'admin' criado com sucesso.");
                    } else {
                        System.err.println("Falha ao criar usuário 'admin' padrão.");
                    }
                } else {
                    System.out.println("Tabela 'usuarios' já contém dados.");
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao verificar usuário admin: " + e.getMessage());
            e.printStackTrace();
        }
    }
}