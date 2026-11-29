
import io.github.wolfraam.chessgame.ChessGame;

public class ChessLibraryTest {

    public static void main(String[] args) {

        ChessGame game = new ChessGame();

        System.out.println("Starting board:");
        System.out.println(game.getASCII());

        System.out.println();
        System.out.println("Legal moves:");
        System.out.println(game.getLegalMoves());

        System.out.println();
        System.out.println("Starting FEN:");
        System.out.println(game.getFen());

        System.out.println();
        System.out.println("Chess library test successful!");
    }
}
