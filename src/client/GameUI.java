package client;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * GameUI
 * ------
 * The single Swing window for a player: move buttons, round result,
 * live scoreboard, and a chat box. This class owns all Swing components;
 * GameClient calls its public methods whenever server data arrives.
 */
public class GameUI extends JFrame {

    private GameClient client;

    // ---- Scoreboard state ----
    private int wins = 0;
    private int losses = 0;
    private int draws = 0;

    // ---- Swing components ----
    private JLabel statusLabel;
    private JLabel resultLabel;
    private JLabel scoreLabel;
    private JTextArea chatArea;
    private JTextField chatInput;
    private JButton stoneBtn, paperBtn, scissorsBtn;

    public GameUI() {
        setTitle("Online Stone Paper Scissors");
        setSize(480, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        buildTopPanel();
        buildCenterPanel();
        buildChatPanel();

        connectToServer();

        setVisible(true);
    }

    /** Top section: connection status + live scoreboard. */
    private void buildTopPanel() {
        JPanel topPanel = new JPanel(new GridLayout(2, 1));

        statusLabel = new JLabel("Connecting to server...", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));

        scoreLabel = new JLabel(getScoreText(), SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        topPanel.add(statusLabel);
        topPanel.add(scoreLabel);
        add(topPanel, BorderLayout.NORTH);
    }

    /** Center section: Stone/Paper/Scissors buttons + result display. */
    private void buildCenterPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        stoneBtn = new JButton("Stone");
        paperBtn = new JButton("Paper");
        scissorsBtn = new JButton("Scissors");

        stoneBtn.addActionListener(e -> playMove("STONE"));
        paperBtn.addActionListener(e -> playMove("PAPER"));
        scissorsBtn.addActionListener(e -> playMove("SCISSORS"));

        buttonPanel.add(stoneBtn);
        buttonPanel.add(paperBtn);
        buttonPanel.add(scissorsBtn);

        resultLabel = new JLabel("Make your move!", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 16));

        centerPanel.add(resultLabel, BorderLayout.CENTER);
        centerPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);
    }

    /** Bottom section: chat history + input field + send button. */
    private void buildChatPanel() {
        JPanel chatPanel = new JPanel(new BorderLayout(5, 5));
        chatPanel.setBorder(BorderFactory.createTitledBorder("Chat"));

        chatArea = new JTextArea(8, 30);
        chatArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(chatArea);

        chatInput = new JTextField();
        JButton sendBtn = new JButton("Send");

        ActionListener sendAction = e -> sendChatMessage();
        chatInput.addActionListener(sendAction);
        sendBtn.addActionListener(sendAction);

        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.add(chatInput, BorderLayout.CENTER);
        inputPanel.add(sendBtn, BorderLayout.EAST);

        chatPanel.add(scrollPane, BorderLayout.CENTER);
        chatPanel.add(inputPanel, BorderLayout.SOUTH);

        add(chatPanel, BorderLayout.SOUTH);
    }

    /** Asks for the server IP and opens the socket connection. */
    private void connectToServer() {
        String serverIp = JOptionPane.showInputDialog(this,
                "Enter Server IP Address:", "localhost");
        if (serverIp == null || serverIp.trim().isEmpty()) {
            serverIp = "localhost";
        }

        try {
            client = new GameClient(serverIp.trim(), 5000, this);
            setStatus("Connected. Waiting for opponent...");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not connect to server: " + e.getMessage());
            System.exit(0);
        }
    }

    /** Called when a move button is clicked. */
    private void playMove(String move) {
        client.sendMove(move);
        resultLabel.setText("You chose " + move + ". Waiting for opponent...");
        setButtonsEnabled(false);
    }

    /** Called when Send is clicked or Enter is pressed in the chat field. */
    private void sendChatMessage() {
        String msg = chatInput.getText().trim();
        if (!msg.isEmpty()) {
            client.sendChat(msg);
            appendChat("You: " + msg);
            chatInput.setText("");
        }
    }

    private void setButtonsEnabled(boolean enabled) {
        stoneBtn.setEnabled(enabled);
        paperBtn.setEnabled(enabled);
        scissorsBtn.setEnabled(enabled);
    }

    private String getScoreText() {
        return "Wins: " + wins + "    Losses: " + losses + "    Draws: " + draws;
    }

    // ---------------------------------------------------------------
    // Methods below are called by GameClient whenever the server sends data.
    // They all use invokeLater() because Swing components must only be
    // updated on the Event Dispatch Thread (EDT).
    // ---------------------------------------------------------------

    public void setPlayerName(String name) {
        SwingUtilities.invokeLater(() -> setTitle("Online Stone Paper Scissors - " + name));
    }

    public void setStatus(String status) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(status));
    }

    public void appendChat(String message) {
        SwingUtilities.invokeLater(() -> chatArea.append(message + "\n"));
    }

    public void showResult(String yourMove, String oppMove, String outcome) {
        SwingUtilities.invokeLater(() -> {
            String text = "You: " + yourMove + "   |   Opponent: " + oppMove;

            if (outcome.equals("WIN")) {
                wins++;
                text += "<br><b>You Win!</b>";
            } else if (outcome.equals("LOSE")) {
                losses++;
                text += "<br><b>You Lose!</b>";
            } else {
                draws++;
                text += "<br><b>It's a Draw!</b>";
            }

            resultLabel.setText("<html><center>" + text + "</center></html>");
            scoreLabel.setText(getScoreText());
            setStatus("Round over. Play again!");
            setButtonsEnabled(true); // allow the next round without reconnecting
        });
    }

    /** Application entry point for a client instance. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(GameUI::new);
    }
}
