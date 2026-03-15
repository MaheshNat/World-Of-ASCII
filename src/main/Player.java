package main;

import utils.*;

public class Player {
	public static final int START_ROW = 10;
	public static final int START_COL = 10;
	public static final int MAX_LIVES = 20;

	private static final int RESPAWN_INVULNERABILITY_FRAMES = 36;
	private static final int RESPAWN_FLASH_INTERVAL_FRAMES = 4;

	private int currentRow, currentCol, checkpointRow, checkpointCol; //variables to hold the location of the player in the room, as well as its previous checkpoint location
	private int gold; //variable to hold the amount of gold the player has; the game ends once the player collects all the gold
	private Room currentRoom; //Room variable stating the current room the player is in
	private Direction moveDirection; //Direction constant to store in which direction the player has moved
	private int lives; //the number of lives the player has; the game ends when the player has 0 lives
	private int invulnerabilityFramesRemaining;
	
	private String name; //name of the player
	private int health; //health (from 0 to 100)
	private int endurance; //endurance (from 0 to 10)
	
	//pre-set players
	public static Player brock_o_lee = new Player("Brock O' Lee", 40, 7);
	public static Player kanye_east = new Player("Kanye East", 60, 4);
	public static Player not_so_sherlock = new Player("Not So Sher - lock", 35, 9);
	
	//initialization block, used to set default attributes of player
	{
		currentRoom = Rooms.start;
		gold = 0;
		currentRow = START_ROW;
		currentCol = START_COL;
		checkpointRow = currentRow;
		checkpointCol = currentCol;
		lives = MAX_LIVES;
		
		for(Room room: Rooms.rooms)
			room.setPlayer(this);
	}
	
	//default constructor
	public Player() {
		health = 500;
		endurance = 500;
		name = "John Smith";
	}
	
	//specialized constructor
	public Player(String name, int health, int endurance) {
		this.name = name;
		this.health = health;
		this.endurance = endurance;
	}
	
	//getters and setters
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getHealth() {
		return health;
	}

	public void setHealth(int health) {
		this.health = health;
	}

	public int getEndurance() {
		return endurance;
	}

	public void setEndurance(int endurance) {
		this.endurance = endurance;
	}
	
	public int getCurrentRow() {
		return currentRow;
	}
	
	public void setCurrentRow(int currentRow) {
		this.currentRow = currentRow;
	}

	public int getCurrentCol() {
		return currentCol;
	}

	public void setCurrentCol(int currentCol) {
		this.currentCol = currentCol;
	}

	public Direction getMoveDirection() {
		return moveDirection;
	}
	
	public void setMoveDirection(Direction moveDirection) {
		this.moveDirection = moveDirection;
	}

	public int getCheckpointRow() {
		return checkpointRow;
	}

	public void setCheckpointRow(int checkpointRow) {
		this.checkpointRow = checkpointRow;
	}

	public int getCheckpointCol() {
		return checkpointCol;
	}

	public void setCheckpointCol(int checkpointCol) {
		this.checkpointCol = checkpointCol;
	}

	public int getGold() {
		return gold;
	}

	public void setGold(int gold) {
		this.gold = gold;
	}

	public Room getCurrentRoom() {
		return currentRoom;
	}

	public void setCurrentRoom(Room currentRoom) {
		this.currentRoom = currentRoom;
	}
	
	public boolean isBoundary(int row, int col) {
		return (currentRoom.getRawArray()[row][col] == '#');
	}
	
	public int getLives() {
		return lives;
	}
	
	public void setLives(int lives) {
		this.lives = lives;
	}
	
	public void decrementLives() {
		lives = lives - 1;
	}

	public boolean canTakeDamage() {
		return invulnerabilityFramesRemaining == 0;
	}

	public void damageAndRespawn() {
		if(!canTakeDamage())
			return;

		int damageRow = currentRow;
		int damageCol = currentCol;
		setCurrentRow(checkpointRow);
		setCurrentCol(checkpointCol);
		decrementLives();
		invulnerabilityFramesRemaining = RESPAWN_INVULNERABILITY_FRAMES;
		Main.playSound(SoundEffect.DAMAGE, damageRow, damageCol);
		Main.debug("Player damaged. Lives=%d checkpoint=(%d,%d) room=%s", lives, checkpointRow, checkpointCol, currentRoom.getName());
		Main.requestAutosave();
	}

	public void tickRespawnEffect() {
		if(invulnerabilityFramesRemaining > 0)
			invulnerabilityFramesRemaining--;
	}

	public boolean isVisibleForRender() {
		if(invulnerabilityFramesRemaining == 0)
			return true;

		return ((invulnerabilityFramesRemaining / RESPAWN_FLASH_INTERVAL_FRAMES) % 2) == 0;
	}
	
	//move method, used to move the player around the room
	public boolean move(Direction direction) {
		moveDirection = direction;
		int targetRow = currentRow;
		int targetCol = currentCol;

		switch(direction) {
		case UP:
			targetRow--;
			break;
		case DOWN:
			targetRow++;
			break;
		case LEFT:
			targetCol--;
			break;
		case RIGHT:
			targetCol++;
			break;
		}

		if(!currentRoom.contains(targetRow, targetCol))
			return false;

		char destination = currentRoom.getRawArray()[targetRow][targetCol];
		if(destination == '#')
			return false;

		if(destination == '@') {
			Block block = currentRoom.getBlockAt(targetRow, targetCol);
			if(block != null && block.getType() == BlockType.MOVABLE && block.tryPush(direction)) {
				currentRow = targetRow;
				currentCol = targetCol;
				return true;
			}
			return false;
		}

		currentRow = targetRow;
		currentCol = targetCol;
		return true;
	}

	public void clearTransientState() {
		invulnerabilityFramesRemaining = 0;
	}

	public GameSave.PlayerState toSaveState() {
		GameSave.PlayerState state = new GameSave.PlayerState();
		state.currentRoom = currentRoom.getName();
		state.currentRow = currentRow;
		state.currentCol = currentCol;
		state.checkpointRow = checkpointRow;
		state.checkpointCol = checkpointCol;
		state.gold = gold;
		state.lives = lives;
		state.name = name;
		state.health = health;
		state.endurance = endurance;
		return state;
	}

	public void applySaveState(GameSave.PlayerState state) {
		Room savedRoom = Rooms.roomsMap.get(state.currentRoom);
		currentRoom = savedRoom == null ? Rooms.start : savedRoom;
		currentRow = currentRoom.contains(state.currentRow, state.currentCol) ? state.currentRow : START_ROW;
		currentCol = currentRoom.contains(state.currentRow, state.currentCol) ? state.currentCol : START_COL;
		checkpointRow = currentRoom.contains(state.checkpointRow, state.checkpointCol) ? state.checkpointRow : currentRow;
		checkpointCol = currentRoom.contains(state.checkpointRow, state.checkpointCol) ? state.checkpointCol : currentCol;
		gold = Math.max(0, state.gold);
		lives = Math.max(0, Math.min(MAX_LIVES, state.lives));
		name = state.name;
		health = state.health;
		endurance = state.endurance;
		clearTransientState();
	}
	
	//toString method which is used in the beginning (console) part of the game
	public String toString2() {
		return "name: " + name + ", health: " + health + ", endurance: " + endurance;
	}
	
	//toString method which is used during the javafx portion of the game
	@Override
	public String toString() {
		return "row: " + currentRow + "\ncol: " + currentCol + "\ncheckpoint row: " + checkpointRow + "\ncheckpoint col: " + checkpointCol + "\ncurrent room: " + currentRoom.getName() + "\ngold: " + gold + "\nlives: " + lives;
	}
}
