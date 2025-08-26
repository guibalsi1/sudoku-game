
class SudokuController {
    private final SudokuModel model;
    private final SudokuView view;

    public SudokuController(SudokuModel model, SudokuView view) {
        this.model = model;
        this.view = view;
        this.view.setController(this);

        updateView();
    }

    public void startNewGame() {
        model.generateNewGame();
        updateView();
        view.setStatus("Novo jogo iniciado!");
    }

    public void setCellValue(int row, int col, int value) {
        if (model.isEditable(row, col)) {
            if (model.isValidMove(row, col, value)) {
                model.setValue(row, col, value);
                view.setCellInvalid(row, col, false);
                view.setStatus("Movimento válido!");

                // Verifica se o jogo foi completado
                if (model.isGameComplete()) {
                    view.showGameCompleteMessage();
                    view.setStatus("Jogo concluído! Parabéns!");
                }
            } else {
                model.setValue(row, col, value);
                view.setCellInvalid(row, col, true);
                view.setStatus("Movimento inválido!");
            }
            view.updateCell(row, col, model.getValue(row, col));
        }
    }

    public void clearCell(int row, int col) {
        if (model.isEditable(row, col)) {
            model.clearCell(row, col);
            view.updateCell(row, col, 0);
            view.setCellInvalid(row, col, false);
            view.setStatus("Célula limpa.");
        }
    }

    public void checkGameComplete() {
        if (model.isGameComplete()) {
            view.showGameCompleteMessage();
            view.setStatus("Jogo concluído! Parabéns!");
        } else {
            // Verifica movimentos inválidos
            boolean hasInvalidMoves = false;
            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    int value = model.getValue(i, j);
                    if (value != 0) {
                        // Temporariamente remove o valor para testar
                        model.setValue(i, j, 0);
                        boolean isValid = model.isValidMove(i, j, value);
                        model.setValue(i, j, value);

                        if (!isValid) {
                            view.setCellInvalid(i, j, true);
                            hasInvalidMoves = true;
                        } else {
                            view.setCellInvalid(i, j, false);
                        }
                    }
                }
            }

            if (hasInvalidMoves) {
                view.setStatus("Há movimentos inválidos marcados em vermelho!");
            } else {
                view.setStatus("Progresso correto até agora, continue!");
            }
        }
    }

    public void showSolution() {
        model.showSolution();
        updateView();
        view.setStatus("Solução exibida!");
    }

    private void updateView() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                view.updateCell(i, j, model.getValue(i, j));
                view.setCellEditable(i, j, model.isEditable(i, j));
                view.setCellInvalid(i, j, false);
            }
        }
    }
}
