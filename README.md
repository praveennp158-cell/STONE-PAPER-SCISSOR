# Online Stone Paper Scissors (Java Sockets + Swing)

A complete, beginner-friendly **two-player online Stone-Paper-Scissors game**
with a built-in chat box, written entirely in **Core Java** — no frameworks,
no build tools, no external libraries. Just `javac` and `java`.

---

## 1. Project Overview

This project demonstrates a classic **Client-Server architecture** using
**TCP sockets**. One machine runs the `GameServer`, and exactly two players
run the `GameClient` (Swing GUI) to connect to it. Players pick Stone, Paper,
or Scissors each round, see both choices and the result instantly, chat with
each other in real time, and keep playing round after round without ever
reconnecting.

It's intentionally kept small (~450 lines across 5 files) so a fresher can
open every file, understand it in a few minutes, and confidently explain it
in an HR / technical interview.

---

## 2. Features

- **Real-time two-player communication** using plain Java Sockets (TCP)
- **Integrated chat system** — send messages to your opponent instantly
- **Graphical User Interface** built with Java Swing (buttons, labels, chat box)
- **Live scoreboard** — tracks Wins, Losses, and Draws for each player
- **Replay without reconnecting** — after a round, just pick again
- **Modular code structure** — server, client, and shared logic are cleanly separated
- **Simple text-based protocol** — easy to read in a network log (`MOVE:STONE`, `CHAT:Hello`, `RESULT:...`)

---

## 3. Folder Structure

```
OnlineStonePaperScissors/          <-- Open this folder directly in VS Code
├── src/
│   ├── server/
│   │   ├── GameServer.java        (accepts exactly 2 players, starts their threads)
│   │   └── ClientHandler.java     (handles one player: moves, chat, round result)
│   ├── client/
│   │   ├── GameClient.java        (socket connection + protocol parsing)
│   │   └── GameUI.java            (Swing GUI: buttons, result, scoreboard, chat)
│   └── shared/
│       └── GameLogic.java         (pure win/lose/draw rules, used by the server)
└── README.md
```

---

## 4. The Communication Protocol

A simple line-based text protocol is used over the socket. Every message is
one line ending with `\n` (handled automatically by `println` / `readLine`).

| Message                                  | Direction         | Meaning                                   |
|-------------------------------------------|-------------------|--------------------------------------------|
| `START:Player1`                           | Server → Client   | Tells the client its assigned name         |
| `INFO:<text>`                             | Server → Client   | Status updates (e.g. "waiting...")         |
| `MOVE:STONE` / `PAPER` / `SCISSORS`       | Client → Server   | The player's move for the current round    |
| `CHAT:<message>`                          | Both directions   | Chat message (server relays it to opponent)|
| `RESULT:yourMove:opponentMove:outcome`    | Server → Client   | Round result; outcome is WIN / LOSE / DRAW |

Because the result message is **personalized per player**, both clients
correctly see themselves as the winner/loser without any extra logic on the
client side — all the decision-making happens once, on the server.

---

## 5. How to Compile and Run (in VS Code)

### Prerequisites
- Install the **Java Extension Pack** in VS Code (optional but recommended).
- Make sure the **JDK (Java 8+)** is installed: check with `java -version` and `javac -version` in a terminal.

### Step 1 — Open the project
Open the `OnlineStonePaperScissors` folder directly in VS Code
(File → Open Folder...).

### Step 2 — Open a terminal in VS Code
`Terminal → New Terminal` (this opens at the project root, `OnlineStonePaperScissors/`).

### Step 3 — Compile everything
```bash
cd src
javac shared/GameLogic.java server/GameServer.java server/ClientHandler.java client/GameClient.java client/GameUI.java -d ../out
```
This compiles all `.java` files into an `out/` folder, preserving the
`server`, `client`, and `shared` packages.

### Step 4 — Start the server
Open a terminal and run:
```bash
cd out
java server.GameServer
```
You should see:
```
=== Online Stone Paper Scissors - Server ===
Server started on port 5000
Waiting for Player 1 to connect...
```

### Step 5 — Start Player 1 (open a **second** VS Code terminal)
```bash
cd out
java client.GameUI
```
A dialog box will ask for the **Server IP Address** — type `localhost`
(if playing on the same machine) and press OK.

### Step 6 — Start Player 2 (open a **third** VS Code terminal)
```bash
cd out
java client.GameUI
```
Again enter `localhost` (or the server's actual IP address if playing across
two different computers on the same network).

### Step 7 — Play!
Once both clients are connected, the server terminal prints
`Both players connected. Game is live!`, and both Swing windows enable their
Stone / Paper / Scissors buttons. Pick a move, see the result, chat, and play
again — as many rounds as you like, with no reconnecting required.

> **Playing over a real network?** Replace `localhost` with the server
> machine's IP address (find it with `ipconfig` on Windows or `ifconfig` /
> `ip addr` on Mac/Linux), and make sure port `5000` is allowed through the
> firewall.

---

## 6. Example Gameplay

```
Player1's window:
  Status: Connected. Waiting for opponent...
  (Player 2 connects)
  Status: Both players connected. Choose Stone, Paper or Scissors!

Player1 clicks "Stone"      Player2 clicks "Scissors"

Player1's screen:                     Player2's screen:
  You: STONE | Opponent: SCISSORS       You: SCISSORS | Opponent: STONE
  You Win!                              You Lose!
  Wins: 1  Losses: 0  Draws: 0          Wins: 0  Losses: 1  Draws: 0

Chat box (both sides):
  Player1: gg, one more round?
  Player2: sure, go again!

(Both click their next move — no reconnect needed)
Player1: PAPER   Player2: PAPER  ->  It's a Draw!  (Draws: 1 for both)
```

---

## 7. Client-Server Architecture — Short Explanation

This project follows the classic **Client-Server model** over **TCP sockets**:

- The **Server** (`GameServer` + `ClientHandler`) is the single source of
  truth. It never has its own GUI — it just listens for connections,
  keeps track of both players' moves, decides the winner using `GameLogic`,
  and relays chat messages between the two clients.
- Each **Client** (`GameClient` + `GameUI`) only talks to the server —
  clients never talk to each other directly. This is why the server can
  safely relay chat and results: it's the middleman for every message.
- Communication happens over a **TCP socket**, which guarantees messages
  arrive in order and without corruption — ideal for a turn-based game
  where move order matters.
- Each connected client is handled on its **own thread** (`ClientHandler
  implements Runnable`) so both players can send/receive data at the same
  time, independently of each other.
- A simple **text-based protocol** (`MOVE:`, `CHAT:`, `RESULT:`, `INFO:`,
  `START:`) keeps the design easy to read, easy to debug (you could even
  test it manually with `telnet`), and easy to extend later.

---

## 8. Interview Questions & Answers

**Q1. Why did you use TCP sockets instead of UDP for this game?**
> TCP guarantees reliable, ordered delivery of data — every move and chat
> message arrives exactly once, in the order it was sent. For a turn-based
> game like this, losing or reordering a "MOVE" packet would break the game,
> so TCP's reliability is worth its slightly higher overhead compared to UDP.

**Q2. Why does each client run on a separate thread on the server?**
> Because `socket.getInputStream().read()` (via `BufferedReader.readLine()`)
> is a **blocking call** — it pauses the thread until data arrives. If both
> players shared one thread, the server could only listen to one player at a
> time. Giving each `ClientHandler` its own thread lets the server listen to
> both players simultaneously and relay messages instantly.

**Q3. How does the server decide the winner, and why is that logic on the
server instead of the client?**
> The `GameLogic.decide()` method compares both moves using simple `if`
> conditions (Stone beats Scissors, Paper beats Stone, Scissors beats Paper).
> This decision is made **only on the server** — never on the client — so
> that neither player can cheat by looking at their own client's code or
> tampering with the result. The server is the single, trusted authority.

**Q4. How does "Play Again" work without reconnecting to the server?**
> After the server resolves a round (`resolveRound()` in `ClientHandler`),
> it resets both players' stored `currentMove` back to `null`. The socket
> connection itself is never closed — only the in-memory move values are
> cleared. So the next time each player clicks a button, a fresh `MOVE:`
> message is sent and compared, without ever needing a new `Socket` or
> `ServerSocket.accept()` call.

---

## 9. Key Talking Points for HR / Non-Technical Interviewers

- **Real-time two-player communication** using Java Sockets (TCP)
- **Integrated chat system** so players can talk while playing
- **Graphical User Interface** built using Java Swing — no command-line game
- **Modular code structure** — server, client, and shared game rules are
  neatly separated into their own files/packages
- **Score tracking and replay** — the app remembers Wins/Losses/Draws and
  lets players keep playing round after round
- Built with **Core Java only** — proves solid fundamentals (OOP, sockets,
  threads, Swing) without leaning on frameworks
