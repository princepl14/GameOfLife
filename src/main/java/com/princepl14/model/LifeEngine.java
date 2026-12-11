package com.princepl14.model;

import lombok.Getter;
import lombok.Setter;

import java.util.Random;

public class LifeEngine {

    public static final byte DEAD_STATE = 0;
    public static final byte NEWBORN_AGE = 1;
    public static final byte MATURE_AGE = 2;
    public static final byte BLOOM_AGE = 3;
    public static final byte OLD_AGE = 4;

    @Getter
    private final int rows;
    @Getter
    private final int columns;
    private byte[][] currentField;
    private byte[][] nextField;
    @Getter
    private int generation = 0;
    @Getter
    @Setter
    private boolean autoStopEnabled = true;

    private final WorldHistory history = new WorldHistory();

    public LifeEngine(int rows, int columns){
        this.rows = rows;
        this.columns = columns;
        this.currentField = new byte[rows][columns];
        this.nextField = new byte[rows][columns];
    }

    public boolean step(){
        for(int row = 0; row < rows; row++){
            for(int column = 0; column < columns; column++){
                int neighbors = countAliveNeighbors(row, column);
                nextField[row][column] = isAliveInNextGen(
                        currentField[row][column], neighbors)
                        ? (byte) Math.min(currentField[row][column] + 1, OLD_AGE)
                        : DEAD_STATE;
            }
        }
        boolean isStabilized = autoStopEnabled && history.isCycle(nextField);
        history.record(copyField(currentField));
        byte[][] temp = currentField;
        currentField = nextField;
        nextField = temp;
        generation++;
        return isStabilized;
    }
    public void seedRandom(double probability){
        Random random = new Random();
        for(int row = 0; row < rows; row++){
            for(int column = 0; column < columns; column++){
                currentField[row][column] = (random.nextDouble() < probability)
                        ? NEWBORN_AGE
                        : DEAD_STATE;
            }
        }
        generation = 0;
        history.clear();
    }
    private int countAliveNeighbors(int row, int column){
        int aliveNeighbors = 0;
        for(int deltaRow = -1; deltaRow <= 1; deltaRow++){
            for(int deltaColumn = -1; deltaColumn <= 1; deltaColumn++){
                if(deltaRow == 0 && deltaColumn == 0){continue;}//Пропуск самой клетки
                int neighborRow =
                        (row + deltaRow + currentField.length) % currentField.length;
                int neighborColumn =
                        (column + deltaColumn + currentField[row].length) % currentField[row].length;
                if(currentField[neighborRow][neighborColumn] != DEAD_STATE){
                    aliveNeighbors++;
                }
            }
        }
        return aliveNeighbors;
    }
    private boolean isAliveInNextGen(byte currentCell, int aliveNeighbors){
        if(currentCell != DEAD_STATE){
            return aliveNeighbors == 2 || aliveNeighbors == 3;
        }
        return aliveNeighbors == 3;
    }
    public boolean hasAliveCells(){
        return countAliveCells() > 0;
    }
    public int countAliveCells(){
        int aliveCells = 0;
        for (byte[] row : currentField) {
            for (byte cell : row) {
                if(cell != DEAD_STATE){aliveCells++;}
            }
        }
        return aliveCells;
    }
    private byte[][] copyField(byte[][] source){
        byte[][] copy = new byte[rows][columns];
        for(int i = 0; i < rows; i++){
            System.arraycopy(source[i], 0, copy[i], 0, columns);
        }
        return copy;
    }
    public void clear(){
        for(int row = 0; row < rows; row++){
            for(int column = 0; column < columns; column++){
                currentField[row][column] = DEAD_STATE;
            }
        }
        generation = 0;
        history.clear();
    }
    public void setCell(int row, int column, byte state){
        if(row >= 0 && row < rows && column >= 0 && column < columns){
            currentField[row][column] = state;
            history.clear();
        }
    }
    public byte getCellAge(int row, int column){
        return currentField[row][column];
    }

    public void spawnSignature(Pattern pattern, boolean clearBeforeSpawn){
        if(clearBeforeSpawn){
            clear();
        }
        byte[][] shape = pattern.getShape();
        int startRow = (rows - shape.length) / 2;
        int startColumn = (columns - shape[0].length) / 2;
        for(int i = 0; i < shape.length; i++){
            for(int j = 0; j < shape[i].length; j++){
                if(shape[i][j] == NEWBORN_AGE){
                    int targetRow = (startRow + i + rows) % rows;
                    int targetColumns = (startColumn + j + columns) % columns;
                    currentField[targetRow][targetColumns] = NEWBORN_AGE;
                }
            }
        }
        history.clear();
    }
    public void loadDestinyIntroScene() {
        clear();
        autoStopEnabled = false;
        int midRow = rows / 2;
        int travelerCol = columns / 4;
        int pyramidCol = (columns * 3) / 4;
        int radius = Math.min(rows, columns) / 5;
        for (int r = midRow - radius; r <= midRow + radius; r++) {
            for (int c = travelerCol - radius; c <= travelerCol + radius; c++) {
                int dr = r - midRow;
                int dc = c - travelerCol;
                if (dr * dr + dc * dc <= radius * radius) {
                    if (dr > radius * 0.6 && (c + r) % 2 == 0) continue;
                    setCell(r, c, OLD_AGE);
                }
            }
        }
        int pyramidHeight = radius * 2;
        int topRow = midRow - radius;
        for (int i = 0; i < pyramidHeight; i++) {
            int r = topRow + i;
            int halfWidth = (int) (i * 0.75);
            for (int c = pyramidCol - halfWidth; c <= pyramidCol + halfWidth; c++) {
                setCell(r, c, NEWBORN_AGE);
            }
        }
    }
}
