import java.util.Scanner;
import java.util.Arrays;
import java.util.ArrayList;


public class SudokuSolver {
	
	public static void main(String[] args) {
		Cell[][] puzzle = getPuzzleInput();
		printSudoku(puzzle);
		//System.out.println(valueAtLocationMightBeValid(2, 0, 0, puzzle));
		printSudoku(solveSudoku(puzzle));
	}
	
	public static Cell[][] getPuzzleInput() {
		Scanner scnr = new Scanner(System.in);
		
		System.out.print("Enter the sudoko, row by row, to be solved. Enter 81 (9x9) integers seperated by spaces.\nEnter 0 for ungiven cells.\n");
		
		Cell[][] output = new Cell[9][9];
		
		for (int i = 0; i < 9; i ++) {
			for (int j = 0; j < 9; j ++) {
				int value = scnr.nextInt();
				output[i][j] = new Cell(value, i, j);
			}
		}
		
		scnr.close();
		
		return output;
	}
	
	public static void printSudoku(Cell[][] sudoku) {
		System.out.print("\n\n");
		
		System.out.println("-------------------------");
		
		String row;
		for (int i = 0; i < 9; i ++) {
			row = "| ";
			for (int j = 0; j < 9; j++) {
				String value;
				if (sudoku[i][j].possibleValues.size() > 0) {
					value = Integer.toString(sudoku[i][j].possibleValues.get(0));
				} else {
					value = "~";
				}
				
				if (sudoku[i][j].possibleValues.size() > 1) {
					value = "□";
					//value += ".";
				}
				row += value + " ";
				if ((double)(j+1) % 3.0 == 0) {
					row += "| ";
				}
			}
			System.out.println(row);
			if ((double)(i+1) % 3.0 == 0) {
				System.out.println("-------------------------");
			}
		}
		
		System.out.print("\n\n");
	}
	

	private static boolean valueAtLocationMightBeValid(int value, int locationRow, int locationColumn, Cell[][] sudoku) {
		Cell checkingCell;
		
		if (sudoku[locationRow][locationColumn].possibleValues.size() == 0) {
			return false;
		}
		
		// check same row
		for (int i = 0; i < 9; i ++) {
			checkingCell = sudoku[locationRow][i];
			if (checkingCell.possibleValues.size() == 0) {
				return false;
			}
			if (checkingCell.possibleValues.size() > 1) {
				continue;
			}
			if (i == locationColumn) {
				continue;
			}
			if (checkingCell.possibleValues.get(0) == value) {
				return false;
			}
		}
		
		// check same column
		for (int i = 0; i < 9; i ++) {
			checkingCell = sudoku[i][locationColumn];
			if (checkingCell.possibleValues.size() == 0) {
				return false;
			}
			if (checkingCell.possibleValues.size() > 1) {
				continue;
			}
			if (i == locationRow) {
				continue;
			}
			if (checkingCell.possibleValues.get(0) == value) {
				return false;
			}
		}
		
		//check same region
		int regionColumn = (locationColumn / 3) * 3;
		int regionRow = (locationRow / 3) * 3;
		for (int i = regionColumn; i <= regionColumn + 2; i ++) {
			for (int j = regionRow; j <= regionRow + 2; j ++) {
				checkingCell = sudoku[j][i];
				if (checkingCell.possibleValues.size() == 0) {
					return false;
				}
				if (checkingCell.possibleValues.size() > 1) {
					continue;
				}
				if (j == locationRow && i == locationColumn) {
					continue;
				}
				if (checkingCell.possibleValues.get(0) == value) {
					return false;
				}
			}
		}
		
		
		return true;
	}
	
	private static CollapseStatus collapseSudokuPossibleValues(Cell[][] sudoku) {
		if (isSudokuSolved(sudoku)) {
			return CollapseStatus.COLLAPSED_NO_VALUES;
		}
		CollapseStatus collapseStatus = CollapseStatus.COLLAPSED_NO_VALUES;
		for (int i = 0; i < sudoku.length; i ++) {
			for (int j = 0; j < sudoku.length; j ++) {
				Cell currentCell = sudoku[i][j];
				if (currentCell.possibleValues.size() == 1) {
					continue;
				}
				for (int k = currentCell.possibleValues.size() - 1; k >= 0; k --) {
					Integer value = currentCell.possibleValues.get(k);
					if (! valueAtLocationMightBeValid(value, i, j, sudoku)) {
						//System.out.println("ruled out value " + value + " at cell (" + j + "," + i + ")");
						currentCell.possibleValues.remove(currentCell.possibleValues.indexOf(value));
						if (currentCell.possibleValues.size() == 0) {
							//System.out.println("ran into conflict at cell (" + j + "," + i + ")");
							return CollapseStatus.RAN_INTO_CONFLICT;
						}
						collapseStatus = CollapseStatus.COLLAPSED_VALUES;
					}
				}
			}
		}
		return collapseStatus;
	}
	
	private static Cell[][] deepCloneSudoku(Cell[][] sudoku) {
		Cell[][] clonedSudoku = new Cell[9][9];
		for (int i = 0; i < sudoku.length; i ++) {
			for (int j = 0; j < sudoku.length; j ++) {
				Cell oldCell = sudoku[i][j];
				clonedSudoku[i][j] = oldCell.clone();
			}
		}
		return clonedSudoku;
	}
	
	private static boolean isSudokuSolved(Cell[][] sudoku) {
		for (int i = 0; i < 9; i ++) {
			for (int j = 0; j < 9; j ++) {
				if (sudoku[i][j] == null) {
					return false;
				}
				if (sudoku[i][j].possibleValues.size() != 1) {
					return false;
				}
			}
		}
		return true;
	}
	
	// for debugging
	private static void printNumCollapsed(Cell[][] sudoku) {
		int counter = 0;
		for (int i = 0; i < 9; i ++) {
			for (int j = 0; j < 9; j ++) {
				if (sudoku[i][j].possibleValues.size() == 1) {
					counter ++;
				}
			}
		}
		System.out.println(counter);
	}
	
	private static Cell[][] solveSudoku(Cell[][] sudoku) {
		CollapseStatus collapseStatus;
		Cell lowestValueCell;
		Cell[][] clone;
		Cell[][] solution;
		while (true) {
			collapseStatus = collapseSudokuPossibleValues(sudoku);
			if (collapseStatus == CollapseStatus.RAN_INTO_CONFLICT) {
				//System.out.println("ran into conflict, backtracking");
				return sudoku;
			}
			if (isSudokuSolved(sudoku)) {
				System.out.println("sudoku complete");
				return(sudoku);
			}
			
			if (collapseStatus == CollapseStatus.COLLAPSED_NO_VALUES) {
				//System.out.println("no cells collapsed, cant collapse any more cells");
				lowestValueCell = getLeastNumValuesCell(sudoku);
				for (int value : lowestValueCell.possibleValues) { 
					//System.out.println("Exploring option with value " + value + " at cell (" + cell.column + "," + cell.row + ")");
					clone = deepCloneSudoku(sudoku);
					clone[lowestValueCell.row][lowestValueCell.column] = new Cell(value, lowestValueCell.row, lowestValueCell.column);
					solution = solveSudoku(clone);
					if (isSudokuSolved(solution)) {
						return solution;
					}
				}	
				//System.out.println("branch fully explored, backtracking");
				return sudoku;
			}
		}
	}
	
	private static Cell getLeastNumValuesCell(Cell[][] sudoku) {
		Cell currentCell;
		
		Cell lowestCell = null;
		int leastNumValues = 9;
		for (int i = 0; i < 9; i ++) {
			for (int j = 0; j < 9; j ++) {
				currentCell = sudoku[i][j];
				if (currentCell.possibleValues.size() <= 1) {
					continue;
				}
				if (currentCell.possibleValues.size() < leastNumValues) {
					leastNumValues = currentCell.possibleValues.size();
					lowestCell = currentCell;
				}
			}
		}
		
		return lowestCell;
	}
}
