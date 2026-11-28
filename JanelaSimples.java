import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

public class JanelaSimples {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Minha Interface");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(350, 150);
            frame.setLocationRelativeTo(null);

            JPanel painelTopo = new JPanel(new FlowLayout());
            JLabel rotuloNome = new JLabel("Nome:");
            JTextField campoNome = new JTextField(15);
            JButton botaoEnviar = new JButton("Enviar");

            painelTopo.add(rotuloNome);
            painelTopo.add(campoNome);
            painelTopo.add(botaoEnviar);

            JLabel rotuloResultado = new JLabel("Digite algo e clique em Enviar", JLabel.CENTER);

            botaoEnviar.addActionListener(e -> {
                String texto = campoNome.getText().trim();
                if (texto.isEmpty()) {
                    rotuloResultado.setText("Por favor, digite um nome.");
                } else {
                    rotuloResultado.setText("Olá, " + texto + "!");
                }
            });

            frame.setLayout(new BorderLayout());
            frame.add(painelTopo, BorderLayout.NORTH);
            frame.add(rotuloResultado, BorderLayout.CENTER);

            frame.setVisible(true);
        });
    }
}