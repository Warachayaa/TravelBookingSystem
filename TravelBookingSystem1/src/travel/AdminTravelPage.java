package travel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.net.URL;
import java.util.ArrayList;

public class AdminTravelPage extends JFrame {

    private TripService tripService = new TripService();
    private JPanel gridPanel;
    private JFrame parent;  
    private String username; 
    private Color headerBgColor = new Color(150, 180, 255); 
    
    private JButton addBtn;
    private JButton backBtn;
    
    public AdminTravelPage(JFrame parent, String username) {
        this.parent = parent;
        this.username = username;
        
        // ❌ ลบ seedData(); ออก เพราะ TripService จัดการโหลดข้อมูลจากไฟล์ให้แล้ว
        // seedData(); 

        setTitle("Trip TH - จัดการทัวร์");
        setSize(1050, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); 

        JPanel headerPanel = createAdminHeader();
        
        gridPanel = new JPanel();
        gridPanel.setLayout(new GridLayout(0, 3, 25, 25)); 
        gridPanel.setBackground(new Color(225, 230, 255)); 
        gridPanel.setBorder(new EmptyBorder(20, 50, 20, 50));
        
        // ⭐ ดึงข้อมูลล่าสุดจาก TripService มาแสดงผล
        refreshCardGrid(tripService.getAllPackages());

        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }

    
    private JPanel createAdminHeader() {
        // Header Panel หลัก - แบ่งเป็น 2 ส่วน
        JPanel mainHeaderPanel = new JPanel(new BorderLayout());
        mainHeaderPanel.setBackground(Color.WHITE);
        
        // ส่วนที่ 1: Logo + Title (สีฟ้า) - ใช้รูปแบบเดียวกับ ManageTripPage
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(150, 180, 255));
        header.setPreferredSize(new Dimension(getWidth(), 100));
        header.setBorder(new EmptyBorder(10, 20, 10, 20));

        JPanel titleContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        titleContainer.setOpaque(false);

        JLabel logo = new JLabel();
        logo.setPreferredSize(new Dimension(60, 60));

        try {
            URL imgUrl = getClass().getResource("/travel/images/Logo.png");
            if (imgUrl != null) {
                ImageIcon originalIcon = new ImageIcon(imgUrl);
                Image scaledImg = originalIcon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
                logo.setIcon(new ImageIcon(scaledImg));
            } else {
                logo.setText("LOGO");
                logo.setFont(new Font("Tahoma", Font.BOLD, 12));
                logo.setHorizontalAlignment(SwingConstants.CENTER);
                logo.setBorder(BorderFactory.createLineBorder(Color.WHITE));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        JLabel title = new JLabel("จัดการทัวร์");
        title.setFont(new Font("Tahoma", Font.PLAIN, 28));
        title.setForeground(Color.BLACK);

        titleContainer.add(logo);
        titleContainer.add(title);
        header.add(titleContainer, BorderLayout.CENTER);
        
        // ส่วนที่ 2: Back Button + Add Button (สีม่วงอ่อน)
        JPanel bottomSection = new JPanel(new BorderLayout());
        bottomSection.setBackground(new Color(225, 230, 255));
        bottomSection.setPreferredSize(new Dimension(getWidth(), 80));
        bottomSection.setBorder(new EmptyBorder(15, 40, 15, 40));
        
        // ปุ่ม Back (ซ้าย)
        backBtn = new JButton("←"); 
        backBtn.setFont(new Font("Tahoma", Font.BOLD, 36));
        backBtn.setContentAreaFilled(false);
        backBtn.setBorderPainted(false);
        backBtn.setFocusPainted(false);
        backBtn.setForeground(Color.BLACK);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> {
            parent.setVisible(true);
            dispose();
        });
        
        JPanel backBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        backBtnPanel.setOpaque(false);
        backBtnPanel.add(backBtn);
        
        // ปุ่ม Add (ขวา)
        addBtn = createStyledButton("+ เพิ่มข้อมูล", new Color(130, 160, 255));
        addBtn.setFont(new Font("Tahoma", Font.BOLD, 15));
        addBtn.setPreferredSize(new Dimension(140, 38));
        addBtn.addActionListener(e -> {
            new AdminAddEditDialog(this, tripService).setVisible(true);
        });

        JPanel addBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        addBtnPanel.setOpaque(false);
        addBtnPanel.add(addBtn);
        
        bottomSection.add(backBtnPanel, BorderLayout.WEST);
        bottomSection.add(addBtnPanel, BorderLayout.EAST);
        
        // รวม 2 ส่วนเข้าด้วยกัน
        mainHeaderPanel.add(header, BorderLayout.NORTH);
        mainHeaderPanel.add(bottomSection, BorderLayout.CENTER);
        
        return mainHeaderPanel;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Tahoma", Font.BOLD, 14)); 
        btn.setForeground(Color.WHITE); 
        btn.setBackground(bgColor);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setMargin(new Insets(10, 20, 10, 20)); 
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); 
        return btn;
    }

    private JPanel createTripCard(PackageTravel p) {
        JPanel card = new JPanel();
        card.setPreferredSize(new Dimension(300, 400)); // ปรับความสูงเพิ่มนิดนึงเพื่อให้พอดีกับบรรทัดโรงแรม
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180), 2, true),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        card.setBackground(Color.WHITE);

        // ========== IMAGE PANEL ==========
        Dimension imgSize = new Dimension(296, 200); 
        Image cardImage = null;

        try {
            // ดึงรูปภาพตามที่ตั้งค่าไว้ใน Object p
            ImageIcon icon = new ImageIcon(getClass().getResource("/travel/images/"+ p.getImageName())); 
            cardImage = icon.getImage().getScaledInstance(imgSize.width, imgSize.height, Image.SCALE_SMOOTH);
        } catch (Exception ex) {
            System.err.println("Error loading image: " + ex.getMessage());
        }
        
        JPanel imgPanel = new JPanel(new BorderLayout());
        imgPanel.setPreferredSize(new Dimension(300, 200));
        imgPanel.setBackground(new Color(230, 230, 230));
        
        if (cardImage != null) {
            JLabel imgLabel = new JLabel(new ImageIcon(cardImage));
            imgPanel.add(imgLabel, BorderLayout.CENTER);
        } else {
            JLabel fallback = new JLabel("No Image", SwingConstants.CENTER);
            imgPanel.add(fallback, BorderLayout.CENTER);
        }

        // ========== INFO PANEL ==========
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS)); 
        info.setBackground(Color.WHITE);
        info.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 1. ชื่อทัวร์
        JLabel name = new JLabel("<html>" + p.getName() + "</html>"); 
        name.setFont(new Font("Tahoma", Font.BOLD, 15));
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // ⭐ 2. ชื่อโรงแรม (จุดที่ต้องเพิ่มเพื่อให้ชื่อโรงแรมโชว์ในการ์ด)
        String hName = p.getHotelName();
        String hotelDisplay = (hName == null || hName.equals("โรงแรมมาตรฐาน") || hName.trim().isEmpty()) 
                              ? "โรงแรม: - (ยังไม่ระบุ)" : "โรงแรม: " + hName;
        JLabel hotelLabel = new JLabel(hotelDisplay);
        hotelLabel.setFont(new Font("Tahoma", Font.ITALIC, 12));
        hotelLabel.setForeground(new Color(100, 100, 100));
        hotelLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 3. สถานที่
        JLabel location = new JLabel("สถานที่: " + p.getLocation()); 
        location.setFont(new Font("Tahoma", Font.PLAIN, 13));
        location.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // 4. ราคา
        JLabel price = new JLabel("ราคา: " + String.format("%.1f", p.getPrice()) + " บาท"); 
        price.setFont(new Font("Tahoma", Font.PLAIN, 13));
        price.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // 5. ที่นั่งคงเหลือ
        JLabel seats = new JLabel("ที่นั่งคงเหลือ: " + p.getSeats()); 
        seats.setFont(new Font("Tahoma", Font.PLAIN, 13));
        seats.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // 6. ปุ่มแก้ไข/ลบ
        JButton editBtnCard = new JButton("แก้ไข/ลบ");
        editBtnCard.setBackground(new Color(255, 180, 80)); 
        editBtnCard.setCursor(new Cursor(Cursor.HAND_CURSOR));
        editBtnCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        editBtnCard.addActionListener(e -> {
            new AdminAddEditDialog(this, tripService, p).setVisible(true);
        });

        // เพิ่มส่วนประกอบลงใน Card
        info.add(name);
        info.add(Box.createVerticalStrut(5));
        info.add(hotelLabel); // ⭐ แอดชื่อโรงแรมลงไปตรงนี้
        info.add(Box.createVerticalStrut(8));
        info.add(location);
        info.add(Box.createVerticalStrut(4));
        info.add(price);
        info.add(Box.createVerticalStrut(4));
        info.add(seats);
        info.add(Box.createVerticalStrut(12)); 
        info.add(editBtnCard);

        card.add(imgPanel, BorderLayout.NORTH); 
        card.add(info, BorderLayout.CENTER);

        return card;
    }
    
    public void refreshCardGrid(ArrayList<PackageTravel> list) {
        gridPanel.removeAll(); 
        for (PackageTravel p : list) {
            // ⭐ เพิ่มเงื่อนไขการกรองตรงนี้:
            // ให้แสดงเฉพาะ ID ที่ขึ้นต้นด้วย "T" (Tours) เท่านั้น
            if (p.getId() != null && p.getId().toUpperCase().startsWith("T")) {
                gridPanel.add(createTripCard(p));
            }
        }
        gridPanel.revalidate(); 
        gridPanel.repaint(); 
    }
    
    private void seedData() {
        tripService.getAllPackages().clear(); 
        
        PackageTravel p1 = new PackageTravel("T01", "ทัวร์ทะเลกระบี่ 3 วัน 2 คืน", "กระบี่",
            "ทัวร์ดำน้ำเกาะพีพีและอ่าวมาหยา", 4500, "ทัวร์ทะเลกระบี่.jpg", 3);
        p1.setSeats(25); 
        tripService.addPackage(p1);
        
        PackageTravel p2 = new PackageTravel("T02", "เส้นทางมรดกโลกอยุธยา", "อยุธยา",
            "ทัวร์จักรยานชมวัดวาอารามสำคัญ", 1500, "กิจกรรมเที่ยวอยุธยา.jpg", 1);
        p2.setSeats(40);
        tripService.addPackage(p2);
        
        PackageTravel p3 = new PackageTravel("T03", "ทัวร์สัมผัสวัฒนธรรมเชียงราย", "เชียงราย",
            "ทัวร์วัดร่องขุ่น ดอยแม่สลอง และสามเหลี่ยมทองคำ", 3000, "ทัวร์สัมผัสวัฒนธรรมเชียงราย.jpg", 2);
        p3.setSeats(10);
        tripService.addPackage(p3);
        
        PackageTravel p4 = new PackageTravel("T04", "ทัวร์เกาะเสม็ดสุดสัปดาห์", "ระยอง",
            "แพ็กเกจพร้อมที่พักและอาหารเช้า", 2200, "ทัวร์เกาะเสม็ด.jpg", 2);
        p4.setSeats(35);
        tripService.addPackage(p4);
        
        PackageTravel p5 = new PackageTravel("T05", "ทัวร์วังและพิพิธภัณฑ์กรุงเทพฯ", "กรุงเทพ",
            "เยี่ยมชมพระบรมมหาราชวังและวัดคู่บ้านคู่เมือง", 1800, "ทัวร์วังและพิพิธภัณฑ์กรุงเทพฯ.jpg", 1);
        p5.setSeats(50);
        tripService.addPackage(p5);
        
        PackageTravel p6 = new PackageTravel("T06", "ทริปขึ้นภูกระดึง", "เลย",
            "แพ็กเกจนำทางและลูกหาบสำหรับการเดินป่า", 4000, "ทริปขึ้นภูกระดึง.jpg", 4);
        p6.setSeats(15);
        tripService.addPackage(p6);
        
        PackageTravel p7 = new PackageTravel("T07", "ทัวร์ล่องแก่งน้ำว้า จ.น่าน", "น่าน",
            "ทริปผจญภัยล่องแก่งสุดมันส์ (ระดับ 3-4)", 3500, "ทัวร์ล่องแก่งน้ำว้า.jpg", 2);
        p7.setSeats(20);
        tripService.addPackage(p7);
        
        PackageTravel p8 = new PackageTravel("T08", "ชมซากุระเมืองไทย (นางพญาเสือโคร่ง)", "เชียงใหม่",
            "ทัวร์ดอยอินทนนท์ ชมดอกไม้ตามฤดูกาล", 2800, "ชมซากุระเมืองไทย.jpg", 2);
        p8.setSeats(12);
        tripService.addPackage(p8);
        
        PackageTravel p9 = new PackageTravel("T09", "ทัวร์แม่กำปอง", "เชียงใหม่",
            "ทัวร์แม่กำปอง เดินชิว", 2800, "ทัวร์แม่กำปอง.jpg", 2);
        p9.setSeats(18);
        tripService.addPackage(p9);
    }
}