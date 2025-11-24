package com.mycompany.codelinelogin;

import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;

import org.mindrot.jbcrypt.BCrypt;

public class LoginDialog extends JDialog {

    private final JTextField txtUsuario = new JTextField();
    private final JPasswordField txtSenha = new JPasswordField();
    private boolean autenticado = false;

    LoginDialog(JFrame owner) {
        super(owner, "Login", true);
        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; content.add(new JLabel("Usuário:"), c);
        c.gridx = 1; c.gridy = 0; content.add(txtUsuario, c);
        c.gridx = 0; c.gridy = 1; content.add(new JLabel("Senha:"), c);
        c.gridx = 1; c.gridy = 1; content.add(txtSenha, c);

        JButton btnEntrar = new JButton("Entrar");
        JButton btnCancelar = new JButton("Sair");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnCancelar);
        botoes.add(btnEntrar);
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2; content.add(botoes, c);

        setContentPane(content);
        getRootPane().setDefaultButton(btnEntrar); // Botão ENTER
        setSize(360, 180);
        setLocationRelativeTo(owner);

      
        btnCancelar.addActionListener(e -> dispose());
        btnEntrar.addActionListener(e -> autenticar());
        content.registerKeyboardAction(e -> dispose(), //Botão ESC
                KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
    }

   
    private void autenticar() {
        String u = txtUsuario.getText().trim();
        String s = new String(txtSenha.getPassword());

        
        if (autenticar_banco(u, s)) { //u = user | s = password
            autenticado = true;
            dispose();
        } else {
            
            JOptionPane.showMessageDialog(this, "Usuário ou senha inválidos.", 
                    "Erro", JOptionPane.ERROR_MESSAGE);
            txtSenha.setText("");
            txtSenha.requestFocus();
        }
    }

   
    private boolean autenticar_banco(String usuario, String senha) {
        String sqlSelect = "SELECT senha_hash FROM usuarios WHERE usuario = ?";

        
        try (Connection conn = ConexaoBD.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sqlSelect)) {

            pstmt.setString(1, usuario); // Substitui o '?' pelo nome do usuário

            // 2. Executa a consulta
            try (var rs = pstmt.executeQuery()) { // rs = ResultSet

                // 3. Verifica se encontrou o usuário
                if (rs.next()) {
                    // Usuário ENCONTRADO. Pega o hash (senha criptografada) do banco.
                    String hashDoBanco = rs.getString("senha_hash");

                    // 4. Compara a senha digitada com o hash do banco
                    if (BCrypt.checkpw(senha, hashDoBanco)) {
                        // Senha correta!
                        return true;
                    } else {
                        // Senha incorreta
                        return false;
                    }
                } else {
                    // Usuário NÃO encontrado
                    return false;
                }
            }

        } catch (SQLException e) {
            System.err.println("Erro ao autenticar usuário: " + e.getMessage());
            e.printStackTrace();
            return false; // Retorna falso em caso de erro de SQL
        }
    }

    boolean isAutenticado() {
        return autenticado;
    }

    String getUsuario() {
        return txtUsuario.getText().trim();
    }
}