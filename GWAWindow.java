import javax.swing.*;
import java.awt.*;

public class GWAWindow extends JFrame {

    private GWAPanel gwaPanel;

    public GWAWindow() {
        super("GWA Calculator");
        initWindow();
    }

    private void initWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        gwaPanel = new GWAPanel();
        add(gwaPanel);

        pack();
        setLocationRelativeTo(null);
    }
}
