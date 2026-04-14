/**
 * Représente le plateau d'échecs 8x8
 */
public class Board {
    private Piece[][] squares;
    private static final int SIZE = 8;

    public Board() {
        this.squares = new Piece[SIZE][SIZE];
        initializeBoard();
    }

    private void initializeBoard() {
        // Pièces noires
        squares[0][0] = new Piece(Piece.Type.ROOK, false);
        squares[0][1] = new Piece(Piece.Type.KNIGHT, false);
        squares[0][2] = new Piece(Piece.Type.BISHOP, false);
        squares[0][3] = new Piece(Piece.Type.QUEEN, false);
        squares[0][4] = new Piece(Piece.Type.KING, false);
        squares[0][5] = new Piece(Piece.Type.BISHOP, false);
        squares[0][6] = new Piece(Piece.Type.KNIGHT, false);
        squares[0][7] = new Piece(Piece.Type.ROOK, false);

        for (int i = 0; i < SIZE; i++) {
            squares[1][i] = new Piece(Piece.Type.PAWN, false);
        }

        // Pièces blanches
        for (int i = 0; i < SIZE; i++) {
            squares[6][i] = new Piece(Piece.Type.PAWN, true);
        }

        squares[7][0] = new Piece(Piece.Type.ROOK, true);
        squares[7][1] = new Piece(Piece.Type.KNIGHT, true);
        squares[7][2] = new Piece(Piece.Type.BISHOP, true);
        squares[7][3] = new Piece(Piece.Type.QUEEN, true);
        squares[7][4] = new Piece(Piece.Type.KING, true);
        squares[7][5] = new Piece(Piece.Type.BISHOP, true);
        squares[7][6] = new Piece(Piece.Type.KNIGHT, true);
        squares[7][7] = new Piece(Piece.Type.ROOK, true);
    }

    public boolean movePiece(Position from, Position to, boolean isWhite) {
        if (!isValidPosition(from) || !isValidPosition(to)) {
            throw new IllegalArgumentException("Invalid position");
        }

        Piece piece = squares[from.getRow()][from.getCol()];

        if (piece == null) {
            throw new IllegalArgumentException("No piece at source position");
        }

        if (piece.isWhite() != isWhite) {
            throw new IllegalArgumentException("Cannot move opponent's piece");
        }

        if (!piece.isValidMove(from, to, this)) {
            throw new IllegalArgumentException("Piece cannot move this way");
        }

        // Simulate the move to check if it leaves king in check
        Piece capturedPiece = squares[to.getRow()][to.getCol()];
        squares[to.getRow()][to.getCol()] = piece;
        squares[from.getRow()][from.getCol()] = null;

        if (isInCheck(isWhite)) {
            // Undo the move
            squares[from.getRow()][from.getCol()] = piece;
            squares[to.getRow()][to.getCol()] = capturedPiece;
            throw new IllegalArgumentException("Move would leave king in check");
        }

        return true;
    }

    public Piece getPiece(Position pos) {
        if (!isValidPosition(pos)) {
            return null;
        }
        return squares[pos.getRow()][pos.getCol()];
    }

    public boolean isSquareEmpty(Position pos) {
        return getPiece(pos) == null;
    }

    public boolean isValidPosition(Position pos) {
        return pos.getRow() >= 0 && pos.getRow() < SIZE &&
               pos.getCol() >= 0 && pos.getCol() < SIZE;
    }

    public boolean isEnemyPiece(Position pos, boolean isWhite) {
        Piece piece = getPiece(pos);
        return piece != null && piece.isWhite() != isWhite;
    }

    public boolean isInCheck(boolean isWhite) {
        Position kingPos = findKing(isWhite);
        if (kingPos == null) return false;

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Piece attacker = squares[row][col];
                if (attacker != null && attacker.isWhite() != isWhite) {
                    Position attackPos = new Position(col, row);
                    if (attacker.isValidMove(attackPos, kingPos, this)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean isCheckmate(boolean isWhite) {
        if (!isInCheck(isWhite)) {
            return false;
        }
        return !hasLegalMoves(isWhite);
    }

    public boolean isStalemate(boolean isWhite) {
        if (isInCheck(isWhite)) {
            return false;
        }
        return !hasLegalMoves(isWhite);
    }

    private boolean hasLegalMoves(boolean isWhite) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Piece piece = squares[row][col];
                if (piece != null && piece.isWhite() == isWhite) {
                    Position from = new Position(col, row);
                    if (canMovePieceAnywhere(from, isWhite)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean canMovePieceAnywhere(Position from, boolean isWhite) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Position to = new Position(col, row);
                Piece startingPiece = squares[from.getRow()][from.getCol()];
                Piece capturedPiece = squares[to.getRow()][to.getCol()];
                try {
                    if (movePiece(from, to, isWhite)) {
                        // Undo the move
                        squares[to.getRow()][to.getCol()] = capturedPiece;
                        squares[from.getRow()][from.getCol()] = startingPiece;
                        return true;
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return false;
    }

    private Position findKing(boolean isWhite) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Piece piece = squares[row][col];
                if (piece != null && piece.getType() == Piece.Type.KING && 
                    piece.isWhite() == isWhite) {
                    return new Position(col, row);
                }
            }
        }
        return null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n  a b c d e f g h\n");
        sb.append("  ────────────────\n");

        for (int row = 0; row < SIZE; row++) {
            sb.append((8 - row)).append("│");
            for (int col = 0; col < SIZE; col++) {
                Piece piece = squares[row][col];
                if (piece == null) {
                    sb.append(" .");
                } else {
                    sb.append(" ").append(piece.getSymbol());
                }
            }
            sb.append("│").append((8 - row)).append("\n");
        }

        sb.append("  ────────────────\n");
        sb.append("  a b c d e f g h\n");
        return sb.toString();
    }
}
