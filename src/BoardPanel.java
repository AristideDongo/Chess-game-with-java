import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Panneau d'affichage du plateau d'échecs avec gestion des clics
 */
public class BoardPanel extends JPanel {
    private ChessGameGUI game;
    private static final int SQUARE_SIZE = 70;
    private static final int BOARD_SIZE = 8;
    private Position selectedFrom = null;
    private Color lightSquare = new Color(240, 217, 181);
    private Color darkSquare = new Color(181, 136, 99);
    private Color selectedColor = new Color(200, 200, 100);
    private Color validMoveColor = new Color(100, 200, 100);

    public BoardPanel(ChessGameGUI game) {
        this.game = game;
        setPreferredSize(new Dimension(SQUARE_SIZE * BOARD_SIZE, SQUARE_SIZE * BOARD_SIZE));
        setBackground(new Color(100, 100, 100));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
    }

    public void setGame(ChessGameGUI newGame) {
        this.game = newGame;
        this.selectedFrom = null;
    }

    private void handleClick(int x, int y) {
        int col = x / SQUARE_SIZE;
        int row = y / SQUARE_SIZE;

        if (col < 0 || col >= BOARD_SIZE || row < 0 || row >= BOARD_SIZE) {
            return;
        }

        Position clickedPos = new Position(col, row);

        if (selectedFrom == null) {
            Piece piece = game.getPiece(clickedPos);
            if (piece != null && piece.isWhite() == game.isWhiteToMove()) {
                selectedFrom = clickedPos;
                repaint();
            }
        } else {
            try {
                if (game.movePiece(selectedFrom, clickedPos)) {
                    selectedFrom = null;
                    ((ChessGUI) SwingUtilities.getWindowAncestor(this)).updateStatus();
                } else {
                    selectedFrom = null;
                }
            } catch (IllegalArgumentException e) {
                selectedFrom = null;
            }
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Dessiner le plateau
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                int x = col * SQUARE_SIZE;
                int y = row * SQUARE_SIZE;

                // Couleur de la case
                boolean isLight = (row + col) % 2 == 0;
                Position pos = new Position(col, row);

                if (selectedFrom != null && selectedFrom.equals(pos)) {
                    g2d.setColor(selectedColor);
                } else if (isValidMove(pos)) {
                    g2d.setColor(validMoveColor);
                } else {
                    g2d.setColor(isLight ? lightSquare : darkSquare);
                }

                g2d.fillRect(x, y, SQUARE_SIZE, SQUARE_SIZE);
                g2d.setColor(Color.BLACK);
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRect(x, y, SQUARE_SIZE, SQUARE_SIZE);

                // Dessiner la pièce
                Piece piece = game.getPiece(pos);
                if (piece != null) {
                    drawPiece(g2d, piece, x, y);
                }
            }
        }

        // Dessiner les coordonnées
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        for (int i = 0; i < BOARD_SIZE; i++) {
            g2d.drawString(String.valueOf((char) ('a' + i)), i * SQUARE_SIZE + 5, getHeight() - 5);
            g2d.drawString(String.valueOf(8 - i), 5, (i + 1) * SQUARE_SIZE - 5);
        }
    }

    private boolean isValidMove(Position to) {
        if (selectedFrom == null) {
            return false;
        }

        try {
            Piece piece = game.getPiece(selectedFrom);
            return piece != null && piece.isValidMove(selectedFrom, to, game.getBoard());
        } catch (Exception e) {
            return false;
        }
    }

    private void drawPiece(Graphics2D g, Piece piece, int x, int y) {
        Color fill = piece.isWhite() ? new Color(230, 230, 230) : new Color(50, 50, 50);
        Color outline = piece.isWhite() ? Color.DARK_GRAY : Color.WHITE;
        Color textColor = piece.isWhite() ? Color.BLACK : Color.WHITE;

        int margin = 10;
        int diameter = SQUARE_SIZE - 2 * margin;
        g.setColor(fill);
        g.fillOval(x + margin, y + margin, diameter, diameter);
        g.setColor(outline);
        g.setStroke(new BasicStroke(2));
        g.drawOval(x + margin, y + margin, diameter, diameter);

        String symbol = getPieceSymbol(piece);
        g.setColor(textColor);
        g.setFont(new Font("Arial", Font.BOLD, 32));
        FontMetrics fm = g.getFontMetrics();
        int textX = x + (SQUARE_SIZE - fm.stringWidth(symbol)) / 2;
        int textY = y + (SQUARE_SIZE - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(symbol, textX, textY);
    }

    private String getPieceSymbol(Piece piece) {
        switch (piece.getType()) {
            case PAWN:
                return "P";
            case KNIGHT:
                return "N";
            case BISHOP:
                return "B";
            case ROOK:
                return "R";
            case QUEEN:
                return "Q";
            case KING:
                return "K";
            default:
                return "?";
        }
    }
}
