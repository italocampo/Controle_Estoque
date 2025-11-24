package com.mycompany.codelinelogin;

import javax.swing.*;
import java.awt.*;

public class FormPrincipal extends JFrame
{
   
    private String usuarioLogado = null;
    
   // Final -> Usado apenas uma vez
    
    private final JMenuBar menuBar;
    private final JMenu menuSistema;
    
  
    private JMenu menuSeguranca; 
    private JMenuItem itemUsuarios; 

    
    private JMenu menuCadastros;
    private JMenuItem itemProdutos;
    private JMenuItem itemCategorias;

 
    private final JMenuItem itemFechar;
    private final JMenuItem itemLogin;

    public FormPrincipal() 
    {
        super("CodeLine"); 

        //Clase Jpanel | Objeto painelFundo 
        JPanel painelFundo = new JPanel()
        {
            Image img = new ImageIcon(getClass().getResource("/imgCodeLine.JPG")).getImage();
            @Override //Sobrescreve o paintComponent
            
            protected void paintComponent(Graphics g) //Protected -> Manter o encapsulamento seguro
            {
                super.paintComponent(g);
                g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
            }
        };
        setLayout(new BorderLayout());
        add(painelFundo, BorderLayout.CENTER);

   
        menuBar = new JMenuBar();
        menuSistema = new JMenu("Sistema");
        itemLogin = new JMenuItem("Logar");
        itemFechar = new JMenuItem("Fechar");
        menuSistema.add(itemLogin);
        menuSistema.addSeparator();
        menuSistema.add(itemFechar);
        menuBar.add(menuSistema);
        setJMenuBar(menuBar);

        itemLogin.addActionListener(e -> 
        {
            if (usuarioLogado == null) 
            {
                realizarLogin();
            } else {
                int op = JOptionPane.showConfirmDialog(this,
                        "Deseja sair da sessão de \"" + usuarioLogado + "\"?",
                        "Logout", JOptionPane.YES_NO_OPTION);
                if (op == JOptionPane.YES_OPTION) 
                {
                    usuarioLogado = null;
                    aplicarEstadoAutenticacao(); // remove menus
                    JOptionPane.showMessageDialog(this, "Sessão encerrada.");
                }
            }
        });

 
        itemFechar.addActionListener(e ->
        {
            int resposta = JOptionPane.showConfirmDialog(this,
                    "Deseja realmente sair?",
                    "Confirmação",
                    JOptionPane.YES_NO_OPTION);
            if (resposta == JOptionPane.YES_OPTION) System.exit(0);
        });

    
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

     
        aplicarEstadoAutenticacao();

        setVisible(true); // Mostra a janela
    }

    
    private void aplicarEstadoAutenticacao()
    {
        boolean logado = (usuarioLogado != null);
        itemLogin.setText(logado ? "Logout" : "Logar");

        if (logado)
        {
     
            if (menuSeguranca == null) 
            {
                menuSeguranca = new JMenu("Segurança");
                itemUsuarios = new JMenuItem("Usuários");
                itemUsuarios.addActionListener(e ->
                {
                    GerenciamentoUsuariosDialog dlg = new GerenciamentoUsuariosDialog(this); 
                    dlg.setVisible(true);
                });
                menuSeguranca.add(itemUsuarios); 
            }
            if (menuSeguranca.getParent() == null) 
            {
                menuBar.add(menuSeguranca);
            }
            menuSeguranca.setVisible(true); 

           
            if (menuCadastros == null)
            {
                menuCadastros = new JMenu("Cadastros");
                itemProdutos = new JMenuItem("Produtos");
                itemCategorias = new JMenuItem("Categorias");

               
                itemProdutos.addActionListener(e -> {
                    new GerenciamentoProdutosDialog(this).setVisible(true);
                });
              
                itemCategorias.addActionListener(e -> {
                    new GerenciamentoCategoriasDialog(this).setVisible(true);
                });

                menuCadastros.add(itemProdutos);
                menuCadastros.add(itemCategorias);
            }
            if (menuCadastros.getParent() == null)
            {
                menuBar.add(menuCadastros);
            }
            menuCadastros.setVisible(true); 

        } else {
     
            if (menuSeguranca != null && menuSeguranca.getParent() != null) 
            {
                menuBar.remove(menuSeguranca);
            }
            if (menuCadastros != null && menuCadastros.getParent() != null)
            {
                menuBar.remove(menuCadastros);
            }
        }

        // Recalcula e desenha
        menuBar.revalidate();
        menuBar.repaint();
    }

 
    private void realizarLogin() 
    {
        LoginDialog dlg = new LoginDialog(this);
        dlg.setVisible(true);
        if (dlg.isAutenticado()) {
            this.usuarioLogado = dlg.getUsuario(); 
            
           
            aplicarEstadoAutenticacao(); 
            JOptionPane.showMessageDialog(this, "Bem-vindo, " + usuarioLogado + "!");
        }
    }

    public static void main(String[] args) 
    {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Erro ao aplicar LookAndFeel: " + e.getMessage());
        }

        ConexaoBD.inicializarBanco();
    
        UsuarioDAO.verificarECriarAdminPadrao();
    
        SwingUtilities.invokeLater(FormPrincipal::new);
    }
}