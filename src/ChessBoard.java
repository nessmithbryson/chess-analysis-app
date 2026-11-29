import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ChessBoard extends JPanel {

    private final String[][] pieces = {
            {"♜", "♞", "♝", "♛", "♚", "♝", "♞", "♜"},
            {"♟", "♟", "♟", "♟", "♟", "♟", "♟", "♟"},
            {"", "", "", "", "", "", "", ""},
            {"", "", "", "", "", "", "", ""},
            {"", "", "", "", "", "", "", ""},
            {"", "", "", "", "", "", "", ""},
            {"♙", "♙", "♙", "♙", "♙", "♙", "♙", "♙"},
            {"♖", "♘", "♗", "♕", "♔", "♗", "♘", "♖"}
    };

    private int selectedRow = -1;
    private int selectedCol = -1;

    private final Color lightSquare = new Color(240, 217, 181);
    private final Color darkSquare = new Color(181, 136, 99);

    public ChessBoard() {
        setLayout(new GridLayout(8, 8));
        setPreferredSize(new Dimension(600, 600));

        drawBoard();
    }

    private void drawBoard() {
        removeAll();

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

                if (row == selectedRow && col == selectedCol) {
                    square.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 4));
                }

                int clickedRow = row;
                int clickedCol = col;

                square.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        handleClick(clickedRow, clickedCol);
                    }
                });

                add(square);
            }
        }

        revalidate();
        repaint();
    }

    private void handleClick(int row, int col) {

        if (selectedRow == -1) {
            if (!pieces[row][col].isEmpty()) {
                selectedRow = row;
                selectedCol = col;
            }
        } else if (row == selectedRow && col == selectedCol) {
            selectedRow = -1;
            selectedCol = -1;
        } else {
            pieces[row][col] = pieces[selectedRow][selectedCol];
            pieces[selectedRow][selectedCol] = "";

            selectedRow = -1;
            selectedCol = -1;
        }

        drawBoard();
    }
}