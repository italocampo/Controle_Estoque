package com.mycompany.codelinelogin;

/**
 * Classe Modelo (POJO) para representar um Usuário.
 * Usada para preencher a tabela de gerenciamento.
 * Note: Não incluímos a senha_hash aqui por segurança e boas práticas.
 */
public class Usuario {

    private int id;
    private String usuario;

    public Usuario(int id, String usuario) {
        this.id = id;
        this.usuario = usuario;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    // Sobrescrever o toString() ajuda na depuração
    @Override
    public String toString() {
        return "Usuario{" +
                "id=" + id +
                ", usuario='" + usuario + '\'' +
                '}';
    }
}