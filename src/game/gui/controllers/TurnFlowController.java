package game.gui.controllers;

import game.engine.Board;
import game.engine.Game;
import game.engine.cards.Card;
import game.engine.cells.CardCell;
import game.engine.cells.Cell;
import game.engine.cells.ConveyorBelt;
import game.engine.cells.ContaminationSock;
import game.engine.cells.DoorCell;
import game.engine.exceptions.InvalidMoveException;
import game.engine.exceptions.OutOfEnergyException;
import game.engine.monsters.Dasher;
import game.engine.monsters.Monster;
import game.engine.monsters.MultiTasker;
import game.engine.Constants;
import game.gui.views.GameBoardView;
import game.gui.views.TurnFlowPanel;

public class TurnFlowController {

    private final Game          game;
    private final TurnFlowPanel panel;
    private final GameBoardView boardView;

    private int     turnNumber  = 1;
    private boolean powerupUsed = false;
    private boolean diceRolled  = false;
    private int lastRoll = 0;

    public TurnFlowController(Game game, TurnFlowPanel panel, GameBoardView boardView) {
        this.game      = game;
        this.panel     = panel;
        this.boardView = boardView;
        wireButtons();
        refreshAll();
    }

    private void wireButtons() {
        panel.getPowerupButton().setOnAction(e -> handlePowerup());
        panel.getRollButton().setOnAction(e    -> handleRoll());
    }

    // ── Powerup ────────────────────────────────────────────────────────────────
    private void handlePowerup() {
        Monster current = game.getCurrent();

        if (current.isFrozen()) {
            panel.setActionStatus("🧊 " + current.getName() + " is FROZEN — entire turn skipped!");
            return;
        }
        if (powerupUsed) {
            boardView.showInvalidAction("Powerup Already Used", "You already activated your powerup this turn!");
            panel.setActionStatus("⚡ Powerup already used this turn!");
            return;
        }
        if (diceRolled) {
            boardView.showInvalidAction("Too Late for Powerup", "You must activate your powerup BEFORE rolling the dice.");
            panel.setActionStatus("⚡ Must activate powerup BEFORE rolling!");
            return;
        }

        try {
            game.usePowerup();
            powerupUsed = true;
            panel.getPowerupButton().setDisable(true);

            Monster activated = game.getCurrent();
            String status = "⚡ " + activated.getName() + " activated powerup!";
            Monster foe = (activated == game.getPlayer()) ? game.getOpponent() : game.getPlayer();
            if (foe.isFrozen()) {
                status += " 🧊 " + foe.getName() + " is frozen next turn!";
            }
            panel.setActionStatus(status);
            refreshMonsterPanels();
            updateFreezeTurnUi();

        } catch (OutOfEnergyException ex) {
            boardView.showInvalidAction("Cannot Use Powerup", ex.getMessage());
            panel.setActionStatus("❌ Not enough energy for powerup.");
        }
    }

    // ── Dice roll ──────────────────────────────────────────────────────────────
    private void handleRoll() {
        if (diceRolled) {
            boardView.showInvalidAction("Already Rolled", "You have already rolled the dice this turn.");
            panel.setActionStatus("🎲 Already rolled this turn!");
            return;
        }

        Monster current = game.getCurrent();

        // ── Freeze: skip entire turn ───────────────────────────────────────────
        if (current.isFrozen()) {
            panel.setActionStatus("🧊 " + current.getName() + " is FROZEN — turn skipped!");
            panel.setDiceResult(0);
            panel.getRollButton().setDisable(true);
            panel.getPowerupButton().setDisable(true);

            boardView.flashCell(current.getPosition(), "#00bcd4");

            current.setFrozen(false);
            game.setCurrent(
                current == game.getPlayer() ? game.getOpponent() : game.getPlayer()
            );

            completeTurn(0);
            return;
        }

        // ── Normal roll ───────────────────────────────────────────────────────
        panel.setActionStatus("🎲 Rolling the dice…");
        panel.getRollButton().setDisable(true);
        panel.getPowerupButton().setDisable(true);

        int energyBefore    = current.getEnergy();
        int deckSizeBefore  = Board.getCards().size();
        
        // Clear last drawn card before this turn
        Board.clearLastDrawnCard();

        try {
            int lastRoll = game.playTurn();

            int posAfter    = current.getPosition();
            int energyAfter = current.getEnergy();

            // Derive dice roll (1-6)
         // lastRoll already set above

            panel.setDiceResult(lastRoll);
            boardView.showDiceRoll(lastRoll);

            // Build action status
            String cellDesc = describeCellAt(posAfter);
            panel.setActionStatus("🎲 " + lastRoll + " rolled! " + current.getName()
                + " → cell " + posAfter + " " + cellDesc);

            // Flash landed cell
            String flashColor = current.getRole().name().equals("SCARER") ? "#c0392b" : "#f1c40f";
            boardView.flashCell(posAfter, flashColor);

            // Energy change floating text
            int energyDelta = energyAfter - energyBefore;
            if (energyDelta != 0) {
                boolean shieldBlocked = !current.isShielded() && energyDelta == 0;
                boardView.showEnergyChange(posAfter, energyDelta, shieldBlocked);
            }

            // ── Card drawn? Show ACTUAL card popup ────────────────────────────
            Card drawnCard = Board.getLastDrawnCard();
            if (drawnCard != null) {
                boardView.showCardDrawn(drawnCard);
                panel.setActionStatus("🃏 " + drawnCard.getName() + " drawn! " + drawnCard.getDescription());
            }

            // Full board resync
            boardView.syncBoardFromEngine();
            
            diceRolled = true;
            completeTurn(lastRoll);

        } catch (InvalidMoveException ex) {
            boardView.showInvalidAction("Invalid Move", ex.getMessage());
            panel.setActionStatus("❌ " + ex.getMessage());
            panel.getRollButton().setDisable(false);
            if (!powerupUsed) panel.getPowerupButton().setDisable(false);
        }
    }
    
    private String describeCellAt(int pos) {
        if (game == null) return "";
        Cell[][] cells = game.getBoard().getBoardCells();
        int cols = Constants.BOARD_COLS;
        int row = pos / cols;
        int col = pos % cols;
        if (row % 2 == 1) col = cols - 1 - col;
        if (row >= cells.length || col >= cells[row].length) return "";
        Cell cell = cells[row][col];
        if (cell instanceof DoorCell) return "(Door)";
        if (cell instanceof CardCell) return "(Card Cell)";
        if (cell instanceof ConveyorBelt) return "(Conveyor Belt)";
        if (cell instanceof ContaminationSock) return "(Contamination Sock ☠)";
        if (cell instanceof game.engine.cells.MonsterCell) return "(Monster Cell)";
        return "";
    }

    // ── End of turn ────────────────────────────────────────────────────────────
    private void completeTurn(int roll) {
        turnNumber++;
        powerupUsed = false;
        diceRolled  = false;

        panel.getRollButton().setDisable(false);
        panel.getPowerupButton().setDisable(false);

        refreshAll();
        checkWin();
    }

    // ── Win check ──────────────────────────────────────────────────────────────
    private void checkWin() {
        Monster winner = game.getWinner();
        if (winner == null) return;

        Monster loser = (winner == game.getPlayer()) ? game.getOpponent() : game.getPlayer();

        String winReason  = "TOUCHDOWN at Cell 99! ⚡ " + winner.getEnergy() + " Energy!";
        String loseReason = "Better luck next time!";

        boardView.showGameOver(
            winner.getName(), winner.getRole().name(), winner.getClass().getSimpleName(), winner.getEnergy(),
            loser.getName(),  loser.getRole().name(),  loser.getClass().getSimpleName(),  loser.getEnergy(),
            winReason, loseReason
        );
    }

    // ── Refresh all UI ─────────────────────────────────────────────────────────
    public void refreshAll() {
        Monster current  = game.getCurrent();
        Monster opponent = (current == game.getPlayer()) ? game.getOpponent() : game.getPlayer();

        panel.setTurnNumber(turnNumber);
        panel.setCurrentPlayer(current.getName(),  current.getRole().name());
        panel.setOpponent(opponent.getName(),       opponent.getRole().name());
        panel.setDeckCount(Board.getCards().size());

        updateFreezeTurnUi();

        String turnHint = current.isFrozen()
            ? current.getName() + " — FROZEN (skip turn)"
            : current.getName() + " (" + current.getRole() + ")";
        boardView.updateTurnDisplay(turnNumber, turnHint);
        refreshMonsterPanels();
    }

    private void updateFreezeTurnUi() {
        Monster current = game.getCurrent();
        panel.setFreezeTurnMode(current.isFrozen(), current.getName());
    }

    public void refreshMonsterPanels() {
        Monster p1 = game.getPlayer();
        Monster p2 = game.getOpponent();

        boardView.updatePlayer1(
            p1.getName(), p1.getClass().getSimpleName(),
            p1.getOriginalRole().name(), p1.getRole().name(),
            p1.getEnergy(), p1.getPosition(),
            p1.isShielded(), p1.getConfusionTurns(),
            p1.isFrozen(), momentumTurns(p1), focusTurns(p1)
        );
        boardView.updatePlayer2(
            p2.getName(), p2.getClass().getSimpleName(),
            p2.getOriginalRole().name(), p2.getRole().name(),
            p2.getEnergy(), p2.getPosition(),
            p2.isShielded(), p2.getConfusionTurns(),
            p2.isFrozen(), momentumTurns(p2), focusTurns(p2)
        );
    }

    private int momentumTurns(Monster m) {
        if (m instanceof Dasher) return ((Dasher) m).getMomentumTurns();
        return 0;
    }

    private int focusTurns(Monster m) {
        if (m instanceof MultiTasker) return ((MultiTasker) m).getNormalSpeedTurns();
        return 0;
    }

    public int getTurnNumber() { return turnNumber; }
    public int getLastRoll()   { return lastRoll; }
}
