import javax.swing.*;
import java.awt.*;

public class LoginApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginApp::mostrarLogin);
    }

    // Tela de login: aceita qualquer usuário e senha (desde que não estejam vazios)
    private static void mostrarLogin() {
        JFrame login = new JFrame("Login");
        login.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        login.setSize(320, 200);
        login.setLocationRelativeTo(null);
        login.setLayout(new GridLayout(4, 2, 8, 8));

        JTextField campoUsuario = new JTextField();
        JPasswordField campoSenha = new JPasswordField();
        JButton botaoEntrar = new JButton("Entrar");
        JLabel mensagem = new JLabel("", SwingConstants.CENTER);
        mensagem.setForeground(Color.RED);

        login.add(new JLabel("  Usuário:"));
        login.add(campoUsuario);
        login.add(new JLabel("  Senha:"));
        login.add(campoSenha);
        login.add(new JLabel(""));
        login.add(botaoEntrar);
        login.add(mensagem);

        Runnable entrar = () -> {
            String usuario = campoUsuario.getText().trim();
            String senha = new String(campoSenha.getPassword());

            if (usuario.isEmpty() || senha.isEmpty()) {
                mensagem.setText("Preencha usuário e senha!");
                return;
            }
            login.dispose();
            mostrarJanelaPrincipal(usuario);
        };

        botaoEntrar.addActionListener(e -> entrar.run());
        campoSenha.addActionListener(e -> entrar.run()); // Enter na senha também loga

        login.getRootPane().setDefaultButton(botaoEntrar);
        login.setVisible(true);
    }

    // Janela principal (interface "de qualquer coisa")
    private static void mostrarJanelaPrincipal(String usuario) {
        JFrame janela = new JFrame("Painel Principal");
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setSize(700, 450);
        janela.setLocationRelativeTo(null);
        janela.setLayout(new BorderLayout());

        // Barra de menu
        JMenuBar menuBar = new JMenuBar();
        JMenu menuArquivo = new JMenu("Arquivo");
        JMenuItem sair = new JMenuItem("Sair");
        sair.addActionListener(e -> System.exit(0));
        menuArquivo.add(sair);
        JMenu menuAjuda = new JMenu("Ajuda");
        JMenuItem sobre = new JMenuItem("Sobre");
        sobre.addActionListener(e ->
                JOptionPane.showMessageDialog(janela, "Aplicativo de exemplo em Java Swing."));
        menuAjuda.add(sobre);
        menuBar.add(menuArquivo);
        menuBar.add(menuAjuda);
        janela.setJMenuBar(menuBar);

        // Topo: boas-vindas
        JLabel boasVindas = new JLabel("  Bem-vindo, " + usuario + "!");
        boasVindas.setFont(new Font("SansSerif", Font.BOLD, 18));
        boasVindas.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        janela.add(boasVindas, BorderLayout.NORTH);

        // Lateral: botões
        JPanel lateral = new JPanel(new GridLayout(5, 1, 6, 6));
        lateral.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        String[] opcoes = {"Início", "Tarefas", "Relatórios", "Configurações", "Perfil"};
        JTextArea area = new JTextArea("Selecione uma opção no menu ao lado.");
        area.setEditable(false);
        area.setMargin(new Insets(10, 10, 10, 10));
        for (String op : opcoes) {
            JButton b = new JButton(op);
            b.addActionListener(e -> area.setText("Você abriu: " + op));
            lateral.add(b);
        }
        janela.add(lateral, BorderLayout.WEST);
        janela.add(new JScrollPane(area), BorderLayout.CENTER);

        // Rodapé
        JLabel rodape = new JLabel("  Logado como: " + usuario);
        rodape.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        janela.add(rodape, BorderLayout.SOUTH);

        janela.setVisible(true);
    }
}