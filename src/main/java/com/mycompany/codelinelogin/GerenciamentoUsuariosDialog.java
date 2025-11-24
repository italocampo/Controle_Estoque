package com.mycompany.codelinelogin;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class GerenciamentoUsuariosDialog extends JDialog {

    private final UsuarioDAO usuarioDAO;
    private final JTable tabelaUsuarios;
    private final DefaultTableModel tableModel;

    public GerenciamentoUsuariosDialog(JFrame owner) {
        super(owner, "Gerenciamento de Usuários", true);
        this.usuarioDAO = new UsuarioDAO();

        // --- Tabela (READ) ---
        // Definindo as colunas
        String[] colunas = {"ID", "Usuário"};
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Trava a edição direta na tabela
            }
        };
        tabelaUsuarios = new JTable(tableModel);
        tabelaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // --- Botões (CREATE, UPDATE, DELETE) ---
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnNovo = new JButton("Novo (Create)");
        JButton btnEditar = new JButton("Editar (Update)");
        JButton btnResetarSenha = new JButton("Resetar Senha");
        JButton btnExcluir = new JButton("Excluir (Delete)");
        JButton btnFechar = new JButton("Fechar");

        painelBotoes.add(btnNovo);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnResetarSenha);
        painelBotoes.add(btnExcluir);
        painelBotoes.add(btnFechar);

        // --- Layout da Janela ---
        setLayout(new BorderLayout(10, 10));
        add(new JScrollPane(tabelaUsuarios), BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);

        // --- Ações dos Botões ---
        btnFechar.addActionListener(e -> dispose());
        
        btnNovo.addActionListener(e -> acaoNovoUsuario());
        btnEditar.addActionListener(e -> acaoEditarUsuario());
        btnExcluir.addActionListener(e -> acaoExcluirUsuario());
        btnResetarSenha.addActionListener(e -> acaoResetarSenha());

        // --- Carregar Dados ---
        carregarUsuariosNaTabela();

        // --- Configurações Finais ---
        setSize(600, 400);
        setLocationRelativeTo(owner);
    }

    /**
     * [READ] Carrega/Atualiza os dados do DAO para a JTable.
     */
    private void carregarUsuariosNaTabela() {
        // 1. Limpa a tabela
        tableModel.setRowCount(0);
        
        // 2. Busca dados do DAO
        List<Usuario> usuarios = usuarioDAO.listarUsuarios();
        
        // 3. Preenche a tabela
        for (Usuario u : usuarios) {
            tableModel.addRow(new Object[]{u.getId(), u.getUsuario()});
        }
    }

    /**
     * [HELPER] Pega o Usuário selecionado na tabela.
     * @return O objeto Usuario selecionado, ou null se ninguém for selecionado.
     */
    private Usuario getUsuarioSelecionado() {
        int linhaSelecionada = tabelaUsuarios.getSelectedRow();
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, selecione um usuário na tabela primeiro.", "Nenhum Usuário Selecionado", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        
        int id = (int) tableModel.getValueAt(linhaSelecionada, 0);
        String nome = (String) tableModel.getValueAt(linhaSelecionada, 1);
        return new Usuario(id, nome);
    }

    // --- AÇÕES DO CRUD ---

    /**
     * [CREATE] Abre a tela de cadastro que você já criou.
     */
    private void acaoNovoUsuario() {
        // Reutilizamos a sua tela de cadastro!
        CadastroUsuarioDialog dialogCadastro = new CadastroUsuarioDialog( (JFrame) getOwner() );
        dialogCadastro.setVisible(true);
        
        // Após fechar a tela de cadastro, atualiza a lista
        carregarUsuariosNaTabela();
    }

    /**
     * [UPDATE] Edita o nome do usuário selecionado.
     */
    private void acaoEditarUsuario() {
        Usuario usuario = getUsuarioSelecionado();
        if (usuario == null) return; // Já deu a mensagem de erro

        String novoNome = JOptionPane.showInputDialog(this, "Digite o novo nome para '" + usuario.getUsuario() + "':", "Editar Usuário", JOptionPane.PLAIN_MESSAGE);
        
        if (novoNome != null && !novoNome.trim().isEmpty()) {
            boolean sucesso = usuarioDAO.atualizarUsuario(usuario.getId(), novoNome.trim());
            if (sucesso) {
                JOptionPane.showMessageDialog(this, "Usuário atualizado!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                carregarUsuariosNaTabela(); // Atualiza a tabela
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao atualizar usuário.\n(Verifique se o nome já está em uso)", "Erro de Banco", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * [DELETE] Exclui o usuário selecionado.
     */
    private void acaoExcluirUsuario() {
        Usuario usuario = getUsuarioSelecionado();
        if (usuario == null) return;

        // Impede a exclusão do usuário 'admin' (ID 1, geralmente)
        if (usuario.getUsuario().equalsIgnoreCase("admin")) {
            JOptionPane.showMessageDialog(this, "Não é permitido excluir o usuário 'admin'.", "Ação Inválida", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int op = JOptionPane.showConfirmDialog(this, "Deseja realmente excluir o usuário '" + usuario.getUsuario() + "'?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (op == JOptionPane.YES_OPTION) {
            boolean sucesso = usuarioDAO.excluirUsuario(usuario.getId());
            if (sucesso) {
                JOptionPane.showMessageDialog(this, "Usuário excluído!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                carregarUsuariosNaTabela(); // Atualiza a tabela
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao excluir usuário.", "Erro de Banco", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * [UPDATE] Reseta a senha do usuário selecionado.
     */
    private void acaoResetarSenha() {
        Usuario usuario = getUsuarioSelecionado();
        if (usuario == null) return;
        
        String novaSenha = JOptionPane.showInputDialog(this, "Digite a NOVA senha para '" + usuario.getUsuario() + "':", "Resetar Senha", JOptionPane.PLAIN_MESSAGE);
        
        if (novaSenha != null && !novaSenha.trim().isEmpty()) {
            boolean sucesso = usuarioDAO.resetarSenha(usuario.getId(), novaSenha.trim());
            if (sucesso) {
                JOptionPane.showMessageDialog(this, "Senha resetada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao resetar a senha.", "Erro de Banco", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}