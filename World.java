import java.util.ArrayList;
import java.util.Random;

public class World
{
    public static final int TILE_SIZE = 48;
    private char[][][] floors;
    private int currentFloor;
    private Random random;

    private int[] startRows = {41, 40, 40};
    private int[] startCols = {4, 4, 4};
    private int[] ghostRows = {18, 20, 22};
    private int[] ghostCols = {58, 62, 56};

    public World()
    {
        random = new Random();
        floors = new char[3][48][76];
        currentFloor = 0;
        for (int f = 0; f < floors.length; f++)
            for (int r = 0; r < floors[f].length; r++)
                for (int c = 0; c < floors[f][0].length; c++) floors[f][r][c] = '#';
        buildFloorOne();
        buildFloorTwo();
        buildFloorThree();
        currentFloor = 0;
    }

    private char[][] map() { return floors[currentFloor]; }

    private void buildFloorOne()
    {
        currentFloor = 0;
        carveBaseHospital();
        // front entrance/lobby start
        carveRoom(38, 1, 7, 14); // entrance lobby
        startRows[0] = 42; startCols[0] = 4;
        ghostRows[0] = 18; ghostCols[0] = 58;

        // enclosed stairwell to 2F: only reachable through 2-key door '1'
        buildLockedStairwellToNext(35, 57, '1');

        // keys and resources balanced for floor 1
        put(6, 12, 'B');       // blue key in waiting area
        put(21, 63, 'R');      // red key in pharmacy/storage
        put(8, 40, 'S');
        put(19, 18, 'H');
        put(24, 66, 'A');
        put(37, 9, 'T');
        put(26, 34, 'T');
        put(9, 66, 'T');      // extra antidote for fair toxic balance
        put(11, 56, 'S');

        // realistic hospital decorations
        addFloorOneDecorations();
    }

    private void buildFloorTwo()
    {
        currentFloor = 1;
        carveBaseHospital();
        startRows[1] = 40; startCols[1] = 4;
        ghostRows[1] = 20; ghostCols[1] = 62;

        // one-way entry area from stairwell, and locked stairwell to 3F
        carveRoom(37, 1, 7, 14);
        buildLockedStairwellToNext(35, 57, '2');

        put(7, 13, 'G');       // green key in patient ward
        put(20, 41, 'Y');      // yellow key near surgery
        put(33, 18, 'P');      // purple key in records wing
        put(6, 62, 'S');
        put(18, 18, 'H');
        put(23, 65, 'T');
        put(10, 35, 'T');
        put(35, 43, 'T');     // extra antidote for floor 2
        put(37, 42, 'A');
        put(35, 8, 'S');
        addFloorTwoDecorations();
    }

    private void buildFloorThree()
    {
        currentFloor = 2;
        carveBaseHospital();
        startRows[2] = 40; startCols[2] = 4;
        ghostRows[2] = 22; ghostCols[2] = 56;
        carveRoom(37, 1, 7, 14);

        // Antibody/lab objective and final electrical/elevator loop.
        put(6, 42, 'M');       // Antibody Antidote in research lab
        put(5, 12, 'O');       // Orange key in ICU
        put(22, 66, 'W');      // White key in toxic storage

        // Electrical switch room is fully enclosed, but it is NOT the spawn room.
        // The player enters 3F in the lower-left hall, explores for Orange/White,
        // then uses those keys to open this separate electrical room.
        addEnclosedRoom(31, 30, 11, 18, 36, 30, '3');
        put(36, 44, 'Q');

        // Elevator escape room is enclosed on the far right. Touching E only wins
        // after Antibody Antidote + electrical power are both completed.
        addEnclosedRoom(31, 57, 10, 14, 36, 57, '.');
        put(36, 66, 'E');

        put(8, 62, 'S');
        put(20, 18, 'H');
        put(38, 38, 'T');
        put(10, 63, 'T');
        put(26, 18, 'T');
        put(7, 17, 'T');      // extra antidote for floor 3
        put(24, 42, 'A');
        put(33, 65, 'S');
        addFloorThreeDecorations();
    }

    private void carveBaseHospital()
    {
        carveRoom(1, 1, 11, 21);
        carveRoom(1, 28, 11, 21);
        carveRoom(1, 55, 11, 18);
        carveRoom(16, 1, 12, 21);
        carveRoom(16, 28, 12, 21);
        carveRoom(16, 55, 12, 18);
        carveRoom(33, 1, 10, 21);
        carveRoom(33, 28, 10, 21);
        carveRoom(33, 55, 10, 18);
        connectRooms();
        addInteriorDividers();
    }

    private void connectRooms()
    {
        carveRoom(5, 22, 3, 6); carveRoom(5, 49, 3, 6);
        carveRoom(11, 9, 5, 5); carveRoom(11, 36, 5, 5); carveRoom(11, 63, 5, 5);
        carveRoom(21, 22, 3, 6); carveRoom(21, 49, 3, 6);
        carveRoom(28, 9, 5, 5); carveRoom(28, 36, 5, 5); carveRoom(28, 63, 5, 5);
        carveRoom(37, 22, 3, 6); carveRoom(37, 49, 3, 6);
    }

    private void addInteriorDividers()
    {
        carveWallLine(3, 10, 9, 10); carveWallLine(3, 37, 9, 37); carveWallLine(3, 64, 9, 64);
        carveWallLine(18, 11, 25, 11); carveWallLine(18, 37, 25, 37); carveWallLine(18, 64, 25, 64);
        carveWallLine(35, 11, 40, 11); carveWallLine(35, 37, 40, 37); carveWallLine(35, 64, 40, 64);
        put(6,10,'.'); put(6,37,'.'); put(6,64,'.');
        put(21,11,'.'); put(21,37,'.'); put(21,64,'.');
        put(38,11,'.'); put(38,37,'.'); put(38,64,'.');
    }

    private void buildLockedStairwellToNext(int top, int left, char doorChar)
    {
        addEnclosedRoom(top, left, 8, 13, top + 3, left, doorChar);
        put(top + 4, left + 7, 'U');
        put(top + 1, left + 3, 'L');
    }

    private void addFloorOneDecorations()
    {
        // Lobby / emergency / pharmacy
        char[][] d = {
            {'f',40, 8}, {'f',41, 8}, {'v', 5, 60}, {'v', 7, 60}, {'c', 10, 16}, {'c', 18, 62},
            {'h', 18, 6}, {'h', 20, 6}, {'b', 19, 9}, {'b', 23, 61}, {'d', 22, 60}, {'p', 9, 16},
            {'L', 6, 34}, {'L', 22, 40}, {'L', 36, 58}, {'b', 40, 13}, {'n', 27, 65}
        };
        placeDecor(d);
    }

    private void addFloorTwoDecorations()
    {
        char[][] d = {
            {'h', 5, 7}, {'h', 6, 16}, {'h', 18, 8}, {'h', 19, 17}, {'c', 18, 36}, {'c', 24, 66},
            {'n', 8, 12}, {'d', 20, 44}, {'p', 22, 61}, {'b', 21, 44}, {'b', 24, 63}, {'b', 34, 18},
            {'L', 5, 35}, {'L', 20, 63}, {'L', 36, 16}, {'v', 33, 15}, {'c', 36, 42}
        };
        placeDecor(d);
    }

    private void addFloorThreeDecorations()
    {
        char[][] d = {
            {'x', 5, 35}, {'x', 7, 45}, {'x', 20, 65}, {'h', 18, 10}, {'c', 20, 16}, {'v', 23, 66},
            {'d', 7, 42}, {'n', 21, 18}, {'p', 38, 39}, {'b', 6, 41}, {'b', 22, 67}, {'b', 36, 60},
            {'L', 5, 38}, {'L', 20, 12}, {'L', 36, 60}, {'x', 35, 39}, {'c', 33, 58}
        };
        placeDecor(d);
    }

    private void placeDecor(char[][] data)
    {
        for (int i = 0; i < data.length; i++) put((int)data[i][1], (int)data[i][2], data[i][0]);
    }

    private void put(int row, int col, char value)
    {
        if (row >= 0 && row < map().length && col >= 0 && col < map()[0].length) map()[row][col] = value;
    }

    private void carveRoom(int startRow, int startCol, int height, int width)
    {
        for (int r = startRow; r < startRow + height && r < map().length - 1; r++)
            for (int c = startCol; c < startCol + width && c < map()[0].length - 1; c++) put(r, c, '.');
    }

    private void addEnclosedRoom(int top, int left, int height, int width, int doorRow, int doorCol, char doorChar)
    {
        for (int r = top; r < top + height; r++)
            for (int c = left; c < left + width; c++)
                put(r, c, (r == top || r == top + height - 1 || c == left || c == left + width - 1) ? '#' : '.');
        put(doorRow, doorCol, doorChar);
    }

    private void carveWallLine(int r1, int c1, int r2, int c2)
    {
        if (r1 == r2) for (int c = Math.min(c1, c2); c <= Math.max(c1, c2); c++) put(r1, c, '#');
        else if (c1 == c2) for (int r = Math.min(r1, r2); r <= Math.max(r1, r2); r++) put(r, c1, '#');
    }

    public int getCurrentFloor() { return currentFloor; }
    public String getFloorName()
    {
        if (currentFloor == 0) return "1F Entrance / Emergency";
        if (currentFloor == 1) return "2F Patient Ward / Surgery";
        return "3F Lab / Electrical Wing";
    }
    public void setCurrentFloor(int floor) { if (floor >= 0 && floor < floors.length) currentFloor = floor; }
    public boolean canGoUp() { return currentFloor < floors.length - 1; }
    public boolean canGoDown() { return false; }

    public double getPlayerStartX(int floor) { return startCols[floor] * TILE_SIZE + TILE_SIZE / 2.0; }
    public double getPlayerStartY(int floor) { return startRows[floor] * TILE_SIZE + TILE_SIZE / 2.0; }

    public double[] getSafePlayerStart(int floor)
    {
        int oldFloor = currentFloor;
        setCurrentFloor(floor);
        int sr = startRows[floor];
        int sc = startCols[floor];
        if (canPlayerMoveToTile(sr, sc, new Player(tileCenterX(sc), tileCenterY(sr))))
        {
            currentFloor = oldFloor;
            return new double[] {tileCenterX(sc), tileCenterY(sr)};
        }
        for (int radius = 1; radius <= 8; radius++)
        {
            for (int r = sr - radius; r <= sr + radius; r++)
            {
                for (int c = sc - radius; c <= sc + radius; c++)
                {
                    if (canGhostMoveToTile(r, c))
                    {
                        currentFloor = oldFloor;
                        return new double[] {tileCenterX(c), tileCenterY(r)};
                    }
                }
            }
        }
        currentFloor = oldFloor;
        return new double[] {tileCenterX(4), tileCenterY(40)};
    }

    public double getGhostStartX(int floor) { return ghostCols[floor] * TILE_SIZE + TILE_SIZE / 2.0; }
    public double getGhostStartY(int floor) { return ghostRows[floor] * TILE_SIZE + TILE_SIZE / 2.0; }

    public char getTile(int row, int col)
    {
        if (row < 0 || row >= map().length || col < 0 || col >= map()[0].length) return '#';
        return map()[row][col];
    }

    public int[] findTile(char target)
    {
        for (int r = 0; r < map().length; r++)
            for (int c = 0; c < map()[0].length; c++) if (map()[r][c] == target) return new int[] {r, c};
        return null;
    }

    public boolean isResourceOrKey(char tile)
    {
        return tile == 'S' || tile == 'H' || tile == 'A' || tile == 'T' || tile == 'B' || tile == 'R' || tile == 'G'
            || tile == 'Y' || tile == 'P' || tile == 'O' || tile == 'W' || tile == 'M';
    }

    public boolean isDecoration(char tile)
    {
        return tile == 'L' || tile == 'Q' || tile == 'b' || tile == 'd' || tile == 'n' || tile == 'p' || tile == 'c'
            || tile == 'h' || tile == 'f' || tile == 'v' || tile == 'x';
    }

    public boolean canGhostMoveToTile(int row, int col)
    {
        char tile = getTile(row, col);
        return tile == '.' || tile == 'E' || tile == 'U' || isResourceOrKey(tile) || isDecoration(tile) || tile == '1' || tile == '2' || tile == '3';
    }

    public boolean canMoveToTile(int row, int col) { return canGhostMoveToTile(row, col); }

    public boolean canPlayerMoveToTile(int row, int col, Player player)
    {
        char tile = getTile(row, col);
        if (tile == '.' || tile == 'E' || isResourceOrKey(tile) || isDecoration(tile)) return true;
        if (tile == 'U')
        {
            if (currentFloor == 0) return player.canEnterFloor2();
            if (currentFloor == 1) return player.canEnterFloor3();
            return false;
        }
        if (tile == '1') return player.canEnterFloor2();
        if (tile == '2') return player.canEnterFloor3();
        if (tile == '3') return player.canEnterElectricalRoom();
        return false;
    }

    public boolean canStandAt(double x, double y)
    {
        return canGhostMoveToTile((int)(y / TILE_SIZE), (int)(x / TILE_SIZE));
    }
    public boolean canPlayerStandAt(double x, double y, Player player)
    {
        return canPlayerMoveToTile((int)(y / TILE_SIZE), (int)(x / TILE_SIZE), player);
    }

    public char collectItemAt(double x, double y)
    {
        int row = (int)(y / TILE_SIZE), col = (int)(x / TILE_SIZE);
        char tile = getTile(row, col);
        if (isResourceOrKey(tile)) { map()[row][col] = '.'; return tile; }
        return ' ';
    }

    public char openDoorAt(double x, double y, Player player)
    {
        int row = (int)(y / TILE_SIZE), col = (int)(x / TILE_SIZE);
        char tile = getTile(row, col);
        boolean canOpen = false;
        if (tile == '1') canOpen = player.canEnterFloor2();
        else if (tile == '2') canOpen = player.canEnterFloor3();
        else if (tile == '3') canOpen = player.canEnterElectricalRoom();
        if (canOpen) { map()[row][col] = '.'; return tile; }
        return ' ';
    }

    public boolean isSwitchAt(double x, double y) { return getTile((int)(y/TILE_SIZE), (int)(x/TILE_SIZE)) == 'Q'; }
    public boolean isExitAt(double x, double y) { return getTile((int)(y/TILE_SIZE), (int)(x/TILE_SIZE)) == 'E'; }
    public boolean isFlickeringLightAt(int row, int col) { return getTile(row, col) == 'L'; }
    public int getRows() { return map().length; }
    public int getCols() { return map()[0].length; }
    public double tileCenterX(int col) { return col * TILE_SIZE + TILE_SIZE / 2.0; }
    public double tileCenterY(int row) { return row * TILE_SIZE + TILE_SIZE / 2.0; }
    public int rowFromY(double y) { return (int)(y / TILE_SIZE); }
    public int colFromX(double x) { return (int)(x / TILE_SIZE); }

    public int[] getRandomFloorTile()
    {
        ArrayList<int[]> floorsList = new ArrayList<int[]>();
        for (int r = 0; r < map().length; r++)
            for (int c = 0; c < map()[0].length; c++) if (canGhostMoveToTile(r, c)) floorsList.add(new int[] {r, c});
        return floorsList.get(random.nextInt(floorsList.size()));
    }


    public int[][] getPatrolTiles()
    {
        if (currentFloor == 0)
        {
            return new int[][] { {6, 12}, {6, 40}, {21, 40}, {37, 12}, {37, 40} };
        }
        else if (currentFloor == 1)
        {
            return new int[][] { {7, 13}, {7, 40}, {20, 41}, {33, 18}, {37, 42}, {21, 63} };
        }
        else
        {
            return new int[][] { {5, 12}, {6, 42}, {22, 66}, {24, 42}, {36, 44}, {36, 66} };
        }
    }

    public boolean isNearFlickeringLight(double x, double y, double maxDistance)
    {
        for (int r = 0; r < map().length; r++)
            for (int c = 0; c < map()[0].length; c++) if (map()[r][c] == 'L')
            {
                double dx = tileCenterX(c) - x, dy = tileCenterY(r) - y;
                if (Math.sqrt(dx * dx + dy * dy) <= maxDistance) return true;
            }
        return false;
    }
}
