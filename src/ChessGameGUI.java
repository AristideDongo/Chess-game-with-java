/**
 * Logique du jeu d'échecs adaptée pour l'interface graphique
 */
public class ChessGameGUI {
    private Board board;
    private boolean whiteToMove;

    public ChessGameGUI() {
        this.board = new Board();
        this.whiteToMove = true;
    }

    public boolean movePiece(Position from, Position to) {
        try {
            if (board.movePiece(from, to, whiteToMove)) {
                whiteToMove = !whiteToMove;
                return true;
            }
        } catch (IllegalArgumentException e) {
            return false;
        }
        return false;
    }

    public Piece getPiece(Position pos) {
        return board.getPiece(pos);
    }

    public Board getBoard() {
        return board;
    }

    public boolean isWhiteToMove() {
        return whiteToMove;
    }

    public boolean isCheck(boolean isWhite) {
        return board.isInCheck(isWhite);
    }

    public boolean isCheckmate(boolean isWhite) {
        return board.isCheckmate(isWhite);
    }

    public boolean isStalemate(boolean isWhite) {
        return board.isStalemate(isWhite);
    }
}
