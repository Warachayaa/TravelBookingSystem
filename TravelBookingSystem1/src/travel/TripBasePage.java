package travel;

import javax.swing.JFrame;
import java.awt.*;
import java.util.ArrayList;

// คลาสแม่สำหรับหน้าจอ UI ที่เกี่ยวข้องกับการเดินทาง
public abstract class TripBasePage extends JFrame {

    // ตัวแปรที่ใช้ร่วมกันในคลาสลูก (protected เพื่อให้คลาสลูกเข้าถึงได้)
    protected TripService tripService = new TripService();
    protected Color topPanelColor = new Color(204, 204, 255); 
    protected boolean isThai = true;

    public TripBasePage() {
        // ตั้งค่า JFrame พื้นฐานที่ทุกหน้าจอใช้ร่วมกัน
        setSize(1000, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
    
    // เมธอด Abstract ที่บังคับให้คลาสลูกต้อง implement
    protected abstract void updateLanguage();
    protected abstract void refreshCardGrid(ArrayList<PackageTravel> list);
    
    // ✅ เมธอด Seed Data: มีข้อมูลครบ 8 การ์ดแล้ว
    protected void seedData() {
        // 8 การ์ดสำหรับหน้ากิจกรรม/แพ็กเกจ
        tripService.addPackage(new PackageTravel("P01", "แพ็กเกจล่องเรือเจ้าพระยา", "กรุงเทพ",
                "ล่องเรือชมวิวกลางคืน พร้อมอาหารสุดหรู", 1299, "กิจกรรมล่องเรือเจ้าพระยา.jpg", 1));

        tripService.addPackage(new PackageTravel("P02", "กิจกรรมภูเขาเชียงใหม่", "เชียงใหม่",
                "เที่ยวดอยสุดฮิต 3 จุดแบบ 2 วัน 1 คืน", 2999, "กิจกรรมภูเขาเชียงใหม่.jpg", 2));

        tripService.addPackage(new PackageTravel("P03", "กิจกรรมดำน้ำเกาะเต่า", "สุราษฎร์ธานี",
                "ดำน้ำชมปะการังและโลกใต้ทะเลสุดสวย", 3500, "กิจกรรมดำน้ำเกาะเต่า.jpg", 2));

        tripService.addPackage(new PackageTravel("P04", "กิจกรรมเที่ยวเกาะล้าน", "ชลบุรี",
                "นั่งเรือสปีดโบ๊ต เล่นน้ำ ดำน้ำดูปะการัง", 899, "กิจกรรมเที่ยวเกาะล้าน.jpg", 1));

        tripService.addPackage(new PackageTravel("P05", "กิจกรรมเขาใหญ่", "นครราชสีมา",
                "เดินป่า ถ่ายรูป สูดอากาศสดชื่น", 1500, "กิจกรรมเขาใหญ่.jpg", 1));

        tripService.addPackage(new PackageTravel("P06", "กิจกรรมเที่ยวอยุธยาโบราณ", "อยุธยา",
                "ล่องเรือ ไหว้พระ พร้อมไกด์", 1200, "กิจกรรมเที่ยวอยุธยา.jpg", 1));

        tripService.addPackage(new PackageTravel("P07", "กิจกรรมภูเก็ตซิตี้ทัวร์", "ภูเก็ต",
                "ชมเมืองเก่า แหลมพรหมเทพ ถ่ายรูปคาเฟ่ดัง", 2800, "กิจกรรมภูเก็ต.jpg", 2));

        tripService.addPackage(new PackageTravel("P08", "กิจกรรมสวนสนประดิพัทธ์", "ประจวบคีรีขันธ์",
                "ชายหาดบรรยากาศสงบ", 1100, "กิจกรรมสวน.jpg", 1));
        tripService.addPackage(new PackageTravel("P09", "กิจกรรมชมดอกไม้ไฟ", "พัทยา",
                "ทะเลบางแสนสวยงาม", 1100, "กิจกรรมงานพลุพัทยา.jpg", 1));
    }
}