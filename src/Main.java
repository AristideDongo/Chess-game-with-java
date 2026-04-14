/**
 * Point d'entrée principal du jeu d'échecs avec interface graphique
 */
public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            new ChessGUI();
        });
    }
}

