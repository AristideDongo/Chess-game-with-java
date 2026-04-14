/**
 * Représente une pièce d'échecs avec ses propriétés et mouvements valides
 */
public class Piece {
    public enum Type {
        PAWN, KNIGHT, BISHOP, ROOK, QUEEN, KING
    }

    private Type type;
    private boolean isWhite;

    public Piece(Type type, boolean isWhite) {
        this.type = type;
        this.isWhite = isWhite;
    }

    public Type getType() {
        return type;
    }

    public boolean isWhite() {
        return isWhite;
    }

    public String getSymbol() {
        String symbol = "";
        switch (type) {
            case PAWN:
                symbol = "p";
                break;
            case KNIGHT:
                symbol = "n";
                break;
            case BISHOP:
                symbol = "b";
                break;
            case ROOK:
                symbol = "r";
                break;
            case QUEEN:
                symbol = "q";
                break;
            case KING:
                symbol = "k";
                break;
        }
        return isWhite ? symbol.toUpperCase() : symbol;
    }

    public boolean isValidMove(Position from, Position to, Board board) {
        if (from.equals(to)) {
            return false;
        }

        Piece targetPiece = board.getPiece(to);
        if (targetPiece != null && targetPiece.isWhite() == this.isWhite) {
            return false;
        }

        switch (type) {
            case PAWN:
                return isValidPawnMove(from, to, board);
            case KNIGHT:
                return isValidKnightMove(from, to);
            case BISHOP:
                return isValidBishopMove(from, to, board);
            case ROOK:
                return isValidRookMove(from, to, board);
            case QUEEN:
                return isValidQueenMove(from, to, board);
            case KING:
                return isValidKingMove(from, to);
            default:
                return false;
        }
    }

    private boolean isValidPawnMove(Position from, Position to, Board board) {
        int direction = isWhite ? -1 : 1;
        int startRow = isWhite ? 6 : 1;

        // Mouvement avant d'une case
        if (to.getCol() == from.getCol() && to.getRow() == from.getRow() + direction) {
            return board.isSquareEmpty(to);
        }

        // Mouvement initial de deux cases
        if (to.getCol() == from.getCol() && from.getRow() == startRow &&
            to.getRow() == from.getRow() + 2 * direction) {
            Position intermediate = new Position(from.getCol(), from.getRow() + direction);
            return board.isSquareEmpty(to) && board.isSquareEmpty(intermediate);
        }

        // Capture en diagonale
        if (Math.abs(to.getCol() - from.getCol()) == 1 &&
            to.getRow() == from.getRow() + direction) {
            return board.isEnemyPiece(to, isWhite);
        }

        return false;
    }

    private boolean isValidKnightMove(Position from, Position to) {
        int rowDiff = Math.abs(to.getRow() - from.getRow());
        int colDiff = Math.abs(to.getCol() - from.getCol());
        return (rowDiff == 2 && colDiff == 1) || (rowDiff == 1 && colDiff == 2);
    }

    private boolean isValidBishopMove(Position from, Position to, Board board) {
        int rowDiff = Math.abs(to.getRow() - from.getRow());
        int colDiff = Math.abs(to.getCol() - from.getCol());

        if (rowDiff != colDiff) {
            return false;
        }

        return isPathClear(from, to, board);
    }

    private boolean isValidRookMove(Position from, Position to, Board board) {
        if (from.getRow() != to.getRow() && from.getCol() != to.getCol()) {
            return false;
        }

        return isPathClear(from, to, board);
    }

    private boolean isValidQueenMove(Position from, Position to, Board board) {
        return isValidRookMove(from, to, board) || isValidBishopMove(from, to, board);
    }

    private boolean isValidKingMove(Position from, Position to) {
        int rowDiff = Math.abs(to.getRow() - from.getRow());
        int colDiff = Math.abs(to.getCol() - from.getCol());
        return rowDiff <= 1 && colDiff <= 1;
    }

    private boolean isPathClear(Position from, Position to, Board board) {
        int rowStep = Integer.compare(to.getRow(), from.getRow());
        int colStep = Integer.compare(to.getCol(), from.getCol());

        int row = from.getRow() + rowStep;
        int col = from.getCol() + colStep;

        while (row != to.getRow() || col != to.getCol()) {
            Position current = new Position(col, row);
            if (!board.isSquareEmpty(current)) {
                return false;
            }
            row += rowStep;
            col += colStep;
        }

        return true;
    }
}
