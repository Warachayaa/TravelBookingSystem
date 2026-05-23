package travel;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class RegisterPanel extends JPanel {

    private String currentLanguage = "TH";

    private JLabel nameLabel, emailLabel, passwordLabel, confirmPasswordLabel;
    private JTextField nameField, emailField;
    private JPasswordField passwordField, confirmPasswordField;
    private JButton registerButton;
    private JButton backButton;

    private LoginSystem parentFrame;

    private static final Color BACKGROUND_COLOR = new Color(230, 230, 255);

    public RegisterPanel(LoginSystem parentFrame) {
        this.parentFrame = parentFrame;

        setLayout(new GridBagLayout());
        setBackground(BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();

        /* ======================
            ROW 0 : Language switch
        ====================== */
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.anchor = GridBagConstraints.NORTHEAST;
        gbc.insets = new Insets(10, 0, 0, 20);
        add(createLanguagePanel(), gbc);

        /* ======================
            ROW 1 : Logo
        ====================== */
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(30, 10, 10, 10);

        JLabel logoLabel = new JLabel();
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/travel/images/Logo.png"));
            Image scaled = icon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(scaled));
        } catch (Exception e) {
            logoLabel.setText("<html><h1>Trip TH</h1></html>");
        }
        add(logoLabel, gbc);

        /* ======================
            ROW 2 : Input Panel
        ====================== */
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setOpaque(false);

        GridBagConstraints ip = new GridBagConstraints();
        ip.insets = new Insets(10, 5, 10, 5);
        ip.fill = GridBagConstraints.HORIZONTAL;

        // Labels
        nameLabel = new JLabel("ชื่อ:");
        emailLabel = new JLabel("อีเมล:");
        passwordLabel = new JLabel("รหัสผ่าน:");
        confirmPasswordLabel = new JLabel("ยืนยันรหัสผ่าน:");

        // Field size
        Dimension fieldSize = new Dimension(200, 26);
        Dimension passwordPanelSize = new Dimension(260, 26);

        // Name
        nameField = new JTextField();
        nameField.setPreferredSize(fieldSize);
        nameField.setBackground(Color.WHITE);
        nameField.setForeground(Color.BLACK);
        nameField.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        // Email
        emailField = new JTextField();
        emailField.setPreferredSize(fieldSize);
        emailField.setBackground(Color.WHITE);
        emailField.setForeground(Color.BLACK);
        emailField.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        // Password
        passwordField = new JPasswordField();
        passwordField.setBackground(Color.WHITE);
        passwordField.setForeground(Color.BLACK);
        passwordField.setBorder(BorderFactory.createEmptyBorder());

        JPanel passwordPanel = new JPanel(new BorderLayout());
        passwordPanel.setPreferredSize(passwordPanelSize);
        passwordPanel.setBackground(Color.WHITE);
        passwordPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        passwordPanel.add(passwordField, BorderLayout.CENTER);

        JButton togglePassword = new JButton("🔒");
        togglePassword.setPreferredSize(new Dimension(40, 40));
        togglePassword.setFocusPainted(false);
        togglePassword.setContentAreaFilled(false);
        togglePassword.setBorder(BorderFactory.createEmptyBorder());
        togglePassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        togglePassword.setFont(new Font("SansSerif", Font.PLAIN, 18));
        togglePassword.addActionListener(e -> {
            if (passwordField.getEchoChar() != (char) 0) {
                passwordField.setEchoChar((char) 0);
                togglePassword.setText("👁");
            } else {
                passwordField.setEchoChar('•');
                togglePassword.setText("🔒");
            }
        });
        passwordPanel.add(togglePassword, BorderLayout.EAST);

        // Confirm Password
        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setBackground(Color.WHITE);
        confirmPasswordField.setForeground(Color.BLACK);
        confirmPasswordField.setBorder(BorderFactory.createEmptyBorder());

        JPanel confirmPasswordPanel = new JPanel(new BorderLayout());
        confirmPasswordPanel.setPreferredSize(passwordPanelSize);
        confirmPasswordPanel.setBackground(Color.WHITE);
        confirmPasswordPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        confirmPasswordPanel.add(confirmPasswordField, BorderLayout.CENTER);

        JButton toggleConfirmPassword = new JButton("🔒");
        toggleConfirmPassword.setPreferredSize(new Dimension(40, 40));
        toggleConfirmPassword.setFocusPainted(false);
        toggleConfirmPassword.setContentAreaFilled(false);
        toggleConfirmPassword.setBorder(BorderFactory.createEmptyBorder());
        toggleConfirmPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggleConfirmPassword.setFont(new Font("SansSerif", Font.PLAIN, 18));
        toggleConfirmPassword.addActionListener(e -> {
            if (confirmPasswordField.getEchoChar() != (char) 0) {
                confirmPasswordField.setEchoChar((char) 0);
                toggleConfirmPassword.setText("👁");
            } else {
                confirmPasswordField.setEchoChar('•');
                toggleConfirmPassword.setText("🔒");
            }
        });
        confirmPasswordPanel.add(toggleConfirmPassword, BorderLayout.EAST);

        // Add to inputPanel
        ip.gridx = 0; ip.gridy = 0; inputPanel.add(nameLabel, ip);
        ip.gridx = 1; inputPanel.add(nameField, ip);

        ip.gridx = 0; ip.gridy = 1; inputPanel.add(emailLabel, ip);
        ip.gridx = 1; inputPanel.add(emailField, ip);

        ip.gridx = 0; ip.gridy = 2; inputPanel.add(passwordLabel, ip);
        ip.gridx = 1; inputPanel.add(passwordPanel, ip);

        ip.gridx = 0; ip.gridy = 3; inputPanel.add(confirmPasswordLabel, ip);
        ip.gridx = 1; inputPanel.add(confirmPasswordPanel, ip);

        gbc.gridy = 2;
        gbc.weighty = 0.2;
        gbc.insets = new Insets(0, 10, 10, 10);
        add(inputPanel, gbc);

        /* ======================
            REGISTER BUTTON
        ====================== */
        gbc.gridy = 3;
        gbc.insets = new Insets(25, 10, 10, 10);

        registerButton = new JButton("ลงทะเบียน") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x1D, 0x28, 0x5D));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Tahoma", Font.BOLD, 16));
        registerButton.setFocusPainted(false);
        registerButton.setBorder(BorderFactory.createEmptyBorder());
        registerButton.setContentAreaFilled(false);
        registerButton.setOpaque(false);
        registerButton.setPreferredSize(new Dimension(250, 45));
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerButton.addActionListener(new RegisterButtonListener());
        add(registerButton, gbc);

        /* ======================
            BACK BUTTON BELOW REGISTER
        ====================== */
        gbc.gridy = 4;
        gbc.insets = new Insets(10, 10, 40, 10);

        backButton = new JButton("← กลับสู่หน้าเข้าสู่ระบบ");
        backButton.setBorderPainted(false);
        backButton.setFocusPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setForeground(Color.BLUE);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> parentFrame.showLogin());
        add(backButton, gbc);

        updateLanguage();
    }

    /* ======================
        LANGUAGE PANEL
    ====================== */
    private JPanel createLanguagePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(10, Color.LIGHT_GRAY, true, Color.WHITE),
                BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));
        panel.add(makeLangButton("TH", "TH"));
        panel.add(new JLabel("|"));
        panel.add(makeLangButton("EN", "EN"));
        return panel;
    }

    private JButton makeLangButton(String text, String lang) {
        JButton btn = new JButton(text);
        btn.setFont(btn.getFont().deriveFont(Font.BOLD, 12f));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            currentLanguage = lang;
            updateLanguage();
        });
        return btn;
    }

    /* ======================
        LANGUAGE UPDATE
    ====================== */
    private void updateLanguage() {
        if (currentLanguage.equals("TH")) {
            nameLabel.setText("ชื่อ:");
            emailLabel.setText("อีเมล:");
            passwordLabel.setText("รหัสผ่าน:");
            confirmPasswordLabel.setText("ยืนยันรหัสผ่าน:");
            registerButton.setText("ลงทะเบียน");
            backButton.setText("← กลับสู่หน้าเข้าสู่ระบบ");
        } else {
            nameLabel.setText("Name:");
            emailLabel.setText("Email:");
            passwordLabel.setText("Password:");
            confirmPasswordLabel.setText("Confirm Password:");
            registerButton.setText("Register");
            backButton.setText("← Back to Login");
        }
        repaint();
        revalidate();
    }

    /* ======================
        REGISTER EVENT
    ====================== */
    private class RegisterButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String name = nameField.getText();
            String email = emailField.getText();
            String pass = new String(passwordField.getPassword());
            String confirm = new String(confirmPasswordField.getPassword());

            String emptyMsg = (currentLanguage.equals("TH")) ? "กรุณากรอกข้อมูลให้ครบทุกช่อง" : "Please fill in all fields";
            String mismatchMsg = (currentLanguage.equals("TH")) ? "รหัสผ่านไม่ตรงกัน" : "Passwords do not match";
            String existsMsg = (currentLanguage.equals("TH")) ? "อีเมลนี้ถูกใช้แล้ว" : "Email already exists";
            String successMsg = (currentLanguage.equals("TH")) ? "ลงทะเบียนสำเร็จ!" : "Registration successful!";

            if (name.isEmpty() || email.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
                JOptionPane.showMessageDialog(RegisterPanel.this, emptyMsg, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!pass.equals(confirm)) {
                JOptionPane.showMessageDialog(RegisterPanel.this, mismatchMsg, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            User newUser = new User(name, email, pass, email);
            if (User.registerUser(newUser)) {
                JOptionPane.showMessageDialog(RegisterPanel.this, successMsg, "Success", JOptionPane.INFORMATION_MESSAGE);
                parentFrame.showLogin();
            } else {
                JOptionPane.showMessageDialog(RegisterPanel.this, existsMsg, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /* ======================
        ROUNDED BORDER
    ====================== */
    private static class RoundedBorder implements Border {
        private int radius;
        private Color color;
        private boolean fill;
        private Color fillColor;

        RoundedBorder(int radius, Color color, boolean fill, Color fillColor) {
            this.radius = radius;
            this.color = color;
            this.fill = fill;
            this.fillColor = fillColor;
        }

        public Insets getBorderInsets(Component c) { return new Insets(10, 10, 10, 10); }
        public boolean isBorderOpaque() { return false; }

        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int arc = radius * 2;
            if (fill) {
                g2.setColor(fillColor);
                g2.fillRoundRect(x, y, w - 1, h - 1, arc, arc);
            }
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, arc, arc);
            g2.dispose();
        }
    }
}