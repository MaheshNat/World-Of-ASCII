package main;

import java.util.ArrayList;

final class GameSave {
	static final int CURRENT_VERSION = 1;

	int version = CURRENT_VERSION;
	long savedAtEpochMillis = System.currentTimeMillis();
	PlayerState player = new PlayerState();
	ArrayList<RoomState> rooms = new ArrayList<RoomState>();

	static final class PlayerState {
		String currentRoom = "start";
		int currentRow = Player.START_ROW;
		int currentCol = Player.START_COL;
		int checkpointRow = Player.START_ROW;
		int checkpointCol = Player.START_COL;
		int gold;
		int lives = Player.MAX_LIVES;
		String name = "John Smith";
		int health = 500;
		int endurance = 500;
	}

	static final class RoomState {
		String name = "";
		ArrayList<BlockState> blocks = new ArrayList<BlockState>();
	}

	static final class BlockState {
		String type = "";
		int row;
		int col;
		int speed;
		int counter;
		int bulletSpeed;
		int value;
		String nextRoom = "";
		int nextRoomRow;
		int nextRoomCol;
		String direction = "";
	}
}
