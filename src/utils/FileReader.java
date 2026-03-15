package utils;

import java.util.*;
import java.io.*;
import main.*;

public class FileReader {

	public static Room getRoom(String resourceName) throws FileNotFoundException {
		InputStream inputStream = FileReader.class.getResourceAsStream("/utils/" + resourceName);
		if(inputStream == null) {
			throw new FileNotFoundException("Missing room resource: " + resourceName);
		}

		try(Scanner scan = new Scanner(inputStream)) {
			String name = scan.nextLine();
			int rows = Integer.parseInt(scan.nextLine());
			int cols = Integer.parseInt(scan.nextLine());
			char[][] rawArray = new char[rows][cols];

			for(int i = 0; i < rows; i++) {
				rawArray[i] = scan.nextLine().toCharArray();
			}

			char[][] blankArray = copy(rawArray);

			for(int i = 0; i < blankArray.length; i++) {
				for(int j = 0; j < blankArray[i].length; j++) {
					if(blankArray[i][j] != '#' && blankArray[i][j] != '.') {
						if(blankArray[i][j] == 'D')
							blankArray[i][j] = '#';
						else
							blankArray[i][j] = '.';
					}
				}
			}

			ArrayList<String> objectLines = new ArrayList<String>();
			while(scan.hasNextLine()) {
				String line = scan.nextLine().trim();
				if(!line.isEmpty())
					objectLines.add(line);
			}

			ArrayList<Block> blocks = getBlocks(objectLines);
			Room room = new Room(rows, cols, name, rawArray, blankArray, blocks);
			room.setFilepath(resourceName);
			applyRoomDirectives(room, objectLines);
			return room;
		}
	}

	//method to test if a specific character is a boundary (#, D, or @), given a row, col, and an array of characters
	public static boolean isBoundary(int row, int col, char[][] array) {
		return (array[row][col] == '#') || (array[row][col] == 'D') || (array[row][col] == '@');
	}
	
	//method to test if a specific character is a boundary (#, D, or @)
	public static boolean isBoundary(char character) {
		return (character == '#') || (character == 'D') || (character == '@');
	}
	
	//copy method to copy the elements in one char[][] to another
	public static char[][] copy(char[][] input) {
		char[][] output = new char[input.length][input[0].length];
		
		for(int i = 0; i < input.length; i++) {
			for(int j = 0; j < input[i].length; j++) {
				output[i][j] = input[i][j];
			}
		}
		
		return output;
	}

	//method which returns an arraylist of block objects from a file
	public static ArrayList<Block> getBlocks(ArrayList<String> lines) {
		ArrayList<Block> blocks = new ArrayList<Block>();
		
		for(String str : lines) {
			String[] parts = str.split(" ");
			String type = parts[0];
			if(type.equals("XRF"))
				continue;
			int row = Integer.parseInt(parts[1]);
			int col = Integer.parseInt(parts[2]);
			
			switch(type) {
			case "D":
				String nextRoom = parts[3];
				int nextRoomRow = Integer.parseInt(parts[4]);
				int nextRoomCol = Integer.parseInt(parts[5]);
				Block block = new Block(row, col, nextRoom, nextRoomRow, nextRoomCol);
				blocks.add(block);
				break;
			case "G":
				int value = Integer.parseInt(parts[3]);
				Block block1 = new Block(row, col, value);
				blocks.add(block1);
				break;
			case "C":
				Block block2 = new Block(row, col, BlockType.CHECKPOINT);
				blocks.add(block2);
				break;
			case "@":
				Block block3 = new Block(row, col, BlockType.MOVABLE);
				blocks.add(block3);
				break;
			case "+":
				int speed = Integer.parseInt(parts[4]);
				int bulletSpeed = Integer.parseInt(parts[5]);
				Block block4 = new Block(row, col, Direction.valueOf(parts[3]), speed, bulletSpeed);
				blocks.add(block4);
				break;
			case "o":
				int speed1 = Integer.parseInt(parts[4]);
				Block block5 = new Block(row, col, BlockType.CANNONBALL, Direction.valueOf(parts[3]), speed1);
				blocks.add(block5);
				break;
			case "S":
				int speed2 = Integer.parseInt(parts[4]);
				Block block6 = new Block(row, col, BlockType.HORIZONTAL_ENEMY, Direction.valueOf(parts[3]), speed2);
				blocks.add(block6);
				break;
			case "X":
				int speed3 = Integer.parseInt(parts[3]);
				Block block7 = new Block(row, col, BlockType.RANDOM_ENEMY, Direction.UP, speed3);
				blocks.add(block7);
				break;
			case "T":
				Block block8 = new Block(row, col, BlockType.STATIC_ENEMY);
				blocks.add(block8);
				break;
			}
		}
		return blocks;
	}

	public static void applyRoomDirectives(Room room, ArrayList<String> lines) {
		for(String str : lines) {
			String[] parts = str.split(" ");
			if(parts[0].equals("XRF"))
				room.addRandomEnemyRestrictedTile(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
		}
	}
}
