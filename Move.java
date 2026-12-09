public class Move {
    public final int fromRow, fromCol, toRow, toCol;

    public Move(int fromRow, int fromCol, int toRow, int toCol) {
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
    }

    public static Move parse(String text) {
        String[] parts = text.trim().toUpperCase().split("\\s+");
        if (parts.length != 2 || !parts[0].matches("[A-G][1-7]") || !parts[1].matches("[A-G][1-7]")) {
            throw new IllegalArgumentException("Use C4 C5 format.");
        }
        return new Move('7' - parts[0].charAt(1), parts[0].charAt(0) - 'A',  '7' - parts[1].charAt(1), parts[1].charAt(0) - 'A');
    }

    public String toString() {
        return "" + (char) ('A' + fromCol) + (7 - fromRow) + " " + (char) ('A' + toCol) + (7 - toRow);
    }
}

