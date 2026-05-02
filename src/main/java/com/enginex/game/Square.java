package com.enginex.game;

public class Square {
    private final int row;
    private final int col;

    public Square(int row, int col) {
        if (row < 0 || row >= 8 || col < 0 || col >= 8) {
            throw new IllegalArgumentException("Square coordinates out of bounds: " + row + "," + col);
        }

        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public static Square fromString(String squareStr) {
        if (squareStr == null || squareStr.length() != 2) {
            throw new IllegalArgumentException("Invalid square string: " + squareStr);
        }
        char file = Character.toLowerCase(squareStr.charAt(0));
        char rank = squareStr.charAt(1);
        int col = file - 'a';
        int row = rank - '1';
        
        return new Square(row, col);
    }


    @Override
    public String toString() {
        return Board.toSquare(row, col);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Square square = (Square) o;
        return row == square.row && col == square.col;
    }

    @Override
    public int hashCode() {  // this function is injective for all valid squares, so we won't have collisions in hash-based collections
        return 8 * row + col;
    }

}
