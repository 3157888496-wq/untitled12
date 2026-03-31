// File: SokobanGame.java

import java.util.*;
import java.io.*;

/**
 * Sokoban Game - Object-Oriented Programming Implementation
 * Course: Object-Oriented Programming
 *
 * Main Classes:
 * 1. GameObject - Base class for all game objects
 * 2. Player - Player character
 * 3. Box - Movable boxes
 * 4. Wall - Immovable walls
 * 5. Target - Target locations for boxes
 * 6. GameMap - Manages the game level
 * 7. GameEngine - Main game logic and control
 * 8. SokobanGame - Main class with entry point
 */

// ==================== CUSTOM EXCEPTIONS ====================
class GameException extends Exception {
    public GameException(String message) {
        super(message);
    }
}

class InvalidMoveException extends GameException {
    public InvalidMoveException(String message) {
        super(message);
    }
}

// ==================== ABSTRACT BASE CLASS ====================
abstract class GameObject {
    protected int x;
    protected int y;
    protected char symbol;

    public GameObject(int x, int y, char symbol) {
        this.x = x;
        this.y = y;
        this.symbol = symbol;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public char getSymbol() { return symbol; }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public abstract String getType();

    @Override
    public String toString() {
        return String.format("%s at (%d, %d)", getType(), x, y);
    }
}

// ==================== PLAYER CLASS ====================
class Player extends GameObject {
    private int movesCount;
    private int pushesCount;

    public Player(int x, int y) {
        super(x, y, 'P');
        this.movesCount = 0;
        this.pushesCount = 0;
    }

    // Overloaded constructor
    public Player(int x, int y, char symbol) {
        super(x, y, symbol);
        this.movesCount = 0;
        this.pushesCount = 0;
    }

    public void move(int dx, int dy) {
        this.x += dx;
        this.y += dy;
        movesCount++;
    }

    public void incrementPush() {
        pushesCount++;
    }

    public int getMovesCount() { return movesCount; }
    public int getPushesCount() { return pushesCount; }

    @Override
    public String getType() {
        return "Player";
    }
}

// ==================== BOX CLASS ====================
class Box extends GameObject {
    private boolean onTarget;

    public Box(int x, int y) {
        super(x, y, 'B');
        this.onTarget = false;
    }

    public void move(int dx, int dy) {
        this.x += dx;
        this.y += dy;
    }

    public boolean isOnTarget() { return onTarget; }
    public void setOnTarget(boolean onTarget) {
        this.onTarget = onTarget;
        this.symbol = onTarget ? 'X' : 'B';
    }

    @Override
    public String getType() {
        return onTarget ? "Box (on target)" : "Box";
    }
}

// ==================== WALL CLASS ====================
class Wall extends GameObject {
    public Wall(int x, int y) {
        super(x, y, '#');
    }

    @Override
    public String getType() {
        return "Wall";
    }
}

// ==================== TARGET CLASS ====================
class Target extends GameObject {
    private boolean occupied;

    public Target(int x, int y) {
        super(x, y, '.');
        this.occupied = false;
    }

    public boolean isOccupied() { return occupied; }
    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
        this.symbol = occupied ? 'X' : '.';
    }

    @Override
    public String getType() {
        return occupied ? "Target (occupied)" : "Target";
    }
}

// ==================== GAME MAP CLASS ====================
class GameMap {
    private int width;
    private int height;
    private char[][] mapData;
    private List<Wall> walls;
    private List<Target> targets;
    private List<Box> boxes;
    private Player player;

    public GameMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.mapData = new char[height][width];
        this.walls = new ArrayList<>();
        this.targets = new ArrayList<>();
        this.boxes = new ArrayList<>();
    }

    // Load map from string array
    public void loadMap(String[] mapLines) {
        this.height = mapLines.length;
        this.width = mapLines[0].length();
        this.mapData = new char[height][width];

        // Clear previous objects
        walls.clear();
        targets.clear();
        boxes.clear();
        player = null;

        for (int y = 0; y < height; y++) {
            String row = mapLines[y];
            for (int x = 0; x < width; x++) {
                char ch = row.charAt(x);
                mapData[y][x] = ch;

                switch(ch) {
                    case '#':
                        walls.add(new Wall(x, y));
                        break;
                    case 'P':
                        player = new Player(x, y);
                        break;
                    case 'B':
                        boxes.add(new Box(x, y));
                        break;
                    case '.':
                        targets.add(new Target(x, y));
                        break;
                    case 'X':
                        // Box on target
                        Box box = new Box(x, y);
                        box.setOnTarget(true);
                        boxes.add(box);
                        Target target = new Target(x, y);
                        target.setOccupied(true);
                        targets.add(target);
                        break;
                }
            }
        }

        // Update target status for boxes
        updateAllTargets();
    }

    private void updateAllTargets() {
        for (Target target : targets) {
            boolean occupied = false;
            for (Box box : boxes) {
                if (box.getX() == target.getX() && box.getY() == target.getY()) {
                    occupied = true;
                    box.setOnTarget(true);
                    break;
                }
            }
            target.setOccupied(occupied);
        }
    }

    public boolean isWall(int x, int y) {
        for (Wall wall : walls) {
            if (wall.getX() == x && wall.getY() == y) {
                return true;
            }
        }
        return false;
    }

    public Box getBoxAt(int x, int y) {
        for (Box box : boxes) {
            if (box.getX() == x && box.getY() == y) {
                return box;
            }
        }
        return null;
    }

    public Target getTargetAt(int x, int y) {
        for (Target target : targets) {
            if (target.getX() == x && target.getY() == y) {
                return target;
            }
        }
        return null;
    }

    public boolean movePlayer(int dx, int dy) throws InvalidMoveException {
        if (player == null) {
            return false;
        }

        int newX = player.getX() + dx;
        int newY = player.getY() + dy;

        // Check if position is valid
        if (!isValidPosition(newX, newY)) {
            throw new InvalidMoveException("Cannot move into wall!");
        }

        // Check if there's a box
        Box box = getBoxAt(newX, newY);
        if (box != null) {
            // Try to move the box
            if (!moveBox(box, dx, dy)) {
                throw new InvalidMoveException("Cannot push box!");
            }
            player.incrementPush();
        }

        // Move player
        player.move(dx, dy);
        return true;
    }

    private boolean moveBox(Box box, int dx, int dy) {
        int newX = box.getX() + dx;
        int newY = box.getY() + dy;

        // Check if box can move to new position
        if (!isValidPosition(newX, newY) || getBoxAt(newX, newY) != null) {
            return false;
        }

        // Update target status for old position
        Target oldTarget = getTargetAt(box.getX(), box.getY());
        if (oldTarget != null) {
            oldTarget.setOccupied(false);
            box.setOnTarget(false);
        }

        // Move box
        box.move(dx, dy);

        // Update target status for new position
        Target newTarget = getTargetAt(newX, newY);
        if (newTarget != null) {
            newTarget.setOccupied(true);
            box.setOnTarget(true);
        }

        return true;
    }

    private boolean isValidPosition(int x, int y) {
        return !isWall(x, y);
    }

    public void render() {
        // Create empty map
        char[][] display = new char[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                display[y][x] = ' ';
            }
        }

        // Draw walls
        for (Wall wall : walls) {
            display[wall.getY()][wall.getX()] = wall.getSymbol();
        }

        // Draw targets (only if not occupied by box)
        for (Target target : targets) {
            if (!target.isOccupied()) {
                display[target.getY()][target.getX()] = target.getSymbol();
            }
        }

        // Draw boxes
        for (Box box : boxes) {
            display[box.getY()][box.getX()] = box.getSymbol();
        }

        // Draw player
        if (player != null) {
            display[player.getY()][player.getX()] = player.getSymbol();
        }

        // Update map data
        this.mapData = display;
    }

    public void display() {
        render();
        System.out.println("\n=== SOKOBAN ===\n");
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                System.out.print(mapData[y][x]);
            }
            System.out.println();
        }
        System.out.println();
    }

    public boolean isLevelComplete() {
        for (Target target : targets) {
            if (!target.isOccupied()) {
                return false;
            }
        }
        return true;
    }

    // Getter methods
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public Player getPlayer() { return player; }
    public List<Box> getBoxes() { return boxes; }
    public List<Target> getTargets() { return targets; }
    public List<Wall> getWalls() { return walls; }
}

// ==================== GAME ENGINE CLASS ====================
class GameEngine {
    private GameMap currentMap;
    private int currentLevel;
    private boolean isRunning;
    private Scanner scanner;
    private Map<Integer, String[]> levels;

    public GameEngine() {
        this.currentLevel = 1;
        this.isRunning = true;
        this.scanner = new Scanner(System.in);
        this.levels = new HashMap<>();
        initializeLevels();
    }

    private void initializeLevels() {
        // Level 1 - Simple
        String[] level1 = {
                "########",
                "#      #",
                "#  .P  #",
                "#  B   #",
                "#  .   #",
                "#      #",
                "########"
        };

        // Level 2 - More complex
        String[] level2 = {
                "  ####  ",
                "###  ###",
                "#  B   #",
                "# P.B. #",
                "#   B  #",
                "###  ###",
                "  ####  "
        };

        // Level 3 - Classic sokoban
        String[] level3 = {
                "  #####",
                "###   #",
                "#.PB  #",
                "### B #",
                "# #B .#",
                "#    .#",
                "#####"
        };

        // Level 4 - Challenge
        String[] level4 = {
                "  #######",
                "###     #",
                "#   ### #",
                "# #B  . #",
                "#  P B# #",
                "### #  .#",
                "  #   ##",
                "  #####"
        };

        levels.put(1, level1);
        levels.put(2, level2);
        levels.put(3, level3);
        levels.put(4, level4);
    }

    public void start() {
        System.out.println("=== SOKOBAN GAME ===");
        System.out.println("Move the boxes (B) to the targets (.)");
        System.out.println("Controls: W=Up, A=Left, S=Down, D=Right");
        System.out.println("         R=Reset, Q=Quit");
        System.out.println("======================================");

        loadLevel(currentLevel);

        while (isRunning) {
            displayGameInfo();
            currentMap.display();

            if (currentMap.isLevelComplete()) {
                System.out.println("\nCONGRATULATIONS! Level " + currentLevel + " completed!");

                if (currentLevel < levels.size()) {
                    currentLevel++;
                    System.out.println("Loading level " + currentLevel + "...\n");
                    loadLevel(currentLevel);
                    continue;
                } else {
                    System.out.println("YOU WIN! All levels completed!");
                    break;
                }
            }

            System.out.print("Enter move (W/A/S/D/R/Q): ");
            String input = scanner.nextLine().trim().toUpperCase();

            if (input.isEmpty()) {
                continue;
            }

            char command = input.charAt(0);

            switch (command) {
                case 'W':
                    tryMove(0, -1);
                    break;
                case 'A':
                    tryMove(-1, 0);
                    break;
                case 'S':
                    tryMove(0, 1);
                    break;
                case 'D':
                    tryMove(1, 0);
                    break;
                case 'R':
                    resetLevel();
                    break;
                case 'Q':
                    isRunning = false;
                    System.out.println("Thanks for playing!");
                    break;
                default:
                    System.out.println("Invalid command! Use W/A/S/D to move, R to reset, Q to quit.");
            }
        }

        scanner.close();
    }

    private void tryMove(int dx, int dy) {
        try {
            if (currentMap.movePlayer(dx, dy)) {
                // Move successful
            }
        } catch (InvalidMoveException e) {
            System.out.println("Cannot move: " + e.getMessage());
        }
    }

    private void loadLevel(int level) {
        if (levels.containsKey(level)) {
            currentMap = new GameMap(0, 0);
            currentMap.loadMap(levels.get(level));
        } else {
            System.out.println("Level " + level + " not found!");
            isRunning = false;
        }
    }

    private void resetLevel() {
        loadLevel(currentLevel);
        System.out.println("Level reset!");
    }

    private void displayGameInfo() {
        if (currentMap != null && currentMap.getPlayer() != null) {
            Player player = currentMap.getPlayer();
            System.out.println("Level: " + currentLevel +
                    " | Moves: " + player.getMovesCount() +
                    " | Pushes: " + player.getPushesCount());

            int completed = 0;
            int total = currentMap.getTargets().size();
            for (Target target : currentMap.getTargets()) {
                if (target.isOccupied()) completed++;
            }
            System.out.println("Targets: " + completed + "/" + total);
            System.out.println("----------------------");
        }
    }
}

// ==================== MAIN CLASS ====================
public class SokobanGame {
    public static void main(String[] args) {
        try {
            GameEngine game = new GameEngine();
            game.start();
        } catch (Exception e) {
            System.err.println("Error running game: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

// ==================== TEST CLASS ====================
class SokobanTest {
    public static void main(String[] args) {
        System.out.println("=== SOKOBAN TEST SUITE ===\n");

        // Test 1: Create objects
        System.out.println("Test 1: Creating game objects...");
        Player player = new Player(2, 2);
        Box box = new Box(3, 3);
        Wall wall = new Wall(0, 0);
        Target target = new Target(4, 4);

        System.out.println("- Player: " + player);
        System.out.println("- Box: " + box);
        System.out.println("- Wall: " + wall);
        System.out.println("- Target: " + target);
        System.out.println("✓ Test 1 passed\n");

        // Test 2: Map loading
        System.out.println("Test 2: Testing map loading...");
        String[] testMap = {
                "#####",
                "#P B#",
                "# . #",
                "#####"
        };

        GameMap map = new GameMap(0, 0);
        map.loadMap(testMap);
        map.display();
        System.out.println("✓ Test 2 passed\n");

        // Test 3: Movement
        System.out.println("Test 3: Testing movement...");
        try {
            map.movePlayer(1, 0); // Move right
            map.display();
            System.out.println("✓ Test 3 passed\n");
        } catch (Exception e) {
            System.out.println("✗ Test 3 failed: " + e.getMessage());
        }

        // Test 4: Game completion check
        System.out.println("Test 4: Testing game completion...");
        System.out.println("Level complete? " + map.isLevelComplete());
        System.out.println("✓ Test 4 passed\n");

        System.out.println("All tests completed!");
    }
}