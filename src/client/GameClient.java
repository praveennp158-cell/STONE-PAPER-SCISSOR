package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * GameClient
 * ----------
 * Handles the network side of the client: connecting to the server,
 * sending moves/chat, and listening for incoming messages.
 * All UI updates are delegated to GameUI, keeping networking and
 * UI code cleanly separated (good "modular design" talking point).
 */
public class GameClient {

    private final PrintWriter out;
    private final GameUI ui;

    public GameClient(String serverAddress, int port, GameUI ui) throws IOException {
        this.ui = ui;

        Socket socket = new Socket(serverAddress, port);
        this.out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // Background thread that continuously listens for server messages,
        // so the UI never freezes while waiting for network data.
        Thread listenerThread = new Thread(() -> listenToServer(in));
        listenerThread.start();
    }

    /** Reads lines from the server forever and forwards each one for parsing. */
    private void listenToServer(BufferedReader in) {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                processServerMessage(line);
            }
        } catch (IOException e) {
            ui.appendChat("System: Disconnected from server.");
        }
    }

    /** Parses the simple text protocol and updates the UI accordingly. */
    private void processServerMessage(String message) {
        if (message.startsWith("START:")) {
            ui.setPlayerName(message.substring("START:".length()));

        } else if (message.startsWith("INFO:")) {
            ui.setStatus(message.substring("INFO:".length()));

        } else if (message.startsWith("CHAT:")) {
            ui.appendChat(message.substring("CHAT:".length()));

        } else if (message.startsWith("RESULT:")) {
            // Format: RESULT:yourMove:opponentMove:outcome
            String[] parts = message.substring("RESULT:".length()).split(":");
            String yourMove = parts[0];
            String oppMove = parts[1];
            String outcome = parts[2];
            ui.showResult(yourMove, oppMove, outcome);
        }
    }

    /** Sends the player's chosen move to the server. */
    public void sendMove(String move) {
        out.println("MOVE:" + move);
    }

    /** Sends a chat message to the server, which forwards it to the opponent. */
    public void sendChat(String message) {
        out.println("CHAT:" + message);
    }
}
