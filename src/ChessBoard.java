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

    private final JLabel statusLabel = new JLabel("Select a piece to begin.");
    private final JTextArea moveHistory = new JTextArea();

    private JPanel squaresPanel;

    public ChessBoard() {
        setLayout(new BorderLayout(10, 10));

        JPanel boardArea = new JPanel(new BorderLayout());
        squaresPanel = new JPanel(new GridLayout(8, 8));
        squaresPanel.setPreferredSize(new Dimension(520, 520));

        JPanel rankLabels = new JPanel(new GridLayout(8, 1));
        for (int rank = 8; rank >= 1; rank--) {
            rankLabels.add(new JLabel(String.valueOf(rank), SwingConstants.CENTER));
        }

        JPanel fileLabels = new JPanel(new GridLayout(1, 8));
        for (char file = 'a'; file <= 'h'; file++) {
            fileLabels.add(new JLabel(String.valueOf(file), SwingConstants.CENTER));
        }

        boardArea.add(rankLabels, BorderLayout.WEST);
        boardArea.add(squaresPanel, BorderLayout.CENTER);
        boardArea.add(fileLabels, BorderLayout.SOUTH);

        moveHistory.setEditable(false);
        moveHistory.setFont(new Font("Monospaced", Font.PLAIN, 14));

        JScrollPane historyScroll = new JScrollPane(moveHistory);
        historyScroll.setPreferredSize(new Dimension(180, 520));

        add(statusLabel, BorderLayout.NORTH);
        add(boardArea, BorderLayout.CENTER);
        add(historyScroll, BorderLayout.EAST);

        drawBoard();
    }

    private void drawBoard() {
        squaresPanel.removeAll();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {

                JLabel square = new JLabel(pieces[row][col], SwingConstants.CENTER);

                if ((row + col) % 2 == 0) {
                    square.setBackground(lightSquare);
                } else {
                    square.setBackground(darkSquare);
                }

                square.setOpaque(true);
                square.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 42));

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

                squaresPanel.add(square);
            }
        }

        squaresPanel.revalidate();
        squaresPanel.repaint();
    }

    private void handleClick(int row, int col) {

        if (selectedRow == -1) {
            if (!pieces[row][col].isEmpty()) {
                selectedRow = row;
                selectedCol = col;
                statusLabel.setText("Selected " + pieces[row][col]
                        + " at " + getSquareName(row, col));
            } else {
                statusLabel.setText("Select a piece first.");
            }
        } else if (row == selectedRow && col == selectedCol) {
            selectedRow = -1;
            selectedCol = -1;
            statusLabel.setText("Selection cancelled.");
        } else if (!pieces[row][col].isEmpty()
                && isSameColor(pieces[selectedRow][selectedCol], pieces[row][col])) {

            selectedRow = row;
            selectedCol = col;
            statusLabel.setText("Selected " + pieces[row][col]
                    + " at " + getSquareName(row, col));

        } else if (isLegalMove(selectedRow, selectedCol, row, col)) {

            String movingPiece = pieces[selectedRow][selectedCol];
            String capturedPiece = pieces[row][col];

            String from = getSquareName(selectedRow, selectedCol);
            String to = getSquareName(row, col);

            pieces[row][col] = movingPiece;
            pieces[selectedRow][selectedCol] = "";

            String moveText = from + " -> " + to;

            if (!capturedPiece.isEmpty()) {
                moveText += " (capture)";
            }

            moveHistory.append(moveText + "\n");
            statusLabel.setText("Moved " + movingPiece + " from " + from + " to " + to);

            selectedRow = -1;
            selectedCol = -1;

        } else {
            statusLabel.setText("That is not a legal move for this piece.");
        }

        drawBoard();
    }

    private boolean isLegalMove(int fromRow, int fromCol, int toRow, int toCol) {

        String piece = pieces[fromRow][fromCol];
        String target = pieces[toRow][toCol];

        if (piece.isEmpty()) {
            return false;
        }

        if (!target.isEmpty() && isSameColor(piece, target)) {
            return false;
        }

        int rowChange = toRow - fromRow;
        int colChange = toCol - fromCol;

        switch (piece) {

            case "♙":
                return isWhitePawnMove(fromRow, fromCol, toRow, toCol);

            case "♟":
                return isBlackPawnMove(fromRow, fromCol, toRow, toCol);

            case "♖":
            case "♜":
                return (rowChange == 0 || colChange == 0)
                        && pathIsClear(fromRow, fromCol, toRow, toCol);

            case "♗":
            case "♝":
                return Math.abs(rowChange) == Math.abs(colChange)
                        && pathIsClear(fromRow, fromCol, toRow, toCol);

            case "♕":
            case "♛":
                return (rowChange == 0 || colChange == 0
                        || Math.abs(rowChange) == Math.abs(colChange))
                        && pathIsClear(fromRow, fromCol, toRow, toCol);

            case "♘":
            case "♞":
                return (Math.abs(rowChange) == 2 && Math.abs(colChange) == 1)
                        || (Math.abs(rowChange) == 1 && Math.abs(colChange) == 2);

            case "♔":
            case "♚":
                return Math.abs(rowChange) <= 1
                        && Math.abs(colChange) <= 1
                        && (rowChange != 0 || colChange != 0);

            default:
                return false;
        }
    }

    private boolean isWhitePawnMove(int fromRow, int fromCol, int toRow, int toCol) {

        int rowChange = toRow - fromRow;
        int colChange = toCol - fromCol;

        if (colChange == 0 && pieces[toRow][toCol].isEmpty()) {
            if (rowChange == -1) {
                return true;
            }

            if (fromRow == 6 && rowChange == -2
                    && pieces[fromRow - 1][fromCol].isEmpty()) {
                return true;
            }
        }

        if (rowChange == -1 && Math.abs(colChange) == 1
                && !pieces[toRow][toCol].isEmpty()
                && !isSameColor(pieces[fromRow][fromCol], pieces[toRow][toCol])) {
            return true;
        }

        return false;
    }

    private boolean isBlackPawnMove(int fromRow, int fromCol, int toRow, int toCol) {

        int rowChange = toRow - fromRow;
        int colChange = toCol - fromCol;

        if (colChange == 0 && pieces[toRow][toCol].isEmpty()) {
            if (rowChange == 1) {
                return true;
            }

            if (fromRow == 1 && rowChange == 2
                    && pieces[fromRow + 1][fromCol].isEmpty()) {
                return true;
            }
        }

        if (rowChange == 1 && Math.abs(colChange) == 1
                && !pieces[toRow][toCol].isEmpty()
                && !isSameColor(pieces[fromRow][fromCol], pieces[toRow][toCol])) {
            return true;
        }

        return false;
    }

    private boolean pathIsClear(int fromRow, int fromCol, int toRow, int toCol) {

        int rowStep = Integer.compare(toRow, fromRow);
        int colStep = Integer.compare(toCol, fromCol);

        int currentRow = fromRow + rowStep;
        int currentCol = fromCol + colStep;

        while (currentRow != toRow || currentCol != toCol) {

            if (!pieces[currentRow][currentCol].isEmpty()) {
                return false;
            }

            currentRow += rowStep;
            currentCol += colStep;
        }

        return true;
    }

    private boolean isSameColor(String piece1, String piece2) {
        return isWhitePiece(piece1) == isWhitePiece(piece2);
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