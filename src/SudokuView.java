import javax.swing.*;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

class SudokuView extends JFrame {
    private JTextField[][] cells;
    private JButton newGameButton;
    private JButton checkButton;
    private JButton solutionButton;
    private JLabel statusLabel;
    private SudokuController controller;

    public SudokuView() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }

    private void initializeComponents() {
        setTitle("Sudoku Game - MVC Architecture");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        cells = new JTextField[9][9];
        newGameButton = new JButton("Novo Jogo");
        checkButton = new JButton("Verificar");
        solutionButton = new JButton("Mostrar Solução");
        statusLabel = new JLabel("Bem-vindo ao Sudoku!", JLabel.CENTER);

        // Inicializa células
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                cells[i][j] = new JTextField();
                cells[i][j].setHorizontalAlignment(JTextField.CENTER);
                cells[i][j].setFont(new Font("Arial", Font.BOLD, 18));
                cells[i][j].setBorder(BorderFactory.createLineBorder(Color.BLACK));

                // Limita a 1 caractere
                cells[i][j].setDocument(new PlainDocument() {
                    @Override
                    public void insertString(int offset, String str, AttributeSet attr)
                            throws BadLocationException {
                        if (str != null && str.length() + getLength() <= 1) {
                            super.insertString(offset, str, attr);
                        }
                    }
                });
            }
        }
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Painel principal do Sudoku
        JPanel sudokuPanel = new JPanel(new GridLayout(3, 3, 5, 5));
        sudokuPanel.setBackground(Color.BLACK);
        sudokuPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Criar os 9 sub-painéis (boxes 3x3)
        for (int box = 0; box < 9; box++) {
            JPanel boxPanel = new JPanel(new GridLayout(3, 3, 1, 1));
            boxPanel.setBackground(Color.DARK_GRAY);
            boxPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

            int startRow = (box / 3) * 3;
            int startCol = (box % 3) * 3;

            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    int row = startRow + i;
                    int col = startCol + j;
                    boxPanel.add(cells[row][col]);
                }
            }
            sudokuPanel.add(boxPanel);
        }

        // Painel de botões
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(newGameButton);
        buttonPanel.add(checkButton);
        buttonPanel.add(solutionButton);

        // Status
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        add(sudokuPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        add(statusLabel, BorderLayout.NORTH);

        pack();
        setLocationRelativeTo(null);
    }

    private void setupEventHandlers() {
        newGameButton.addActionListener(e -> {
            if (controller != null) {
                controller.startNewGame();
            }
        });

        checkButton.addActionListener(e -> {
            if (controller != null) {
                controller.checkGameComplete();
            }
        });

        solutionButton.addActionListener(e -> {
            if (controller != null) {
                int option = JOptionPane.showConfirmDialog(
                        this,
                        "Tem certeza que deseja ver a solução?",
                        "Confirmar",
                        JOptionPane.YES_NO_OPTION
                );
                if (option == JOptionPane.YES_OPTION) {
                    controller.showSolution();
                }
            }
        });

        // Event handlers para as células
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                final int row = i;
                final int col = j;

                cells[i][j].addKeyListener(new KeyListener() {
                    @Override
                    public void keyTyped(KeyEvent e) {
                        char c = e.getKeyChar();
                        if (c == KeyEvent.VK_BACK_SPACE || c == KeyEvent.VK_DELETE) {
                            return; // Permite backspace e delete
                        }
                        if (!(c >= '1' && c <= '9')) {
                            e.consume(); // Bloqueia caracteres inválidos
                        }
                    }

                    @Override
                    public void keyPressed(KeyEvent e) {
                        if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE ||
                                e.getKeyCode() == KeyEvent.VK_DELETE) {
                            if (controller != null) {
                                controller.clearCell(row, col);
                            }
                        }
                    }

                    @Override
                    public void keyReleased(KeyEvent e) {
                        if (controller != null) {
                            String text = cells[row][col].getText();
                            if (!text.isEmpty()) {
                                try {
                                    int value = Integer.parseInt(text);
                                    controller.setCellValue(row, col, value);
                                } catch (NumberFormatException ex) {
                                    cells[row][col].setText("");
                                }
                            }
                        }
                    }
                });
            }
        }
    }

    public void setController(SudokuController controller) {
        this.controller = controller;
    }

    public void updateCell(int row, int col, int value) {
        if (value == 0) {
            cells[row][col].setText("");
        } else {
            cells[row][col].setText(String.valueOf(value));
        }
    }

    public void setCellEditable(int row, int col, boolean editable) {
        cells[row][col].setEditable(editable);
        if (!editable) {
            cells[row][col].setBackground(Color.LIGHT_GRAY);
            cells[row][col].setFont(new Font("Arial", Font.BOLD, 18));
        } else {
            cells[row][col].setBackground(Color.WHITE);
            cells[row][col].setFont(new Font("Arial", Font.PLAIN, 18));
        }
    }

    public void setCellInvalid(int row, int col, boolean invalid) {
        if (invalid) {
            cells[row][col].setForeground(Color.RED);
        } else {
            cells[row][col].setForeground(Color.BLACK);
        }
    }

    public void setStatus(String message) {
        statusLabel.setText(message);
    }

    public void showGameCompleteMessage() {
        JOptionPane.showMessageDialog(
                this,
                "Parabéns! Você completou o Sudoku!",
                "Jogo Concluído",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}