package com.mycompany.codelinelogin;

import java.math.BigDecimal;

public class Produto {
    private int id;
    private String descricao;
    private int quantidadeEstoque;
    private BigDecimal precoVenda;
    
    // Um Produto "tem uma" Categoria.
    // Usamos o objeto Categoria, e não só o ID.
    private Categoria categoria; 

    public Produto(int id, String descricao, int quantidadeEstoque, BigDecimal precoVenda, Categoria categoria) {
        this.id = id;
        this.descricao = descricao;
        this.quantidadeEstoque = quantidadeEstoque;
        this.precoVenda = precoVenda;
        this.categoria = categoria;
    }

    // Getters e Setters para todos os campos...
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public int getQuantidadeEstoque() { return quantidadeEstoque; }
    public void setQuantidadeEstoque(int quantidadeEstoque) { this.quantidadeEstoque = quantidadeEstoque; }
    public BigDecimal getPrecoVenda() { return precoVenda; }
    public void setPrecoVenda(BigDecimal precoVenda) { this.precoVenda = precoVenda; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
}