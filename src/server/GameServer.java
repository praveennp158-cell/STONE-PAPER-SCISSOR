package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * GameServer
 * ----------
 * Entry point for the server side of the application.
 *
 * Responsibilities:
 *  1. Open a TCP ServerSocket on a fixed port.
 *  2. Accept EXACTLY two client connections (Player 1 and Player 2).
 *  3. Wrap each connection in a ClientHandler and link them together
 *     as opponents so they can relay moves and chat messages.
 *  4. Start each ClientHandler on its own thread so both players
 *     can send/receive data at the same time (no thread pools needed
 *     for a simple 2-player game).
 */
public class GameServer {

    private static final int PORT = 5000;

    public static void main(String[] args) {
        System.out.println("=== Online Stone Paper Scissors - Server ===");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT);

            // ---- Wait for Player 1 ----
            System.out.println("Waiting for Player 1 to connect...");
            Socket socket1 = serverSocket.accept();
            System.out.println("Player 1 connected from " + socket1.getInetAddress());

            // ---- Wait for Player 2 ----
            System.out.println("Waiting for Player 2 to connect...");
            Socket socket2 = serverSocket.accept();
            System.out.println("Player 2 connected from " + socket2.getInetAddress());

            // Create a handler object for each player
            ClientHandler player1 = new ClientHandler(socket1, "Player1");
            ClientHandler player2 = new ClientHandler(socket2, "Player2");

            // Tell each handler who its opponent is, so moves/chat can be relayed
            player1.setOpponent(player2);
            player2.setOpponent(player1);

            // Run each player's read-loop on its own thread
            new Thread(player1).start();
            new Thread(player2).start();

            System.out.println("Both players connected. Game is live!");

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}
