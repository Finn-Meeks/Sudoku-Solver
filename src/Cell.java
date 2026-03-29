import java.util.ArrayList;

public class Cell {
	ArrayList<Integer> possibleValues;
	
	int row;
	int column;
	
	public Cell(int value, int row, int column) {
		possibleValues = new ArrayList<Integer>();
		
		this.row = row;
		this.column = column;
		
		if (value == 0) {
			for (int i = 1; i <= 9; i++) {
				possibleValues.add(i);
			}
		} else {
			possibleValues.add(value);
		}
	}
	
	public Cell(int row, int column) {
		possibleValues = new ArrayList<Integer>();
		
		this.row = row;
		this.column = column;
		
		for (int i = 1; i <= 9; i++) {
			possibleValues.add(i);
		}
	}
	
	public Cell clone() {
		Cell clone = new Cell(row, column);
		clone.possibleValues = new ArrayList<Integer>();
		for (int value : possibleValues) {
			clone.possibleValues.add(value);
		}

		return clone;
	}
}
