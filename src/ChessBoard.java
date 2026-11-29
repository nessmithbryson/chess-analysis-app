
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

    private boolean whiteTurn = true;

    private final Color lightColor = new Color(240, 217, 181);
    private final Color darkColor = new Color(181, 136, 99);
    private final Color selectedColor = new Color(255, 215, 0);

    private JLabel statusLabel;
    private JTextArea moveHistory;
    private JPanel squaresPanel;

    public ChessBoard() {
        setLayout(new BorderLayout());

        statusLabel = new JLabel("White's turn", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(statusLabel, BorderLayout.NORTH);

        squaresPanel = new JPanel(new GridLayout(8, 8));
        drawBoard();

        add(squaresPanel, BorderLayout.CENTER);

        moveHistory = new JTextArea();
        moveHistory.setEditable(false);
        moveHistory.setFont(new Font("Monospaced", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(moveHistory);
        scrollPane.setPreferredSize(new Dimension(180, 0));
        add(scrollPane, BorderLayout.EAST);
    }

    private void drawBoard() {
        squaresPanel.removeAll();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                JPanel square = new JPanel(new BorderLayout());

                if ((row + col) % 2 == 0) {
                    square.setBackground(lightColor);
                } else {
                    square.setBackground(darkColor);
                }

                if (row == selectedRow && col == selectedCol) {
                    square.setBorder(BorderFactory.createLineBorder(selectedColor, 4));
                }

                JLabel pieceLabel = new JLabel(pieces[row][col], SwingConstants.CENTER);
                pieceLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 42));
                square.add(pieceLabel, BorderLayout.CENTER);

                int clickedRow = row;
                int clickedCol = col;

                square.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        handleClick(clickedRow, clickedCol);
                    }
                });

                squaresPanel.add(square);
            }
        }

        squaresPanel.revalidate();
        squaresPanel.repaint();
    }

    private void handleClick(int row, int col) {

        // If no piece is currently selected
        if (selectedRow == -1) {

            // Only allow selecting a piece belonging to the current player
            if (!pieces[row][col].isEmpty()
                    && isWhitePiece(pieces[row][col]) == whiteTurn) {

                selectedRow = row;
                selectedCol = col;
            }

        } else {

            // Clicking another piece belonging to the current player selects it
            if (!pieces[row][col].isEmpty()
                    && isWhitePiece(pieces[row][col]) == whiteTurn) {

                selectedRow = row;
                selectedCol = col;

            } else if (isLegalMove(selectedRow, selectedCol, row, col)) {

                String piece = pieces[selectedRow][selectedCol];
                String capturedPiece = pieces[row][col];

                String move = getSquareName(selectedRow, selectedCol)
                        + " - " + getSquareName(row, col);

                if (!capturedPiece.isEmpty()) {
                    move += " (captured " + capturedPiece + ")";
                }

                pieces[row][col] = piece;
                pieces[selectedRow][selectedCol] = "";

                moveHistory.append(move + "\n");

                // Switch turns after a successful move
                whiteTurn = !whiteTurn;

                // Update the status to show whose turn it is
                statusLabel.setText(whiteTurn ? "White's turn" : "Black's turn");

                selectedRow = -1;
                selectedCol = -1;

            } else {

                // Invalid move: deselect the piece
                selectedRow = -1;
                selectedCol = -1;
            }
        }

        drawBoard();
    }

    private boolean isLegalMove(int startRow, int startCol, int endRow, int endCol) {

        String piece = pieces[startRow][startCol];

        if (piece.isEmpty()) {
            return false;
        }

        if (startRow == endRow && startCol == endCol) {
            return false;
        }

        if (!pieces[endRow][endCol].isEmpty()
                && isWhitePiece(piece) == isWhitePiece(pieces[endRow][endCol])) {
            return false;
        }

        switch (piece) {
            case "♙":
                return isWhitePawnMove(startRow, startCol, endRow, endCol);

            case "♟":
                return isBlackPawnMove(startRow, startCol, endRow, endCol);

            case "♖":
            case "♜":
                return (startRow == endRow || startCol == endCol)
                        && pathIsClear(startRow, startCol, endRow, endCol);

            case "♗":
            case "♝":
                return Math.abs(endRow - startRow) == Math.abs(endCol - startCol)
                        && pathIsClear(startRow, startCol, endRow, endCol);

            case "♕":
            case "♛":
                boolean straight = startRow == endRow || startCol == endCol;
                boolean diagonal = Math.abs(endRow - startRow)
                        == Math.abs(endCol - startCol);

                return (straight || diagonal)
                        && pathIsClear(startRow, startCol, endRow, endCol);

            case "♘":
            case "♞":
                int rowDifference = Math.abs(endRow - startRow);
                int colDifference = Math.abs(endCol - startCol);

                return (rowDifference == 2 && colDifference == 1)
                        || (rowDifference == 1 && colDifference == 2);

            case "♔":
            case "♚":
                return Math.abs(endRow - startRow) <= 1
                        && Math.abs(endCol - startCol) <= 1;

            default:
                return false;
        }
    }

    private boolean isWhitePawnMove(int startRow, int startCol, int endRow, int endCol) {

        // White pawns move upward
        if (startCol == endCol && pieces[endRow][endCol].isEmpty()) {

            // Move one square forward
            if (endRow == startRow - 1) {
                return true;
            }

            // Move two squares forward from starting position
            if (startRow == 6 && endRow == 4
                    && pieces[5][startCol].isEmpty()) {
                return true;
            }
        }

        // White pawn captures diagonally
        if (endRow == startRow - 1
                && Math.abs(endCol - startCol) == 1
                && !pieces[endRow][endCol].isEmpty()
                && !isWhitePiece(pieces[endRow][endCol])) {
            return true;
        }

        return false;
    }

    private boolean isBlackPawnMove(int startRow, int startCol, int endRow, int endCol) {

        // Black pawns move downward
        if (startCol == endCol && pieces[endRow][endCol].isEmpty()) {

            // Move one square forward
            if (endRow == startRow + 1) {
                return true;
            }

            // Move two squares forward from starting position
            if (startRow == 1 && endRow == 3
                    && pieces[2][startCol].isEmpty()) {
                return true;
            }
        }

        // Black pawn captures diagonally
        if (endRow == startRow + 1
                && Math.abs(endCol - startCol) == 1
                && !pieces[endRow][endCol].isEmpty()
                && isWhitePiece(pieces[endRow][endCol])) {
            return true;
        }

        return false;
    }

    private boolean pathIsClear(int startRow, int startCol, int endRow, int endCol) {

        int rowStep = Integer.compare(endRow, startRow);
        int colStep = Integer.compare(endCol, startCol);

        int currentRow = startRow + rowStep;
        int currentCol = startCol + colStep;

        while (currentRow != endRow || currentCol != endCol) {

            if (!pieces[currentRow][currentCol].isEmpty()) {
                return false;
            }

            currentRow += rowStep;
            currentCol += colStep;
        }

        return true;
    }

    private boolean isWhitePiece(String piece) {
        return "♙♖♘♗♕♔".contains(piece);
    }

    private String getSquareName(int row, int col) {
        char file = (char) ('a' + col);
        int rank = 8 - row;

        return "" + file + rank;
    }
}
