package travel;

import java.io.*;
import java.util.Map;  
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TripService {

    private static ArrayList<PackageTravel> packages = new ArrayList<>();
    private static final String FILE_NAME = "all_trips.dat";

    // --- เมธอดเดิมของคุณที่มีอยู่แล้ว ---
    public TripService() {
        loadFromFile();
        if (packages.isEmpty()) {
            seedInitialData();
        }
    }

 // ⭐ ฟังก์ชันสำหรับนับสถานะ Success หรือ ยกเลิก เพื่อไปทำ Pie Chart
 //
    public int getBookingCountByKeyword(String keyword) {
        int count = 0;
        File file = new File("bookings.csv");
        if (!file.exists()) return 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.replace("\"", "").contains(keyword)) {
                    count++;
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
        return count;
    }
    public int getTotalPassengerCount(String type) {
        int total = 0;
        File file = new File("bookings.csv");
        if (!file.exists()) return 0;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                // ใช้ Regex เพื่อแยกคอมม่าที่อยู่นอกเครื่องหมายคำพูดให้ถูกต้อง
                String[] data = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                
                // จากรูป CSV ของคุณ ข้อมูลจำนวนคนอยู่ที่คอลัมน์ที่ 3 (Index 2)
                if (data.length >= 3) {
                    // ลบเครื่องหมายคำพูดออกเพื่อให้เหลือแค่: ผู้ใหญ่:5 AddOns:1
                    String info = data[2].replace("\"", "").trim(); 
                    
                    if (type.equalsIgnoreCase("adult")) {
                        total += parseValue(info, "ผู้ใหญ่:");
                    } else if (type.equalsIgnoreCase("child")) {
                        total += parseValue(info, "เด็ก:");
                    }
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
        return total;
    }

    // ⭐ ฟังก์ชันช่วยดึงตัวเลขที่อยู่หลังคำสำคัญ (ปรับให้ดึงได้แม้ไม่มีเว้นวรรค)
    private int parseValue(String text, String key) {
        if (text.contains(key)) {
            try {
                int start = text.indexOf(key) + key.length();
                String temp = text.substring(start).trim();
                
                // หาตัวเลขที่อยู่ติดกับคำสำคัญจนกว่าจะเจออักขระที่ไม่ใช่ตัวเลข
                StringBuilder numStr = new StringBuilder();
                for (int i = 0; i < temp.length(); i++) {
                    char c = temp.charAt(i);
                    if (Character.isDigit(c)) {
                        numStr.append(c);
                    } else {
                        break;
                    }
                }
                
                if (numStr.length() > 0) {
                    return Integer.parseInt(numStr.toString());
                }
            } catch (Exception e) { return 0; }
        }
        return 0;
    }
    
    public Map<String, Integer> getAllPassengerTypeCounts() {
        Map<String, Integer> counts = new HashMap<>();
        File file = new File("bookings.csv");
        if (!file.exists()) return counts;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            // Regex หาคำว่า "ชื่อประเภท:ตัวเลข" เช่น ผู้ใหญ่:5 หรือ เด็ก:2
            Pattern pattern = Pattern.compile("([^,\\s\"'\\(\\)]+):(\\d+)");
            
            while ((line = br.readLine()) != null) {
                Matcher matcher = pattern.matcher(line);
                while (matcher.find()) {
                    String type = matcher.group(1); 
                    int value = Integer.parseInt(matcher.group(2));
                    // สะสมยอดรวมลงใน Map
                    counts.put(type, counts.getOrDefault(type, 0) + value);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return counts;
    }
 //// ในไฟล์ TripService.java ให้หาและแก้ไข 2 เมธอดนี้:
   
    // 2. Method สำหรับนับตามสถานะ (เช่น "Success", "อนุมัติยกเลิก")
    public int getBookingStatusCount(String status) {
        int count = 0;
        File file = new File("bookings.csv");
        if (!file.exists()) return 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.contains(status)) {
                    count++;
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
        return count;
    }

    // --- เมธอดอื่นๆ ของคุณ (คงเดิมไว้ทั้งหมด) ---
    private void seedInitialData() {
        ArrayList<String> existingIds = new ArrayList<>();
        for (PackageTravel p : packages) {
            existingIds.add(p.getId());
        }

        addIfMissing(existingIds, "P01", "ทริปดำน้ำเกาะล้าน", "ชลบุรี", "ชมปะการังน้ำตื้นและพักผ่อนหาดทรายขาว", 1299.0, "กิจกรรมเที่ยวเกาะล้าน.jpg", 1);
        addIfMissing(existingIds, "P02", "เที่ยวเชียงใหม่ ดอยอินทนนท์", "เชียงใหม่", "สัมผัสอากาศหนาว จุดสูงสุดแดนสยาม", 2999.0, "กิจกรรมภูเขาเชียงใหม่.jpg", 3);
        addIfMissing(existingIds, "P03", "ล่องใต้ กระบี่ ทะเลแหวก", "กระบี่", "ทัวร์ 4 เกาะ มหัศจรรย์อันดามัน", 3500.0, "ทัวร์ทะเลกระบี่.jpg", 4);
        addIfMissing(existingIds, "P04", "วันเดย์ทริป อยุธยา", "อยุธยา", "ชมวัดเก่า ไหว้พระขอพร", 899.0, "กิจกรรมเที่ยวอยุธยา.jpg", 1);
        addIfMissing(existingIds, "P05", "ทัวร์เกาะเสม็ด", "ระยอง", "พักผ่อนหาดทรายแก้ว", 1500.0, "ทัวร์เกาะเสม็ด.jpg", 2);
        addIfMissing(existingIds, "P06", "ชมเมืองเก่า กรุงเทพ", "กรุงเทพฯ", "วัดพระแก้วและเยาวราช", 1200.0, "ทัวร์วังและพิพิธภัณฑ์กรุงเทพฯ.jpg", 1);
        addIfMissing(existingIds, "P07", "เดินป่า ภูกระดึง", "เลย", "พิชิตยอดภู ดูพระอาทิตย์ขึ้น", 2800.0, "ทริปขึ้นภูกระดึง.jpg", 3);
        addIfMissing(existingIds, "P08", "สโลว์ไลฟ์ น่าน", "น่าน", "ล่องแก่ง ชมทุ่งนาปัว", 1100.0, "ทัวร์ล่องแก่งน้ำว้า.jpg", 3);

        addIfMissing(existingIds, "T01", "แกรนด์ทัวร์ เชียงราย", "เชียงราย", "วัดร่องขุ่น ไร่ชา และดอยตุง", 4500.0, "ทัวร์สัมผัสวัฒนธรรมเชียงราย.jpg", 3);
        addIfMissing(existingIds, "T02", "ทริปไหว้พระ รอบเกาะรัตนโกสินทร์", "กรุงเทพฯ", "ไหว้พระ 9 วัดเสริมสิริมงคล", 1500.0, "ทัวร์วังและพิพิธภัณฑ์กรุงเทพฯ.jpg", 1);
        addIfMissing(existingIds, "T03", "เที่ยวเมืองเก่า สุโขทัย", "สุโขทัย", "ปั่นจักรยานชมอุทยานประวัติศาสตร์", 3000.0, "ทัวร์เที่ยวเมืองเก่าสุโขทัย.jpg", 2);
        addIfMissing(existingIds, "T04", "ทริปน้ำตก เอราวัณ", "กาญจนบุรี", "เล่นน้ำตก 7 ชั้นและสะพานข้ามแม่น้ำแคว", 2200.0, "ทัวร์น้ำตกเอราวัณ.jpg", 2);
        addIfMissing(existingIds, "T05", "ตลาดน้ำดำเนินสะดวก", "ราชบุรี", "สัมผัสวิถีชีวิตริมน้ำดั้งเดิม", 1800.0, "ทัวร์ตลาดน้ำดำเนินสะดวก.jpg", 1);
        addIfMissing(existingIds, "T06", "เที่ยวป่า ฮาลาบาลา", "นราธิวาส", "ส่องสัตว์และล่องเรือชมธรรมชาติ", 4000.0, "ทัวร์เที่ยวป่าฮาลาบาลา.jpg", 3);
        addIfMissing(existingIds, "T07", "ชมซากุระเมืองไทย", "เชียงใหม่", "ดอยขุนวางและดอยอินทนนท์", 3500.0, "ชมซากุระเมืองไทย.jpg", 3);
        addIfMissing(existingIds, "T08", "ทริปทะเล ภูเก็ต", "ภูเก็ต", "ล่องเรือยอร์ช ชมพระอาทิตย์ตกแหลมพรหมเทพ", 2800.0, "กิจกรรมภูเก็ต.jpg", 3);

        saveToFile(); 
    }

    private void addIfMissing(ArrayList<String> existingIds, String id, String name, String loc, String desc, double price, String img, int day) {
        if (!existingIds.contains(id)) {
            packages.add(new PackageTravel(id, name, loc, desc, price, img, day));
        }
    }

    public void addPackage(PackageTravel p) {
        packages.add(p);
        saveToFile(); 
    }

    public ArrayList<PackageTravel> getAllPackages() {
        return packages;
    }

    public void updatePackage(PackageTravel updatedPackage) {
        for (int i = 0; i < packages.size(); i++) {
            if (packages.get(i).getId().equals(updatedPackage.getId())) {
                packages.set(i, updatedPackage);
                saveToFile(); 
                return;
            }
        }
    }

    public void deletePackage(String id) {
        packages.removeIf(p -> p.getId().equals(id));
        saveToFile(); 
    }

    private void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(packages);
        } catch (IOException e) {
            System.err.println("ไม่สามารถบันทึกข้อมูลได้: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (obj instanceof ArrayList) {
                packages = (ArrayList<PackageTravel>) obj;
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("ไม่สามารถโหลดข้อมูลได้: " + e.getMessage());
        }
    }
    public String getDailyBookingSummary(String dateStr) {
        StringBuilder summary = new StringBuilder();
        int count = 0;
        double totalRevenue = 0;
        
        File file = new File("bookings.csv");
        if (!file.exists()) return "ไม่มีข้อมูลการจอง";

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                // สมมติวันที่อยู่ในคอลัมน์ที่ 5 (index 4) ตามโครงสร้างไฟล์คุณ: 19/12/2025
                if (line.contains(dateStr)) {
                    String[] data = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                    if (data.length > 5) {
                        count++;
                        // ดึงชื่อทริป (index 2) และราคา (index 4) มาแสดง
                        String tripName = data[2].replace("\"", "");
                        String price = data[4].replace("\"", "");
                        totalRevenue += Double.parseDouble(price);
                        summary.append("- ").append(tripName).append("\n");
                    }
                }
            }
        } catch (Exception e) {
            return "เกิดข้อผิดพลาดในการดึงข้อมูล";
        }

        if (count == 0) return "ไม่มีรายการจองในวันนี้";
        
        return "สถิติของวันนี้:\n" +
               "- จำนวนการจอง: " + count + " รายการ\n" +
               "- รายได้รวม: " + String.format("%,.2f", totalRevenue) + " บาท\n\n" +
               "รายการทริป:\n" + summary.toString();
    }
    public ArrayList<PackageTravel> searchByKeyword(String keyword) {
        ArrayList<PackageTravel> result = new ArrayList<>();
        for (PackageTravel p : packages) {
            if (p.getName().toLowerCase().contains(keyword.toLowerCase()) ||
                p.getLocation().toLowerCase().contains(keyword.toLowerCase())) {
                result.add(p);
            }
        }
        return result;
    }

    public void sortByPriceASC() {
        packages.sort(Comparator.comparingDouble(PackageTravel::getPrice));
    }

    public void sortByPriceDESC() {
        packages.sort(Comparator.comparingDouble(PackageTravel::getPrice).reversed());
    }
}