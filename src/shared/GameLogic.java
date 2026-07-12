package shared;

/**
 * GameLogic
 * ---------
 * Pure game-rule class shared conceptually by both server and client.
 * It contains ONLY the logic to decide a winner between two moves.
 * Keeping this separate from networking code is a simple example
 * of "separation of concerns" - a good point to mention in interviews.
 */
public class GameLogic {

    /**
     * Decides the winner between two moves.
     *
     * @param move1 first player's move  (STONE / PAPER / SCISSORS)
     * @param move2 second player's move (STONE / PAPER / SCISSORS)
     * @return "PLAYER1" if move1 wins, "PLAYER2" if move2 wins, "DRAW" if tie
     */
    public static String decide(String move1, String move2) {

        // Same move -> it's a draw
        if (move1.equalsIgnoreCase(move2)) {
            return "DRAW";
        }

        // All winning combinations for move1 (Player 1's perspective)
        boolean player1Wins =
                (move1.equalsIgnoreCase("STONE") && move2.equalsIgnoreCase("SCISSORS")) ||
                (move1.equalsIgnoreCase("PAPER") && move2.equalsIgnoreCase("STONE")) ||
                (move1.equalsIgnoreCase("SCISSORS") && move2.equalsIgnoreCase("PAPER"));

        return player1Wins ? "PLAYER1" : "PLAYER2";
    }
}
