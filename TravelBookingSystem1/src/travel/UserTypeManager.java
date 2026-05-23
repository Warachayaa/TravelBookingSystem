package travel;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class UserTypeManager {
    private static final String FILE_NAME = "usertypes.txt";
    private static List<UserType> userTypes = new ArrayList<>();

    // โหลดข้อมูลจากไฟล์เมื่อเริ่มโปรแกรม
    static {
        loadTypes();
        // ถ้าไม่มีไฟล์ (รันครั้งแรก) ให้สร้างค่า Default
        if (userTypes.isEmpty()) {
            userTypes.add(new UserType("ผู้ใหญ่", 15, 99, 3000));
            userTypes.add(new UserType("เด็ก", 8, 14, 1000));
            saveTypes();
        }
    }

    public static List<UserType> getAllTypes() {
        return userTypes;
    }

    public static void addType(UserType type) {
        userTypes.add(type);
        saveTypes();
    }

    public static void updateType(int index, UserType type) {
        if (index >= 0 && index < userTypes.size()) {
            userTypes.set(index, type);
            saveTypes();
        }
    }
    
    public static void removeType(int index) {
        if (index >= 0 && index < userTypes.size()) {
            userTypes.remove(index);
            saveTypes();
        }
    }

    // ฟังก์ชันค้นหาราคาตามชื่อประเภท (ใช้สำหรับหน้า Client)
    public static double getPriceByName(String typeName) {
        for (UserType type : userTypes) {
            if (type.getTypeName().equalsIgnoreCase(typeName)) {
                return type.getPrice();
            }
        }
        return 0.0; // ไม่พบ
    }
    
    // ฟังก์ชันค้นหาราคาตามอายุ (เผื่อใช้ตรวจสอบอัตโนมัติ)
    public static double getPriceByAge(int age) {
        for (UserType type : userTypes) {
            if (age >= type.getMinAge() && age <= type.getMaxAge()) {
                return type.getPrice();
            }
        }
        return 0.0;
    }

    // --- ส่วนจัดการไฟล์ (File I/O) ---
    public static void saveTypes() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (UserType type : userTypes) {
                writer.write(type.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void loadTypes() {
        userTypes.clear();
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    userTypes.add(new UserType(
                        parts[0], 
                        Integer.parseInt(parts[1]), 
                        Integer.parseInt(parts[2]), 
                        Double.parseDouble(parts[3])
                    ));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}