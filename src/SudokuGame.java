import javax.swing.*;

public class SudokuGame {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Cria instâncias usando arquitetura MVC
            SudokuModel model = new SudokuModel();
            SudokuView view = new SudokuView();
            SudokuController controller = new SudokuController(model, view);

            view.setVisible(true);
        });
    }
}