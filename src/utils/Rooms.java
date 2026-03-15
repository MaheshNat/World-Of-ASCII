package utils;

import java.io.FileNotFoundException;
import java.util.*;
import main.*;

public class Rooms {
	//static room objects
	public static Room start;
	public static Room startRight;
	public static Room startUp;
	public static Room hallway;
	public static Room maze;
	public static Room startDown;
	
	//map and list of all rooms to locate a room from its name
	public static HashMap<String, Room> roomsMap = new HashMap<String, Room>();
	public static ArrayList<Room> rooms = new ArrayList<Room>();
	
	//initializing rooms and putting them intside of maps inside of a static initilizer block
	static {
		reloadRooms();
	}
	
	public static void reset() {
		reloadRooms();
	}

	private static void reloadRooms() {
		roomsMap.clear();
		rooms.clear();

		try {
			start = FileReader.getRoom("START");
			rooms.add(start);
			startRight = FileReader.getRoom("START_RIGHT");
			rooms.add(startRight);
			startUp = FileReader.getRoom("START_UP");
			rooms.add(startUp);
			hallway = FileReader.getRoom("HALLWAY");
			rooms.add(hallway);
			maze = FileReader.getRoom("MAZE");
			rooms.add(maze);
			startDown = FileReader.getRoom("START_DOWN");
			rooms.add(startDown);
		} catch (FileNotFoundException e) {
			throw new IllegalStateException("Failed to load room resources", e);
		}

		roomsMap.put("start", start);
		roomsMap.put("startRight", startRight);
		roomsMap.put("startUp", startUp);
		roomsMap.put("hallway", hallway);
		roomsMap.put("maze", maze);
		roomsMap.put("startDown", startDown);
	}
} 
