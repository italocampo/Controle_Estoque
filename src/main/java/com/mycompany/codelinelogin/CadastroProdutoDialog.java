package com.mycompany.codelinelogin;

import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.text.NumberFormatter;

/**
 * Formulário (JDialog) para Criar ou Editar um Produto.
 */
public class CadastroProdutoDialog extends JDialog {

    private final ProdutoDAO produtoDAO;
    private final CategoriaDAO categoriaDAO;
    private final Produto produtoAtual; // null se for "Novo", preenchido se for "Editar"
    private boolean salvo = false;

    // Componentes da UI
    private JTextField txtDescricao;
    private JSpinner spinnerQuantidade;
    private JFormattedTextField txtPreco;
    private JComboBox<Categoria> comboCategoria;
    private DefaultComboBoxModel<Categoria> comboModel;

    public CadastroProdutoDialog(JFrame owner, Produto produto) {
        super(owner, "Cadastro de Produto", true);
        this.produtoDAO = new ProdutoDAO();
        this.categoriaDAO = new CategoriaDAO();
        this.produtoAtual = produto; // Armazena o produto (pode ser null)

        // --- Monta a UI ---
        montarLayout();
        
        // --- Carrega Dados ---
        carregarCategoriasNoCombo();
        
        // --- Preenche os campos (se for edição) ---
        if (produtoAtual != null) {
            preencherFormulario();
        }

        // --- Configurações Finais ---
        setSize(450, 300);
        setLocationRelativeTo(owner);
    }

    private void montarLayout() {
        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        // 1. Descrição
        txtDescricao = new JTextField(20);
        c.gridx = 0; c.gridy = 0; content.add(new JLabel("Descrição:"), c);
        c.gridx = 1; c.gridy = 0; content.add(txtDescricao, c);

        // 2. Quantidade
        spinnerQuantidade = new JSpinner(new SpinnerNumberModel(0, 0, 99999, 1));
        c.gridx = 0; c.gridy = 1; content.add(new JLabel("Quantidade:"), c);
        c.gridx = 1; c.gridy = 1; content.add(spinnerQuantidade, c);

        // 3. Preço (Usando JFormattedTextField para moeda)
        NumberFormatter formatter = new NumberFormatter(java.text.NumberFormat.getCurrencyInstance());
        formatter.setValueClass(BigDecimal.class);
        formatter.setAllowsInvalid(false);
        txtPreco = new JFormattedTextField(formatter);
        txtPreco.setColumns(20);
        txtPreco.setValue(BigDecimal.ZERO); // Valor inicial
        c.gridx = 0; c.gridy = 2; content.add(new JLabel("Preço (R$):"), c);
        c.gridx = 1; c.gridy = 2; content.add(txtPreco, c);

        // 4. Categoria
        comboModel = new DefaultComboBoxModel<>();
        comboCategoria = new JComboBox<>(comboModel);
        c.gridx = 0; c.gridy = 3; content.add(new JLabel("Categoria:"), c);
        c.gridx = 1; c.gridy = 3; content.add(comboCategoria, c);

        // --- Botões ---
        JButton btnSalvar = new JButton("Salvar");
        JButton btnCancelar = new JButton("Cancelar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnCancelar);
        botoes.add(btnSalvar);
        c.gridx = 0; c.gridy = 4; c.gridwidth = 2; content.add(botoes, c);

        // --- Ações ---
        btnCancelar.addActionListener(e -> dispose());
        btnSalvar.addActionListener(e -> salvarProduto());

        setContentPane(content);
    }

    /**
     * Busca as categorias no DAO e preenche o JComboBox.
     */
    private void carregarCategoriasNoCombo() {
        List<Categoria> categorias = categoriaDAO.listarCategorias();
        comboModel.removeAllElements();
        for (Categoria c : categorias) {
            comboModel.addElement(c);
        }
    }

    /**
     * Pega os dados do 'produtoAtual' e joga nos campos (modo Edição).
     */
    private void preencherFormulario() {
        txtDescricao.setText(produtoAtual.getDescricao());
        spinnerQuantidade.setValue(produtoAtual.getQuantidadeEstoque());
        txtPreco.setValue(produtoAtual.getPrecoVenda());
        
        // Seleciona a categoria correta no combo
        // O '.toString()' do objeto Categoria já retorna o nome!
        comboModel.setSelectedItem(produtoAtual.getCategoria());
    }

    /**
     * Valida os campos e chama o DAO para salvar (Create ou Update).
     */
    private void salvarProduto() {
        // 1. Validar campos
        String descricao = txtDescricao.getText().trim();
        if (descricao.isEmpty()) {
            JOptionPane.showMessageDialog(this, "A 'Descrição' não pode estar vazia.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Categoria categoriaSelecionada = (Categoria) comboModel.getSelectedItem();
        if (categoriaSelecionada == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma 'Categoria'.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 2. Pegar valores
        int quantidade = (int) spinnerQuantidade.getValue();
        BigDecimal preco = (BigDecimal) txtPreco.getValue();
        
        boolean sucesso;
        
        if (produtoAtual == null) {
            // --- MODO CREATE ---
            Produto novoProduto = new Produto(0, descricao, quantidade, preco, categoriaSelecionada);
            sucesso = produtoDAO.criarProduto(novoProduto);
        } else {
            // --- MODO UPDATE ---
            // Atualiza o objeto existente antes de salvar
            produtoAtual.setDescricao(descricao);
            produtoAtual.setQuantidadeEstoque(quantidade);
            produtoAtual.setPrecoVenda(preco);
            produtoAtual.setCategoria(categoriaSelecionada);
            sucesso = produtoDAO.atualizarProduto(produtoAtual);
        }

        // 3. Feedback
        if (sucesso) {
            this.salvo = true;
            JOptionPane.showMessageDialog(this, "Produto salvo com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            dispose(); // Fecha a janela
        } else {
            JOptionPane.showMessageDialog(this, "Erro ao salvar produto.", "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Usado pela tela de gerenciamento para saber se deve atualizar a lista.
     */
    public boolean isSalvo() {
        return salvo;
    }
}