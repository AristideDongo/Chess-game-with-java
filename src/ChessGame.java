import java.util.Scanner;

/**
 * Classe principale pour gérer le jeu d'échecs
 */
public class ChessGame {
    private Board board;
    private boolean whiteToMove;
    private boolean gameOver;
    private String gameStatus;

    public ChessGame() {
        this.board = new Board();
        this.whiteToMove = true;
        this.gameOver = false;
        this.gameStatus = "Game started - White to move";
    }

    public void play() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║     WELCOME TO JAVA CHESS GAME      ║");
        System.out.println("╚════════════════════════════════════╝\n");
        System.out.println("Notation: Enter moves as 'e2e4' (from to)");
        System.out.println("Example: e2e4 moves a piece from e2 to e4\n");

        while (!gameOver) {
            displayGame();
            String input = getPlayerMove(scanner);
            
            if (input.equalsIgnoreCase("quit")) {
                gameOver = true;
                System.out.println("\nGame ended. Thanks for playing!");
                break;
            }

            if (processMove(input)) {
                whiteToMove = !whiteToMove;
                checkGameStatus();
            }
        }

        scanner.close();
    }

    private void displayGame() {
        System.out.println("\n" + board.toString());
        System.out.println((whiteToMove ? "White" : "Black") + " to move");
        System.out.println(gameStatus);
    }

    private String getPlayerMove(Scanner scanner) {
        while (true) {
            System.out.print("\nEnter move (or 'quit'): ");
            String input = scanner.nextLine().trim().toLowerCase();

            if (input.equalsIgnoreCase("quit") || isValidMoveFormat(input)) {
                return input;
            }

            System.out.println("Invalid format. Use notation like 'e2e4'");
        }
    }

    private boolean isValidMoveFormat(String move) {
        return move.length() == 4 && 
               move.charAt(0) >= 'a' && move.charAt(0) <= 'h' &&
               move.charAt(1) >= '1' && move.charAt(1) <= '8' &&
               move.charAt(2) >= 'a' && move.charAt(2) <= 'h' &&
               move.charAt(3) >= '1' && move.charAt(3) <= '8';
    }

    private boolean processMove(String moveStr) {
        Position from = new Position(moveStr.charAt(0) - 'a', 8 - (moveStr.charAt(1) - '0'));
        Position to = new Position(moveStr.charAt(2) - 'a', 8 - (moveStr.charAt(3) - '0'));

        try {
            if (board.movePiece(from, to, whiteToMove)) {
                gameStatus = "Move successful";
                return true;
            } else {
                gameStatus = "Invalid move!";
                return false;
            }
        } catch (IllegalArgumentException e) {
            gameStatus = "Error: " + e.getMessage();
            return false;
        }
    }

    private void checkGameStatus() {
        if (board.isCheckmate(!whiteToMove)) {
            gameStatus = (whiteToMove ? "Black" : "White") + " is checkmated! " + 
                        (whiteToMove ? "White" : "Black") + " wins!";
            gameOver = true;
        } else if (board.isInCheck(!whiteToMove)) {
            gameStatus = (whiteToMove ? "Black" : "White") + " is in check!";
        } else if (board.isStalemate(!whiteToMove)) {
            gameStatus = "Stalemate! Game is a draw.";
            gameOver = true;
        } else {
            gameStatus = "Game continues...";
        }
    }

    public static void main(String[] args) {
        ChessGame game = new ChessGame();
        game.play();
    }
}
