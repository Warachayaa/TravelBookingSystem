package travel;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.RoundRectangle2D;

/* หน้าฟอร์มเข้าสู่ระบบ */
public class LoginPanel extends JPanel {

    private String currentLanguage = "TH";
    private JLabel emailLabel;
    private JLabel passwordLabel;
    private JButton noAccountLink;
    private JButton loginButton;
    private JTextField emailField;
    private JPasswordField passwordField;
    private LoginSystem parentFrame;

    private static final Color BACKGROUND_COLOR = new Color(230, 230, 255);
    private static final Color LOGIN_BUTTON_COLOR = new Color(30, 30, 100);

    public LoginPanel(LoginSystem parentFrame) {
        this.parentFrame = parentFrame;

        setLayout(new GridBagLayout());
        setBackground(BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();

        /* ======================
            ROW 0 : Language Switch
        ====================== */
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 0;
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
        gbc.insets = new Insets(40, 10, 10, 10);
        JLabel logoLabel = new JLabel();

        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/travel/images/Logo.png"));
            Image scaledImage = icon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(scaledImage));
        } catch (Exception ex) {
            logoLabel.setText("<html><h1>Trip TH</h1></html>");
        }

        add(logoLabel, gbc);

        /* ======================
            ROW 2 : Welcome
        ====================== */
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 10, 20, 10);

        JLabel welcomeLabel = new JLabel("Welcome !");
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);

        add(welcomeLabel, gbc);

        /* ======================
        ROW 3 : Input Panel (จัดกึ่งกลาง)
       ====================== */
      JPanel inputPanel = new JPanel(new GridBagLayout());
      inputPanel.setOpaque(false);
      inputPanel.setPreferredSize(new Dimension(280, 120));

      GridBagConstraints ip = new GridBagConstraints();
      ip.insets = new Insets(10, 5, 10, 5);
      ip.fill = GridBagConstraints.HORIZONTAL;

      // Labels
      emailLabel = new JLabel("Email:");
      passwordLabel = new JLabel("Password:");

      // Email Field
      emailField = new JTextField(20);
      emailField.setPreferredSize(new Dimension(200, 35));
      emailField.setBackground(Color.WHITE);
      emailField.setForeground(Color.BLACK);
      emailField.setBorder(BorderFactory.createLineBorder(Color.GRAY));

      // Password Field with toggle button inside
      passwordField = new JPasswordField(20);
      passwordField.setPreferredSize(new Dimension(200, 35));
      passwordField.setBackground(Color.WHITE);
      passwordField.setForeground(Color.BLACK);
      passwordField.setBorder(BorderFactory.createLineBorder(Color.GRAY));

      // ใช้ JPanel ครอบ Password Field และปุ่มตา
      JPanel passwordPanel = new JPanel(new BorderLayout());
      passwordPanel.setPreferredSize(new Dimension(260, 40));
      passwordPanel.setBackground(Color.WHITE);
      passwordPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

      passwordPanel.add(passwordField, BorderLayout.CENTER);

    // Toggle Button แบบ Unicode 🔒 / 👁
      JButton togglePassword = new JButton("🔒"); // เริ่มต้นล็อก
      togglePassword.setPreferredSize(new Dimension(40, 40));
      togglePassword.setFocusPainted(false);
      togglePassword.setContentAreaFilled(false);
      togglePassword.setBorder(BorderFactory.createEmptyBorder());
      togglePassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
      togglePassword.setFont(new Font("SansSerif", Font.PLAIN, 18));

      // Toggle การมองเห็นรหัส
      togglePassword.addActionListener(e -> {
          if (passwordField.getEchoChar() != (char) 0) {
              passwordField.setEchoChar((char) 0); // แสดงรหัส
              togglePassword.setText("👁");        // เปลี่ยนเป็นตาเปิด
          } else {
              passwordField.setEchoChar('•');      // ซ่อนรหัส
              togglePassword.setText("🔒");        // เปลี่ยนกลับเป็นล็อก
          }
      });


      passwordPanel.add(togglePassword, BorderLayout.EAST);

      // Row Email
      ip.gridx = 0; ip.gridy = 0; ip.weightx = 0;
      inputPanel.add(emailLabel, ip);

      ip.gridx = 1; ip.weightx = 1;
      inputPanel.add(emailField, ip);

      // Row Password
      ip.gridx = 0; ip.gridy = 1; ip.weightx = 0;
      inputPanel.add(passwordLabel, ip);

      ip.gridx = 1; ip.weightx = 1;
      inputPanel.add(passwordPanel, ip);

      // เพิ่มเข้า JPanel หลัก
      gbc.gridy = 3;
      gbc.insets = new Insets(0, 10, 10, 10);
      gbc.weighty = 0.2;
      add(inputPanel, gbc);

        /* ======================
            ROW 4 : "no account?"
        ====================== */
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 10, 10, 10);

        noAccountLink = new JButton("no account ?");
        noAccountLink.setOpaque(false);
        noAccountLink.setContentAreaFilled(false);
        noAccountLink.setBorderPainted(false);
        noAccountLink.setForeground(Color.blue);
        noAccountLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        noAccountLink.addActionListener(e -> parentFrame.showRegister());

        add(noAccountLink, gbc);

        /* ======================
        ROW 5 : Login Button
    ====================== */
    gbc.gridy = 5;
    gbc.insets = new Insets(25, 10, 40, 10);

    // ปุ่ม Login แบบโค้ง พื้นหลังเข้ม ข้อความสีขาว
    loginButton = new JButton("Login") {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // วาดพื้นหลังโค้งมน
            g2.setColor(new Color(0x1D, 0x28, 0x5D)); // สีเข้ม #1D285D
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);

            g2.dispose();

            // ให้ JButton วาดข้อความปกติ
            super.paintComponent(g);
        }
    };

    // ตั้งค่าปุ่ม
    loginButton.setForeground(Color.WHITE); // ตัวอักษรสีขาว
    loginButton.setFont(new Font("Tahoma", Font.BOLD, 16)); // Font รองรับไทย
    loginButton.setFocusPainted(false);
    loginButton.setBorder(BorderFactory.createEmptyBorder());
    loginButton.setContentAreaFilled(false);
    loginButton.setOpaque(false);
    loginButton.setPreferredSize(new Dimension(250, 45));
    loginButton.addActionListener(new LoginButtonListener());
    
    add(loginButton, gbc);


        /* ======================
            ROW 6 : Bottom Spacer
        ====================== */
        gbc.gridy = 6;
        gbc.weighty = 0.3;
        add(new JLabel(), gbc);

        updateLanguage();
    }

    /* ========================== LANGUAGE PANEL ========================== */

    private JPanel createLanguagePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        panel.setOpaque(false);

        panel.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(10, Color.LIGHT_GRAY, true, Color.WHITE),
                BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));

        JButton th = makeLangButton("TH", "TH");
        JButton en = makeLangButton("EN", "EN");

        panel.add(th);
        panel.add(new JLabel("|"));
        panel.add(en);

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

    /* ========================== LANGUAGE UPDATE ========================== */

    private void updateLanguage() {
        if ("TH".equals(currentLanguage)) {
            emailLabel.setText("อีเมลผู้ใช้:");
            passwordLabel.setText("รหัสผ่าน:");
            noAccountLink.setText("ยังไม่มีบัญชี ?");
            loginButton.setText("เข้าสู่ระบบ");
        } else {
            emailLabel.setText("Email:");
            passwordLabel.setText("Password:");
            noAccountLink.setText("no account ?");
            loginButton.setText("Login");
        }

        repaint();
        revalidate();
    }

    /* ========================== LOGIN HANDLER (ส่วนที่ถูกแก้ไข) ========================== */

    private class LoginButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String email = emailField.getText();
            String password = new String(passwordField.getPassword());

            // 1. ตรวจสอบการล็อกอิน
            User loggedInUser = User.checkLogin(email, password);

            if (loggedInUser != null) {
                // 2. ถ้าล็อกอินสำเร็จ ให้ส่ง Object User ทั้งหมดไปที่ LoginSystem
                //    เพื่อให้ LoginSystem สามารถตรวจสอบสิทธิ์ Admin/User ได้
                parentFrame.successfulLogin(loggedInUser); // <--- แก้ไขตรงนี้!
            } else {
                String msg = ("TH".equals(currentLanguage))
                        ? "ชื่อผู้ใช้หรือรหัสผ่านไม่ถูกต้อง"
                        : "Invalid Username or Password";

                JOptionPane.showMessageDialog(LoginPanel.this, msg, "Login Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /* ========================== ROUNDED BORDER ========================== */

    private static class RoundedBorder implements Border {

        private int radius;
        private Color color;
        private boolean fill;
        private Color fillColor;

        RoundedBorder(int radius, Color color, boolean fill) {
            this(radius, color, fill, null);
        }

        RoundedBorder(int radius, Color color, boolean fill, Color fillColor) {
            this.radius = radius;
            this.color = color;
            this.fill = fill;
            this.fillColor = fillColor;
        }

        public Insets getBorderInsets(Component c) {
            return new Insets(radius, radius, radius, radius);
        }

        public boolean isBorderOpaque() {
            return false;
        }

        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int arc = radius * 2;

            if (fill) {
                g2.setColor(fillColor != null ? fillColor : c.getBackground());
                g2.fillRoundRect(x, y, w - 1, h - 1, arc, arc);
            }

            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, arc, arc);
            g2.dispose();
        }
    }
}