import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> {
            GWAWindow window = new GWAWindow();
            window.setVisible(true);
        });
    }
}
