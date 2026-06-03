package pl.glodek;

import javax.swing.*;

/**
 * @author michal.glodek.ctr@mark43.com
 * @since 01/06/2026
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                }
                new MainFrame().setVisible(true);
            }
        });
    }
}