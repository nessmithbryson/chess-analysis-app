
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Set;

import io.github.wolfraam.chessgame.ChessGame;
import io.github.wolfraam.chessgame.board.Piece;
import io.github.wolfraam.chessgame.board.PieceType;
import io.github.wolfraam.chessgame.board.Side;
import io.github.wolfraam.chessgame.board.Square;
import io.github.wolfraam.chessgame.move.Move;
import io.github.wolfraam.chessgame.notation.NotationType;
import io.github.wolfraam.chessgame.result.ChessGameResultType;

public class ChessBoard extends JPanel {

    private final ChessGame game = new ChessGame();

    private int selectedRow = -1;
    private int selectedCol = -1;

    private final Color lightColor = new Color(240, 217, 181);
    private final Color darkColor = new Color(181, 136, 99);
    private final Color selectedColor = new Color(255, 215, 0);
    private final Color legalMoveColor = new Color(120, 190, 120);

    private JLabel statusLabel;
    private JLabel analysisLabel;
    private JButton analyzeButton;
    private JTextArea moveHistory;
    private JPanel squaresPanel;

    public ChessBoard() {
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new GridLayout(3, 1));

        statusLabel = new JLabel("White's turn", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));
        topPanel.add(statusLabel);

        analyzeButton = new JButton("Analyze Position");
        analyzeButton.addActionListener(e -> analyzePosition());
        topPanel.add(analyzeButton);

        analysisLabel = new JLabel("Click Analyze Position to analyze the current board",
                SwingConstants.CENTER);
        analysisLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        topPanel.add(analysisLabel);

        add(topPanel, BorderLayout.NORTH);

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

    private void analyzePosition() {
        analyzeButton.setEnabled(false);
        analysisLabel.setText("Analyzing position...");

        String fen = game.getFen();

        SwingWorker<StockfishEngine.AnalysisResult, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected StockfishEngine.AnalysisResult doInBackground()
                            throws Exception {

                        StockfishEngine engine = new StockfishEngine();

                        try {
                            return engine.analyzePosition(fen, 15);
                        } finally {
                            engine.close();
                        }
                    }

                    @Override
                    protected void done() {
                        analyzeButton.setEnabled(true);

                        try {
                            StockfishEngine.AnalysisResult result = get();

                            analysisLabel.setText(
                                    "Best move: " + result.getBestMove()
                                            + " | Evaluation: "
                                            + result.getEvaluation()
                            );

                        } catch (Exception ex) {
                            analysisLabel.setText("Analysis failed: "
                                    + ex.getMessage());
                            ex.printStackTrace();
                        }
                    }
                };

        worker.execute();
    }

    private void drawBoard() {
        squaresPanel.removeAll();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {

                JPanel squarePanel = new JPanel(new BorderLayout());

                if ((row + col) % 2 == 0) {
                    squarePanel.setBackground(lightColor);
                } else {
                    squarePanel.setBackground(darkColor);
                }

                if (row == selectedRow && col == selectedCol) {
                    squarePanel.setBorder(
                            BorderFactory.createLineBorder(selectedColor, 4));
                } else if (isLegalDestination(row, col)) {
                    squarePanel.setBorder(
                            BorderFactory.createLineBorder(legalMoveColor, 4));
                }

                String piece = getPieceAt(row, col);

                JLabel pieceLabel = new JLabel(piece, SwingConstants.CENTER);
                pieceLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 42));
                squarePanel.add(pieceLabel, BorderLayout.CENTER);

                int clickedRow = row;
                int clickedCol = col;

                squarePanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        handleClick(clickedRow, clickedCol);
                    }
                });

                squaresPanel.add(squarePanel);
            }
        }

        squaresPanel.revalidate();
        squaresPanel.repaint();
    }

    private String getPieceAt(int row, int col) {
        Square square = getLibrarySquare(row, col);
        Piece piece = game.getPiece(square);

        if (piece == null) {
            return "";
        }

        return getUnicodePiece(piece.fenCharacter);
    }

    private String getUnicodePiece(char fenCharacter) {
        switch (fenCharacter) {
            case 'K':
                return "♔";
            case 'Q':
                return "♕";
            case 'R':
                return "♖";
            case 'B':
                return "♗";
            case 'N':
                return "♘";
            case 'P':
                return "♙";
            case 'k':
                return "♚";
            case 'q':
                return "♛";
            case 'r':
                return "♜";
            case 'b':
                return "♝";
            case 'n':
                return "♞";
            case 'p':
                return "♟";
            default:
                return "";
        }
    }

    private Square getLibrarySquare(int row, int col) {
        return Square.fromName(getSquareName(row, col));
    }

    private String getSquareName(int row, int col) {
        char file = (char) ('a' + col);
        int rank = 8 - row;

        return "" + file + rank;
    }

    private boolean isLegalDestination(int row, int col) {
        if (selectedRow == -1) {
            return false;
        }

        Square selectedSquare = getLibrarySquare(selectedRow, selectedCol);
        Square targetSquare = getLibrarySquare(row, col);

        Set<Move> legalMoves = game.getLegalMoves(selectedSquare);

        for (Move move : legalMoves) {
            if (move.to.equals(targetSquare)) {
                return true;
            }
        }

        return false;
    }

    private void handleClick(int row, int col) {

        if (game.getGameResultType() != null) {
            return;
        }

        Square clickedSquare = getLibrarySquare(row, col);
        Piece clickedPiece = game.getPiece(clickedSquare);
        Side currentSide = game.getSideToMove();

        if (selectedRow == -1) {

            if (clickedPiece != null && clickedPiece.side == currentSide) {
                selectedRow = row;
                selectedCol = col;
            }

        } else {

            Square selectedSquare = getLibrarySquare(selectedRow, selectedCol);

            if (clickedPiece != null && clickedPiece.side == currentSide) {

                selectedRow = row;
                selectedCol = col;

            } else {

                Set<Move> legalMoves = game.getLegalMoves(selectedSquare);

                Move chosenMove = null;

                for (Move move : legalMoves) {
                    if (move.to.equals(clickedSquare)) {
                        chosenMove = move;
                        break;
                    }
                }

                if (chosenMove != null) {
                    makeMove(selectedSquare, clickedSquare, legalMoves);
                } else {
                    selectedRow = -1;
                    selectedCol = -1;
                }
            }
        }

        updateStatus();
        drawBoard();
    }

    private void makeMove(Square from, Square to, Set<Move> legalMoves) {

        Move chosenMove = null;

        for (Move move : legalMoves) {

            if (move.to.equals(to)) {

                if (move.promotion == null) {
                    chosenMove = move;
                    break;
                }
            }
        }

        if (chosenMove == null) {
            chosenMove = choosePromotionMove(to, legalMoves);
        }

        if (chosenMove == null) {
            return;
        }

        String notation = game.getNotation(NotationType.SAN, chosenMove);
        int moveNumber = game.getMoves().size();

        if (moveNumber % 2 == 0) {
            moveHistory.append((moveNumber / 2 + 1) + ". " + notation + " ");
        } else {
            moveHistory.append(notation + "\n");
        }

        game.playMove(chosenMove);

        selectedRow = -1;
        selectedCol = -1;

        moveHistory.setCaretPosition(moveHistory.getDocument().getLength());
    }

    private Move choosePromotionMove(Square to, Set<Move> legalMoves) {

        Move queenMove = null;
        Move rookMove = null;
        Move bishopMove = null;
        Move knightMove = null;

        for (Move move : legalMoves) {
            if (!move.to.equals(to) || move.promotion == null) {
                continue;
            }

            if (move.promotion == PieceType.QUEEN) {
                queenMove = move;
            } else if (move.promotion == PieceType.ROOK) {
                rookMove = move;
            } else if (move.promotion == PieceType.BISHOP) {
                bishopMove = move;
            } else if (move.promotion == PieceType.KNIGHT) {
                knightMove = move;
            }
        }

        if (queenMove == null) {
            return null;
        }

        String[] options = {"Queen", "Rook", "Bishop", "Knight"};

        int choice = JOptionPane.showOptionDialog(
                this,
                "Choose a promotion piece:",
                "Pawn Promotion",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == 0) {
            return queenMove;
        } else if (choice == 1) {
            return rookMove;
        } else if (choice == 2) {
            return bishopMove;
        } else if (choice == 3) {
            return knightMove;
        }

        return null;
    }

    private void updateStatus() {

        ChessGameResultType result = game.getGameResultType();

        if (result == ChessGameResultType.WHITE_WINS) {
            statusLabel.setText("Checkmate — White wins!");
            return;
        }

        if (result == ChessGameResultType.BLACK_WINS) {
            statusLabel.setText("Checkmate — Black wins!");
            return;
        }

        if (result == ChessGameResultType.DRAW) {

            String drawReason = "Draw";

            if (game.getGameResult() != null
                    && game.getGameResult().drawType != null) {

                drawReason = game.getGameResult().drawType
                        .toString()
                        .replace("_", " ")
                        .toLowerCase();
            }

            statusLabel.setText("Game drawn — " + drawReason);
            return;
        }

        String turn = game.getSideToMove() == Side.WHITE
                ? "White's turn"
                : "Black's turn";

        if (game.isKingAttacked()) {
            turn += " — CHECK!";
        }

        statusLabel.setText(turn);
    }
}
