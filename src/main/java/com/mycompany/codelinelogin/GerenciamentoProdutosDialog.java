package com.mycompany.codelinelogin;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class GerenciamentoProdutosDialog extends JDialog {

    private final ProdutoDAO produtoDAO;
    private final JTable tabelaProdutos;
    private final DefaultTableModel tableModel;

    public GerenciamentoProdutosDialog(JFrame owner) {
        super(owner, "Gerenciamento de Produtos", true);
        this.produtoDAO = new ProdutoDAO();

        // --- Tabela (READ) ---
        String[] colunas = {"ID", "Descrição", "Qtd.", "Preço (R$)", "Categoria"};
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Trava a edição
            }
            
            // Define as classes de cada coluna para formatação correta
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3) return BigDecimal.class;
                if (columnIndex == 4) return Categoria.class;
                return super.getColumnClass(columnIndex);
            }
        };
        tabelaProdutos = new JTable(tableModel);
        tabelaProdutos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Formata a coluna de Preço (R$)
        tabelaProdutos.setDefaultRenderer(BigDecimal.class, new CurrencyRenderer());

        // --- Botões (CRUD) ---
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnNovo = new JButton("Novo");
        JButton btnEditar = new JButton("Editar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnFechar = new JButton("Fechar");
        painelBotoes.add(btnNovo);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnExcluir);
        painelBotoes.add(btnFechar);

        // --- Layout da Janela ---
        setLayout(new BorderLayout(10, 10));
        add(new JScrollPane(tabelaProdutos), BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);

        // --- Ações dos Botões ---
        btnFechar.addActionListener(e -> dispose());
        btnNovo.addActionListener(e -> acaoNovoProduto());
        btnEditar.addActionListener(e -> acaoEditarProduto());
        btnExcluir.addActionListener(e -> acaoExcluirProduto());

        // --- Carregar Dados ---
        carregarProdutosNaTabela();

        // --- Configurações Finais ---
        setSize(700, 450); // Tela maior para caber as colunas
        setLocationRelativeTo(owner);
    }

    /**
     * [READ] Carrega/Atualiza os dados do DAO para a JTable.
     */
    private void carregarProdutosNaTabela() {
        tableModel.setRowCount(0); // Limpa a tabela
        List<Produto> produtos = produtoDAO.listarProdutos();
        
        for (Produto p : produtos) {
            tableModel.addRow(new Object[]{
                p.getId(),
                p.getDescricao(),
                p.getQuantidadeEstoque(),
                p.getPrecoVenda(),
                p.getCategoria() // O .toString() da Categoria será usado
            });
        }
    }

    /**
     * [HELPER] Pega o Produto selecionado na tabela.
     * Recria o objeto a partir dos dados da tabela.
     */
    private Produto getProdutoSelecionado() {
        int linhaSelecionada = tabelaProdutos.getSelectedRow();
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela.", "Nenhum Produto Selecionado", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        
        // Pega os dados diretamente do modelo da tabela
        int id = (int) tableModel.getValueAt(linhaSelecionada, 0);
        String descricao = (String) tableModel.getValueAt(linhaSelecionada, 1);
        int qtd = (int) tableModel.getValueAt(linhaSelecionada, 2);
        BigDecimal preco = (BigDecimal) tableModel.getValueAt(linhaSelecionada, 3);
        Categoria categoria = (Categoria) tableModel.getValueAt(linhaSelecionada, 4);

        return new Produto(id, descricao, qtd, preco, categoria);
    }

    // --- AÇÕES DO CRUD ---

    /**
     * [CREATE] Abre o formulário de cadastro em modo "Novo".
     */
    private void acaoNovoProduto() {
        // Passa 'null' para o construtor, indicando que é um NOVO produto
        CadastroProdutoDialog dialog = new CadastroProdutoDialog((JFrame) getOwner(), null);
        dialog.setVisible(true);
        
        // Se o diálogo foi salvo (usuário clicou em "Salvar")
        if (dialog.isSalvo()) {
            carregarProdutosNaTabela(); // Atualiza a lista
        }
    }

    /**
     * [UPDATE] Abre o formulário de cadastro em modo "Edição".
     */
    private void acaoEditarProduto() {
        Produto produto = getProdutoSelecionado();
        if (produto == null) return;

        // Passa o 'produto' selecionado para o construtor
        CadastroProdutoDialog dialog = new CadastroProdutoDialog((JFrame) getOwner(), produto);
        dialog.setVisible(true);
        
        if (dialog.isSalvo()) {
            carregarProdutosNaTabela();
        }
    }

    /**
     * [DELETE] Exclui o produto selecionado.
     */
    private void acaoExcluirProduto() {
        Produto produto = getProdutoSelecionado();
        if (produto == null) return;

        int op = JOptionPane.showConfirmDialog(this, "Deseja realmente excluir o produto '" + produto.getDescricao() + "'?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (op == JOptionPane.YES_OPTION) {
            boolean sucesso = produtoDAO.excluirProduto(produto.getId());
            if (sucesso) {
                JOptionPane.showMessageDialog(this, "Produto excluído!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                carregarProdutosNaTabela();
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao excluir produto.", "Erro de Banco", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

/**
 * Classe 'Helper' interna para formatar a coluna de Preço (BigDecimal) como Moeda (R$).
 */
class CurrencyRenderer extends DefaultTableCellRenderer {
    NumberFormat currencyFormat;

    public CurrencyRenderer() {
        super();
        currencyFormat = NumberFormat.getCurrencyInstance(new java.util.Locale("pt", "BR"));
        setHorizontalAlignment(RIGHT); // Alinha o preço à direita
    }

    @Override
    public void setValue(Object value) {
        if (value instanceof BigDecimal) {
            value = currencyFormat.format(value);
        }
        super.setValue(value);
    }
}