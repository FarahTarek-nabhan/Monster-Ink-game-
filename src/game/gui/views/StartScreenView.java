package game.gui.views;

import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * StartScreenView — Person 1
 *
 * Displays:
 *  - Animated title & splash screen
 *  - Side selection (SCARER / LAUGHER)
 *  - Game instructions modal
 *  - "Start Game" button that launches the GameSetupController
 *
 * Design: Dark haunted-carnival aesthetic.
 *   Deep midnight-navy bg, crimson/gold accents for SCARER,
 *   electric-yellow/teal accents for LAUGHER.
 *   Particle system (floating emojis/sparks), pulsing title glow.
 */
public class StartScreenView {

    // ── Palette ────────────────────────────────────────────────────────────────
    private static final String BG_DARK        = "#0b0c1a";
    private static final String BG_PANEL       = "#12132b";
    private static final String ACCENT_SCARER  = "#c0392b";   // deep red
    private static final String ACCENT_LAUGHER = "#f1c40f";   // gold-yellow
    private static final String ACCENT_GLOW    = "#8e44ad";   // purple glow
    private static final String TEXT_PRIMARY   = "#f0f0f0";
    private static final String TEXT_DIM       = "#8888aa";
    private static final String CARD_BG        = "#1a1b35";
    private static final String BORDER_SUBTLE  = "#2a2b50";

    // ── Fonts (loaded from CSS, fallback to system serifs) ─────────────────────
    // We rely on CSS @font-face for Creepster / Bangers; if absent, fall through.

    private final Stage stage;
    private String selectedSide = null;   // "SCARER" or "LAUGHER"

    // Particle timeline (kept as field so we can stop it if needed)
    private Timeline particleTimeline;

    public StartScreenView(Stage stage) {
        this.stage = stage;
    }

    // ── Public entry ───────────────────────────────────────────────────────────

    public void show() {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: " + BG_DARK + ";");

        // Layers (back → front)
        Pane particleLayer = buildParticleLayer();
        VBox contentLayer  = buildContentLayer();

        root.getChildren().addAll(particleLayer, contentLayer);

        Scene scene = new Scene(root, 1280, 800);
        scene.getStylesheets().add(getClass().getResource("/com/doordash/css/theme.css") != null
                ? getClass().getResource("/com/doordash/css/theme.css").toExternalForm()
                : "");

        stage.setScene(scene);

        // Entrance animation
        runEntranceAnimation(contentLayer);

        // 🎵 Start Monsters Inc. theme
        game.gui.audio.AudioManager.get().playTheme();
    }

    // ── Content layer ──────────────────────────────────────────────────────────

    private VBox buildContentLayer() {
        VBox vbox = new VBox(40);
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(new Insets(60, 80, 60, 80));

        vbox.getChildren().addAll(
                buildTitleBlock(),
                buildTagline(),
                buildSideSelectionBlock(),
                buildActionRow()
        );
        return vbox;
    }

    // ── Title block ────────────────────────────────────────────────────────────

    private VBox buildTitleBlock() {
        VBox block = new VBox(4);
        block.setAlignment(Pos.CENTER);

        // Main title
        Text title = new Text("DoorDasH");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 88));
        title.setFill(Color.web(TEXT_PRIMARY));
        title.setStyle("-fx-font-family: 'Georgia', serif;");

        // Glow effect
        DropShadow glow = new DropShadow(40, Color.web(ACCENT_GLOW));
        glow.setSpread(0.3);
        title.setEffect(glow);

        // Pulse animation
        ScaleTransition pulse = new ScaleTransition(Duration.seconds(2), title);
        pulse.setFromX(1.0); pulse.setToX(1.04);
        pulse.setFromY(1.0); pulse.setToY(1.04);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();

        // Subtitle
        Text subtitle = new Text("Scare  vs  Laugh  Touchdown");
        subtitle.setFont(Font.font("Georgia", FontWeight.NORMAL, 22));
        subtitle.setFill(Color.web(TEXT_DIM));

        // Separator line
        HBox sep = buildGlowSeparator();

        block.getChildren().addAll(title, subtitle, sep);
        return block;
    }

    private HBox buildGlowSeparator() {
        HBox sep = new HBox();
        sep.setAlignment(Pos.CENTER);

        Rectangle line = new Rectangle(500, 2);
        line.setFill(new LinearGradient(0,0,1,0,true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.TRANSPARENT),
                new Stop(0.3, Color.web(ACCENT_SCARER)),
                new Stop(0.5, Color.web(ACCENT_GLOW)),
                new Stop(0.7, Color.web(ACCENT_LAUGHER)),
                new Stop(1, Color.TRANSPARENT)));

        // Shimmer the line
        FadeTransition shimmer = new FadeTransition(Duration.seconds(1.5), line);
        shimmer.setFromValue(0.5); shimmer.setToValue(1.0);
        shimmer.setAutoReverse(true);
        shimmer.setCycleCount(Animation.INDEFINITE);
        shimmer.play();

        sep.getChildren().add(line);
        return sep;
    }

    private Text buildTagline() {
        Text tag = new Text("Choose your side. Roll the dice. Claim the hall.");
        tag.setFont(Font.font("Georgia", FontPosture.ITALIC, 16));
        tag.setFill(Color.web(TEXT_DIM));
        return tag;
    }

    // ── Side selection ─────────────────────────────────────────────────────────

    private HBox buildSideSelectionBlock() {
        HBox row = new HBox(40);
        row.setAlignment(Pos.CENTER);

        VBox scarerCard  = buildSideCard("SCARER",  "👻", ACCENT_SCARER,
                "Command fear.\nFreeze your foes with terror.\nDrain their energy.");
        VBox laugherCard = buildSideCard("LAUGHER", "😂", ACCENT_LAUGHER,
                "Spread laughter.\nConfuse enemies with joy.\nOutrun them all.");

        row.getChildren().addAll(scarerCard, laugherCard);
        return row;
    }

    private VBox buildSideCard(String side, String emoji, String accentHex, String desc) {
        VBox card = new VBox(16);
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(260);
        card.setPrefHeight(300);
        card.setPadding(new Insets(30, 24, 30, 24));
        card.setStyle(
                "-fx-background-color: " + CARD_BG + ";" +
                "-fx-border-color: " + BORDER_SUBTLE + ";" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 16;" +
                "-fx-background-radius: 16;"
        );

        // Emoji icon
        Text icon = new Text(emoji);
        icon.setFont(Font.font(52));

        ScaleTransition iconBounce = new ScaleTransition(Duration.seconds(1.4), icon);
        iconBounce.setFromY(1.0); iconBounce.setToY(0.88);
        iconBounce.setAutoReverse(true);
        iconBounce.setCycleCount(Animation.INDEFINITE);
        iconBounce.play();

        // Side name
        Text label = new Text(side);
        label.setFont(Font.font("Georgia", FontWeight.BOLD, 28));
        label.setFill(Color.web(accentHex));

        DropShadow labelGlow = new DropShadow(12, Color.web(accentHex));
        label.setEffect(labelGlow);

        // Description
        Text descText = new Text(desc);
        descText.setFont(Font.font("Georgia", 13));
        descText.setFill(Color.web(TEXT_DIM));
        descText.setTextAlignment(TextAlignment.CENTER);
        descText.setWrappingWidth(200);

        // Select button
        Button selectBtn = new Button("SELECT");
        selectBtn.getStyleClass().add("side-btn");
        styleSelectButton(selectBtn, accentHex);

        selectBtn.setOnAction(e -> handleSideSelection(side, accentHex, selectBtn));

        card.getChildren().addAll(icon, label, descText, selectBtn);

        // Hover lift
        card.setOnMouseEntered(e -> {
            TranslateTransition lift = new TranslateTransition(Duration.millis(180), card);
            lift.setToY(-8);
            lift.play();
            card.setStyle(card.getStyle().replace(BORDER_SUBTLE, accentHex));
        });
        card.setOnMouseExited(e -> {
            TranslateTransition drop = new TranslateTransition(Duration.millis(180), card);
            drop.setToY(0);
            drop.play();
            if (!side.equals(selectedSide)) {
                card.setStyle(card.getStyle().replace(accentHex, BORDER_SUBTLE));
            }
        });

        // Tag card with side name for selection reset
        card.setId("card_" + side);

        return card;
    }

    private void styleSelectButton(Button btn, String accentHex) {
        btn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-border-color: " + accentHex + ";" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;" +
                "-fx-text-fill: " + accentHex + ";" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 8 24 8 24;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(btn.getStyle()
                .replace("-fx-background-color: transparent;",
                         "-fx-background-color: " + accentHex + "33;")));
        btn.setOnMouseExited(e -> {
            if (!btn.getText().equals("✓ SELECTED")) {
                btn.setStyle(btn.getStyle()
                        .replace("-fx-background-color: " + accentHex + "33;",
                                 "-fx-background-color: transparent;"));
            }
        });
    }

    private void handleSideSelection(String side, String accentHex, Button btn) {
        selectedSide = side;

        // Reset all cards visually first
        // We'd need refs; simplest approach: re-style based on ID lookup via stage
        // For simplicity, we mark the clicked button as selected
        btn.setText("✓ SELECTED");
        btn.setStyle(
                "-fx-background-color: " + accentHex + ";" +
                "-fx-border-color: " + accentHex + ";" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;" +
                "-fx-text-fill: #0b0c1a;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 8 24 8 24;"
        );

        // Pulse confirm
        ScaleTransition pop = new ScaleTransition(Duration.millis(150), btn);
        pop.setFromX(1); pop.setToX(1.12);
        pop.setFromY(1); pop.setToY(1.12);
        pop.setAutoReverse(true);
        pop.setCycleCount(2);
        pop.play();
    }

    // ── Action row (Start + Instructions) ─────────────────────────────────────

    private HBox buildActionRow() {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER);

        Button startBtn        = buildStartButton();
        Button instructionsBtn = buildInstructionsButton();

        row.getChildren().addAll(instructionsBtn, startBtn);
        return row;
    }

    private Button buildStartButton() {
        Button btn = new Button("▶  START GAME");
        btn.setPrefWidth(220);
        btn.setPrefHeight(54);
        btn.setStyle(
                "-fx-background-color: linear-gradient(to right, " + ACCENT_SCARER + ", " + ACCENT_GLOW + ", " + ACCENT_LAUGHER + ");" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-cursor: hand;"
        );

        DropShadow btnGlow = new DropShadow(20, Color.web(ACCENT_GLOW));
        btn.setEffect(btnGlow);

        btn.setOnMouseEntered(e -> {
            ScaleTransition s = new ScaleTransition(Duration.millis(120), btn);
            s.setToX(1.05); s.setToY(1.05); s.play();
        });
        btn.setOnMouseExited(e -> {
            ScaleTransition s = new ScaleTransition(Duration.millis(120), btn);
            s.setToX(1.0); s.setToY(1.0); s.play();
        });

        btn.setOnAction(e -> handleStartGame());

        return btn;
    }

    private Button buildInstructionsButton() {
        Button btn = new Button("📖  HOW TO PLAY");
        btn.setPrefWidth(200);
        btn.setPrefHeight(54);
        btn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-border-color: " + TEXT_DIM + ";" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-text-fill: " + TEXT_DIM + ";" +
                "-fx-font-size: 15px;" +
                "-fx-cursor: hand;"
        );

        btn.setOnMouseEntered(e -> btn.setStyle(btn.getStyle()
                .replace("-fx-background-color: transparent;",
                         "-fx-background-color: #ffffff11;")));
        btn.setOnMouseExited(e -> btn.setStyle(btn.getStyle()
                .replace("-fx-background-color: #ffffff11;",
                         "-fx-background-color: transparent;")));

        btn.setOnAction(e -> showInstructionsDialog());
        return btn;
    }

    // ── Start game handler ─────────────────────────────────────────────────────

    private void handleStartGame() {
        if (selectedSide == null) {
            showErrorDialog("No Side Selected",
                    "Please choose a side — SCARER or LAUGHER — before starting the game.");
            return;
        }

        // Fade out and launch game board
        Scene scene = stage.getScene();
        FadeTransition fadeOut = new FadeTransition(Duration.millis(600), scene.getRoot());
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(e -> launchGameBoard());
        fadeOut.play();
    }

    private void launchGameBoard() {
        if (particleTimeline != null) particleTimeline.stop();
        GameBoardView boardView = new GameBoardView(stage, selectedSide, null);
        boardView.show();
    }

    // ── Instructions dialog ────────────────────────────────────────────────────

    private void showInstructionsDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("How to Play — DoorDasH");
        dialog.initOwner(stage);

        ScrollPane scroll = new ScrollPane(buildInstructionsContent());
        scroll.setStyle("-fx-background: " + BG_DARK + "; -fx-background-color: " + BG_DARK + ";");
        scroll.setFitToWidth(true);
        scroll.setPrefSize(680, 560);

        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: " + BG_DARK + ";");

        // Header bar
        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20, 24, 20, 24));
        header.setStyle("-fx-background-color: " + BG_PANEL + ";");

        Text titleText = new Text("📖  How to Play");
        titleText.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        titleText.setFill(Color.web(TEXT_PRIMARY));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: " + TEXT_DIM + ";" +
                "-fx-font-size: 18px; -fx-cursor: hand; -fx-border-color: transparent;");
        closeBtn.setOnAction(e -> dialog.close());

        header.getChildren().addAll(titleText, spacer, closeBtn);
        root.getChildren().addAll(header, scroll);

        Scene dialogScene = new Scene(root, 680, 620);
        dialog.setScene(dialogScene);

        // Slide in
        root.setTranslateY(40);
        root.setOpacity(0);
        TranslateTransition slide = new TranslateTransition(Duration.millis(300), root);
        slide.setToY(0);
        FadeTransition fade = new FadeTransition(Duration.millis(300), root);
        fade.setToValue(1);
        ParallelTransition pt = new ParallelTransition(slide, fade);
        dialog.setOnShown(e -> pt.play());

        dialog.show();
    }

    private VBox buildInstructionsContent() {
        VBox box = new VBox(24);
        box.setPadding(new Insets(28, 32, 32, 32));
        box.setStyle("-fx-background-color: " + BG_DARK + ";");

        box.getChildren().addAll(
                instrSection("🎯 Objective",
                        "Race your monster from Cell 0 to Cell 99. Be the first to reach or exceed " +
                        "Cell 99 — OR be the last monster standing with energy above zero."),
                instrSection("🎲 Taking a Turn",
                        "1. Optionally activate your Power-Up before rolling.\n" +
                        "2. Roll the dice — your monster moves forward by the rolled amount.\n" +
                        "3. Land on a cell and trigger its effect automatically.\n" +
                        "4. Your turn ends; the other player goes."),
                instrSection("🗺️ Cell Types",
                        "• Normal Cell — nothing happens.\n" +
                        "• SCARER Door — Scarers activate it; Laughers take damage.\n" +
                        "• LAUGHER Door — Laughers activate it; Scarers take damage.\n" +
                        "• Monster Cell — a stationed monster may attack or interact.\n" +
                        "• Card Cell — draw a card for a random effect.\n" +
                        "• Conveyor Belt — moves you forward or backward extra steps.\n" +
                        "• Contamination Sock — triggers a status effect (Freeze, Confusion, etc.)."),
                instrSection("🃏 Cards",
                        "Each Card Cell has one of 25 shuffled cards. Effects range from " +
                        "Swapping positions, Starting over, gaining/losing energy, and more. " +
                        "The card's name and effect are always shown when drawn."),
                instrSection("⚡ Status Effects",
                        "• Shield — blocks the next energy loss.\n" +
                        "• Freeze — skip your next turn (clearly indicated).\n" +
                        "• Confusion — your monster's Role is temporarily swapped.\n" +
                        "• Momentum Rush — bonus movement for N turns.\n" +
                        "• Focus Mode — improved dice rolls for N turns."),
                instrSection("🏆 Winning",
                        "The game ends when a monster reaches or passes Cell 99, OR when " +
                        "a monster's energy drops to zero. The surviving / first-to-finish " +
                        "monster wins. The winner's name, role, and final energies are displayed.")
        );
        return box;
    }

    private VBox instrSection(String heading, String body) {
        VBox sec = new VBox(8);

        Text h = new Text(heading);
        h.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        h.setFill(Color.web(ACCENT_LAUGHER));

        Text b = new Text(body);
        b.setFont(Font.font("Georgia", 14));
        b.setFill(Color.web(TEXT_DIM));
        b.setWrappingWidth(580);
        b.setLineSpacing(3);

        Rectangle divider = new Rectangle(100, 1);
        divider.setFill(Color.web(BORDER_SUBTLE));

        sec.getChildren().addAll(h, b, divider);
        return sec;
    }

    // ── Error dialog ───────────────────────────────────────────────────────────

    /**
     * Shows a non-terminating error/info popup.
     * Closing this popup does NOT stop the game (requirement).
     */
    private void showErrorDialog(String title, String message) {
        Stage dialog = new Stage();
        dialog.setTitle(title);
        dialog.initOwner(stage);
        dialog.setResizable(false);

        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(32, 40, 32, 40));
        root.setStyle("-fx-background-color: " + BG_PANEL + ";");

        Text icon = new Text("⚠️");
        icon.setFont(Font.font(40));

        Text titleText = new Text(title);
        titleText.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        titleText.setFill(Color.web(ACCENT_SCARER));

        Text msgText = new Text(message);
        msgText.setFont(Font.font("Georgia", 14));
        msgText.setFill(Color.web(TEXT_DIM));
        msgText.setWrappingWidth(320);
        msgText.setTextAlignment(TextAlignment.CENTER);

        Button ok = new Button("OK, Got It");
        ok.setStyle(
                "-fx-background-color: " + ACCENT_SCARER + ";" +
                "-fx-text-fill: white; -fx-font-weight: bold;" +
                "-fx-border-radius: 8; -fx-background-radius: 8;" +
                "-fx-cursor: hand; -fx-padding: 8 32 8 32;");
        ok.setOnAction(e -> dialog.close());

        root.getChildren().addAll(icon, titleText, msgText, ok);

        Scene s = new Scene(root, 400, 260);
        dialog.setScene(s);

        // Shake animation on open
        TranslateTransition shake = new TranslateTransition(Duration.millis(60), root);
        shake.setFromX(-8); shake.setToX(8);
        shake.setCycleCount(6); shake.setAutoReverse(true);
        dialog.setOnShown(e -> shake.play());

        dialog.show();
    }

    // ── Particle layer ─────────────────────────────────────────────────────────

    private Pane buildParticleLayer() {
        Pane layer = new Pane();
        layer.setMouseTransparent(true);
        layer.setPrefSize(1280, 800);

        String[] particles = {"👻","😂","⚡","🎃","✨","💀","🃏","🎲","🌀","⭐"};

        particleTimeline = new Timeline();

        for (int i = 0; i < 18; i++) {
            final int idx = i;
            KeyFrame kf = new KeyFrame(Duration.millis(i * 320), e -> {
                Text p = new Text(particles[idx % particles.length]);
                p.setFont(Font.font(16 + (idx % 3) * 6));
                p.setOpacity(0.18 + (idx % 4) * 0.05);

                double startX = Math.random() * 1240;
                double startY = 820;
                p.setTranslateX(startX);
                p.setTranslateY(startY);

                layer.getChildren().add(p);

                // Float up and fade
                TranslateTransition floatUp = new TranslateTransition(
                        Duration.seconds(6 + Math.random() * 5), p);
                floatUp.setToY(-60);
                floatUp.setByX((Math.random() - 0.5) * 140);

                FadeTransition fade = new FadeTransition(
                        Duration.seconds(6 + Math.random() * 5), p);
                fade.setFromValue(p.getOpacity());
                fade.setToValue(0);

                ParallelTransition anim = new ParallelTransition(floatUp, fade);
                anim.setOnFinished(ev -> layer.getChildren().remove(p));
                anim.play();
            });
            particleTimeline.getKeyFrames().add(kf);
        }

        particleTimeline.setCycleCount(Animation.INDEFINITE);
        particleTimeline.play();

        return layer;
    }

    // ── Entrance animation ─────────────────────────────────────────────────────

    private void runEntranceAnimation(VBox content) {
        content.setOpacity(0);
        content.setTranslateY(30);

        FadeTransition fade = new FadeTransition(Duration.millis(900), content);
        fade.setFromValue(0); fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(900), content);
        slide.setFromY(30); slide.setToY(0);

        ParallelTransition pt = new ParallelTransition(fade, slide);
        pt.setDelay(Duration.millis(200));
        pt.play();
    }
}
