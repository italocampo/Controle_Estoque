package com.mycompany.codelinelogin;

import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class CadastroUsuarioDialog extends JDialog {

    private final JTextField txtUsuario = new JTextField(20); // 20 é o tamanho
    private final JPasswordField txtSenha = new JPasswordField(20);
    private final JPasswordField txtConfirmarSenha = new JPasswordField(20);

    // Construtor
    public CadastroUsuarioDialog(JFrame owner) {
        // super(owner, "Título", éModal)
        super(owner, "Cadastro de Novo Usuário", true);

        // --- Layout (Igual ao LoginDialog) ---
        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; content.add(new JLabel("Usuário:"), c);
        c.gridx = 1; c.gridy = 0; content.add(txtUsuario, c);

        c.gridx = 0; c.gridy = 1; content.add(new JLabel("Senha:"), c);
        c.gridx = 1; c.gridy = 1; content.add(txtSenha, c);

        c.gridx = 0; c.gridy = 2; content.add(new JLabel("Confirmar Senha:"), c);
        c.gridx = 1; c.gridy = 2; content.add(txtConfirmarSenha, c);

        // --- Botões ---
        JButton btnSalvar = new JButton("Salvar");
        JButton btnCancelar = new JButton("Cancelar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnCancelar);
        botoes.add(btnSalvar);
        
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2; content.add(botoes, c);

        // --- Ações ---
        btnCancelar.addActionListener(e -> dispose()); // Só fecha a janela
        btnSalvar.addActionListener(e -> salvarNovoUsuario()); // Chama o método para salvar

        // --- Configurações Finais da Janela ---
        setContentPane(content);
        pack(); // Ajusta o tamanho da janela automaticamente ao conteúdo
        setLocationRelativeTo(owner); // Centraliza
    }

    /**
     * Método chamado quando o botão "Salvar" é clicado.
     */
    private void salvarNovoUsuario() {
        String usuario = txtUsuario.getText().trim();
        char[] senha = txtSenha.getPassword();
        char[] confirmarSenha = txtConfirmarSenha.getPassword();

        // 1. Validar os campos
        if (usuario.isEmpty()) {
            JOptionPane.showMessageDialog(this, "O campo 'Usuário' não pode estar vazio.", "Erro", JOptionPane.ERROR_MESSAGE);
            txtUsuario.requestFocus();
            return; // Para a execução
        }
        if (senha.length == 0) {
            JOptionPane.showMessageDialog(this, "O campo 'Senha' não pode estar vazio.", "Erro", JOptionPane.ERROR_MESSAGE);
            txtSenha.requestFocus();
            return; // Para a execução
        }
        if (!Arrays.equals(senha, confirmarSenha)) {
            JOptionPane.showMessageDialog(this, "As senhas não conferem!", "Erro", JOptionPane.ERROR_MESSAGE);
            txtConfirmarSenha.requestFocus();
            return; // Para a execução
        }

        // 2. Se a validação passou, tentar criar o usuário
        UsuarioDAO dao = new UsuarioDAO();
        boolean sucesso = dao.criarUsuario(usuario, new String(senha));

        // 3. Dar feedback
        if (sucesso) {
            JOptionPane.showMessageDialog(this, "Usuário '" + usuario + "' criado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            dispose(); // Fecha a janela de cadastro
        } else {
            // O DAO já imprimiu o erro no console, aqui só avisamos o usuário.
            JOptionPane.showMessageDialog(this, "Erro ao criar usuário.\n(Verifique se o usuário já existe).", "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
        
        // Limpa as senhas da memória por segurança
        Arrays.fill(senha, '0');
        Arrays.fill(confirmarSenha, '0');
    }
}