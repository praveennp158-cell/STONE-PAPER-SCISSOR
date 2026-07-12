package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import shared.GameLogic;

/**
 * ClientHandler
 * -------------
 * Represents the server-side connection to ONE player.
 * Implements Runnable so it can run its own read-loop on a dedicated thread.
 *
 * Protocol messages understood (received FROM client):
 *   MOVE:STONE / MOVE:PAPER / MOVE:SCISSORS  -> player's move for this round
 *   CHAT:<text>                              -> chat message to forward
 *
 * Protocol messages sent TO client:
 *   START:<playerName>                       -> tells client its assigned name
 *   INFO:<text>                               -> status/info message
 *   CHAT:<text>                               -> chat message from opponent
 *   RESULT:<yourMove>:<opponentMove>:<outcome> -> round result (WIN/LOSE/DRAW)
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final String playerName;
    private ClientHandler opponent;

    private final BufferedReader in;
    private final PrintWriter out;

    // Holds this player's move for the CURRENT round only. Reset after each round.
    private String currentMove = null;

    // Shared lock so both handler threads don't resolve the same round twice.
    private static final Object ROUND_LOCK = new Object();

    public ClientHandler(Socket socket, String playerName) throws IOException {
        this.socket = socket;
        this.playerName = playerName;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
    }

    public void setOpponent(ClientHandler opponent) {
        this.opponent = opponent;
    }

    public String getCurrentMove() {
        return currentMove;
    }

    public void clearMove() {
        currentMove = null;
    }

    /** Sends a raw protocol line to this player's client. */
    public void send(String message) {
        out.println(message);
    }

    @Override
    public void run() {
        try {
            // Let this client know its name and that the match is starting
            send("START:" + playerName);
            send("INFO:Both players connected. Choose Stone, Paper or Scissors!");

            String line;
            while ((line = in.readLine()) != null) {
                if (line.startsWith("MOVE:")) {
                    handleMove(line.substring("MOVE:".length()));
                } else if (line.startsWith("CHAT:")) {
                    handleChat(line.substring("CHAT:".length()));
                }
            }
        } catch (IOException e) {
            System.out.println(playerName + " disconnected: " + e.getMessage());
        } finally {
            closeConnection();
        }
    }

    /** Stores this player's move, then checks whether the round can be resolved. */
    private void handleMove(String move) {
        currentMove = move.trim().toUpperCase();
        send("INFO:Move received. Waiting for opponent...");

        // Only one thread should resolve a round, so we synchronize here.
        synchronized (ROUND_LOCK) {
            if (currentMove != null && opponent.getCurrentMove() != null) {
                resolveRound();
            }
        }
    }

    /** Called once both players have submitted a move for the current round. */
    private void resolveRound() {
        String myMove = this.currentMove;
        String oppMove = opponent.getCurrentMove();

        // GameLogic decides the winner treating "this" player as player1
        String winner = GameLogic.decide(myMove, oppMove);

        String myOutcome;
        String oppOutcome;

        if (winner.equals("DRAW")) {
            myOutcome = "DRAW";
            oppOutcome = "DRAW";
        } else if (winner.equals("PLAYER1")) {
            myOutcome = "WIN";
            oppOutcome = "LOSE";
        } else {
            myOutcome = "LOSE";
            oppOutcome = "WIN";
        }

        // Send each player a personalized result: RESULT:yourMove:opponentMove:outcome
        this.send("RESULT:" + myMove + ":" + oppMove + ":" + myOutcome);
        opponent.send("RESULT:" + oppMove + ":" + myMove + ":" + oppOutcome);

        // Reset moves so both players can play again without reconnecting
        this.clearMove();
        opponent.clearMove();
    }

    /** Forwards a chat message to the opponent only. */
    private void handleChat(String message) {
        if (opponent != null) {
            opponent.send("CHAT:" + playerName + ": " + message);
        }
    }

    private void closeConnection() {
        try {
            if (opponent != null) {
                opponent.send("INFO:Opponent has disconnected.");
            }
            socket.close();
        } catch (IOException e) {
            System.out.println("Error closing socket for " + playerName + ": " + e.getMessage());
        }
    }
}
