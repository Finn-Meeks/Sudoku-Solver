A sudoku solving algorithm written in Java.

Sudoku is a game played on a 9x9 grid subdivided in to 3x3 regions. Some cells are pre-filled with numbers
which cannot be changed. The remaining cells must be filled in according to the following rules:
  1. Each row must contain every number 1-9 without repeats.
  2. Each column must contain every number 1-9 without repeats.
  3. Each region must contain every number 1-9 without repeats.

The solving algorithm keeps track of all the possible values that each cell can have based on the rules above.
It then iteratively 'collapses' the cells by ruling out values which the cell cannot contain. When it gets stuck,
it rules out a value from a cell arbitrarily and continues. If it turns out that it made an incorrect choice, it
backtracks and makes a different choice using recursion. Eventually, it will always arrive at the correct solution.

<img width="803" height="839" alt="image" src="https://github.com/user-attachments/assets/eb7eb443-0b1d-4434-b2d7-eae072a1943f" />
