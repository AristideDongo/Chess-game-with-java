import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Interface graphique du jeu d'échecs
 */
public class ChessGUI extends JFrame {
    private ChessGameGUI game;
    private BoardPanel boardPanel;
    private JLabel statusLabel;

    public ChessGUI() {
        setTitle("Jeu d'Échecs");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);

        game = new ChessGameGUI();
        boardPanel = new BoardPanel(game);
        statusLabel = new JLabel("Blanc à jouer");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(240, 240, 240));
        topPanel.add(statusLabel);

        JPanel buttonPanel = new JPanel();
        JButton resetButton = new JButton("Nouvelle Partie");
        resetButton.setFont(new Font("Arial", Font.PLAIN, 14));
        resetButton.addActionListener(e -> {
            game = new ChessGameGUI();
            boardPanel.setGame(game);
            updateStatus();
            repaint();
        });

        buttonPanel.add(resetButton);

        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setVisible(true);
    }

    public void updateStatus() {
        String status = (game.isWhiteToMove() ? "Blanc" : "Noir") + " à jouer";
        
        if (game.isCheckmate(!game.isWhiteToMove())) {
            status = (game.isWhiteToMove() ? "Noir" : "Blanc") + " est échec et mat! " + 
                    (game.isWhiteToMove() ? "Blanc" : "Noir") + " a gagné!";
        } else if (game.isCheck(!game.isWhiteToMove())) {
            status = (game.isWhiteToMove() ? "Noir" : "Blanc") + " est en échec!";
        } else if (game.isStalemate(!game.isWhiteToMove())) {
            status = "Égalité par pat!";
        }
        
        statusLabel.setText(status);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChessGUI());
    }
}
