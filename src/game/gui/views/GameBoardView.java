package game.gui.views;

import game.engine.Board;
import game.engine.Constants;
import game.engine.Game;
import game.engine.Role;
import game.engine.cards.Card;
import game.engine.cells.CardCell;
import game.engine.cells.Cell;
import game.engine.cells.ContaminationSock;
import game.engine.cells.ConveyorBelt;
import game.engine.cells.DoorCell;
import game.engine.cells.MonsterCell;
import game.engine.cells.TransportCell;
import game.engine.monsters.Monster;
import game.gui.controllers.TurnFlowController;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.image.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import game.gui.audio.AudioManager;

public class GameBoardView {

    // ── Palette ────────────────────────────────────────────────────────────────
    private static final String BG_DARK        = "#0b0c1a";
    private static final String BG_PANEL       = "#12132b";
    private static final String CELL_NORMAL    = "#1c1d38";
    private static final String CELL_SCARER    = "#3d0a0a";
    private static final String CELL_LAUGHER   = "#3d2f00";
    private static final String CELL_MONSTER   = "#2a0a3d";
    private static final String CELL_CARD      = "#0a2e3d";
    private static final String CELL_CONVEYOR  = "#0a1a3d";
    private static final String CELL_CONTAM    = "#0a3d15";
    private static final String BORDER_NORMAL  = "#2a2b50";
    private static final String BORDER_SCARER  = "#c0392b";
    private static final String BORDER_LAUGHER = "#f1c40f";
    private static final String BORDER_MONSTER = "#8e44ad";
    private static final String BORDER_CARD    = "#00bcd4";
    private static final String BORDER_CONVEYOR= "#2196f3";
    private static final String BORDER_CONTAM  = "#4caf50";
    private static final String TEXT_PRIMARY   = "#f0f0f0";
    private static final String TEXT_DIM       = "#8888aa";
    private static final String ACCENT_SCARER  = "#e74c3c";
    private static final String ACCENT_LAUGHER = "#f1c40f";
    private static final String ACCENT_GLOW    = "#8e44ad";

    // Cell size
    private static final double CELL_W   = 62;
    private static final double CELL_H   = 58;
    private static final double CELL_GAP = 3;

    public enum CellType {
        NORMAL, SCARER_DOOR, LAUGHER_DOOR, MONSTER_CELL,
        CARD_CELL, CONVEYOR_BELT, CONTAMINATION
    }

    // ── Fields ─────────────────────────────────────────────────────────────────
    private final Stage   stage;
    private final String  playerSide;
    private final StackPane[] cellPanes = new StackPane[100];

    private Game game;
    private Label turnLabel;
    private Label currentPlayerLabel;
    private BorderPane rootPane;
    private StackPane  sceneRoot;
    private MonsterPanel monsterPanelPlayer;
    private MonsterPanel monsterPanelOpponent;
    private TurnFlowController turnFlowController;

    // ── Constructor ────────────────────────────────────────────────────────────
    public GameBoardView(Stage stage, String playerSide, Object gameEngine) {
        this.stage      = stage;
        this.playerSide = playerSide;
       
    }

    // ── show() ─────────────────────────────────────────────────────────────────
    public void show() {
        try {
            game = new Game(Role.valueOf(playerSide));
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        boolean isScarer = playerSide.equals("SCARER");
        monsterPanelPlayer   = new MonsterPanel("YOU", isScarer);
        monsterPanelOpponent = new MonsterPanel("OPPONENT", !isScarer);

        rootPane = new BorderPane();
        rootPane.setStyle("-fx-background-color: " + BG_DARK + ";");
        rootPane.setTop(buildTopBar());
        rootPane.setLeft(buildLeftPanel());
        rootPane.setCenter(buildBoardArea());
        rootPane.setRight(buildRightPanel());

        // ADDED: Set the Legend to the bottom of the BorderPane
        rootPane.setBottom(createColorLegend());

        sceneRoot = new StackPane(rootPane);
        Scene scene = new Scene(sceneRoot, 1280, 800);
        
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.W) {
                Monster current = game.getCurrent();
                current.setPosition(99);
                syncBoardFromEngine();
                refreshMonsterPanels();
                Monster winner = game.getWinner();
                if (winner != null) {
                    Monster loser = (winner == game.getPlayer()) ? game.getOpponent() : game.getPlayer();
                    showGameOver(
                        winner.getName(), winner.getRole().name(), winner.getClass().getSimpleName(), winner.getEnergy(),
                        loser.getName(),  loser.getRole().name(),  loser.getClass().getSimpleName(),  loser.getEnergy(),
                        "TOUCHDOWN! 🎉", "Defeated"
                    );
                }
            } else if (event.getCode() == KeyCode.E) {
                Monster current = game.getCurrent();
                current.setEnergy(current.getEnergy() + 500);
                syncBoardFromEngine();
                refreshMonsterPanels();
                showEnergyChange(current.getPosition(), 500, false);
            }
        });
        
        stage.setScene(scene);
        stage.show();

        // 🎵 Start/resume Monsters Inc. theme
        AudioManager.get().playTheme();

        syncBoardFromEngine();
        refreshMonsterPanels();
    }

    /**
     * Creates a visual legend matching the game theme.
     */
    private HBox createColorLegend() {
        HBox legend = new HBox(25);
        legend.setAlignment(Pos.CENTER);
        legend.setPadding(new Insets(15));
        // Uses BG_DARK and a subtle top border for separation
        legend.setStyle("-fx-background-color: #0b0c1a; -fx-border-color: #2a2b50; -fx-border-width: 1 0 0 0;");

        legend.getChildren().addAll(
            createLegendItem("#5B4FCF", "Scarer Door"),
            createLegendItem("#F1C40F", "Laugher Door"),
            createLegendItem("#E74C3C", "Card Cell"),
            createLegendItem("#00BCD4", "Conveyor Belt"),
            createLegendItem("#FF9800", "Contamination Sock")
        );

        return legend;
    }

    private HBox createLegendItem(String color, String text) {
        HBox item = new HBox(8);
        item.setAlignment(Pos.CENTER);

        Region colorBox = new Region();
        colorBox.setPrefSize(14, 14);
        colorBox.setStyle("-fx-background-color: " + color + "; -fx-border-color: rgba(255,255,255,0.2); -fx-border-radius: 3; -fx-background-radius: 3;");

        Label label = new Label(text);
        label.setStyle("-fx-text-fill: #8888aa; -fx-font-size: 12px; -fx-font-weight: bold;");

        item.getChildren().addAll(colorBox, label);
        return item;
    }
    // ── Top bar ────────────────────────────────────────────────────────────────
    private HBox buildTopBar() {
        HBox bar = new HBox(24);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 24, 10, 20));
        bar.setStyle(
            "-fx-background-color: " + BG_PANEL + ";" +
            "-fx-border-color: transparent transparent " + BORDER_NORMAL + " transparent;" +
            "-fx-border-width: 0 0 1 0;");

        Text title = new Text("👁 DoorDasH");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setFill(Color.web(TEXT_PRIMARY));
        title.setEffect(new DropShadow(10, Color.web(ACCENT_GLOW)));

        Label mu = new Label("Monsters University Arena");
        mu.setFont(Font.font("Georgia", 11));
        mu.setTextFill(Color.web(TEXT_DIM));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        turnLabel = new Label("Turn 1");
        turnLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        turnLabel.setTextFill(Color.web(TEXT_DIM));

        currentPlayerLabel = new Label("Current: " + playerSide);
        currentPlayerLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        currentPlayerLabel.setTextFill(Color.web(ACCENT_LAUGHER));
        
        // Cheat hint
        Label cheatHint = new Label("[W]=Cell99  [E]=+500⚡");
        cheatHint.setFont(Font.font("Georgia", 10));
        cheatHint.setTextFill(Color.web("#555577"));

        // 🔊 Volume slider
        Label volIcon = new Label("🔊");
        volIcon.setFont(Font.font(13));
        javafx.scene.control.Slider volSlider = new javafx.scene.control.Slider(0, 1, AudioManager.get().getVolume());
        volSlider.setPrefWidth(80);
        volSlider.setStyle("-fx-control-inner-background: #1a1b35; -fx-accent: #8e44ad;");
        volSlider.valueProperty().addListener((obs, o, n) -> AudioManager.get().setVolume(n.doubleValue()));

        bar.getChildren().addAll(title, mu, spacer, cheatHint, volIcon, volSlider, turnLabel,
            new Separator(Orientation.VERTICAL), currentPlayerLabel);
        return bar;
    }

    // ── Left panel ─────────────────────────────────────────────────────────────
    private VBox buildLeftPanel() {
        VBox wrapper = new VBox();
        wrapper.setPrefWidth(240);
        wrapper.setMinWidth(240);
        wrapper.setPadding(new Insets(10, 8, 10, 8));
        wrapper.setStyle(
            "-fx-background-color: " + BG_DARK + ";" +
            "-fx-border-color: transparent " + BORDER_NORMAL + " transparent transparent;" +
            "-fx-border-width: 0 1 0 0;");
        wrapper.getChildren().add(monsterPanelPlayer);
        return wrapper;
    }

    // ── Right panel ────────────────────────────────────────────────────────────
    private ScrollPane buildRightPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setPrefWidth(255);
        panel.setStyle(
            "-fx-background-color: " + BG_DARK + ";" +
            "-fx-border-color: transparent transparent transparent " + BORDER_NORMAL + ";" +
            "-fx-border-width: 0 0 0 1;");

        TurnFlowPanel turnFlowPanel = new TurnFlowPanel();
        turnFlowController = new TurnFlowController(game, turnFlowPanel, this);

        panel.getChildren().addAll(turnFlowPanel, new Separator(), monsterPanelOpponent);

        ScrollPane sp = new ScrollPane(panel);
        sp.setStyle("-fx-background: " + BG_DARK + "; -fx-background-color: " + BG_DARK + ";");
        sp.setFitToWidth(true);
        sp.setFitToHeight(false);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        return sp;
    }

    // ── Board ──────────────────────────────────────────────────────────────────
    private StackPane buildBoardArea() {
        GridPane grid = new GridPane();
        grid.setHgap(CELL_GAP);
        grid.setVgap(CELL_GAP);
        grid.setPadding(new Insets(14));
        grid.setAlignment(Pos.CENTER);

        for (int visualRow = 0; visualRow < 10; visualRow++) {
            int gameRow = 9 - visualRow;
            boolean ltr = (gameRow % 2 == 0);
            for (int col = 0; col < 10; col++) {
                int idx = ltr ? (gameRow * 10 + col) : (gameRow * 10 + (9 - col));
                if (idx >= 0 && idx < 100) {
                    StackPane cell = buildCell(idx, CellType.NORMAL);
                    cellPanes[idx] = cell;
                    grid.add(cell, col, visualRow);
                }
            }
        }

        // Staggered entrance
        for (int i = 0; i < 100; i++) {
            final StackPane cell = cellPanes[i];
            if (cell == null) continue;
            cell.setOpacity(0);
            cell.setScaleX(0.5); cell.setScaleY(0.5);
            final int d = i;
            PauseTransition pt = new PauseTransition(Duration.millis(d * 8));
            pt.setOnFinished(e -> {
                FadeTransition ft = new FadeTransition(Duration.millis(200), cell);
                ft.setToValue(1);
                ScaleTransition st = new ScaleTransition(Duration.millis(200), cell);
                st.setToX(1); st.setToY(1);
                st.setInterpolator(Interpolator.EASE_OUT);
                new ParallelTransition(ft, st).play();
            });
            pt.play();
        }

        StackPane wrapper = new StackPane(grid);
        wrapper.setStyle("-fx-background-color: " + BG_DARK + ";");
        return wrapper;
    }

    private StackPane buildCell(int index, CellType type) {
        StackPane pane = new StackPane();
        pane.setPrefSize(CELL_W, CELL_H);
        pane.setMinSize(CELL_W, CELL_H);
        pane.setMaxSize(CELL_W, CELL_H);

        Rectangle bg = new Rectangle(CELL_W, CELL_H);
        bg.setArcWidth(7); bg.setArcHeight(7);
        bg.setFill(Color.web(getCellBg(type)));
        bg.setStroke(Color.web(getCellBorder(type)));
        bg.setStrokeWidth(1.5);
        bg.setId("bg_" + index);

        VBox inner = new VBox(1);
        inner.setAlignment(Pos.CENTER);
        inner.setMouseTransparent(true);

        Text numText = new Text(String.valueOf(index));
        numText.setFont(Font.font("Arial", 8));
        numText.setFill(Color.web("#606080"));

        Label iconLbl = new Label(getCellIcon(type));
        iconLbl.setFont(Font.font(13));
        iconLbl.setId("icon_" + index);

        Label energyLbl = new Label("");
        energyLbl.setFont(Font.font("Arial", FontWeight.BOLD, 8));
        energyLbl.setTextFill(Color.web(ACCENT_LAUGHER));
        energyLbl.setId("energy_" + index);

        Label tokenLbl = new Label("");
        tokenLbl.setFont(Font.font(15));
        tokenLbl.setId("token_" + index);

        inner.getChildren().addAll(numText, iconLbl, energyLbl, tokenLbl);
        pane.getChildren().addAll(bg, inner);

        Tooltip tt = new Tooltip("Cell " + index + " — " + getTypeName(type));
        tt.setStyle("-fx-background-color:#1a1b35;-fx-text-fill:#f0f0f0;-fx-font-size:11px;");
        Tooltip.install(pane, tt);

        String borderColor = getCellBorder(type);
        pane.setOnMouseEntered(e -> {
            pane.setEffect(new DropShadow(10, Color.web(borderColor)));
            ScaleTransition s = new ScaleTransition(Duration.millis(80), pane);
            s.setToX(1.08); s.setToY(1.08); s.play();
        });
        pane.setOnMouseExited(e -> {
            pane.setEffect(null);
            ScaleTransition s = new ScaleTransition(Duration.millis(80), pane);
            s.setToX(1.0); s.setToY(1.0); s.play();
        });

        return pane;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  BOARD SYNC — reads live engine state, updates every cell visually
    // ══════════════════════════════════════════════════════════════════════════
    public void syncBoardFromEngine() {
        if (game == null) return;
        Cell[][] cells = game.getBoard().getBoardCells();

        // Clear all tokens first
        for (int i = 0; i < 100; i++) {
            Label tok = getCellLabel("token_", i);
            if (tok != null) tok.setText("");
        }

        for (int index = 0; index < 100; index++) {
            Cell cell = getCellAt(cells, index);
            if (cell == null) continue;

            CellType type = toCellType(cell);
            applyCellVisual(index, type);

            Label iconLbl   = getCellLabel("icon_",   index);
            Label energyLbl = getCellLabel("energy_", index);

            // ── Door cells ────────────────────────────────────────────────────
            if (cell instanceof DoorCell) {
                DoorCell door = (DoorCell) cell;
                if (door.isActivated()) {
                    setRectFill(index, "#333344", getCellBorder(type));
                    if (iconLbl   != null) iconLbl.setText("💤");
                    if (energyLbl != null) {
                        energyLbl.setText("used");
                        energyLbl.setTextFill(Color.web("#555577"));
                    }
                } else {
                    if (iconLbl != null) iconLbl.setText(door.getRole() == Role.SCARER ? "👻🚪" : "😂🚪");
                    if (energyLbl != null) {
                        energyLbl.setText("⚡" + door.getEnergy());
                        energyLbl.setTextFill(door.getRole() == Role.SCARER
                            ? Color.web(BORDER_SCARER) : Color.web(BORDER_LAUGHER));
                    }
                }
                // Update tooltip
                Tooltip tt = new Tooltip("Cell " + index + " — " + (door.getRole() == Role.SCARER ? "SCARER" : "LAUGHER") +
                    " Door\n⚡ Energy: " + door.getEnergy() + (door.isActivated() ? "\n(EXHAUSTED)" : "\n(ACTIVE)"));
                tt.setStyle("-fx-background-color:#1a1b35;-fx-text-fill:#f0f0f0;-fx-font-size:11px;");
                Tooltip.install(cellPanes[index], tt);
            }
            // ── Monster cells ─────────────────────────────────────────────────
            else if (cell instanceof MonsterCell) {
                MonsterCell mc = (MonsterCell) cell;
                Monster stationed = mc.getCellMonster();
                if (stationed != null) {
                    if (iconLbl   != null) iconLbl.setText(stationed.getRole() == Role.SCARER ? "👾" : "🎭");
                    if (energyLbl != null) {
                        energyLbl.setText(initials(stationed.getName()));
                        energyLbl.setTextFill(stationed.getRole() == Role.SCARER
                            ? Color.web(BORDER_SCARER) : Color.web(BORDER_LAUGHER));
                    }
                    Tooltip tt2 = new Tooltip(
                        stationed.getName() + " stationed here\nRole: " + stationed.getRole() +
                        "\n⚡ " + stationed.getEnergy());
                    tt2.setStyle("-fx-background-color:#2a0a3d;-fx-text-fill:#f0f0f0;");
                    Tooltip.install(cellPanes[index], tt2);
                }
            }
            // ── Conveyor ──────────────────────────────────────────────────────
            else if (cell instanceof ConveyorBelt) {
                ConveyorBelt cb = (ConveyorBelt) cell;
                if (iconLbl != null) iconLbl.setText(cb.getEffect() > 0 ? "⬆️🏃" : "⬇️🏃");
                if (energyLbl != null) energyLbl.setText((cb.getEffect() > 0 ? "+" : "") + cb.getEffect());
            }
            // ── Contamination ─────────────────────────────────────────────────
            else if (cell instanceof ContaminationSock) {
                ContaminationSock cs = (ContaminationSock) cell;
                if (iconLbl != null) iconLbl.setText("🧦☠️");
                if (energyLbl != null) {
                    energyLbl.setText(cs.getEffect() + " -100⚡");
                    energyLbl.setTextFill(Color.web("#ff6600"));
                }
            }
            // ── Card cell ─────────────────────────────────────────────────────
            else if (cell instanceof CardCell) {
                if (iconLbl != null) iconLbl.setText("🃏✨");
                if (energyLbl != null) energyLbl.setText("");
            }
            // ── Normal ────────────────────────────────────────────────────────
            else {
                if (iconLbl   != null) iconLbl.setText(getCellIcon(type));
                if (energyLbl != null) energyLbl.setText("");
            }
        }

        // Place player tokens
        placeToken(game.getPlayer());
        placeToken(game.getOpponent());
    }

    private void placeToken(Monster m) {
        if (m == null) return;
        int pos = m.getPosition();
        if (pos < 0 || pos >= 100) return;
        Label tok = getCellLabel("token_", pos);
        if (tok == null) return;

        boolean isPlayer = m == game.getPlayer();
        String emoji = m.getRole() == Role.SCARER ? (isPlayer ? "👻" : "💀") : (isPlayer ? "😂" : "🤡");
        tok.setText(emoji);
        tok.setEffect(new DropShadow(8, m.getRole() == Role.SCARER
            ? Color.web(ACCENT_SCARER) : Color.web(ACCENT_LAUGHER)));

        ScaleTransition bounce = new ScaleTransition(Duration.millis(300), tok);
        bounce.setFromX(1.6); bounce.setToX(1.0);
        bounce.setFromY(1.6); bounce.setToY(1.0);
        bounce.setInterpolator(Interpolator.EASE_OUT);
        bounce.play();
    }

    // Convert 2D board array index to Cell
    private Cell getCellAt(Cell[][] cells, int index) {
        int cols = Constants.BOARD_COLS;
        int row  = index / cols;
        int col  = index % cols;
        if (row % 2 == 1) col = cols - 1 - col;
        if (row >= cells.length || col >= cells[row].length) return null;
        return cells[row][col];
    }

    private CellType toCellType(Cell cell) {
        if (cell instanceof DoorCell)
            return ((DoorCell) cell).getRole() == Role.SCARER
                ? CellType.SCARER_DOOR : CellType.LAUGHER_DOOR;
        if (cell instanceof MonsterCell)   return CellType.MONSTER_CELL;
        if (cell instanceof CardCell)      return CellType.CARD_CELL;
        if (cell instanceof ConveyorBelt)  return CellType.CONVEYOR_BELT;
        if (cell instanceof ContaminationSock) return CellType.CONTAMINATION;
        return CellType.NORMAL;
    }

    private void applyCellVisual(int index, CellType type) {
        if (cellPanes[index] == null) return;
        cellPanes[index].getChildren().stream()
            .filter(n -> n instanceof Rectangle)
            .map(n -> (Rectangle) n)
            .findFirst()
            .ifPresent(r -> {
                r.setFill(Color.web(getCellBg(type)));
                r.setStroke(Color.web(getCellBorder(type)));
            });
    }

    private void setRectFill(int index, String fill, String stroke) {
        if (cellPanes[index] == null) return;
        cellPanes[index].getChildren().stream()
            .filter(n -> n instanceof Rectangle)
            .map(n -> (Rectangle) n)
            .findFirst()
            .ifPresent(r -> {
                r.setFill(Color.web(fill));
                r.setStroke(Color.web(stroke));
            });
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  ENERGY CHANGE FLOATING TEXT
    // ══════════════════════════════════════════════════════════════════════════
    public void showEnergyChange(int cellIndex, int delta, boolean shieldBlocked) {
        if (cellIndex < 0 || cellIndex >= 100 || cellPanes[cellIndex] == null) return;

        String text  = shieldBlocked ? "🛡️ BLOCKED!"
                     : (delta >= 0   ? "+" + delta + " ⚡" : delta + " ⚡");
        String color = shieldBlocked ? "#00d4ff"
                     : (delta >= 0   ? "#69FF47" : "#FF4444");

        Label floatLbl = new Label(text);
        floatLbl.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        floatLbl.setTextFill(Color.web(color));
        floatLbl.setEffect(new DropShadow(6, Color.web(color)));
        floatLbl.setMouseTransparent(true);

        StackPane cell = cellPanes[cellIndex];
        cell.getChildren().add(floatLbl);
        StackPane.setAlignment(floatLbl, Pos.TOP_CENTER);

        TranslateTransition rise = new TranslateTransition(Duration.millis(1200), floatLbl);
        rise.setByY(-60);
        FadeTransition fade = new FadeTransition(Duration.millis(1200), floatLbl);
        fade.setFromValue(1.0); fade.setToValue(0.0);

        ParallelTransition pt = new ParallelTransition(rise, fade);
        pt.setOnFinished(e -> cell.getChildren().remove(floatLbl));
        pt.play();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  CARD DRAWN POPUP — shows actual card name + effect
    // ══════════════════════════════════════════════════════════════════════════
    // ══════════════════════════════════════════════════════════════════════════
    //  CARD FLIP ANIMATION — real 3D card flip from back → front
    // ══════════════════════════════════════════════════════════════════════════
    public void showCardDrawn(Card card) {
        if (card == null || sceneRoot == null) return;

        String accent    = card.isLucky() ? "#00d4ff" : "#ff4488";
        String accentAlt = card.isLucky() ? "#7fffff" : "#ff99cc";
        String bgFront   = card.isLucky() ? "#020e18"  : "#18020d";
        String bgBack    = "#0e0e22";

        // ── Dim overlay ────────────────────────────────────────────────────────
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.72);");
        overlay.setPickOnBounds(true);

        // ── Card BACK face ─────────────────────────────────────────────────────
        StackPane cardBack = buildCardBack(bgBack);

        // ── Card FRONT face ────────────────────────────────────────────────────
        StackPane cardFront = buildCardFront(card, accent, accentAlt, bgFront);
        cardFront.setOpacity(0); // hidden until flip reveals it

        // ── Card container (both faces stacked) ───────────────────────────────
        StackPane cardContainer = new StackPane(cardBack, cardFront);
        cardContainer.setPrefSize(320, 480);
        cardContainer.setMaxSize(320, 480);

        // ── Particle burst layer ───────────────────────────────────────────────
        Pane particles = new Pane();
        particles.setPrefSize(700, 600);
        particles.setMouseTransparent(true);
        particles.setPickOnBounds(false);

        StackPane scene = new StackPane(particles, cardContainer);
        scene.setAlignment(Pos.CENTER);
        overlay.getChildren().add(scene);
        sceneRoot.getChildren().add(overlay);

        // ── PHASE 1: Card flies in from top + slight rotation ─────────────────
        cardContainer.setTranslateY(-500);
        cardContainer.setOpacity(0);
        cardContainer.setRotate(-8);

        TranslateTransition flyIn = new TranslateTransition(Duration.millis(500), cardContainer);
        flyIn.setToY(0);
        flyIn.setInterpolator(Interpolator.EASE_OUT);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(400), cardContainer);
        fadeIn.setToValue(1.0);

        RotateTransition tiltIn = new RotateTransition(Duration.millis(500), cardContainer);
        tiltIn.setToAngle(0);

        ParallelTransition arrive = new ParallelTransition(flyIn, fadeIn, tiltIn);

        // ── PHASE 2: Wobble ────────────────────────────────────────────────────
        RotateTransition wobble = new RotateTransition(Duration.millis(80), cardContainer);
        wobble.setFromAngle(-5); wobble.setToAngle(5);
        wobble.setCycleCount(4); wobble.setAutoReverse(true);

        // ── PHASE 3: 3D flip (Y-axis scale trick) ─────────────────────────────
        // Phase 3a: squash to 0 width (first half of flip — shows back)
        ScaleTransition squash = new ScaleTransition(Duration.millis(280), cardContainer);
        squash.setFromX(1.0); squash.setToX(0.0);
        squash.setInterpolator(Interpolator.EASE_IN);
        squash.setOnFinished(e -> {
            // Mid-flip: swap back→front
            cardBack.setOpacity(0);
            cardFront.setOpacity(1);
            // Particle burst at flip moment
            launchCardParticles(particles, accent);
        });

        // Phase 3b: expand from 0 width (second half of flip — shows front)
        ScaleTransition expand = new ScaleTransition(Duration.millis(320), cardContainer);
        expand.setFromX(0.0); expand.setToX(1.0);
        expand.setInterpolator(Interpolator.EASE_OUT);

        // Slight upward float during reveal
        TranslateTransition floatUp = new TranslateTransition(Duration.millis(320), cardContainer);
        floatUp.setByY(-18);

        // Glow pulse on front card at reveal
        DropShadow glowPulse = new DropShadow(40, Color.web(accent));
        cardFront.setEffect(glowPulse);
        Timeline glowAnim = new Timeline(
            new KeyFrame(Duration.ZERO,       new KeyValue(glowPulse.radiusProperty(), 10)),
            new KeyFrame(Duration.millis(300), new KeyValue(glowPulse.radiusProperty(), 55)),
            new KeyFrame(Duration.millis(700), new KeyValue(glowPulse.radiusProperty(), 22))
        );

        ParallelTransition reveal = new ParallelTransition(expand, floatUp);
        reveal.setOnFinished(e -> glowAnim.play());

        SequentialTransition flip3D = new SequentialTransition(squash, reveal);

        // ── PHASE 4: Gentle float idle ─────────────────────────────────────────
        TranslateTransition idle = new TranslateTransition(Duration.seconds(2), cardContainer);
        idle.setByY(-12); idle.setAutoReverse(true); idle.setCycleCount(Animation.INDEFINITE);

        // ── Full sequence ──────────────────────────────────────────────────────
        SequentialTransition full = new SequentialTransition(
            arrive,
            new PauseTransition(Duration.millis(120)),
            wobble,
            new PauseTransition(Duration.millis(100)),
            flip3D
        );
        full.setOnFinished(e -> idle.play());
        full.play();

        // ── Auto-dismiss after 5 seconds ──────────────────────────────────────
        PauseTransition wait = new PauseTransition(Duration.seconds(5));
        wait.setOnFinished(e -> dismissCardOverlay(overlay, cardContainer, idle));
        wait.play();
        overlay.setOnMouseClicked(e -> {
            wait.stop();
            idle.stop();
            dismissCardOverlay(overlay, cardContainer, idle);
        });
    }

    // ── Card BACK face ─────────────────────────────────────────────────────────
    private StackPane buildCardBack(String bgHex) {
        StackPane back = new StackPane();
        back.setPrefSize(320, 480);

        // Card body
        Rectangle body = new Rectangle(320, 480);
        body.setArcWidth(22); body.setArcHeight(22);
        body.setFill(Color.web(bgHex));
        body.setStroke(Color.web("#4444aa")); body.setStrokeWidth(2.5);

        // Pattern — tiled diamond grid
        Pane pattern = new Pane();
        pattern.setPrefSize(320, 480);
        pattern.setMouseTransparent(true);
        pattern.setClip(new Rectangle(320, 480));
        for (int r = -2; r < 12; r++) {
            for (int c = -1; c < 10; c++) {
                double x = c * 36 + (r % 2 == 0 ? 0 : 18);
                double y = r * 36;
                Polygon diamond = new Polygon(x+18,y, x+36,y+18, x+18,y+36, x,y+18);
                diamond.setFill(Color.TRANSPARENT);
                diamond.setStroke(Color.web("#2a2b60", 0.55));
                diamond.setStrokeWidth(1);
                pattern.getChildren().add(diamond);
            }
        }

        // Center emblem
        Label emblem = new Label("🃏");
        emblem.setFont(Font.font(72));
        emblem.setOpacity(0.55);

        // "CARD" watermark text
        Text wm = new Text("DOORDASH");
        wm.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        wm.setFill(Color.web("#3333aa", 0.35));
        wm.setRotate(-45);

        // Corner stars
        Label tl = cornerLabel("✦", "#4444cc"); StackPane.setAlignment(tl, Pos.TOP_LEFT);    tl.setPadding(new Insets(12,0,0,14));
        Label tr = cornerLabel("✦", "#4444cc"); StackPane.setAlignment(tr, Pos.TOP_RIGHT);   tr.setPadding(new Insets(12,14,0,0));
        Label bl = cornerLabel("✦", "#4444cc"); StackPane.setAlignment(bl, Pos.BOTTOM_LEFT); bl.setPadding(new Insets(0,0,12,14));
        Label br = cornerLabel("✦", "#4444cc"); StackPane.setAlignment(br, Pos.BOTTOM_RIGHT);br.setPadding(new Insets(0,14,12,0));

        back.getChildren().addAll(body, pattern, wm, emblem, tl, tr, bl, br);
        return back;
    }

    // ── Card FRONT face ────────────────────────────────────────────────────────
    private StackPane buildCardFront(Card card, String accent, String accentAlt, String bgHex) {
        StackPane front = new StackPane();
        front.setPrefSize(320, 480);

        // Card body with gradient
        Rectangle body = new Rectangle(320, 480);
        body.setArcWidth(22); body.setArcHeight(22);
        body.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web(bgHex)),
            new Stop(1, Color.web("#06060f"))));
        body.setStroke(Color.web(accent)); body.setStrokeWidth(2.5);
        body.setEffect(new DropShadow(20, Color.web(accent, 0.5)));

        // Inner border frame
        Rectangle innerBorder = new Rectangle(294, 454);
        innerBorder.setArcWidth(16); innerBorder.setArcHeight(16);
        innerBorder.setFill(Color.TRANSPARENT);
        innerBorder.setStroke(Color.web(accent, 0.35)); innerBorder.setStrokeWidth(1);

        VBox content = new VBox(10);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(22, 18, 18, 18));
        content.setPrefSize(320, 480);

        // Header banner
        HBox banner = new HBox(6);
        banner.setAlignment(Pos.CENTER);
        banner.setPadding(new Insets(6, 14, 6, 14));
        banner.setStyle("-fx-background-color: " + accent + "22;" +
            "-fx-border-color: " + accent + "66; -fx-border-width: 1;" +
            "-fx-border-radius: 6; -fx-background-radius: 6;");
        Label bannerLbl = new Label("🃏  CARD DRAWN!");
        bannerLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 11));
        bannerLbl.setTextFill(Color.web(accent));
        banner.getChildren().add(bannerLbl);

        // Big icon with glow ring
        StackPane iconRing = new StackPane();
        Circle ring = new Circle(52);
        ring.setFill(Color.web(accent, 0.12));
        ring.setStroke(Color.web(accent, 0.5)); ring.setStrokeWidth(2);
        ring.setEffect(new DropShadow(16, Color.web(accent)));
        Label bigIcon = new Label(cardIcon(card));
        bigIcon.setFont(Font.font(52));
        iconRing.getChildren().addAll(ring, bigIcon);

        // Card name
        Label nameLbl = new Label(card.getName());
        nameLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        nameLbl.setTextFill(Color.web(TEXT_PRIMARY));
        nameLbl.setEffect(new DropShadow(10, Color.web(accent)));
        nameLbl.setWrapText(true);
        nameLbl.setMaxWidth(280);
        nameLbl.setTextAlignment(TextAlignment.CENTER);
        nameLbl.setAlignment(Pos.CENTER);

        // Divider
        Rectangle div = new Rectangle(220, 1.5);
        div.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.TRANSPARENT),
            new Stop(0.5, Color.web(accent, 0.7)),
            new Stop(1, Color.TRANSPARENT)));

        // Description box
        VBox descBox = new VBox(4);
        descBox.setAlignment(Pos.CENTER);
        descBox.setPadding(new Insets(10, 14, 10, 14));
        descBox.setStyle("-fx-background-color: " + accent + "11;" +
            "-fx-border-color: " + accent + "33; -fx-border-width: 1;" +
            "-fx-border-radius: 8; -fx-background-radius: 8;");
        Label descLbl = new Label(card.getDescription());
        descLbl.setFont(Font.font("Georgia", 12));
        descLbl.setTextFill(Color.web(TEXT_DIM));
        descLbl.setWrapText(true);
        descLbl.setMaxWidth(260);
        descLbl.setTextAlignment(TextAlignment.CENTER);
        descLbl.setAlignment(Pos.CENTER);
        descBox.getChildren().add(descLbl);

        // Lucky/Unlucky badge
        Label luckyBadge = new Label(card.isLucky() ? "  ✨ Lucky  " : "  ☠ Unlucky  ");
        luckyBadge.setFont(Font.font("Georgia", FontWeight.BOLD, 13));
        luckyBadge.setTextFill(Color.web(bgHex));
        luckyBadge.setStyle("-fx-background-color: " + accent + ";" +
            "-fx-background-radius: 20; -fx-padding: 4 12 4 12;");
        luckyBadge.setEffect(new DropShadow(8, Color.web(accent)));

        // Deck count
        Label deckLbl = new Label("Cards left: " + Board.getCards().size());
        deckLbl.setFont(Font.font("Georgia", 10));
        deckLbl.setTextFill(Color.web(TEXT_DIM));

        Label dismissLbl = new Label("tap to dismiss");
        dismissLbl.setFont(Font.font("Georgia", FontPosture.ITALIC, 10));
        dismissLbl.setTextFill(Color.web("#444466"));

        content.getChildren().addAll(banner, iconRing, nameLbl, div, descBox, luckyBadge, deckLbl, dismissLbl);

        // Corner suit labels
        Label tlType = cornerLabel(cardIcon(card), accent); StackPane.setAlignment(tlType, Pos.TOP_LEFT);    tlType.setPadding(new Insets(14,0,0,14)); tlType.setFont(Font.font(16));
        Label brType = cornerLabel(cardIcon(card), accent); StackPane.setAlignment(brType, Pos.BOTTOM_RIGHT);brType.setPadding(new Insets(0,14,10,0)); brType.setFont(Font.font(16)); brType.setRotate(180);

        front.getChildren().addAll(body, innerBorder, content, tlType, brType);

        // Shimmer line that sweeps across
        Rectangle shimmer = new Rectangle(40, 480);
        shimmer.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.TRANSPARENT),
            new Stop(0.5, Color.web("#ffffff", 0.08)),
            new Stop(1, Color.TRANSPARENT)));
        shimmer.setArcWidth(22); shimmer.setArcHeight(22);
        shimmer.setTranslateX(-40);
        shimmer.setMouseTransparent(true);
        TranslateTransition sweep = new TranslateTransition(Duration.seconds(2.4), shimmer);
        sweep.setFromX(-40); sweep.setToX(340);
        sweep.setCycleCount(Animation.INDEFINITE);
        sweep.setDelay(Duration.millis(800));
        sweep.play();
        front.getChildren().add(shimmer);

        return front;
    }

    private Label cornerLabel(String text, String color) {
        Label l = new Label(text);
        l.setFont(Font.font(14));
        l.setTextFill(Color.web(color));
        return l;
    }

    // ── Particle burst at flip moment ──────────────────────────────────────────
    private void launchCardParticles(Pane layer, String accent) {
        String[] sparks = {"✦","✧","★","·","•","✨","⭐","💫"};
        for (int i = 0; i < 22; i++) {
            final int idx = i;
            Label p = new Label(sparks[idx % sparks.length]);
            p.setFont(Font.font(8 + (idx % 4) * 5));
            p.setTextFill(Color.web(accent, 0.85));
            p.setTranslateX(290 + (Math.random() - 0.5) * 60);
            p.setTranslateY(280 + (Math.random() - 0.5) * 60);
            layer.getChildren().add(p);

            double angle = Math.random() * Math.PI * 2;
            double dist  = 60 + Math.random() * 120;
            TranslateTransition fly = new TranslateTransition(Duration.millis(700 + idx * 30), p);
            fly.setByX(Math.cos(angle) * dist);
            fly.setByY(Math.sin(angle) * dist - 30);
            fly.setInterpolator(Interpolator.EASE_OUT);

            FadeTransition fade = new FadeTransition(Duration.millis(700 + idx * 30), p);
            fade.setToValue(0);

            ParallelTransition burst = new ParallelTransition(fly, fade);
            burst.setOnFinished(e -> layer.getChildren().remove(p));
            burst.play();
        }
    }

    private void dismissCardOverlay(StackPane overlay, StackPane card, Animation idle) {
        if (idle != null) idle.stop();
        ScaleTransition shrink = new ScaleTransition(Duration.millis(250), card);
        shrink.setToX(0.0); shrink.setToY(0.0);
        shrink.setInterpolator(Interpolator.EASE_IN);
        FadeTransition fade = new FadeTransition(Duration.millis(300), overlay);
        fade.setToValue(0);
        ParallelTransition out = new ParallelTransition(shrink, fade);
        out.setOnFinished(e -> sceneRoot.getChildren().remove(overlay));
        out.play();
    }

    private void dismissOverlay(StackPane overlay) {
        FadeTransition ft = new FadeTransition(Duration.millis(300), overlay);
        ft.setToValue(0);
        ft.setOnFinished(ev -> sceneRoot.getChildren().remove(overlay));
        ft.play();
    }

    private String cardIcon(Card card) {
        String name = card.getClass().getSimpleName();
        if (name.contains("Swap"))      return "🔄";
        if (name.contains("Confusion")) return "🌀";
        if (name.contains("Energy"))    return "⚡";
        if (name.contains("StartOver")) return card.isLucky() ? "🎯" : "💀";
        if (name.contains("Shield"))    return "🛡️";
        return "🃏";
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  INVALID ACTION POPUP
    // ══════════════════════════════════════════════════════════════════════════
    public void showInvalidAction(String title, String reason) {
        Stage dialog = new Stage();
        dialog.setTitle(title);
        dialog.setResizable(false);

        VBox root = new VBox(14);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(28, 36, 28, 36));
        root.setStyle("-fx-background-color: #12132b;");

        Label iconLbl  = new Label("⚠️");  iconLbl.setFont(Font.font(36));
        Label titleLbl = new Label(title);
        titleLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        titleLbl.setTextFill(Color.web(ACCENT_SCARER));

        Label reasonLbl = new Label(reason);
        reasonLbl.setFont(Font.font("Georgia", 13));
        reasonLbl.setTextFill(Color.web(TEXT_DIM));
        reasonLbl.setWrapText(true);
        reasonLbl.setMaxWidth(300);
        reasonLbl.setTextAlignment(TextAlignment.CENTER);

        Button okBtn = new Button("OK, Got It");
        okBtn.setStyle(
            "-fx-background-color: " + ACCENT_SCARER + "; -fx-text-fill: white;" +
            "-fx-font-weight: bold; -fx-border-radius: 8; -fx-background-radius: 8;" +
            "-fx-cursor: hand; -fx-padding: 8 24 8 24;");
        okBtn.setOnAction(e -> dialog.close());
        // Closing popup does NOT terminate game
        dialog.setOnCloseRequest(e -> dialog.close());

        root.getChildren().addAll(iconLbl, titleLbl, reasonLbl, okBtn);
        
        Scene s = new Scene(root, 380, 260);
        dialog.setScene(s);
        
        // Shake animation
        TranslateTransition shake = new TranslateTransition(Duration.millis(55), root);
        shake.setFromX(-8); shake.setToX(8);
        shake.setCycleCount(6); shake.setAutoReverse(true);
        dialog.setOnShown(e -> shake.play());
        
        dialog.show();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  GAME OVER SCREEN — shows win_boo.png / fail_boo.png
    // ══════════════════════════════════════════════════════════════════════════
    public void showGameOver(
            String winnerName, String winnerRole, String winnerType, int winnerEnergy,
            String loserName,  String loserRole,  String loserType,  int loserEnergy,
            String winReason,  String loserReason) {

        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(5,6,16,0.97);");

        VBox outer = new VBox(0);
        outer.setAlignment(Pos.TOP_CENTER);
        outer.getChildren().add(buildGoTitleBar(overlay));

        HBox panels = new HBox(0);
        panels.prefWidthProperty().bind(overlay.widthProperty());
        panels.setAlignment(Pos.CENTER);
        panels.getChildren().addAll(
            buildResultPanel(winnerName, winnerRole, winnerType, winnerEnergy,
                loserName, loserRole, loserType, loserEnergy, winReason, true, overlay),
            buildDividerDot(),
            buildResultPanel(loserName, loserRole, loserType, loserEnergy,
                winnerName, winnerRole, winnerType, winnerEnergy, loserReason, false, overlay)
        );
        outer.getChildren().add(panels);
        overlay.getChildren().add(outer);
        sceneRoot.getChildren().add(overlay);

        // 🎵 Win fanfare
        AudioManager.get().playWin();

        launchConfetti();

        overlay.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(600), overlay);
        ft.setToValue(1); ft.play();
    }

    private HBox buildGoTitleBar(StackPane overlayRef) {
        HBox bar = new HBox();
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(12, 20, 12, 20));
        bar.setStyle("-fx-background-color: #0a0b1a;" +
            "-fx-border-color: transparent transparent #1e2040 transparent;" +
            "-fx-border-width: 0 0 1 0;");

        Label title = new Label("⭐ DOORDASH: SCARE VS LAUGH TOUCHDOWN ⭐");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setTextFill(Color.web(TEXT_PRIMARY));
        title.setEffect(new DropShadow(10, Color.web(ACCENT_GLOW)));

        bar.getChildren().add(title);
        return bar;
    }

    private VBox buildDividerDot() {
        VBox d = new VBox(); d.setAlignment(Pos.CENTER); d.setPrefWidth(8);
        Circle dot = new Circle(5, Color.web("#00d4ff"));
        dot.setEffect(new DropShadow(8, Color.web("#00d4ff")));
        d.getChildren().add(dot);
        return d;
    }

    private VBox buildResultPanel(
            String pName, String pRole, String pType, int pEnergy,
            String sName, String sRole, String sType, int sEnergy,
            String reason, boolean isWin, StackPane overlayRef) {

        VBox panel = new VBox(14);
        panel.setAlignment(Pos.TOP_CENTER);
        panel.setPrefWidth(680);
        panel.setPadding(new Insets(80, 32, 80, 32));
        
        String accent = isWin ? "#00d4ff" : "#ff007a";
        String bgCol  = isWin ? "#030d14"  : "#140308";

        panel.setStyle(
            "-fx-background-color: " + bgCol + ";" +
            "-fx-border-color: " + accent + " transparent transparent transparent;" +
            "-fx-border-width: 3 0 0 0;");

        // Win/Lose label
        Label bigLbl = new Label(isWin ? "🏆 VICTORY!" : "💀 DEFEAT!");
        bigLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 40));
        bigLbl.setTextFill(Color.web(accent));
        DropShadow glow = new DropShadow(24, Color.web(accent)); glow.setSpread(0.3);
        bigLbl.setEffect(glow);

        ScaleTransition pulse = new ScaleTransition(Duration.seconds(1.5), bigLbl);
        pulse.setFromX(1.0); pulse.setToX(1.06);
        pulse.setFromY(1.0); pulse.setToY(1.06);
        pulse.setAutoReverse(true); pulse.setCycleCount(Animation.INDEFINITE); pulse.play();

        // Boo image (win_boo.png / fail_boo.png from uploaded assets)
        StackPane frame = buildBooFrame(isWin, accent);

        // Monster name + role
        Label nameLbl = new Label(pName);
        nameLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        nameLbl.setTextFill(Color.web(accent));
        nameLbl.setEffect(new DropShadow(8, Color.web(accent)));

        Label roleLbl = new Label("Role: " + pRole + "   |   Type: " + pType);
        roleLbl.setFont(Font.font("Georgia", 13));
        roleLbl.setTextFill(Color.web(TEXT_DIM));

        // Reason
        Label reasonLbl = new Label(reason.toUpperCase());
        reasonLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        reasonLbl.setTextFill(Color.WHITE);

        // Energy stats
        VBox statsBox = new VBox(4); statsBox.setAlignment(Pos.CENTER);
        Label pStat = new Label("⚡ Final Energy: " + pEnergy);
        pStat.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        pStat.setTextFill(Color.web(accent));
        Label vs = new Label("vs  " + sName + "  ⚡ " + sEnergy);
        vs.setFont(Font.font("Georgia", 12));
        vs.setTextFill(Color.web(TEXT_DIM));
        statsBox.getChildren().addAll(pStat, vs);

        // Button
        Button btn = new Button(isWin ? "↩  RETURN TO START" : "↩  PLAY AGAIN");
        btn.setPrefWidth(220); btn.setPrefHeight(46);
        String btnBg  = isWin ? "#00a8c4" : "#b0006a";
        btn.setStyle("-fx-background-color: " + btnBg + "; -fx-text-fill: white;" +
            "-fx-font-weight: bold; -fx-font-size: 15px;" +
            "-fx-border-radius: 8; -fx-background-radius: 8; -fx-cursor: hand;");
        btn.setEffect(new DropShadow(14, Color.web(btnBg)));
        btn.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), btn);
            st.setToX(1.05); st.setToY(1.05); st.play();
        });
        btn.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), btn);
            st.setToX(1.0); st.setToY(1.0); st.play();
        });
        btn.setOnAction(e -> {
            FadeTransition ft = new FadeTransition(Duration.millis(400), sceneRoot);
            ft.setToValue(0);
            ft.setOnFinished(ev -> { AudioManager.get().stopTheme(); new StartScreenView(stage).show(); });
            ft.play();
        });

        panel.getChildren().addAll(bigLbl, frame, nameLbl, roleLbl, reasonLbl, statsBox, btn);
        return panel;
    }

    private StackPane buildBooFrame(boolean isWin, String accent) {
        StackPane frame = new StackPane();

        Rectangle border = new Rectangle(210, 320);
        border.setArcWidth(12); border.setArcHeight(12);
        border.setFill(Color.TRANSPARENT);
        border.setStroke(Color.web(accent)); border.setStrokeWidth(2.5);
        border.setEffect(new DropShadow(18, Color.web(accent, 0.8)));

        Pane corners = new Pane();
        corners.setMouseTransparent(true); corners.setPrefSize(210, 320);
        Color c = Color.web(accent); double len = 16;
        corners.getChildren().addAll(
            ln(0,0,len,0,c), ln(0,0,0,len,c), ln(210,0,210-len,0,c), ln(210,0,210,len,c),
            ln(0,320,len,320,c), ln(0,320,0,320-len,c),
            ln(210,320,210-len,320,c), ln(210,320,210,320-len,c)
        );

        ImageView iv = new ImageView();
        iv.setFitWidth(206); iv.setFitHeight(316); iv.setPreserveRatio(false);
        
        // Try multiple paths for win/fail boo images
        String[] winPaths  = {"/assests/win_boo.png",  "/assets/win_boo.png",  "assests/win_boo.png"};
        String[] failPaths = {"/assests/fail_boo.png", "/assets/fail_boo.png", "assests/fail_boo.png"};
        String[] paths = isWin ? winPaths : failPaths;
        
        for (String path : paths) {
            try {
                java.io.InputStream s = getClass().getResourceAsStream(path);
                if (s != null) { iv.setImage(new Image(s)); break; }
            } catch (Exception ignored) {}
        }
        
        // If image loaded, add glow
        if (iv.getImage() != null) {
            iv.setEffect(new DropShadow(16, Color.web(accent, 0.5)));
        } else {
            // Fallback emoji
            Label fallback = new Label(isWin ? "🏆\n👾\n✨" : "💀\n👻\n😱");
            fallback.setFont(Font.font(36));
            fallback.setTextAlignment(TextAlignment.CENTER);
            fallback.setAlignment(Pos.CENTER);
            frame.getChildren().addAll(fallback, border, corners);
            return frame;
        }

        frame.getChildren().addAll(iv, border);
        return frame;
    }

    private Line ln(double x1,double y1,double x2,double y2,Color c) {
        Line l=new Line(x1,y1,x2,y2); l.setStroke(c); l.setStrokeWidth(2.5); return l;
    }

    private void launchConfetti() {
        String[] pieces = {"✨","⭐","🎉","👻","😂","🎃","💫","🌟","👁","🏆","🎊","💥"};
        for (int i = 0; i < 35; i++) {
            final int idx = i;
            PauseTransition d = new PauseTransition(Duration.millis(i * 60));
            d.setOnFinished(e -> {
                Label p = new Label(pieces[idx % pieces.length]);
                p.setFont(Font.font(10 + (idx % 5) * 6));
                p.setTranslateX(100 + Math.random() * 1000);
                p.setTranslateY(-30);
                sceneRoot.getChildren().add(p);
                TranslateTransition fall = new TranslateTransition(Duration.seconds(3), p);
                fall.setToY(900); fall.setByX((Math.random()-0.5)*200);
                RotateTransition spin = new RotateTransition(Duration.seconds(3), p);
                spin.setByAngle((Math.random() > 0.5 ? 1 : -1) * 720);
                FadeTransition fade = new FadeTransition(Duration.millis(800), p);
                fade.setDelay(Duration.seconds(2.2)); fade.setToValue(0);
                ParallelTransition anim = new ParallelTransition(fall, spin);
                anim.setOnFinished(ev -> sceneRoot.getChildren().remove(p));
                anim.play(); fade.play();
            });
            d.play();
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PUBLIC UPDATE METHODS called by TurnFlowController
    // ══════════════════════════════════════════════════════════════════════════

    public void updateTurnDisplay(int turn, String currentPlayer) {
        if (turnLabel        != null) turnLabel.setText("Turn " + turn);
        if (currentPlayerLabel != null) currentPlayerLabel.setText("Current: " + currentPlayer);
    }

    public void showDiceRoll(int result) {
        // TurnFlowPanel shows dice already
    }

    public void flashCell(int index, String colorHex) {
        if (index < 0 || index >= 100 || cellPanes[index] == null) return;
        StackPane cell = cellPanes[index];
        
        DropShadow ds = new DropShadow(25, Color.web(colorHex));
        cell.setEffect(ds);
        
        // Pulse flash
        ScaleTransition st = new ScaleTransition(Duration.millis(150), cell);
        st.setToX(1.15); st.setToY(1.15);
        st.setAutoReverse(true); st.setCycleCount(2);
        st.setOnFinished(e -> {
            cell.setEffect(null);
            cell.setScaleX(1.0); cell.setScaleY(1.0);
        });
        st.play();
    }

    // ── updateBoard: used by cheat key W ───────────────────────────────────────
    public void updateBoard() {
        syncBoardFromEngine();
        refreshMonsterPanels();
    }

    public void updatePlayer1(String name, String type, String origRole, String currRole,
            int energy, int position, boolean shield, int confusion,
            boolean freeze, int momentum, int focus) {
        updatePanel(monsterPanelPlayer, name, type, origRole, currRole,
            energy, position, shield, confusion, freeze, momentum, focus);
    }

    public void updatePlayer2(String name, String type, String origRole, String currRole,
            int energy, int position, boolean shield, int confusion,
            boolean freeze, int momentum, int focus) {
        updatePanel(monsterPanelOpponent, name, type, origRole, currRole,
            energy, position, shield, confusion, freeze, momentum, focus);
    }

    private void updatePanel(MonsterPanel panel, String name, String type,
            String origRole, String currRole, int energy, int position,
            boolean shield, int confusion, boolean freeze, int momentum, int focus) {
        if (panel == null) return;
        panel.setName(name);
        panel.setType(type);
        panel.setOriginalRole(origRole);
        panel.setCurrentRole(currRole, confusion > 0);
        panel.setConfused(confusion > 0);
        panel.setEnergy(energy);
        panel.setPosition(position);
        panel.setShield(shield);
        panel.setConfusion(confusion);
        panel.setFreeze(freeze);
        panel.setMomentumRush(momentum);
        panel.setFocusMode(focus);
    }

    public void refreshMonsterPanels() {
        if (game == null) return;
        Monster p1 = game.getPlayer();
        Monster p2 = game.getOpponent();
        updatePlayer1(p1.getName(), p1.getClass().getSimpleName(),
            p1.getOriginalRole().name(), p1.getRole().name(),
            p1.getEnergy(), p1.getPosition(),
            p1.isShielded(), p1.getConfusionTurns(), p1.isFrozen(), 0, 0);
        updatePlayer2(p2.getName(), p2.getClass().getSimpleName(),
            p2.getOriginalRole().name(), p2.getRole().name(),
            p2.getEnergy(), p2.getPosition(),
            p2.isShielded(), p2.getConfusionTurns(), p2.isFrozen(), 0, 0);
    }

    public Game getGame() { return game; }
    public StackPane getSceneRoot() { return sceneRoot; }

    // ── Helpers ────────────────────────────────────────────────────────────────
    private Label getCellLabel(String prefix, int index) {
        if (cellPanes[index] == null) return null;
        return (Label) cellPanes[index].lookup("#" + prefix + index);
    }

    private String initials(String name) {
        if (name == null || name.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (String w : name.split(" ")) if (!w.isEmpty()) sb.append(w.charAt(0));
        return sb.toString().toUpperCase();
    }

    private String getCellBg(CellType t) {
        switch (t) {
            case SCARER_DOOR:   return CELL_SCARER;
            case LAUGHER_DOOR:  return CELL_LAUGHER;
            case MONSTER_CELL:  return CELL_MONSTER;
            case CARD_CELL:     return CELL_CARD;
            case CONVEYOR_BELT: return CELL_CONVEYOR;
            case CONTAMINATION: return CELL_CONTAM;
            default:            return CELL_NORMAL;
        }
    }

    private String getCellBorder(CellType t) {
        switch (t) {
            case SCARER_DOOR:   return BORDER_SCARER;
            case LAUGHER_DOOR:  return BORDER_LAUGHER;
            case MONSTER_CELL:  return BORDER_MONSTER;
            case CARD_CELL:     return BORDER_CARD;
            case CONVEYOR_BELT: return BORDER_CONVEYOR;
            case CONTAMINATION: return BORDER_CONTAM;
            default:            return BORDER_NORMAL;
        }
    }

    private String getCellIcon(CellType t) {
        switch (t) {
            case SCARER_DOOR:   return "👻🚪";
            case LAUGHER_DOOR:  return "😂🚪";
            case MONSTER_CELL:  return "👾";
            case CARD_CELL:     return "🃏✨";
            case CONVEYOR_BELT: return "🏃➡";
            case CONTAMINATION: return "🧦☠️";
            default:            return "";
        }
    }

    private String getTypeName(CellType t) {
        switch (t) {
            case SCARER_DOOR:   return "Scarer Door";
            case LAUGHER_DOOR:  return "Laugher Door";
            case MONSTER_CELL:  return "Monster Cell";
            case CARD_CELL:     return "Card Cell";
            case CONVEYOR_BELT: return "Conveyor Belt";
            case CONTAMINATION: return "Contamination Sock";
            default:            return "Normal Cell";
        }
    }

}
