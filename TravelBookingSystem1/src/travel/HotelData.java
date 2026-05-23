package travel;

import java.util.ArrayList;
import java.util.List;

public class HotelData {

    // สร้างโครงสร้างข้อมูลกลาง (Master Data) ที่มีข้อมูลครบทุกอย่างที่ทั้ง 2 หน้าต้องใช้
    public static class MasterHotel {
        public String name;
        public String address;
        public String imagePath;
        public int price;      // ใช้โดย Customer
        public double rating;  // ใช้โดย Customer
        public String description; // ใช้โดย Admin
        public String roomType;    // ใช้โดย Admin

        public MasterHotel(String name, String address, String imagePath, int price, double rating, String description, String roomType) {
            this.name = name;
            this.address = address;
            this.imagePath = imagePath;
            this.price = price;
            this.rating = rating;
            this.description = description;
            this.roomType = roomType;
        }
    }

    // List กลางที่เก็บข้อมูลจริง (Static เพื่อให้แชร์ข้อมูลกันได้)
    public static List<MasterHotel> centralList = new ArrayList<>();

    // ใส่ข้อมูลเริ่มต้น (รวมจากทั้ง 2 ไฟล์ของคุณมาไว้ที่นี่)
    static {
        // ข้อมูลเดิมจาก HotelPage (ฝั่งลูกค้า)
        centralList.add(new MasterHotel("โรงแรมอลิซาเบธ (กรุงเทพ)", "10 Sukhumvit Rd, Bangkok, Thailand", "/travel/images/โรงแรมอลิส.jpg", 3200, 4.2, "โรงแรมหรูใจกลางเมือง...", "Deluxe Room"));
        centralList.add(new MasterHotel("โรงแรมลานนา พาเลซ (เชียงใหม่)", "12 Huaykaew Rd, Chiang Mai, Thailand", "/travel/images/โรงแรมลานนา.jpg", 1800, 3.9, "สัมผัสบรรยากาศล้านนา...", "Standard Room"));
        centralList.add(new MasterHotel("โรงแรมศรีพันวา (ภูเก็ต)", "8 Patong Beach, Phuket, Thailand", "/travel/images/โรงศรีพันวา.jpg", 6500, 4.7, "วิวทะเลสวยงาม...", "Villa"));
        centralList.add(new MasterHotel("บูทิค โฮเทล (กรุงเทพ)", "5 Silom Rd, Bangkok, Thailand", "/travel/images/บูทิคโฮเทล.jpg", 2500, 4.5, "ดีไซน์ทันสมัย...", "Studio Double Room"));
        centralList.add(new MasterHotel("โรงแรมอนันตา", "15 Nimmanhemin, Chiang Mai, Thailand", "/travel/images/โรงแรมอนันตา.jpg", 4000, 4.0, "ความสงบในเมือง...", "Deluxe Room"));
        
        // ข้อมูลเดิมจาก ManageHotelPage (ฝั่งแอดมิน)
        centralList.add(new MasterHotel("ตราดซิตี้ โฮเทล", "411/17 หมู่ 2 ต.วังกระแจะ อ.เมืองตราด จ.ตราด 23000", "path/to/hotel1.jpg", 1500, 5.0, "โรงแรมขนาดสามดาวที่ตั้งอยู่ในทำเลสะดวกสบาย...", "Studio Double Room"));
        centralList.add(new MasterHotel("โรงแรมริมน้ำ", "123 ถ.ริมน้ำ ต.บางพระ อ.เมืองตราด จ.ตราด", "path/to/hotel2.jpg", 1200, 4.0, "บรรยากาศดี ติดแม่น้ำ...", "Standard Room"));
    }
}
