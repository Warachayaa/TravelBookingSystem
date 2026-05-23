package travel;

import java.io.Serializable;

public class PackageTravel implements Serializable {
	private String hotelDescription; // เพิ่มตัวแปรเก็บรายละเอียดโรงแรม

    public void setHotelDescription(String hotelDescription) {
        this.hotelDescription = hotelDescription;
    }

    public String getHotelDescription() {
        return hotelDescription != null ? hotelDescription : "";
    }
    private static final long serialVersionUID = 1L;
    private String hotelName = ""; // ⭐ เพิ่มตัวแปรเก็บชื่อโรงแรม
  
    private String id;
    private String name; 
    private String location;
    private String description;
    private String descriptionEn; 
    
    private double price; 
    private String imageName;
    private int durationDays; 
    private double basePrice; 
    
    private int seats; 

    public PackageTravel(String id, String name, String location, 
            String description, double price, String imageName, int durationDays) {
    	
this.id = id;
this.name = name;
this.location = location;
this.description = description;
this.price = price;       // ใช้ค่าจากที่รับมา (Admin แก้ตัวนี้)
this.basePrice = price;   // ให้ basePrice เท่ากับ price ไปเลยเพื่อป้องกันความสับสน
this.imageName = imageName;
this.durationDays = durationDays;
this.seats = 0;           // ค่าเริ่มต้น (จะถูกเปลี่ยนด้วย setSeats ภายหลัง)

setDefaultEnglishDescription(name);
}
 // เพิ่มตัวแปรนี้ใน class
    private String hotelImageName = "Logo.png"; 

    // เพิ่ม Getter / Setter
    public String getHotelImageName() { 
        return (hotelImageName == null || hotelImageName.isEmpty()) ? "Logo.png" : hotelImageName; 
    }
    public void setHotelImageName(String hotelImageName) { 
        this.hotelImageName = hotelImageName; 
    }
    // --- Getters ---
 // ⭐ เพิ่ม Getter และ Setter สำหรับชื่อโรงแรม
    public String getHotelName() {
        return (hotelName == null || hotelName.isEmpty()) ? "โรงแรมมาตรฐาน" : hotelName;
    }

    public void setHotelName(String hotelName) {
        this.hotelName = hotelName;
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public String getDescriptionEn() { return descriptionEn; } 
    public double getPrice() { return price; }
    public int getDurationDays() { return durationDays; } 
    public double getBasePrice() { return basePrice; } 
    public String getImageName() { return imageName; }
    public int getSeats() { return seats; } 

    // --- Setters (เพิ่มมาให้ใหม่ตามคำขอ เพื่อใช้ในการแก้ไขข้อมูล) ---
    public void setName(String name) { this.name = name; } // เพิ่มใหม่
    public void setPrice(double price) { this.price = price; } // เพิ่มใหม่
    public void setDescription(String description) { this.description = description; } // เพิ่มใหม่
    
    // --- Setters เดิมของคุณ ---
    public void setImageName(String imageName) { this.imageName = imageName; }
    public void setBasePrice(double basePrice) { this.basePrice = basePrice; }
    public void setDescriptionEn(String descriptionEn) { this.descriptionEn = descriptionEn; }
    public void setSeats(int seats) { this.seats = seats; }
    
    private void setDefaultEnglishDescription(String name) {
        if (name.contains("กระบี่")) {
            this.descriptionEn = "Krabi Islands Tour, 3 days 2 nights, including snorkeling and fresh seafood.";
        } else if (name.contains("อยุธยา")) {
            this.descriptionEn = "Ayutthaya World Heritage Tour: Visit ancient temples and river cruise.";
        } else if (name.contains("เชียงราย")) {
            this.descriptionEn = "Chiang Rai trip: Explore the White Temple, tea plantations, and mountain views.";
        } else if (name.contains("เสม็ด") || name.contains("ระยอง")) {
            this.descriptionEn = "Relaxing trip to Koh Samet, staying on Sai Kaew beach with snorkeling activities.";
        } else if (name.contains("กรุงเทพ")) {
            this.descriptionEn = "Bangkok city tour: Grand Palace, Wat Phra Kaew, and Yaowarat street food experience.";
        } else if (name.contains("ภูกระดึง") || name.contains("เลย")) {
            this.descriptionEn = "Phu Kradueng trekking trip 3 days 2 nights, including sunrise viewing (porter fees included).";
        } else if (name.contains("น่าน")) {
            this.descriptionEn = "Nan Slow Life: Rafting, Pua rice fields, and visiting Wat Phumin.";
        } else if (name.contains("ซากุระ") || name.contains("เชียงใหม่")) {
            this.descriptionEn = "Chiang Mai Cherry Blossom Tour: Visit Doi Inthanon and Khun Wang during the blooming season.";
        } else {
            this.descriptionEn = "Travel package for " + name + " in Thailand.";
        }
    }
}