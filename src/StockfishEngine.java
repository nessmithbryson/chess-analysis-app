import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

public class StockfishEngine {

    private Process process;
    private BufferedReader reader;
    private BufferedWriter writer;

    // Starts Stockfish and initializes communication using the UCI protocol.
    public StockfishEngine() throws IOException {
        String enginePath = "engine/stockfish-windows-x86-64-universal.exe";

        ProcessBuilder builder = new ProcessBuilder(enginePath);
        builder.redirectErrorStream(true);

        process = builder.start();

        reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()));

        writer = new BufferedWriter(
                new OutputStreamWriter(process.getOutputStream()));

        sendCommand("uci");
        waitForResponse("uciok");

        sendCommand("isready");
        waitForResponse("readyok");
    }

    // Sends a command to Stockfish through the UCI protocol.
    private void sendCommand(String command) throws IOException {
        writer.write(command);
        writer.newLine();
        writer.flush();
    }

    // Reads Stockfish's output until the expected response is received.
    private void waitForResponse(String expected) throws IOException {
        String line;

        while ((line = reader.readLine()) != null) {
            if (line.equals(expected)) {
                return;
            }
        }

        throw new IOException("Stockfish did not respond with " + expected);
    }

    // Sends a chess position to Stockfish and retrieves its evaluation and best move.
    public AnalysisResult analyzePosition(String fen, int depth)
            throws IOException {

        sendCommand("position fen " + fen);
        sendCommand("go depth " + depth);

        String bestMove = "";
        String evaluation = "Unknown";
        String line;

        while ((line = reader.readLine()) != null) {

            if (line.startsWith("info") && line.contains("score")) {
                String[] parts = line.split(" ");

                for (int i = 0; i < parts.length - 1; i++) {

                    if (parts[i].equals("cp")) {
                        int centipawns = Integer.parseInt(parts[i + 1]);
                        evaluation = String.format("%.2f", centipawns / 100.0);
                    }

                    if (parts[i].equals("mate")) {
                        evaluation = "Mate in " + parts[i + 1];
                    }
                }
            }

            if (line.startsWith("bestmove")) {
                String[] parts = line.split(" ");
                bestMove = parts.length > 1 ? parts[1] : "";
                break;
            }
        }

        return new AnalysisResult(bestMove, evaluation);
    }

    // Sends the quit command and closes the communication streams.
    public void close() throws IOException {
        if (process != null && process.isAlive()) {
            sendCommand("quit");
            process.destroy();
        }

        if (reader != null) {
            reader.close();
        }

        if (writer != null) {
            writer.close();
        }
    }

    // Stores the best move and evaluation returned by Stockfish.
    public static class AnalysisResult {

        private final String bestMove;
        private final String evaluation;

        public AnalysisResult(String bestMove, String evaluation) {
            this.bestMove = bestMove;
            this.evaluation = evaluation;
        }

        public String getBestMove() {
            return bestMove;
        }

        public String getEvaluation() {
            return evaluation;
        }
    }
}