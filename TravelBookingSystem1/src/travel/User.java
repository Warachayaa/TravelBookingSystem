package travel;

import java.util.ArrayList;
import java.util.List;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class User {

    // --- 1. Fields ---
    private String name;
    private String username; 
    private String password;
    private String email;
    
    // สถานะการใช้ส่วนลดผู้ใช้ใหม่ (ถูกลบออกแล้ว)
    
    // สถานะผู้ดูแลระบบ (Admin role)
    private boolean isAdmin; 

    // List สำหรับเก็บผู้ใช้ในหน่วยความจำ
    private static List<User> userDatabase = new ArrayList<>();
    // ไฟล์สำหรับเก็บข้อมูลผู้ใช้
    private static final String DATA_FILE = "user_data.txt"; 

    // --- 2. Constructors ---
    
    // Constructor เต็มรูปแบบ (ใช้ตอนโหลดจากไฟล์)
    // ** ลบ hasUsedDiscount ออกจากพารามิเตอร์และการกำหนดค่า **
    public User(String name, String username, String password, String email, boolean isAdmin) {
        this.name = name;
        this.username = username;
        this.password = password;
        this.email = email;
        this.isAdmin = isAdmin; 
    }

    // Constructor สำหรับการลงทะเบียนใหม่ (ค่าเริ่มต้น isAdmin = false)
    public User(String name, String username, String password, String email) {
        // กำหนด isAdmin เป็น false สำหรับผู้ใช้ทั่วไป
        this(name, username, password, email, false); 
    }

    // --- 3. Getters and Setters ---

    public String getName() { return name; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
    
    // ** ลบ Getter และ Setter ของ hasUsedNewUserDiscount ออก **
    
    public boolean isAdmin() { 
        return isAdmin; 
    }

    public void setAdmin(boolean admin) {
        isAdmin = admin;
        // เมื่อมีการเปลี่ยนสถานะ ให้บันทึกลงไฟล์ทันที
        saveUsers();
    }

    // --- 4. Core Business Logic & File I/O ---
    
    // --- โหลดข้อมูลผู้ใช้จากไฟล์ (เรียกใช้เมื่อเริ่มต้นโปรแกรม) ---
    public static void loadUsers() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            userDatabase.clear(); 
            while ((line = reader.readLine()) != null) {
                // รูปแบบใหม่: name|username|password|email|isAdmin
                String[] parts = line.split("\\|");
                if (parts.length >= 4) {
                    // isAdmin จะเป็นฟิลด์ที่ 5 (index 4)
                    boolean admin = (parts.length >= 5) && Boolean.parseBoolean(parts[4]); 

                    // ส่งค่า admin เข้า Constructor
                    userDatabase.add(new User(parts[0], parts[1], parts[2], parts[3], admin)); 
                }
            }
            System.out.println("Loaded " + userDatabase.size() + " users.");
        } catch (IOException e) {
            System.err.println("Error loading user data: " + e.getMessage());
        }
    }

    // --- บันทึกข้อมูลผู้ใช้ทั้งหมดลงไฟล์ (Save) ---
    public static void saveUsers() {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(DATA_FILE), StandardCharsets.UTF_8))) {
            for (User user : userDatabase) {
                // รูปแบบใหม่: name|username|password|email|isAdmin
                String line = String.format("%s|%s|%s|%s|%b", 
                        user.getName(), 
                        user.getUsername(), 
                        user.getPassword(), 
                        user.getEmail(),
                        user.isAdmin());
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving user data: " + e.getMessage());
        }
    }

    // --- ลงทะเบียนผู้ใช้ใหม่ (Register) ---
    public static boolean registerUser(User newUser) {
        if (userDatabase.isEmpty()) loadUsers();

        if (isEmailExists(newUser.getEmail())) {
            return false;
        }

        userDatabase.add(newUser);
        saveUsers();
        return true;
    }

    // --- ตรวจสอบว่าอีเมลซ้ำหรือไม่ ---
    public static boolean isEmailExists(String email) {
        for (User user : userDatabase) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    // --- ตรวจสอบการล็อกอิน ---
    public static User checkLogin(String inputUsernameOrEmail, String inputPassword) {
        if (userDatabase.isEmpty()) loadUsers();

        for (User user : userDatabase) {
            boolean isMatchUser = user.getUsername().equals(inputUsernameOrEmail) || user.getEmail().equals(inputUsernameOrEmail);
            
            if (isMatchUser && user.getPassword().equals(inputPassword)) {
                return user; // คืนค่า User ที่ถูกต้อง
            }
        }
        return null; // ไม่พบผู้ใช้ หรือรหัสผิด
    }
}