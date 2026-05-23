package travel;

import javax.swing.*;
import java.awt.*;
import java.util.Locale;


// คลาสหลักที่จัดการหน้าต่างและการสลับหน้าจอ (CardLayout)
public class LoginSystem extends JFrame {

    private CardLayout cardLayout;
    private JPanel cardPanel;

    public LoginSystem() {
        setTitle("Trip TH Travel Booking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 700); 
        setLocationRelativeTo(null); 

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        
        // ***********************************************
        // *** โหลดข้อมูลผู้ใช้จากไฟล์เมื่อเริ่มโปรแกรม ***
        // (ต้องมีเมธอด loadUsers() ในคลาส User.java ก่อน)
        User.loadUsers(); 
        // ***********************************************

        // Initialize panels
        LoginPanel loginPanel = new LoginPanel(this);
        RegisterPanel registerPanel = new RegisterPanel(this);

        // Add panels to the card panel
        cardPanel.add(loginPanel, "Login");
        cardPanel.add(registerPanel, "Register");

        // Set the initial view to Login
        cardLayout.show(cardPanel, "Login");

        add(cardPanel);
        setVisible(true);
    }

    public void showRegister() {
        cardLayout.show(cardPanel, "Register");
    }

    public void showLogin() {
        cardLayout.show(cardPanel, "Login");
    }

    /**
     * เมธอดสำหรับเปิดหน้าจอทริป (Trip.java) หรือหน้า Admin เมื่อ Login สำเร็จ
     * (ต้องเปลี่ยนพารามิเตอร์เป็น User เพื่อรับ Object จาก LoginPanel ที่ปรับปรุงแล้ว)
     */
    public void successfulLogin(User user) { // <--- เปลี่ยนพารามิเตอร์เป็น User
        dispose(); // ปิดหน้าต่าง Login/Register
        
        // *** การตรวจสอบสิทธิ์ ADMIN และแยกการนำทาง ***
        if (user.isAdmin()) {
            // หากเป็น Admin 
            new AdminPage(null, user.getUsername()); 
        } else {
            // หากเป็นผู้ใช้ทั่วไป
            new TripPage(null, user.getUsername());
        }
    }
    
    public static void main(String[] args) {
        
        // --- 1. การแก้ไขปัญหาภาษาไทย: ตั้งค่า Locale และ Default Font ---
        
        // กำหนด Locale เป็นไทย (th-TH) ก่อนเริ่มรัน Swing
        Locale.setDefault(new Locale("th", "TH")); 

        // บังคับใช้ฟอนต์ที่รองรับภาษาไทยกับทุกส่วนประกอบของ Swing
        try {
            Font thaiFont = new Font("Tahoma", Font.PLAIN, 14); 
            
            UIManager.put("Label.font", thaiFont);
            UIManager.put("Button.font", thaiFont);
            UIManager.put("TextField.font", thaiFont);
            UIManager.put("PasswordField.font", thaiFont);
            UIManager.put("TextArea.font", thaiFont);
            UIManager.put("OptionPane.font", thaiFont); // สำหรับข้อความแจ้งเตือน
            
        } catch (Exception e) {
            System.err.println("Error setting Thai font: " + e.getMessage());
        }
        
        // --- 2. เริ่มรัน GUI ---
        SwingUtilities.invokeLater(() -> new LoginSystem());
    }
}