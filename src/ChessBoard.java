import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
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

    private ChessGame game = new ChessGame();

    private final List<Move> playedMoves = new ArrayList<>();
    private final List<String> playedNotations = new ArrayList<>();

    private int selectedRow = -1;
    private int selectedCol = -1;

    private int bestFromRow = -1;
    private int bestFromCol = -1;
    private int bestToRow = -1;
    private int bestToCol = -1;

    private int analysisVersion = 0;

    private final Color lightColor = new Color(240, 217, 181);
    private final Color darkColor = new Color(181, 136, 99);
    private final Color selectedColor = new Color(255, 215, 0);
    private final Color legalMoveColor = new Color(120, 190, 120);
    private final Color bestMoveColor = new Color(40, 190, 80);
    private final Color bestDestinationColor = new Color(145, 220, 145);

    private JLabel statusLabel;
    private JLabel analysisLabel;
    private JTextArea moveHistory;
    private JPanel squaresPanel;
    private EvaluationBar evaluationBar;
    private JButton backButton;

    // Initializes the chessboard, interface components, and starting analysis.
    public ChessBoard() {
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());

        statusLabel = new JLabel("White's turn", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));
        topPanel.add(statusLabel, BorderLayout.NORTH);

        analysisLabel = new JLabel("Stockfish is analyzing...", SwingConstants.CENTER);
        analysisLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        topPanel.add(analysisLabel, BorderLayout.CENTER);

        backButton = new JButton("Back");
        backButton.setEnabled(false);
        backButton.addActionListener(e -> undoLastMove());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(backButton);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        evaluationBar = new EvaluationBar();

        JPanel evaluationPanel = new JPanel(new BorderLayout(5, 0));
        evaluationPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JLabel whiteLabel = new JLabel("White");
        whiteLabel.setFont(new Font("Arial", Font.BOLD, 12));

        JLabel blackLabel = new JLabel("Black");
        blackLabel.setFont(new Font("Arial", Font.BOLD, 12));

        evaluationPanel.add(whiteLabel, BorderLayout.WEST);
        evaluationPanel.add(evaluationBar, BorderLayout.CENTER);
        evaluationPanel.add(blackLabel, BorderLayout.EAST);

        JPanel header = new JPanel(new BorderLayout());
        header.add(topPanel, BorderLayout.NORTH);
        header.add(evaluationPanel, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);

        squaresPanel = new JPanel(new GridLayout(8, 8));
        drawBoard();

        add(squaresPanel, BorderLayout.CENTER);

        moveHistory = new JTextArea();
        moveHistory.setEditable(false);
        moveHistory.setFont(new Font("Monospaced", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(moveHistory);
        scrollPane.setPreferredSize(new Dimension(180, 0));
        add(scrollPane, BorderLayout.EAST);

        SwingUtilities.invokeLater(this::analyzePosition);
    }

    // Runs Stockfish in the background and updates the best move and evaluation.
    private void analyzePosition() {
        int currentVersion = ++analysisVersion;
        String fen = game.getFen();

        clearBestMoveHighlight();

        analysisLabel.setText("Stockfish is analyzing...");
        drawBoard();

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
                        if (currentVersion != analysisVersion) {
                            return;
                        }

                        try {
                            StockfishEngine.AnalysisResult result = get();

                            String bestMove = result.getBestMove();
                            String evaluation = result.getEvaluation();

                            updateBestMoveHighlight(bestMove);

                            double whiteEvaluation =
                                    getWhiteEvaluation(evaluation, fen);

                            evaluationBar.setEvaluation(whiteEvaluation);

                            analysisLabel.setText(
                                    "Best move: " + bestMove
                                            + "     Evaluation: "
                                            + formatEvaluation(whiteEvaluation)
                            );

                            drawBoard();

                        } catch (Exception ex) {
                            analysisLabel.setText("Analysis failed: "
                                    + ex.getMessage());
                            ex.printStackTrace();
                        }
                    }
                };

        worker.execute();
    }

    // Formats the evaluation score to display two decimal places.
    private String formatEvaluation(double evaluation) {
        if (evaluation > 0) {
            return "+" + String.format("%.2f", evaluation);
        }

        return String.format("%.2f", evaluation);
    }

    // Converts Stockfish's recommended move into board coordinates for highlighting.
    private void updateBestMoveHighlight(String bestMove) {
        if (bestMove == null || bestMove.length() < 4
                || bestMove.equals("0000")) {
            return;
        }

        try {
            bestFromCol = bestMove.charAt(0) - 'a';
            bestFromRow = 8 - Character.getNumericValue(bestMove.charAt(1));

            bestToCol = bestMove.charAt(2) - 'a';
            bestToRow = 8 - Character.getNumericValue(bestMove.charAt(3));

            if (bestFromRow < 0 || bestFromRow > 7
                    || bestToRow < 0 || bestToRow > 7
                    || bestFromCol < 0 || bestFromCol > 7
                    || bestToCol < 0 || bestToCol > 7) {
                clearBestMoveHighlight();
            }

        } catch (Exception ex) {
            clearBestMoveHighlight();
        }
    }

    // Resets the coordinates used to highlight Stockfish's recommended move.
    private void clearBestMoveHighlight() {
        bestFromRow = -1;
        bestFromCol = -1;
        bestToRow = -1;
        bestToCol = -1;
    }

    // Converts Stockfish's score into White's perspective for the evaluation bar.
    private double getWhiteEvaluation(String evaluation, String fen) {
        try {
            double score;

            if (evaluation.startsWith("Mate in ")) {
                score = evaluation.substring(8).startsWith("-") ? -10 : 10;
            } else {
                score = Double.parseDouble(evaluation);
            }

            String[] fenParts = fen.split(" ");

            if (fenParts.length > 1 && fenParts[1].equals("b")) {
                score = -score;
            }

            return score;

        } catch (Exception ex) {
            return 0;
        }
    }

    // Rebuilds the board interface and displays pieces and move highlights.
    private void drawBoard() {
        squaresPanel.removeAll();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {

                final int currentRow = row;
                final int currentCol = col;

                boolean isBestFrom = row == bestFromRow && col == bestFromCol;
                boolean isBestTo = row == bestToRow && col == bestToCol;
                boolean isSelected = row == selectedRow && col == selectedCol;
                boolean isLegal = isLegalDestination(row, col);

                Color squareColor = (row + col) % 2 == 0
                        ? lightColor : darkColor;

                if (isBestTo) {
                    squareColor = bestDestinationColor;
                }

                JPanel squarePanel = new JPanel(new BorderLayout()) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);

                        Graphics2D g2 = (Graphics2D) g.create();

                        if (isSelected) {
                            g2.setColor(selectedColor);
                            g2.setStroke(new BasicStroke(4));
                            g2.drawRect(2, 2, getWidth() - 5, getHeight() - 5);

                        } else if (isBestFrom || isBestTo) {
                            g2.setColor(bestMoveColor);
                            g2.setStroke(new BasicStroke(5));
                            g2.drawRect(3, 3, getWidth() - 7, getHeight() - 7);

                        } else if (isLegal) {
                            g2.setColor(legalMoveColor);
                            g2.setStroke(new BasicStroke(4));
                            g2.drawRect(2, 2, getWidth() - 5, getHeight() - 5);
                        }

                        g2.dispose();
                    }
                };

                squarePanel.setBackground(squareColor);
                squarePanel.setOpaque(true);

                String piece = getPieceAt(row, col);

                JLabel pieceLabel = new JLabel(piece, SwingConstants.CENTER);
                pieceLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 42));
                pieceLabel.setForeground(Color.BLACK);
                pieceLabel.setOpaque(false);

                squarePanel.add(pieceLabel, BorderLayout.CENTER);

                squarePanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        handleClick(currentRow, currentCol);
                    }
                });

                squaresPanel.add(squarePanel);
            }
        }

        squaresPanel.revalidate();
        squaresPanel.repaint();
    }

    // Gets the chess piece on a board square and returns its Unicode symbol.
    private String getPieceAt(int row, int col) {
        Square square = getLibrarySquare(row, col);
        Piece piece = game.getPiece(square);

        if (piece == null) {
            return "";
        }

        return getUnicodePiece(piece.fenCharacter);
    }

    // Maps the chess library's piece characters to displayable Unicode symbols.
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

    // Converts the interface's row and column into the chess library's square.
    private Square getLibrarySquare(int row, int col) {
        return Square.fromName(getSquareName(row, col));
    }

    // Converts board coordinates into standard chess notation, such as e4.
    private String getSquareName(int row, int col) {
        char file = (char) ('a' + col);
        int rank = 8 - row;

        return "" + file + rank;
    }

    // Checks whether a destination square is legal for the currently selected piece.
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

    // Handles board clicks, piece selection, and attempts to make legal moves.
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

    // Records and executes a legal move, then refreshes the interface and analysis.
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

        playedMoves.add(chosenMove);
        playedNotations.add(notation);

        game.playMove(chosenMove);

        selectedRow = -1;
        selectedCol = -1;

        backButton.setEnabled(true);

        refreshMoveHistory();
        updateStatus();
        analyzePosition();
    }

    // Undoes the most recent move by rebuilding the game from the remaining moves.
    private void undoLastMove() {

        if (playedMoves.isEmpty()) {
            return;
        }

        playedMoves.remove(playedMoves.size() - 1);
        playedNotations.remove(playedNotations.size() - 1);

        game = new ChessGame();

        for (Move previousMove : playedMoves) {

            Set<Move> legalMoves = game.getLegalMoves(previousMove.from);

            Move matchingMove = null;

            for (Move legalMove : legalMoves) {
                if (legalMove.to.equals(previousMove.to)
                        && legalMove.promotion == previousMove.promotion) {
                    matchingMove = legalMove;
                    break;
                }
            }

            if (matchingMove == null) {
                JOptionPane.showMessageDialog(this,
                        "Could not restore the previous position.");
                return;
            }

            game.playMove(matchingMove);
        }

        selectedRow = -1;
        selectedCol = -1;

        backButton.setEnabled(!playedMoves.isEmpty());

        refreshMoveHistory();
        updateStatus();
        drawBoard();
        analyzePosition();
    }

    // Rebuilds the move history display using the recorded chess notation.
    private void refreshMoveHistory() {

        moveHistory.setText("");

        for (int i = 0; i < playedNotations.size(); i++) {

            if (i % 2 == 0) {
                moveHistory.append((i / 2 + 1) + ". "
                        + playedNotations.get(i) + " ");
            } else {
                moveHistory.append(playedNotations.get(i) + "\n");
            }
        }

        moveHistory.setCaretPosition(moveHistory.getDocument().getLength());
    }

    // Displays the promotion choices when a pawn reaches the opposite end of the board.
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

    // Updates the display for whose turn it is, check, checkmate, or a draw.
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

    // Draws the evaluation bar to show the current advantage for White or Black.
    private class EvaluationBar extends JPanel {

        private double evaluation;

        public EvaluationBar() {
            setPreferredSize(new Dimension(0, 22));
            setMinimumSize(new Dimension(100, 22));
        }

        // Updates the evaluation value and redraws the bar.
        public void setEvaluation(double evaluation) {
            this.evaluation = evaluation;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            int width = getWidth();
            int height = getHeight();

            double clampedEvaluation = Math.max(-10,
                    Math.min(10, evaluation));

            double whiteFraction =
                    1.0 / (1.0 + Math.exp(-clampedEvaluation / 2.0));

            int whiteWidth = (int) (width * whiteFraction);

            g.setColor(Color.BLACK);
            g.fillRect(0, 0, width, height);

            g.setColor(Color.WHITE);
            g.fillRect(0, 0, whiteWidth, height);

            g.setColor(Color.GRAY);
            g.drawRect(0, 0, width - 1, height - 1);
        }
    }
}