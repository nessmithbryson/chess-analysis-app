import javax.swing.*;
import java.awt.*;

public class ChessBoard extends JPanel {

    public ChessBoard() {
        setLayout(new GridLayout(8, 8));
        setPreferredSize(new Dimension(600, 600));

        Color lightSquare = new Color(240, 217, 181);
        Color darkSquare = new Color(181, 136, 99);

        String[][] pieces = {
                {"♜", "♞", "♝", "♛", "♚", "♝", "♞", "♜"},
                {"♟", "♟", "♟", "♟", "♟", "♟", "♟", "♟"},
                {"", "", "", "", "", "", "", ""},
                {"", "", "", "", "", "", "", ""},
                {"", "", "", "", "", "", "", ""},
                {"", "", "", "", "", "", "", ""},
                {"♙", "♙", "♙", "♙", "♙", "♙", "♙", "♙"},
                {"♖", "♘", "♗", "♕", "♔", "♗", "♘", "♖"}
        };

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {

                JLabel square = new JLabel(pieces[row][col], SwingConstants.CENTER);

                if ((row + col) % 2 == 0) {
                    square.setBackground(lightSquare);
                } else {
                    square.setBackground(darkSquare);
                }

                square.setOpaque(true);
                square.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 46));

                add(square);
            }
        }
    }
}