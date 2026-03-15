package main;

import java.util.*;
import java.io.FileNotFoundException;

import utils.*;

//class to house the room object, which houses several blocks and handles updating them as well as supplying each block with information about its surroundings
public class Room {
	private int rows, cols; //variables to store the size of the room's character array
	private ArrayList<Block> blocks; //arraylist to store the blocks which the room contains
	private String filepath; //filepath of the room
	private String name; //name of the room
	
	private char[][] rawArray; //array of the room which contains the entire room, including it's blankArray and its blocks
	private char[][] blankArray;
	private HashSet<String> randomEnemyRestrictedTiles = new HashSet<String>();
	
	private Player player; //player to which the room belongs
	private int lastLoggedBlockCount = -1;
	
	//room constructor
	public Room(int rows, int cols, String name, char[][] rawArray, char[][] blankArray, ArrayList<Block> blocks) {
		this.rows = rows;
		this.cols = cols;
		this.name = name;
		this.rawArray = rawArray;
		this.blankArray = blankArray;
		
		//setting all of its blocks to belong to 'this' room
		for(Block block: blocks) {
			block.setRoom(this);
		}
		
		this.blocks = blocks;
	}
	
	//method which is used to convert the player's current location along with the room's rawArray into a string for the game to display
	public String arrayToString() {
		String output = "";
		
		for(int i = 0; i < rawArray.length; i++) {
			for(int j = 0; j < rawArray[i].length; j++) {
				if(i == player.getCurrentRow() && j == player.getCurrentCol())
					output += 'P' + " ";
				else
					output += getRawArray()[i][j] + " ";
			}	
			output += "\n";
		}
		return output;
	}
	
	//getters and setters
	public int getRows() {
		return rows;
	}

	public void setRows(int rows) {
		this.rows = rows;
	}

	public int getCols() {
		return cols;
	}

	public void setCols(int cols) {
		this.cols = cols;
	}

	public ArrayList<Block> getBlocks() {
		return blocks;
	}

	public void setBlocks(ArrayList<Block> blocks) {
		this.blocks = blocks;
		for(Block block : blocks) {
			block.setRoom(this);
			if(player != null)
				block.setPlayer(player);
		}
	}

	public String getFilepath() {
		return filepath;
	}

	public void setFilepath(String filepath) {
		this.filepath = filepath;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	
	public char[][] getRawArray() {
		char[][] rawArray = FileReader.copy(blankArray);
		
		for(Block block: blocks) {
			rawArray[block.getRow()][block.getCol()] = BlockType.blockType2Character.get(block.getType());
		}
		return rawArray;
	}

	public void setRawArray(char[][] rawArray) {
		this.rawArray = rawArray;
	}
	
	public char[][] getBlankArray() {
		return blankArray;
	}
	
	public void setBlankArray(char[][] blankArray) {
		this.blankArray = blankArray;
	}

	private String tileKey(int row, int col) {
		return row + ":" + col;
	}

	public void addRandomEnemyRestrictedTile(int row, int col) {
		randomEnemyRestrictedTiles.add(tileKey(row, col));
	}

	public boolean isRandomEnemyRestrictedTile(int row, int col) {
		return randomEnemyRestrictedTiles.contains(tileKey(row, col));
	}

	public Player getPlayer() {
		return player;
	}

	public void setPlayer(Player player) {
		this.player = player;
		for(Block block: blocks)
			block.setPlayer(player);
	}

	public Block getBlockAt(int row, int col) {
		for(Block block : blocks) {
			if(block.getRow() == row && block.getCol() == col)
				return block;
		}
		return null;
	}

	public boolean contains(int row, int col) {
		return row >= 0 && row < rows && col >= 0 && col < cols;
	}

	public GameSave.RoomState toSaveState() {
		GameSave.RoomState state = new GameSave.RoomState();
		state.name = name;
		for(Block block : blocks)
			state.blocks.add(block.toSaveState());
		return state;
	}

	public void applySaveState(GameSave.RoomState state) {
		ArrayList<Block> savedBlocks = new ArrayList<Block>();
		for(GameSave.BlockState blockState : state.blocks)
			savedBlocks.add(Block.fromSaveState(blockState));
		setBlocks(savedBlocks);
	}
	
	public void update() {
		ArrayList<Block> snapshot = new ArrayList<Block>(blocks);
		if(Main.DEBUG && snapshot.size() >= 80 && snapshot.size() != lastLoggedBlockCount) {
			Main.debug("Room %s block count=%d", name, snapshot.size());
			lastLoggedBlockCount = snapshot.size();
		}
		for(Block block : snapshot) {
			if(blocks.contains(block))
				block.update();
		}
	}
}
