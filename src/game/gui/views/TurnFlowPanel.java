package game.gui.views;

import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.text.*;
import javafx.util.Duration;

public class TurnFlowPanel extends VBox {

    private static final String BG_PANEL       = "#12132b";
    private static final String BORDER_NORMAL  = "#2a2b50";
    private static final String TEXT_PRIMARY   = "#f0f0f0";
    private static final String TEXT_DIM       = "#8888aa";
    private static final String ACCENT_LAUGHER = "#f1c40f";
    private static final String ACCENT_GLOW    = "#8e44ad";
    private static final String ACCENT_SCARER  = "#e74c3c";
    private static final String ACCENT_FREEZE  = "#00bcd4";
    private static final String ACCENT_DECK    = "#4caf50";

    private Label  turnLabel;
    private Label  currentPlayerLabel;
    private Label  opponentLabel;
    private Label  actionStatusLabel;
    private Label  diceResultLabel;
    private Label  deckCountLabel;
    private Button powerupButton;
    private Button rollButton;
    private VBox   freezeBanner;
    private String rollButtonDefaultText = "🎲  Roll Dice";

    public TurnFlowPanel() {
        super(10);
        setPadding(new Insets(14));
        setPrefWidth(240);
        setStyle(
            "-fx-background-color: " + BG_PANEL + ";" +
            "-fx-border-color: " + BORDER_NORMAL + ";" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 10;" +
            "-fx-background-radius: 10;"
        );

        getChildren().addAll(
            buildHeader(),
            sep(),
            buildPlayerSection(),
            sep(),
            buildActionStatusSection(),
            sep(),
            buildDiceSection(),
            sep(),
            buildButtonSection(),
            sep(),
            buildDeckSection(),
            buildFreezeBanner()
        );
    }

    private VBox buildHeader() {
        VBox box = new VBox(4);
        box.setAlignment(Pos.CENTER);

        Label title = new Label("TURN FLOW");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        title.setTextFill(Color.web(TEXT_DIM));

        turnLabel = new Label("Turn 1");
        turnLabel.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        turnLabel.setTextFill(Color.web(ACCENT_GLOW));
        turnLabel.setEffect(new DropShadow(10, Color.web(ACCENT_GLOW)));

        box.getChildren().addAll(title, turnLabel);
        return box;
    }

    private VBox buildPlayerSection() {
        VBox box = new VBox(6);

        currentPlayerLabel = new Label("Current: —");
        currentPlayerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        currentPlayerLabel.setTextFill(Color.web(ACCENT_LAUGHER));
        currentPlayerLabel.setWrapText(true);
        currentPlayerLabel.setMaxWidth(210);

        opponentLabel = new Label("Opponent: —");
        opponentLabel.setFont(Font.font("Arial", 12));
        opponentLabel.setTextFill(Color.web(TEXT_DIM));
        opponentLabel.setWrapText(true);
        opponentLabel.setMaxWidth(210);

        box.getChildren().addAll(currentPlayerLabel, opponentLabel);
        return box;
    }

    private VBox buildActionStatusSection() {
        VBox box = new VBox(5);

        Label header = new Label("— Current Action —");
        header.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        header.setTextFill(Color.web(TEXT_DIM));

        actionStatusLabel = new Label("Waiting to start…");
        actionStatusLabel.setFont(Font.font("Arial", 12));
        actionStatusLabel.setTextFill(Color.web(TEXT_PRIMARY));
        actionStatusLabel.setWrapText(true);
        actionStatusLabel.setMaxWidth(210);

        box.getChildren().addAll(header, actionStatusLabel);
        return box;
    }

    private VBox buildDiceSection() {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);

        Label header = new Label("— Dice Result —");
        header.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        header.setTextFill(Color.web(TEXT_DIM));

        diceResultLabel = new Label("🎲  —");
        diceResultLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        diceResultLabel.setTextFill(Color.web(TEXT_PRIMARY));
        diceResultLabel.setEffect(new DropShadow(8, Color.web(ACCENT_GLOW)));

        box.getChildren().addAll(header, diceResultLabel);
        return box;
    }

    private VBox buildButtonSection() {
        VBox box = new VBox(8);

        powerupButton = new Button("⚡  Activate Powerup");
        powerupButton.setMaxWidth(Double.MAX_VALUE);
        powerupButton.setPrefHeight(36);
        powerupButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-border-color: " + ACCENT_SCARER + ";" +
            "-fx-border-width: 1.5;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-text-fill: " + ACCENT_SCARER + ";" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;"
        );
        addHover(powerupButton);

        rollButton = new Button(rollButtonDefaultText);
        rollButton.setMaxWidth(Double.MAX_VALUE);
        rollButton.setPrefHeight(40);
        rollButton.setStyle(
            "-fx-background-color: " + ACCENT_GLOW + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
        );
        rollButton.setEffect(new DropShadow(10, Color.web(ACCENT_GLOW)));
        addHover(rollButton);

        box.getChildren().addAll(powerupButton, rollButton);
        return box;
    }

    private VBox buildDeckSection() {
        VBox box = new VBox(4);
        box.setAlignment(Pos.CENTER);

        Label header = new Label("— Card Deck —");
        header.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        header.setTextFill(Color.web(TEXT_DIM));

        deckCountLabel = new Label("🃏  Cards left: 25");
        deckCountLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        deckCountLabel.setTextFill(Color.web(ACCENT_DECK));

        box.getChildren().addAll(header, deckCountLabel);
        return box;
    }

    private VBox buildFreezeBanner() {
        freezeBanner = new VBox(4);
        freezeBanner.setAlignment(Pos.CENTER);
        freezeBanner.setPadding(new Insets(8));
        freezeBanner.setStyle(
            "-fx-background-color: #001a2e;" +
            "-fx-border-color: " + ACCENT_FREEZE + ";" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;"
        );

        Label icon = new Label("🧊");
        icon.setFont(Font.font(22));

        Label msg = new Label("FROZEN — Turn Skipped!");
        msg.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        msg.setTextFill(Color.web(ACCENT_FREEZE));
        msg.setWrapText(true);
        msg.setMaxWidth(200);

        freezeBanner.getChildren().addAll(icon, msg);
        freezeBanner.setVisible(false);
        freezeBanner.setManaged(false);
        return freezeBanner;
    }

    // ── Public update methods called by TurnFlowController ────────────────────

    public void setTurnNumber(int turn) {
        turnLabel.setText("Turn " + turn);
        ScaleTransition pop = new ScaleTransition(Duration.millis(150), turnLabel);
        pop.setFromX(1.3); pop.setToX(1.0);
        pop.setFromY(1.3); pop.setToY(1.0);
        pop.play();
    }

    public void setCurrentPlayer(String name, String role) {
        currentPlayerLabel.setText("▶ Current: " + name + " (" + role + ")");
        currentPlayerLabel.setTextFill(
            role.equals("SCARER") ? Color.web(ACCENT_SCARER) : Color.web(ACCENT_LAUGHER)
        );
    }

    public void setOpponent(String name, String role) {
        opponentLabel.setText("Opponent: " + name + " (" + role + ")");
    }

    public void setActionStatus(String message) {
        actionStatusLabel.setText(message);
        FadeTransition ft = new FadeTransition(Duration.millis(200), actionStatusLabel);
        ft.setFromValue(0.3);
        ft.setToValue(1.0);
        ft.play();
    }

    public void setDiceResult(int result) {
        diceResultLabel.setText(result == 0 ? "🎲  —" : "🎲  " + result);
        if (result > 0) {
            TranslateTransition shake = new TranslateTransition(Duration.millis(50), diceResultLabel);
            shake.setFromX(-6); shake.setToX(6);
            shake.setCycleCount(6); shake.setAutoReverse(true);
            shake.play();
        }
    }

    public void setDeckCount(int count) {
        deckCountLabel.setText("🃏  Cards left: " + count);
        deckCountLabel.setTextFill(count <= 5 ? Color.web(ACCENT_SCARER) : Color.web(ACCENT_DECK));
    }

    public void showFreezeSkip(String monsterName) {
        Label msg = (Label) freezeBanner.getChildren().get(1);
        msg.setText(monsterName + " is FROZEN!\nTurn skipped.");
        freezeBanner.setVisible(true);
        freezeBanner.setManaged(true);
        FadeTransition ft = new FadeTransition(Duration.millis(400), freezeBanner);
        ft.setFromValue(0.3); ft.setToValue(1.0);
        ft.setCycleCount(4); ft.setAutoReverse(true);
        ft.play();
    }

    public void hideFreezeSkip() {
        freezeBanner.setVisible(false);
        freezeBanner.setManaged(false);
    }

    /** When true: frozen monster's turn — only skip action is allowed. */
    public void setFreezeTurnMode(boolean active, String monsterName) {
        if (active) {
            showFreezeSkip(monsterName);
            powerupButton.setDisable(true);
            rollButton.setDisable(false);
            rollButton.setText("🧊  Skip Frozen Turn");
            rollButton.setStyle(
                "-fx-background-color: " + ACCENT_FREEZE + ";" +
                "-fx-text-fill: #001a2e;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
            );
            rollButton.setEffect(new DropShadow(10, Color.web(ACCENT_FREEZE)));
        } else {
            hideFreezeSkip();
            powerupButton.setDisable(false);
            rollButton.setText(rollButtonDefaultText);
            rollButton.setStyle(
                "-fx-background-color: " + ACCENT_GLOW + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
            );
            rollButton.setEffect(new DropShadow(10, Color.web(ACCENT_GLOW)));
        }
    }

    public void showError(String title, String message) {
        javafx.stage.Stage dialog = new javafx.stage.Stage();
        dialog.setTitle(title);
        dialog.setResizable(false);

        VBox root = new VBox(16);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(28, 36, 28, 36));
        root.setStyle("-fx-background-color: #12132b;");

        Label icon = new Label("⚠️");
        icon.setFont(Font.font(36));

        Label titleLbl = new Label(title);
        titleLbl.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        titleLbl.setTextFill(Color.web(ACCENT_SCARER));

        Label msgLbl = new Label(message);
        msgLbl.setFont(Font.font("Arial", 13));
        msgLbl.setTextFill(Color.web(TEXT_DIM));
        msgLbl.setWrapText(true);
        msgLbl.setMaxWidth(280);

        Button okBtn = new Button("OK");
        okBtn.setPrefWidth(100);
        okBtn.setStyle(
            "-fx-background-color: " + ACCENT_SCARER + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-cursor: hand;"
        );
        okBtn.setOnAction(e -> dialog.close());

        root.getChildren().addAll(icon, titleLbl, msgLbl, okBtn);
        javafx.scene.Scene scene = new javafx.scene.Scene(root, 360, 240);
        dialog.setScene(scene);
        dialog.show();
    }

    public Button getPowerupButton() { return powerupButton; }
    public Button getRollButton()    { return rollButton; }

    private Separator sep() {
        Separator s = new Separator();
        s.setStyle("-fx-background-color: " + BORDER_NORMAL + ";");
        return s;
    }

    private void addHover(Button btn) {
        btn.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(80), btn);
            st.setToX(1.04); st.setToY(1.04); st.play();
        });
        btn.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(80), btn);
            st.setToX(1.0); st.setToY(1.0); st.play();
        });
    }
}
