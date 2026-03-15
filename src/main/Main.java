package main;

import utils.*;
import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.geometry.*;

public class Main extends Application {
	private static final Color DARK_BACKGROUND = Color.web("#171717");
	private static final Color DARK_FOREGROUND = Color.web("#FAFAFA");
	private static final Color LIGHT_BACKGROUND = Color.web("#FAFAFA");
	private static final Color LIGHT_FOREGROUND = Color.web("#171717");
	private static final String GRID_FALLBACK_FONT_FAMILY = "Monospaced";
	private static final String GAME_FONT_RESOURCE = "/assets/fonts/JetBrainsMono-Regular.ttf";
	private static final Color DARK_PANEL = Color.web("#232323");
	private static final Color DARK_PANEL_BORDER = Color.web("#343434");
	private static final Color LIGHT_PANEL = Color.web("#f3f3f3");
	private static final Color LIGHT_PANEL_BORDER = Color.web("#d6d6d6");
	private static final Color DARK_FLOOR = Color.web("#5f5a53");
	private static final Color DARK_WALL = Color.web("#8b867c");
	private static final Color DARK_PLAYER = Color.web("#FAFAFA");
	private static final Color DARK_DOOR = Color.web("#9fd4ff");
	private static final Color DARK_GOLD = Color.web("#ffd36e");
	private static final Color DARK_CHECKPOINT = Color.web("#b7f7c8");
	private static final Color DARK_MOVABLE = Color.web("#c9b8ff");
	private static final Color DARK_CANNON = Color.web("#ffbf8f");
	private static final Color DARK_CANNONBALL = Color.web("#ff9b8e");
	private static final Color DARK_HORIZONTAL_ENEMY = Color.web("#ff8aa5");
	private static final Color DARK_RANDOM_ENEMY = Color.web("#e6a6ff");
	private static final Color DARK_STATIC_ENEMY = Color.web("#ffb5b5");
	private static final Color LIGHT_FLOOR = Color.web("#7c766f");
	private static final Color LIGHT_WALL = Color.web("#a49f96");
	private static final Color LIGHT_PLAYER = Color.web("#171717");
	private static final Color LIGHT_DOOR = Color.web("#0077b8");
	private static final Color LIGHT_GOLD = Color.web("#c98a00");
	private static final Color LIGHT_CHECKPOINT = Color.web("#2dbb74");
	private static final Color LIGHT_MOVABLE = Color.web("#7452c8");
	private static final Color LIGHT_CANNON = Color.web("#d9781a");
	private static final Color LIGHT_CANNONBALL = Color.web("#d94b43");
	private static final Color LIGHT_HORIZONTAL_ENEMY = Color.web("#e5464f");
	private static final Color LIGHT_RANDOM_ENEMY = Color.web("#9370db");
	private static final Color LIGHT_STATIC_ENEMY = Color.web("#b94548");
	private static final Path DEBUG_LOG_PATH = Path.of(".world-of-ascii-debug.log");
	private static final GameSaveManager SAVE_MANAGER = new GameSaveManager();
	
	//Logo text
	public static final String LOGO = " __      __            .__       .___ ________   _____     _____    __________________ .___.___ \n" + 
			"/  \\    /  \\___________|  |    __| _/ \\_____  \\_/ ____\\   /  _  \\  /   _____/\\_   ___ \\|   |   |\n" + 
			"\\   \\/\\/   /  _ \\_  __ \\  |   / __ |   /   |   \\   __\\   /  /_\\  \\ \\_____  \\ /    \\  \\/|   |   |\n" + 
			" \\        (  <_> )  | \\/  |__/ /_/ |  /    |    \\  |    /    |    \\/        \\\\     \\___|   |   |\n" + 
			"  \\__/\\  / \\____/|__|  |____/\\____ |  \\_______  /__|    \\____|__  /_______  / \\______  /___|___|\n" + 
			"       \\/                         \\/          \\/                \\/        \\/         \\/         ";
	
	//Legend text
	public static final String LEGEND = "Use Arrow Keys to Move Across the Room.\n\n" +
										"LEGEND:\n" + 
										"'D' -> DOOR (takes the player to other rooms)\n" + 
										"'G' -> GOLD (pieces of gold the player collects throughout their journey to win the game)\n" + 
										"'C' -> CHECKPOINT (once touched by the player, saves the player's checkpoint location to the checkpoint's location)\n" + 
										"'@' -> MOVABLE (a block which can be moved by the player and blocks the paths of enemies (horizontal enemies, cannons, etc.))\n" + 
										"'+' -> CANNON (shoots cannonballs in a specific direction which are deadly to the player)\n" + 
										"'o' -> CANNONBALL (balls shot by cannons which are deadly to the player)\n" + 
										"'S' -> HORIZONTAL_ENEMY (an enemy which moves side to side across the room, and is deadly to the player)\n" + 
										"'X' -> RANDOM_ENEMY (an enemy which moves randomly across the room, and is deadly to the player)\n" + 
										"'T' -> STATIC_ENEMY (an enemy which stands in place, yet still being deadly to the player)";
	
	//javafx objects (stage, scene, borderpane, labels)
	public Stage window = null;
	public TextFlow main = new TextFlow();
	public Label logo = new Label(LOGO);
	public Label roomValue = new Label();
	public Label goldValue = new Label();
	public Label livesValue = new Label();
	public Label legendTitle = new Label("Legend");
	public Label legendBody = new Label(LEGEND);
	public Label resetTitle = new Label("Reset Game");
	public Label resetBody = new Label("This will delete your saved progress, return you to the starting room, restore your gold, checkpoint, and lives to a brand-new run, and overwrite the autosave.\n\nYou cannot undo this.");
	public BorderPane root = new BorderPane();
	public StackPane appShell = new StackPane();
	public StackPane boardContainer = new StackPane();
	public Group boardGroup = new Group(main);
	public HBox header = new HBox(20);
	public HBox statusPanel = new HBox(20);
	public VBox actionRail = new VBox(12);
	public Button themeToggle = new Button();
	public Button legendToggle = new Button("Legend");
	public Button resetToggle = new Button("Reset Game");
	public StackPane modalScrim = new StackPane();
	public StackPane modalHost = new StackPane();
	public VBox legendModal = new VBox(16);
	public Button legendClose = new Button("Close");
	public VBox resetModal = new VBox(16);
	public HBox resetActions = new HBox(12);
	public Button resetConfirm = new Button("Reset Progress");
	public Button resetCancel = new Button("Cancel");
	public Scene scene;
	public AnimationTimer gameLoop;
	public VBox activeModal = null;
	
	//player object
	public static Player player = new Player();
	
	//miscellaneous objects / variables
	public static Scanner scan = new Scanner(System.in);
	public static final int MAXIMUM_GOLD = 85;
	public static MusicPlayer musicPlayer = null;
	public static Main activeInstance = null;
	public boolean darkMode = true;
	public Font boardFont = null;
	public Font logoFont = null;
	public ArrayList<Text> boardGlyphs = new ArrayList<Text>();
	public int renderedBoardRows = -1;
	public int renderedBoardCols = -1;
	public double lastBoardContainerWidth = -1;
	public double lastBoardContainerHeight = -1;
	public boolean autosaveRequested = false;
	public boolean shutdownInProgress = false;
	
	//static initialization to initialize the musicPlayer object and handle its exceptions

	public static final boolean DEBUG = Boolean.getBoolean("worldofascii.debug");

	public static void debug(String message, Object... args) {
		if(!DEBUG)
			return;

		String line = "[world-of-ascii] " + String.format(Locale.ROOT, message, args);
		try {
			Files.writeString(DEBUG_LOG_PATH, line + System.lineSeparator(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch(IOException exception) {
		}
	}

	public static Path getDebugLogPath() {
		return DEBUG_LOG_PATH.toAbsolutePath();
	}

	public static void requestAutosave() {
		if(activeInstance != null)
			activeInstance.autosaveRequested = true;
	}

	public static void playSound(SoundEffect effect, int sourceRow, int sourceCol) {
		debug("Dispatch sound %s active=%s manager=%s player=%s source=(%d,%d)",
				effect.name(),
				Boolean.toString(activeInstance != null),
				Boolean.toString(true),
				Boolean.toString(player != null),
				sourceRow,
				sourceCol);
		if(activeInstance == null || player == null)
			return;

		try {
			NativeSoundPlayer.play(effect, player, sourceRow, sourceCol);
		} catch(RuntimeException exception) {
			debug("Dispatch sound %s failed: %s", effect.name(), exception.getMessage());
		}
	}

	public static void playPlayerSound(SoundEffect effect) {
		if(player != null)
			playSound(effect, player.getCurrentRow(), player.getCurrentCol());
	}
	
	private static Font getGameFont(double size) {
		try(InputStream fontStream = Main.class.getResourceAsStream(GAME_FONT_RESOURCE)) {
			if(fontStream != null) {
				Font font = Font.loadFont(fontStream, size);
				if(font != null)
					return font;
			}
		} catch(IOException e) {
		}
		
		return Font.font(GRID_FALLBACK_FONT_FAMILY, size);
	}

	private Label createIconLabel(String icon, Color color) {
		Label iconLabel = new Label(icon);
		iconLabel.setTextFill(color);
		iconLabel.setFont(Font.font("System", 24));
		iconLabel.setMinWidth(24);
		return iconLabel;
	}

	private VBox createMetricText(String labelText, Label valueLabel) {
		Label label = new Label(labelText);
		label.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-letter-spacing: 0.8px;");
		valueLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
		VBox metricText = new VBox(3, label, valueLabel);
		metricText.setAlignment(Pos.CENTER_LEFT);
		return metricText;
	}

	private HBox createStatCard(String icon, Color color, String labelText, Label valueLabel) {
		HBox statCard = new HBox(12, createIconLabel(icon, color), createMetricText(labelText, valueLabel));
		statCard.setAlignment(Pos.CENTER_LEFT);
		statCard.setPadding(new Insets(10, 22, 10, 22));
		statCard.setPrefWidth(170);
		statCard.setMinWidth(170);
		HBox.setHgrow(statCard, Priority.ALWAYS);
		return statCard;
	}

	private void configureModalPanel(VBox modal, double maxWidth) {
		modal.setMaxWidth(maxWidth);
		modal.setMinHeight(Region.USE_PREF_SIZE);
		modal.setPrefHeight(Region.USE_COMPUTED_SIZE);
		modal.setMaxHeight(Region.USE_PREF_SIZE);
		modal.setFillWidth(true);
	}

	private Color getPanelColor() {
		return darkMode ? DARK_PANEL : LIGHT_PANEL;
	}

	private Color getPanelBorderColor() {
		return darkMode ? DARK_PANEL_BORDER : LIGHT_PANEL_BORDER;
	}

	private Color getBoardColor(char symbol) {
		if(darkMode) {
			switch(symbol) {
			case '#':
				return DARK_WALL;
			case '.':
				return DARK_FLOOR;
			case 'P':
				return DARK_PLAYER;
			case 'D':
				return DARK_DOOR;
			case 'G':
				return DARK_GOLD;
			case 'C':
				return DARK_CHECKPOINT;
			case '@':
				return DARK_MOVABLE;
			case '+':
				return DARK_CANNON;
			case 'o':
				return DARK_CANNONBALL;
			case 'S':
				return DARK_HORIZONTAL_ENEMY;
			case 'X':
				return DARK_RANDOM_ENEMY;
			case 'T':
				return DARK_STATIC_ENEMY;
			default:
				return DARK_FOREGROUND;
			}
		}

		switch(symbol) {
		case '#':
			return LIGHT_WALL;
		case '.':
			return LIGHT_FLOOR;
		case 'P':
			return LIGHT_PLAYER;
		case 'D':
			return LIGHT_DOOR;
		case 'G':
			return LIGHT_GOLD;
		case 'C':
			return LIGHT_CHECKPOINT;
		case '@':
			return LIGHT_MOVABLE;
		case '+':
			return LIGHT_CANNON;
		case 'o':
			return LIGHT_CANNONBALL;
		case 'S':
			return LIGHT_HORIZONTAL_ENEMY;
		case 'X':
			return LIGHT_RANDOM_ENEMY;
		case 'T':
			return LIGHT_STATIC_ENEMY;
		default:
			return LIGHT_FOREGROUND;
		}
	}

	private boolean boardFits(double fontSize, int rows, int cols, double maxWidth, double maxHeight) {
		Font font = getGameFont(fontSize);
		Text widthSample = new Text("W ");
		widthSample.setFont(font);
		Text heightSample = new Text("W");
		heightSample.setFont(font);

		double boardWidth = cols * widthSample.getLayoutBounds().getWidth();
		double boardHeight = rows * (heightSample.getLayoutBounds().getHeight() * 1.18);
		return boardWidth <= maxWidth && boardHeight <= maxHeight;
	}

	private void updateBoardFont() {
		if(boardContainer.getWidth() <= 0 || boardContainer.getHeight() <= 0)
			return;

		char[][] board = player.getCurrentRoom().getRawArray();
		int rows = board.length;
		int cols = board[0].length;
		double containerWidth = boardContainer.getWidth();
		double containerHeight = boardContainer.getHeight();
		if(rows == renderedBoardRows && cols == renderedBoardCols &&
				Math.abs(containerWidth - lastBoardContainerWidth) < 0.5 &&
				Math.abs(containerHeight - lastBoardContainerHeight) < 0.5 &&
				boardFont != null)
			return;

		double maxWidth = Math.max(200, boardContainer.getWidth() - 32);
		double maxHeight = Math.max(200, boardContainer.getHeight() - 32);
		double low = 10;
		double high = 34;

		while(high - low > 0.25) {
			double mid = (low + high) / 2;
			if(boardFits(mid, rows, cols, maxWidth, maxHeight))
				low = mid;
			else
				high = mid;
		}

		boardFont = getGameFont(low);
		lastBoardContainerWidth = containerWidth;
		lastBoardContainerHeight = containerHeight;
	}

	private void ensureBoardGlyphs(int rows, int cols) {
		if(renderedBoardRows == rows && renderedBoardCols == cols && !boardGlyphs.isEmpty())
			return;

		main.getChildren().clear();
		boardGlyphs.clear();

		for(int i = 0; i < rows; i++) {
			for(int j = 0; j < cols; j++) {
				Text tile = new Text(". ");
				boardGlyphs.add(tile);
				main.getChildren().add(tile);
			}

			Text newline = new Text("\n");
			boardGlyphs.add(newline);
			main.getChildren().add(newline);
		}

		renderedBoardRows = rows;
		renderedBoardCols = cols;
		debug("Rebuilt board glyph cache for %dx%d room", rows, cols);
	}

	private void renderBoard() {
		if(boardFont == null)
			return;

		updateBoardFont();
		char[][] board = player.getCurrentRoom().getRawArray();
		ensureBoardGlyphs(board.length, board[0].length);
		int glyphIndex = 0;

		for(int i = 0; i < board.length; i++) {
			for(int j = 0; j < board[i].length; j++) {
				boolean showPlayer = player.isVisibleForRender() && i == player.getCurrentRow() && j == player.getCurrentCol();
				char symbol = showPlayer ? 'P' : board[i][j];
				Text tile = boardGlyphs.get(glyphIndex++);
				tile.setText(symbol + " ");
				tile.setFont(boardFont);
				tile.setFill(getBoardColor(symbol));
			}

			Text newline = boardGlyphs.get(glyphIndex++);
			newline.setText("\n");
			newline.setFont(boardFont);
		}
	}

	private String formatRoomName(String name) {
		String withSpaces = name.replaceAll("([a-z])([A-Z])", "$1 $2");
		return withSpaces.substring(0, 1).toUpperCase(Locale.ROOT) + withSpaces.substring(1);
	}

	private void updateStatusPanel() {
		roomValue.setText(formatRoomName(player.getCurrentRoom().getName()));
		goldValue.setText(player.getGold() + " / " + MAXIMUM_GOLD);
		livesValue.setText(player.getLives() + " / " + Player.MAX_LIVES);
	}

	private Color getBackgroundColor() {
		return darkMode ? DARK_BACKGROUND : LIGHT_BACKGROUND;
	}

	private Color getForegroundColor() {
		return darkMode ? DARK_FOREGROUND : LIGHT_FOREGROUND;
	}

	private String getButtonStyle() {
		String backgroundHex = darkMode ? "#171717" : "#FAFAFA";
		String foregroundHex = darkMode ? "#FAFAFA" : "#171717";
		return "-fx-background-color: " + backgroundHex + ";" +
				"-fx-text-fill: " + foregroundHex + ";" +
				"-fx-border-color: " + foregroundHex + ";" +
				"-fx-border-radius: 0;" +
				"-fx-background-radius: 0;";
	}

	private void requestGameFocus() {
		if(scene != null && scene.getRoot() != null)
			scene.getRoot().requestFocus();
	}

	private boolean isBoardInteractive() {
		return root.getCenter() == boardContainer && activeModal == null;
	}

	private void showModal(VBox modal, Button focusTarget) {
		activeModal = modal;
		modalHost.getChildren().setAll(modal);
		modalScrim.setVisible(true);
		modalScrim.setManaged(true);
		if(focusTarget != null)
			focusTarget.requestFocus();
	}

	private void hideModal() {
		activeModal = null;
		modalHost.getChildren().clear();
		modalScrim.setVisible(false);
		modalScrim.setManaged(false);
		requestGameFocus();
	}

	private void showLegend() {
		showModal(legendModal, legendClose);
	}

	private void showResetConfirmation() {
		showModal(resetModal, resetCancel);
	}

	private void requestAutosaveIfNeeded() {
		if(!autosaveRequested)
			return;

		autosaveRequested = false;
		SAVE_MANAGER.requestSave(createSaveSnapshot());
	}

	private GameSave createSaveSnapshot() {
		GameSave save = new GameSave();
		save.player = player.toSaveState();
		for(Room room : Rooms.rooms)
			save.rooms.add(room.toSaveState());
		return save;
	}

	private void applyLoadedSave(GameSave save) {
		Rooms.reset();
		player = new Player();
		HashMap<String, GameSave.RoomState> savedRooms = new HashMap<String, GameSave.RoomState>();
		for(GameSave.RoomState roomState : save.rooms)
			savedRooms.put(roomState.name, roomState);
		for(Room room : Rooms.rooms) {
			GameSave.RoomState roomState = savedRooms.get(room.getName());
			if(roomState != null)
				room.applySaveState(roomState);
			room.setPlayer(player);
		}
		player.applySaveState(save.player);
		requestAutosave();
		debug("Loaded save from %s", SAVE_MANAGER.getSavePath());
	}

	private void restoreSavedGameIfPresent() {
		Optional<GameSave> save = SAVE_MANAGER.load();
		if(save.isPresent()) {
			try {
				applyLoadedSave(save.get());
				return;
			} catch(RuntimeException exception) {
				debug("Failed to restore save, starting fresh instead: %s", exception.getMessage());
				SAVE_MANAGER.deleteSave();
			}
		}
		resetGameState(false, false);
	}

	private void saveStateNow() {
		SAVE_MANAGER.saveNow(createSaveSnapshot());
	}

	private void beginShutdown() {
		if(shutdownInProgress)
			return;

		shutdownInProgress = true;
		debug("Shutdown requested");
		if(gameLoop != null)
			gameLoop.stop();
		root.setDisable(true);
		requestAutosaveIfNeeded();
		GameSave snapshot = createSaveSnapshot();
		NativeSoundPlayer.stop();

		Thread shutdownThread = new Thread(() -> {
			try {
				SAVE_MANAGER.requestSave(snapshot);
				SAVE_MANAGER.shutdown();
			} finally {
				Platform.runLater(() -> {
					debug("Shutdown completed");
					window.hide();
					Platform.exit();
				});
			}
		}, "world-of-ascii-shutdown");
		shutdownThread.setDaemon(false);
		shutdownThread.start();
	}

	private void resetGameState(boolean deleteSave, boolean persistFreshState) {
		if(deleteSave)
			SAVE_MANAGER.deleteSave();
		Rooms.reset();
		player = new Player();
		player.clearTransientState();
		boardGlyphs.clear();
		renderedBoardRows = -1;
		renderedBoardCols = -1;
		lastBoardContainerWidth = -1;
		lastBoardContainerHeight = -1;
		syncSoundscape();
		if(persistFreshState)
			requestAutosave();
	}

	private void applyTheme() {
		Color backgroundColor = getBackgroundColor();
		Color foregroundColor = getForegroundColor();
		Color panelColor = getPanelColor();
		Color panelBorderColor = getPanelBorderColor();
		String borderStyle = "-fx-background-color: " + toHex(panelColor) + ";" +
				"-fx-border-color: " + toHex(panelBorderColor) + ";" +
				"-fx-border-width: 1;" +
				"-fx-border-radius: 10;" +
				"-fx-background-radius: 10;";

		root.setBackground(new Background(new BackgroundFill(backgroundColor, CornerRadii.EMPTY, Insets.EMPTY)));
		if(scene != null)
			scene.setFill(backgroundColor);

		logo.setTextFill(foregroundColor);
		themeToggle.setText(darkMode ? "Light Mode" : "Dark Mode");
		themeToggle.setStyle(getButtonStyle());
		legendToggle.setStyle(getButtonStyle());
		resetToggle.setStyle(getButtonStyle());
		roomValue.setTextFill(foregroundColor);
		goldValue.setTextFill(foregroundColor);
		livesValue.setTextFill(foregroundColor);
		statusPanel.setPadding(new Insets(6, 0, 6, 0));
		for(Node child : statusPanel.getChildren()) {
			if(child instanceof HBox) {
				((HBox) child).setStyle(borderStyle);
				for(Node cardChild : ((HBox) child).getChildren()) {
					if(cardChild instanceof VBox) {
						for(Node textChild : ((VBox) cardChild).getChildren()) {
							if(textChild instanceof Label)
								((Label) textChild).setTextFill(foregroundColor);
						}
					}
				}
			}
		}
		legendTitle.setTextFill(foregroundColor);
		legendTitle.setFont(Font.font("System", 20));
		legendBody.setTextFill(foregroundColor);
		legendBody.setStyle("-fx-font-size: 15px;");
		resetTitle.setTextFill(foregroundColor);
		resetTitle.setFont(Font.font("System", 20));
		resetBody.setTextFill(foregroundColor);
		resetBody.setStyle("-fx-font-size: 15px;");
		legendModal.setStyle(borderStyle);
		resetModal.setStyle(borderStyle);
		legendClose.setStyle(getButtonStyle());
		resetConfirm.setStyle(getButtonStyle());
		resetCancel.setStyle(getButtonStyle());
		modalScrim.setBackground(new Background(new BackgroundFill(Color.rgb(0, 0, 0, darkMode ? 0.55 : 0.18), CornerRadii.EMPTY, Insets.EMPTY)));
		actionRail.setPadding(new Insets(12, 12, 12, 0));
		renderBoard();

		Node centerNode = root.getCenter();
		if(centerNode instanceof VBox)
			styleOverlay((VBox) centerNode, foregroundColor);
	}

	private String toHex(Color color) {
		int red = (int) Math.round(color.getRed() * 255);
		int green = (int) Math.round(color.getGreen() * 255);
		int blue = (int) Math.round(color.getBlue() * 255);
		return String.format("#%02X%02X%02X", red, green, blue);
	}

	private void styleOverlay(VBox overlay, Color foregroundColor) {
		overlay.setBackground(new Background(new BackgroundFill(getBackgroundColor(), CornerRadii.EMPTY, Insets.EMPTY)));

		for(Node child : overlay.getChildren()) {
			if(child instanceof Label)
				((Label) child).setTextFill(foregroundColor);
			else if(child instanceof Button)
				((Button) child).setStyle(getButtonStyle());
		}
	}

	private VBox createReplayPrompt(String message, Runnable onYes, Runnable onNo) {
		VBox questions = new VBox(12);
		Label playAgain = new Label(message);
		Button yesButton = new Button("Yes");
		Button noButton = new Button("No");

		yesButton.setOnAction(e -> onYes.run());
		noButton.setOnAction(e -> onNo.run());

		questions.getChildren().addAll(playAgain, yesButton, noButton);
		styleOverlay(questions, getForegroundColor());
		questions.setAlignment(Pos.CENTER);
		questions.setPadding(new Insets(24));
		return questions;
	}

	private void showBoard() {
		root.setCenter(boardContainer);
	}

	private void refreshGameView() {
		updateStatusPanel();
		renderBoard();
	}

	private void syncSoundscape() {
	}

	private void handleMovement(Direction direction) {
		if(!isBoardInteractive())
			return;
		boolean moved = player.move(direction);
		debug("Movement %s moved=%s room=%s pos=(%d,%d)", direction.name(), Boolean.toString(moved), player.getCurrentRoom().getName(), player.getCurrentRow(), player.getCurrentCol());
		if(moved) {
			playPlayerSound(SoundEffect.PLAYER_STEP);
			requestAutosave();
		}
	}

	private void showReplayPrompt(String message) {
		root.setCenter(createReplayPrompt(message, () -> {
			resetGameState(true, true);
			showBoard();
			refreshGameView();
			requestGameFocus();
		}, () -> {
			beginShutdown();
		}));
	}
	
	//javafx start method
	@Override
	public void start(Stage primaryStage) throws Exception {
		activeInstance = this;
		window = primaryStage;
		window.setTitle("World Of ASCII");
		boardFont = getGameFont(14);
		logoFont = getGameFont(14);
		restoreSavedGameIfPresent();
		NativeSoundPlayer.warmUp();
		debug("Debug logging enabled. Save=%s Log=%s", SAVE_MANAGER.getSavePath(), getDebugLogPath());
		boardContainer.getChildren().setAll(boardGroup);
		boardContainer.setAlignment(Pos.CENTER);
		boardContainer.setPadding(new Insets(12));
		boardContainer.widthProperty().addListener((observable, oldValue, newValue) -> renderBoard());
		boardContainer.heightProperty().addListener((observable, oldValue, newValue) -> renderBoard());
		main.setTextAlignment(TextAlignment.LEFT);
		main.setMouseTransparent(true);
		logo.setFont(logoFont);
		root.setFocusTraversable(true);
		themeToggle.setFocusTraversable(false);
		legendToggle.setFocusTraversable(false);
		resetToggle.setFocusTraversable(false);
		themeToggle.setOnAction(e -> {
			darkMode = !darkMode;
			applyTheme();
			requestGameFocus();
		});
		legendToggle.setOnAction(e -> showLegend());
		resetToggle.setOnAction(e -> showResetConfirmation());
		legendClose.setOnAction(e -> hideModal());
		resetCancel.setOnAction(e -> hideModal());
		resetConfirm.setOnAction(e -> {
			hideModal();
			resetGameState(true, true);
			showBoard();
			refreshGameView();
		});
		legendBody.setWrapText(true);
		resetBody.setWrapText(true);
		configureModalPanel(legendModal, 420);
		legendModal.setPadding(new Insets(20));
		legendModal.getChildren().setAll(legendTitle, legendBody, legendClose);
		configureModalPanel(resetModal, 460);
		resetModal.setPadding(new Insets(20));
		resetActions.setAlignment(Pos.CENTER_RIGHT);
		resetActions.getChildren().setAll(resetCancel, resetConfirm);
		resetModal.getChildren().setAll(resetTitle, resetBody, resetActions);
		modalScrim.getChildren().setAll(modalHost);
		modalScrim.setAlignment(Pos.CENTER);
		modalScrim.setVisible(false);
		modalScrim.setManaged(false);
		modalScrim.setOnMouseClicked(e -> {
			if(e.getTarget() == modalScrim)
				hideModal();
		});
		HBox roomCard = createStatCard("⌂", Color.web("#9fd4ff"), "ROOM", roomValue);
		HBox goldCard = createStatCard("◈", Color.web("#ffd36e"), "GOLD", goldValue);
		HBox livesCard = createStatCard("♥", Color.web("#ff8aa5"), "LIVES", livesValue);
		statusPanel.getChildren().setAll(roomCard, goldCard, livesCard);
		statusPanel.setAlignment(Pos.CENTER_RIGHT);
		statusPanel.setMaxWidth(Double.MAX_VALUE);
		Region headerSpacer = new Region();
		header.getChildren().setAll(logo, headerSpacer, statusPanel);
		HBox.setHgrow(headerSpacer, Priority.ALWAYS);
		HBox.setHgrow(statusPanel, Priority.ALWAYS);
		header.setAlignment(Pos.TOP_LEFT);
		header.setPadding(new Insets(14, 18, 6, 18));
		actionRail.getChildren().setAll(themeToggle, legendToggle, resetToggle);
		actionRail.setAlignment(Pos.TOP_RIGHT);
		showBoard();
		root.setTop(header);
		root.setBottom(null);
		root.setRight(actionRail);

		appShell.getChildren().setAll(root, modalScrim);
		scene = new Scene(appShell, 1200, 750, getBackgroundColor());
		refreshGameView();
		syncSoundscape();
		applyTheme();

		scene.addEventFilter(KeyEvent.KEY_PRESSED, new EventHandler<KeyEvent>() {
			@Override
			public void handle(KeyEvent event) {
				switch(event.getCode()) {
				case UP:
					handleMovement(Direction.UP);
					event.consume();
					break;
				case DOWN:
					handleMovement(Direction.DOWN);
					event.consume();
					break;
				case LEFT:
					handleMovement(Direction.LEFT);
					event.consume();
					break;
				case RIGHT:
					handleMovement(Direction.RIGHT);
					event.consume();
					break;
				default:
					break;
				}
			}
		});

		gameLoop = new AnimationTimer() {
			@Override
			public void handle(long now) {
				if(isBoardInteractive()) {
					player.tickRespawnEffect();
					player.getCurrentRoom().update();
				}
				syncSoundscape();
				refreshGameView();
				requestAutosaveIfNeeded();

				if(root.getCenter() == boardContainer && player.getGold() >= MAXIMUM_GOLD)
					showReplayPrompt("You won the game! Would you like to play again?");

				if(root.getCenter() == boardContainer && player.getLives() == 0)
					showReplayPrompt("You lost all your lives! Would you like to play again?");
			}
		};
		gameLoop.start();

		window.setOnCloseRequest(event -> {
			event.consume();
			beginShutdown();
		});

		window.setScene(scene);
		window.show();
		requestGameFocus();
	}
	
	//first half of the game, the console portion: 
	
	public static void main(String[] args) {
		//musicPlayer.play();
		launch(args);
//		do {
//			//playing music and introducing the player to the mechanics of the game.
//			musicPlayer.play();
//			String welcomeText = "Welcome to \"World of Ascii\"!!!\n";
//			welcomeText += "In this game you will put your luck and thinking skills to the test.\n";
//			welcomeText += "The game consists of two main parts: choosing and playing.\n";
//			welcomeText += "\"choosing\" is when you are given choices to pick from which will decide your fate, and is played inside of the console.\n";
//			welcomeText += "\"playing\" is when you are put inside of an ASCII world, where you will collect gold until you are ready to move on to the next stage.\n";
//			welcomeText += "press any key to start the game.";
//			
//			System.out.println(welcomeText);
//			
//			scan.next();
//			
//			//asking the player to choose a character
//			System.out.println("Choose your player from the menu, or create your own:\n");
//			System.out.println("(1): " + Player.brock_o_lee.toString2());
//			System.out.println("(2): " + Player.kanye_east.toString2());
//			System.out.println("(3): " + Player.not_so_sherlock.toString2());
//			System.out.println("(4): Create Your Own Character");
//			int choice = scan.nextInt();
//			
//			switch(choice) {
//			case 1:
//				player = Player.brock_o_lee;
//				break;
//			case 2:
//				player = Player.kanye_east;
//				break;
//			case 3:
//				player = Player.not_so_sherlock;
//				break;
//			default:
//				//asking user for details of custom player
//				System.out.println("Enter your player's name:");
//				String name = scan.next();
//				System.out.println("Enter your player's health: ");
//				int health = scan.nextInt();
//				if(health > 100)
//					health = 100;
//				if(health <= 0)
//					health = 0;
//				System.out.println("Enter your player's endurance: ");
//				int endurance = scan.nextInt();
//				if(endurance > 10)
//					endurance = 10;
//				if(endurance <= 0)
//					endurance = 0;
//				player = new Player(name, health, endurance);
//			}
//			
//			System.out.println("You chose: " + player.toString2());
//			
//			//giving the player the first choice
//			System.out.println();
//			System.out.println("You feel the weight of your eyelids pressing down, your legs aching as if walking a thousand miles.");
//			System.out.println("The blazing sun casts its scorching heat upon your skin, distoring the distance and picking at your integrity.");
//			System.out.println("You come across an oasis, its running stream tempting your shriveled throat.\n");
//			System.out.println("What do you do?");
//			System.out.println("(1): drink the river water to quench your days long thirst");
//			System.out.println("(2): continue on your journey");
//			System.out.println("(3): eat a frog frolicking within the stream");
//			int choice1 = scan.nextInt();
//			switch(choice1) {
//			case 1:
//				choice1();
//				break;
//			case 2:
//				choice2();
//				break;
//			case 3:
//				choice3();
//				break;
//			}
//			
//			//telling the player that they can continue to the javafx portion if their health is > 0, and launching the application
//			if(player.getHealth() > 0) {
//				System.out.println("You have successfully avaided your struggles in the desert, and spot a speck in the distance.");
//				System.out.println("Embarking on a journey, you set out to find what lies in the so called 'speck' which you see.");
//				System.out.println("You soon come to realize that it is a dungeon, and so you walk into it, unaware of the struggles to come.");
//				System.out.println("***THE NEXT PART OF YOUR JOURNEY HAS BEGUN!!! (open the window which has been opened by the program, use arrow keys to move)***");
//				System.out.println("Press any key to continue.");
//				scan.next();
//				launch(args);
//			//if the player's health is <= 0, tells player that they can play again
//			} else {
//				System.out.println("Your player has died!!! Thanks for playing!");
//				System.out.println("Would you like to play again? (Y/N)");
//				String choiceString = scan.next();
//				if(choiceString.equalsIgnoreCase("Y")) {
//					playAgain = true;
//				} else {
//					playAgain = false;
//				}	
//			}
//		} while(playAgain);
	}
	
	//choice1 method, which is called after the player chooses to drink the water
	public static void choice1() {
		System.out.println("\nYou feel the water slipping down your throat as if liquid gold, rejuvinating your soul.");
		System.out.println("But in the midst of your drinking, you spot a native american cheif out of the corner of your eye.");
		System.out.println("He comes marching towards you, clearly not happy with the precious water you drank out of his stream.");
		System.out.println("Behind him is a group of bulky individuals, cracking their knuckles and pounding their fists in preparation for your doom.\n");
		System.out.println("What do you do?");
		System.out.println("(1): fight will all your power back at the gang.");
		System.out.println("(2): run for your life!");
		System.out.println("(3): try to negotiate with the officers.");
		int choice = scan.nextInt();
		switch(choice) {
		case 1:
			//decreasing the player's health and endurance if they choose to fight the gang, and if they have low endurance
			if(player.getEndurance() < 5) {
				System.out.println("You crank back your arms to punch the daylight out of these people.");
				System.out.println("However, as your eyes grow increasingly more red in anger and your fists clench tighter, your endurance proves to low to fight back.");
				System.out.println("The gang pummel you into peices, leaving you a sore, miserable sack of black and blue.");
				player.setHealth(player.getHealth() - 70);
				player.setEndurance(player.getEndurance() - 2);
			}
			//decreasing the player's health and endurance if they have adequate endurance, but not as much if they have low endurance
			else {
				System.out.println("You kick the sand behind you and charge with all your might towards the gang.");
				System.out.println("Their bulging six-packs prove no struggle for you, as you effortlessly toss their bruised bodies behind you.");
				System.out.println("With only a few cuts and scratches on you, you walk triumphantly past the pile of moaning boadies and shake the dust of your hands.");
				player.setHealth(player.getHealth() - 20);
				player.setEndurance(player.getEndurance() - 1);
			}
			break;
		case 2:
			//decreasing the player's health and endurance if they choose to run from the gang, and if they have very low endurance
			if(player.getEndurance() <= 4) {
				System.out.println("You muster up all the energy left inside of you and make a run for it.");
				System.out.println("However, years of sitting on the couch playing video games have taken a toll on your physical capabilities.");
				System.out.println("Soon, the gang catch up with you and beat you until you beg them to stop.");
				player.setHealth(player.getHealth() - 70);
				player.setEndurance(player.getEndurance() - 1);
			//killing the player if they choose to run and if they have medium endurance (this is an example of randomness, since the player will not expect that a higher level of endurance could lead to their downfall
			} else if(player.getEndurance() <= 6) {
				System.out.println("Having run with all your energy for the past 20 minutes, you stop to catch your breath as you feel dribbles of sweat cascade down your face.");
				System.out.println("You seem to have lost the gang of ruthless native american killers.");
				System.out.println("However, in all the hurry you seem to have dropped your materials.");
				System.out.println("No matter how desperately you cry for help, the vast, barren land of the mojave desert does not aid in your favor.");
				System.out.println("The environment gets the best of you, taking you down to nothing but skin and bones as you slowly fade out of existence.");
				player.setHealth(0);
			//letting the player go unharmed if they have high endurance
			} else  {
				System.out.println("After running for nearly half an hour, you looking around you to see if anyone is near.");
				System.out.println("It seems you have lost the pack of ferocious natives.");
				System.out.println("You continue on your journey, unharmed by the experience you just went through.");
			}
			break;
		case 3:
			//killing the player if they choose to negotiate with the natives and if they have low endurance
			if(player.getEndurance() <= 5) {
				System.out.println("You try to make peace with the natives, explaining your difficult situation and need of resources.");
				System.out.println("However, the natives seem adamant to your plead, keeping the same expressions as they started with.");
				System.out.println("You nervously wait for their decision, but your efforts seem to be of no avail, the natives not budging at all.");
				System.out.println("Thanks your lack of skills, you wind up being a sacrifice to the gods, meeting your doom.");
				player.setHealth(0);
			//letting the player go unharmed if they have adequate endurance
			} else {
				System.out.println("As you state the situation you are in, the natives start to sympathize with your difficult disposition and let you go.");
				System.out.println("You walk unharmed from your encounter with the natives.");
			}
			break;
		}
		System.out.println("\n" + player.toString2());
	}
	
	//choice method called if the player chooses to continue on their journey
	public static void choice2() {
		System.out.println("\nYou continue on your quest for survival, searching endlessly for a sign of hope");
		System.out.println("A man approaches you, offering medicinal herbs as well as food and water.");
		System.out.println("Seeming to good to be true, you question the credibility of this person and their true intentions.");
		System.out.println("However, they assure you the only hope the best for you.");
		System.out.println("What do you do?");
		System.out.println("(1): reject the man's offer.");
		System.out.println("(2): accept the man's offer.");
		int choice = scan.nextInt();
		switch(choice) { 
		case 1:
			//killing the player if they choose to reject the man's offer and if they have low endurance
			if(player.getEndurance() < 4) {
				System.out.println("You turn down the man's 'to good to be true' offer, shaking your head to the utopia the man seems to promise.");
				System.out.println("The man reassures you that he is part of a non-profit organization, showing his dirt-covered ID to you.");
				System.out.println("Despite his effort, you stubbornly reject his offer and cross your arms.");
				System.out.println("Suddenly, the man snaps! He jumps onto you, and the rest is history, for you have met the end of your existence.");
				player.setHealth(0);
			//letting the player go free if they choose to reject the man's offer and if they have adequate endurance
			} else {
				System.out.println("You stubbornly reject the man's offer, slapping peculiarly gray bottle of water he holds in front of you onto the ground.");
				System.out.println("Threatened by your hostility, the ragged man backs off and scampers off into the vast desert.");
				System.out.println("You walk off unharmed from your encounter with the old man.");
			}
			break;
		case 2:
			//killing the player if they choose to accept the man's offer and if they have low-medium endurance
			if(player.getEndurance() < 6) {
				System.out.println("Happily accepting the man's scrumptious offerings, you dig into the mounds of food he presents to you.");
				System.out.println("However, in the midst of your greed-induced eating frenzy, you feel your throat starting to close up.");
				System.out.println("You watch helplessly as the man's once friendly smile now contorts into a evil grin.");
				System.out.println("Your throat feels sealed shut as you die an unsettling and easily avoidable death.");
				player.setHealth(0);
			//letting the player go free if they accept the man's offer and if they have high endurance
			} else {
				System.out.println("You accept the man's offerings, though only partially, as you drink only the water and walk away from him.");
				System.out.println("Although you feel slightly nauseous, your wise choice leaves you intact, only slightly hurt by the man's poisoned water.");
				System.out.println("You barely avaded the man's true intentions, which were to have you gobble up the mounds of food he presents to you, eventually meeting your doom.");
				System.out.println("You walk away unharmed from the experience.");
			}
			break;
		}
		System.out.println("\n" + player.toString2());
	}
	
	//choice which will be called when the player chooses to eat the frog
	public static void choice3() {
		System.out.println("\nAs you prepare to devour the tasty looking frog, the natives quickly snatch it out of your grasp and tell you to get a life.");
		System.out.println("In a fit of rage, you violently attack the bunch, losing the frog in the proccess.");
		System.out.println("After catching your breath, you sit down to feast on other organisms sitting in the river, being mindful that the natives are nearly knocked out, not completely dead.");
		System.out.println("What do you do?");
		System.out.println("(1): eat the delicious animals in the river.");
		System.out.println("(2): take the animals and flee.");
		int choice = scan.nextInt();
		
		switch(choice) {
		case 1:
			//killing the player regardless of their health / endurance
			System.out.println("As you sit down to eat the animals you have collected, you feel your knees give in to the delight of sitting, something you having experienced in nearly three days.");
			System.out.println("You devour the creatures, but in the corner of your eye, spot a native regaining conciousness.");
			System.out.println("You brush it off as no big deal, however, the know concious native punches you to pieces, leaving you be decomposed by the very animals you caught in the river.");
			player.setHealth(0);
			break;
		case 2:
			//letting the player go free regardless of their health / endurance if they escape with the animals
			System.out.println("You wisely take the animals and make a run for it, escaping out of the encounter with the natives as well as having a ample amount of food to survive.");
			break;
		}
		System.out.println("\n" + player.toString2());
	}
}
