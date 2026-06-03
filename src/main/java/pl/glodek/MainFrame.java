package pl.glodek;

import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;

public class MainFrame extends JFrame {

    private final JTextField sourcePathField;
    private final JTextField destinationPathField;
    private final JPasswordField passwordField;
    private final JButton removePasswordButton;
    private final JLabel statusLabel;

    private final PdfPasswordRemover pdfPasswordRemover = new PdfPasswordRemover();

    private File sourceFile;
    private File destinationFile;

    public MainFrame() {
        super("PDF Password Removal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Source file row
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.gridwidth = 1;
        mainPanel.add(new JLabel("PDF File:"), gbc);

        sourcePathField = new JTextField(30);
        sourcePathField.setEditable(false);
        gbc.gridx = 1;
        gbc.weightx = 1;
        mainPanel.add(sourcePathField, gbc);

        JButton selectSourceButton = new JButton("Browse...");
        gbc.gridx = 2;
        gbc.weightx = 0;
        mainPanel.add(selectSourceButton, gbc);

        // Destination row
        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("Save to:"), gbc);

        destinationPathField = new JTextField(30);
        destinationPathField.setEditable(false);
        gbc.gridx = 1;
        gbc.weightx = 1;
        mainPanel.add(destinationPathField, gbc);

        JButton selectDestButton = new JButton("Browse...");
        gbc.gridx = 2;
        gbc.weightx = 0;
        mainPanel.add(selectDestButton, gbc);

        // Password row
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("Password:"), gbc);

        passwordField = new JPasswordField(30);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        mainPanel.add(passwordField, gbc);

        // Button row
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 3;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        removePasswordButton = new JButton("Remove Password");
        removePasswordButton.setEnabled(false);
        mainPanel.add(removePasswordButton, gbc);

        // Status row
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        statusLabel = new JLabel(" ");
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(statusLabel, gbc);

        // Listeners
        selectSourceButton.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                selectSourceFile();
            }
        });

        selectDestButton.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                selectDestinationFile();
            }
        });

        removePasswordButton.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                performRemovePassword();
            }
        });

        setContentPane(mainPanel);
        pack();
        setLocationRelativeTo(null);
    }

    private void selectSourceFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("PDF Files", "pdf"));
        chooser.setAcceptAllFileFilterUsed(false);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            sourceFile = chooser.getSelectedFile();
            sourcePathField.setText(sourceFile.getAbsolutePath());
            autoFillDestination();
            updateRemoveButton();
            clearStatus();
        }
    }

    private void selectDestinationFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("PDF Files", "pdf"));
        chooser.setAcceptAllFileFilterUsed(false);
        if (sourceFile != null) {
            chooser.setCurrentDirectory(sourceFile.getParentFile());
        }
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            destinationFile = ensurePdfExtension(chooser.getSelectedFile());
            destinationPathField.setText(destinationFile.getAbsolutePath());
            updateRemoveButton();
            clearStatus();
        }
    }

    private void autoFillDestination() {
        if (sourceFile != null) {
            String name = sourceFile.getName();
            String nameWithoutExt = name.substring(0, name.lastIndexOf('.'));
            destinationFile = new File(sourceFile.getParentFile(), nameWithoutExt + "_unlocked.pdf");
            destinationPathField.setText(destinationFile.getAbsolutePath());
        }
    }

    private File ensurePdfExtension(File file) {
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            return new File(file.getAbsolutePath() + ".pdf");
        }
        return file;
    }

    private void updateRemoveButton() {
        removePasswordButton.setEnabled(sourceFile != null && destinationFile != null);
    }

    private void clearStatus() {
        statusLabel.setText(" ");
    }

    private void setStatus(Color color, String message) {
        statusLabel.setForeground(color);
        statusLabel.setText(message);
    }

    private void resetForm() {
        sourceFile = null;
        destinationFile = null;
        sourcePathField.setText("");
        destinationPathField.setText("");
        passwordField.setText("");
        removePasswordButton.setEnabled(false);
    }

    private void performRemovePassword() {
        if (sourceFile == null || !sourceFile.exists()) {
            setStatus(Color.RED, "Please select a valid PDF file.");
            return;
        }
        if (destinationFile == null) {
            setStatus(Color.RED, "Please select a destination.");
            return;
        }
        String password = new String(passwordField.getPassword());
        if (password.isEmpty()) {
            setStatus(Color.RED, "Please enter the PDF password.");
            return;
        }

        try {
            pdfPasswordRemover.removePassword(sourceFile, password, destinationFile);
            String savedPath = destinationFile.getAbsolutePath();
            resetForm();
            setStatus(new Color(0, 128, 0), "Saved: " + savedPath);
        } catch (InvalidPasswordException e) {
            setStatus(Color.RED, "Wrong password.");
        } catch (IllegalStateException e) {
            setStatus(Color.ORANGE.darker(), e.getMessage());
        } catch (IOException e) {
            setStatus(Color.RED, "Error: " + e.getMessage());
        }
    }
}
