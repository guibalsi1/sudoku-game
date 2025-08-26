class SudokuModel {
    private int[][] board;
    private int[][] solution;
    private boolean[][] editable;
    private static final int SIZE = 9;

    public SudokuModel() {
        board = new int[SIZE][SIZE];
        solution = new int[SIZE][SIZE];
        editable = new boolean[SIZE][SIZE];
        generateNewGame();
    }

    public void generateNewGame() {
        // Gera uma solução válida
        generateSolution();

        // Copia a solução para o tabuleiro
        for (int i = 0; i < SIZE; i++) {
            System.arraycopy(solution[i], 0, board[i], 0, SIZE);
        }

        // Remove números aleatórios para criar o puzzle
        removeCells(40); // Remove 40 células para dificuldade média

        // Marca células editáveis
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                editable[i][j] = (board[i][j] == 0);
            }
        }
    }

    private void generateSolution() {
        // Limpa o tabuleiro
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                solution[i][j] = 0;
            }
        }

        // Preenche a diagonal principal
        fillDiagonal();

        // Resolve o resto do tabuleiro
        solveSudoku(solution, 0, 0);
    }

    private void fillDiagonal() {
        for (int i = 0; i < SIZE; i += 3) {
            fillBox(i, i);
        }
    }

    private void fillBox(int row, int col) {
        int[] nums = {1, 2, 3, 4, 5, 6, 7, 8, 9};
        shuffleArray(nums);

        int idx = 0;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                solution[row + i][col + j] = nums[idx++];
            }
        }
    }

    private void shuffleArray(int[] array) {
        for (int i = array.length - 1; i > 0; i--) {
            int index = (int) (Math.random() * (i + 1));
            int temp = array[index];
            array[index] = array[i];
            array[i] = temp;
        }
    }

    private boolean solveSudoku(int[][] grid, int row, int col) {
        if (row == SIZE - 1 && col == SIZE) {
            return true;
        }

        if (col == SIZE) {
            row++;
            col = 0;
        }

        if (grid[row][col] != 0) {
            return solveSudoku(grid, row, col + 1);
        }

        for (int num = 1; num <= SIZE; num++) {
            if (isValidMove(grid, row, col, num)) {
                grid[row][col] = num;

                if (solveSudoku(grid, row, col + 1)) {
                    return true;
                }
            }
            grid[row][col] = 0;
        }
        return false;
    }

    private void removeCells(int count) {
        while (count != 0) {
            int cellId = (int) (Math.random() * (SIZE * SIZE));
            int i = cellId / SIZE;
            int j = cellId % SIZE;

            if (board[i][j] != 0) {
                count--;
                board[i][j] = 0;
            }
        }
    }

    public boolean isValidMove(int row, int col, int num) {
        return isValidMove(board, row, col, num);
    }

    private boolean isValidMove(int[][] grid, int row, int col, int num) {
        // Verifica linha
        for (int x = 0; x < SIZE; x++) {
            if (grid[row][x] == num) {
                return false;
            }
        }

        // Verifica coluna
        for (int x = 0; x < SIZE; x++) {
            if (grid[x][col] == num) {
                return false;
            }
        }

        // Verifica box 3x3
        int startRow = row - row % 3;
        int startCol = col - col % 3;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (grid[i + startRow][j + startCol] == num) {
                    return false;
                }
            }
        }

        return true;
    }

    public void setValue(int row, int col, int value) {
        if (editable[row][col]) {
            board[row][col] = value;
        }
    }

    public int getValue(int row, int col) {
        return board[row][col];
    }

    public boolean isEditable(int row, int col) {
        return editable[row][col];
    }

    public boolean isGameComplete() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (board[i][j] == 0 || board[i][j] != solution[i][j]) {
                    return false;
                }
            }
        }
        return true;
    }

    public void clearCell(int row, int col) {
        if (editable[row][col]) {
            board[row][col] = 0;
        }
    }

    public void showSolution() {
        for (int i = 0; i < SIZE; i++) {
            System.arraycopy(solution[i], 0, board[i], 0, SIZE);
        }
    }
}