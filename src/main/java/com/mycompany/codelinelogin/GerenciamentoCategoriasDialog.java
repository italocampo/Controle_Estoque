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

public class GerenciamentoCategoriasDialog extends JDialog {

    private final CategoriaDAO categoriaDAO;
    private final JTable tabelaCategorias;
    private final DefaultTableModel tableModel;

    public GerenciamentoCategoriasDialog(JFrame owner) {
        super(owner, "Gerenciamento de Categorias", true);
        this.categoriaDAO = new CategoriaDAO();

        // --- Tabela (READ) ---
        String[] colunas = {"ID", "Nome"};
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Trava a edição
            }
        };
        tabelaCategorias = new JTable(tableModel);
        tabelaCategorias.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // --- Botões (CRUD) ---
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnNovo = new JButton("Nova");
        JButton btnEditar = new JButton("Editar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnFechar = new JButton("Fechar");
        painelBotoes.add(btnNovo);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnExcluir);
        painelBotoes.add(btnFechar);

        // --- Layout da Janela ---
        setLayout(new BorderLayout(10, 10));
        add(new JScrollPane(tabelaCategorias), BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);

        // --- Ações dos Botões ---
        btnFechar.addActionListener(e -> dispose());
        btnNovo.addActionListener(e -> acaoNovaCategoria());
        btnEditar.addActionListener(e -> acaoEditarCategoria());
        btnExcluir.addActionListener(e -> acaoExcluirCategoria());

        // --- Carregar Dados ---
        carregarCategoriasNaTabela();

        // --- Configurações Finais ---
        setSize(500, 350); // Um pouco menor que a de usuários
        setLocationRelativeTo(owner);
    }

    /**
     * [READ] Carrega/Atualiza os dados do DAO para a JTable.
     */
    private void carregarCategoriasNaTabela() {
        tableModel.setRowCount(0); // Limpa a tabela
        List<Categoria> categorias = categoriaDAO.listarCategorias();
        for (Categoria c : categorias) {
            tableModel.addRow(new Object[]{c.getId(), c.getNome()});
        }
    }

    /**
     * [HELPER] Pega a Categoria selecionada na tabela.
     */
    private Categoria getCategoriaSelecionada() {
        int linhaSelecionada = tabelaCategorias.getSelectedRow();
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma categoria na tabela.", "Nenhuma Categoria Selecionada", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int id = (int) tableModel.getValueAt(linhaSelecionada, 0);
        String nome = (String) tableModel.getValueAt(linhaSelecionada, 1);
        return new Categoria(id, nome);
    }

    // --- AÇÕES DO CRUD ---

    /**
     * [CREATE] Pede um nome e cria uma nova categoria.
     */
    private void acaoNovaCategoria() {
        String nome = JOptionPane.showInputDialog(this, "Digite o nome da nova categoria:", "Nova Categoria", JOptionPane.PLAIN_MESSAGE);
        
        if (nome != null && !nome.trim().isEmpty()) {
            boolean sucesso = categoriaDAO.criarCategoria(nome.trim());
            if (sucesso) {
                JOptionPane.showMessageDialog(this, "Categoria criada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                carregarCategoriasNaTabela(); // Atualiza a lista
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao criar categoria.\n(Verifique se o nome já existe).", "Erro de Banco", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * [UPDATE] Edita o nome da categoria selecionada.
     */
    private void acaoEditarCategoria() {
        Categoria categoria = getCategoriaSelecionada();
        if (categoria == null) return;

        String novoNome = JOptionPane.showInputDialog(this, "Digite o novo nome para '" + categoria.getNome() + "':", "Editar Categoria", JOptionPane.PLAIN_MESSAGE);
        
        if (novoNome != null && !novoNome.trim().isEmpty()) {
            boolean sucesso = categoriaDAO.atualizarCategoria(categoria.getId(), novoNome.trim());
            if (sucesso) {
                JOptionPane.showMessageDialog(this, "Categoria atualizada!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                carregarCategoriasNaTabela();
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao atualizar categoria.", "Erro de Banco", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * [DELETE] Exclui a categoria selecionada.
     */
    private void acaoExcluirCategoria() {
        Categoria categoria = getCategoriaSelecionada();
        if (categoria == null) return;

        int op = JOptionPane.showConfirmDialog(this, "Deseja realmente excluir a categoria '" + categoria.getNome() + "'?\n(Isso pode falhar se existirem produtos nela)", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (op == JOptionPane.YES_OPTION) {
            boolean sucesso = categoriaDAO.excluirCategoria(categoria.getId());
            if (sucesso) {
                JOptionPane.showMessageDialog(this, "Categoria excluída!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                carregarCategoriasNaTabela();
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao excluir categoria.\n(Verifique se ela não está sendo usada por produtos).", "Erro de Banco", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}