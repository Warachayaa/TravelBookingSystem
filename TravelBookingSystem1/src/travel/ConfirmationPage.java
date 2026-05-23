package travel;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
import java.text.DecimalFormat; 
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
// ⭐ Import ที่จำเป็นสำหรับ Rounded Border
import javax.swing.border.Border;
import java.awt.geom.RoundRectangle2D;
import java.awt.RenderingHints;
// ⭐⭐⭐

// ⭐ Class ใหม่เพื่อใช้ในการส่งข้อมูลรายการย่อย
// ควรเก็บในไฟล์แยก DetailItemData.java หรือเป็น Static Class ในไฟล์ Booking/Confirmation ที่เหมาะสม


    

public class ConfirmationPage extends JFrame {

    private final String bookingId;
    private boolean isThai; 
    private final double finalTotal;
    private final String CURRENCY_UNIT = ".-"; 
    
    // ⭐ เปลี่ยน: ใช้ List ที่รับเข้ามาแทนการ Hardcode
    private final List<DetailItemData> detailItemsData;
    
    // UI Components
    // ⭐ เปลี่ยน: Field นี้จะเก็บ Reference ไปยังหน้า Booking ที่ส่งมา
    private final Booking bookingSource; 
    private JLabel langLabel;
    private JLabel titleLabel;
    private JLabel detailTitle;
    private JButton doneButton;
    private JLabel totalDescLabel; 
    
    // Constants for modern UI colors (ใช้สีที่ใกล้เคียงกับ PaymentPage/BookingPage)
    private static final Color BG_LIGHT = new Color(230, 230, 255);
    
    // ⭐ Field สำหรับเก็บ Reference ของ Label รายการย่อย (เฉพาะ Label ชื่อรายการ)
    private List<DetailLabelItem> detailLabels = new ArrayList<>(); 
    
    // Class ภายในเพื่อเก็บ Label สำหรับการอัปเดตภาษา
    private static class DetailLabelItem {
        JLabel descLabel;
        String descTH;
        String descEN;

        public DetailLabelItem(JLabel descLabel, String descTH, String descEN) {
            this.descLabel = descLabel;
            this.descTH = descTH;
            this.descEN = descEN;
        }

        public void updateLanguage(boolean isThai) {
            descLabel.setText(isThai ? descTH : descEN);
        }
    }
    
    // --- Inner Class สำหรับ Rounded Border ---
    private static class RoundedBorder implements Border {

        private int radius;
        private Color color;

        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        public Insets getBorderInsets(Component c) {
            // ปรับ Insets ให้มีระยะห่างรอบด้านเพียงพอสำหรับวาดเส้นขอบ
            return new Insets(1, 1, 1, 1); 
        }

        public boolean isBorderOpaque() {
            return true;
        }

        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            g2.setColor(color); 
            
            // วาดเส้นขอบโค้งมน 
            g2.draw(new RoundRectangle2D.Float(x, y, width - 1, height - 1, radius, radius));
            
            g2.dispose();
        }
    }
    // ⭐⭐⭐ สิ้นสุด Inner Class Rounded Border ⭐⭐⭐

    // ⭐⭐⭐ จุดที่ 1: แก้ไข Constructor ให้รับ Booking Object ⭐⭐⭐
    public ConfirmationPage(Booking bookingSource, String bookingId, double finalTotal, boolean isThai, List<DetailItemData> detailItemsData) {
        this.bookingSource = bookingSource; // เก็บ Reference ของหน้า Booking
        this.bookingId = bookingId;
        this.finalTotal = finalTotal;
        this.isThai = isThai;
        
        // ⭐ ใช้ข้อมูลที่ถูกส่งเข้ามาจริง
        this.detailItemsData = detailItemsData; 

        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); 
        setTitle(isThai ? "หลักฐานการชำระเงิน" : "Payment Confirmation");

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_LIGHT); // ใช้ BG_LIGHT

        // --- TOP HEADER ---
        JPanel topHeader = createTopHeader();
        mainPanel.add(topHeader, BorderLayout.NORTH);

        // --- CENTER CONTENT ---
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(40, 150, 40, 150)); 
        
        JPanel contentWrapper = new JPanel();
        contentWrapper.setLayout(new BoxLayout(contentWrapper, BoxLayout.Y_AXIS));
        contentWrapper.setOpaque(false);
        contentWrapper.setBorder(new EmptyBorder(0, 50, 0, 50)); 

        // 1. Header (Title + ID)
        JPanel header = createHeader();
        contentWrapper.add(header);
        contentWrapper.add(Box.createVerticalStrut(40));

        // 2. รายละเอียด (Table/List)
        // ⭐ สร้างรายการ UI จาก Dynamic Data
        JPanel detailsPanel = createDetailsPanel(); 
        contentWrapper.add(detailsPanel);
        contentWrapper.add(Box.createVerticalStrut(40));
        
        // 3. ปุ่มเสร็จสิ้น
        JPanel buttonWrapper = createDoneButtonWrapper();
        contentWrapper.add(buttonWrapper);

        centerPanel.add(contentWrapper, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(centerPanel);
        scrollPane.setBorder(null);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);
        updateLanguage(); 
        setVisible(true);
    }
    
    private JPanel createTopHeader() {
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBackground(BG_LIGHT);
        topHeader.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        JLabel logoLabel = new JLabel("Trip");
        logoLabel.setFont(new Font("Arial", Font.BOLD, 24));
        logoLabel.setForeground(new Color(66, 139, 202));
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoPanel.setBackground(BG_LIGHT);
        logoPanel.add(logoLabel);
        
        langLabel = new JLabel();
        langLabel.setFont(new Font("Tahoma", Font.BOLD, 14)); // ใช้ BOLD ตามภาพตัวอย่าง
        langLabel.setCursor(new Cursor(Cursor.HAND_CURSOR)); 
        
        // ⭐⭐⭐ จุดแก้ไขเพื่อทำปุ่มโค้งมน ⭐⭐⭐
        langLabel.setOpaque(true);
        langLabel.setBackground(Color.WHITE); 
        langLabel.setForeground(Color.BLACK); 
        
        Border innerPadding = new EmptyBorder(5, 15, 5, 15); 
        // Radius 20, สีขอบเป็นสีเทาอ่อน
        Border roundedLine = new RoundedBorder(20, new Color(150, 150, 150)); 

        langLabel.setBorder(BorderFactory.createCompoundBorder(
            roundedLine, 
            innerPadding 
        ));
        
        langLabel.setHorizontalAlignment(SwingConstants.CENTER);
        // ⭐⭐⭐ สิ้นสุดจุดแก้ไข ⭐⭐⭐

        langLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                ConfirmationPage.this.isThai = !ConfirmationPage.this.isThai; 
                updateLanguage();
            }
        });
        
        topHeader.add(logoPanel, BorderLayout.WEST);
        
        // ห่อหุ้ม langLabel ใน JPanel ที่มี FlowLayout และ Background เดียวกัน
        JPanel langWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        langWrapper.setBackground(BG_LIGHT); 
        langWrapper.add(langLabel);
        
        topHeader.add(langWrapper, BorderLayout.EAST);
        return topHeader;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(600, 40)); 
        
        titleLabel = new JLabel(); 
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 24));
        
        JLabel idLabel = new JLabel("#" + bookingId);
        idLabel.setFont(new Font("Tahoma", Font.PLAIN, 18));
        
        header.add(titleLabel, BorderLayout.WEST);
        header.add(idLabel, BorderLayout.EAST);
        return header;
    }

    private JPanel createDetailsPanel() {
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setOpaque(false);
        
        detailTitle = new JLabel(); 
        detailTitle.setFont(new Font("Tahoma", Font.BOLD, 18));
        detailTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailsPanel.add(detailTitle);
        detailsPanel.add(Box.createVerticalStrut(20));
        
        DecimalFormat df = new DecimalFormat("#,##0"); 
        
        // ⭐ วนลูปสร้างรายการจาก List ที่รับเข้ามา (Dynamic Data)
        for (DetailItemData data : detailItemsData) {
            JPanel itemPanel = new JPanel(new BorderLayout());
            itemPanel.setOpaque(false);
            itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            
            // รายการ/คำอธิบาย
            JLabel descLabel = new JLabel(isThai ? data.descTH : data.descEN);
            descLabel.setFont(new Font("Tahoma", Font.PLAIN, 16));
            
            // ⭐ เก็บ Reference ของ Label ชื่อรายการ
            detailLabels.add(new DetailLabelItem(descLabel, data.descTH, data.descEN));
            
            JPanel rightContent = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
            rightContent.setOpaque(false);
            
            // จำนวน/Amount (ดึงจาก data.amountText)
            JLabel amountLabel = new JLabel(data.getAmountDisplay(isThai)); 
            amountLabel.setFont(new Font("Tahoma", Font.PLAIN, 16));

            // ราคา/Price (ดึงจาก data.price)
            JLabel priceLabel = new JLabel(df.format(data.price) + CURRENCY_UNIT);
            priceLabel.setFont(new Font("Tahoma", Font.PLAIN, 16));

            rightContent.add(amountLabel);
            rightContent.add(priceLabel);
            
            itemPanel.add(descLabel, BorderLayout.WEST);
            itemPanel.add(rightContent, BorderLayout.EAST);
            detailsPanel.add(itemPanel);
            detailsPanel.add(Box.createVerticalStrut(10));
        }
        
        // --- สรุปรายการ (Final Total) ---
        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setOpaque(false);
        totalPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        totalPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY)); 
        totalPanel.add(Box.createVerticalStrut(10), BorderLayout.NORTH);

        totalDescLabel = new JLabel(); 
        totalDescLabel.setFont(new Font("Tahoma", Font.PLAIN, 16));
        
        DecimalFormat totalDf = new DecimalFormat("#,##0"); 
        JLabel finalTotalLabel = new JLabel(totalDf.format(finalTotal) + CURRENCY_UNIT);
        finalTotalLabel.setFont(new Font("Tahoma", Font.BOLD, 18));
        
        totalPanel.add(totalDescLabel, BorderLayout.WEST);
        totalPanel.add(finalTotalLabel, BorderLayout.EAST);
        detailsPanel.add(totalPanel);

        return detailsPanel;
    }
    
    private JPanel createDoneButtonWrapper() {
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(50, 0, 0, 0));
        
        doneButton = new JButton(); 
        doneButton.setBackground(new Color(76, 175, 80)); 
        doneButton.setForeground(Color.WHITE);
        doneButton.setOpaque(true);
        doneButton.setBorderPainted(false);
        doneButton.setFont(new Font("Tahoma", Font.BOLD, 16));
        doneButton.setPreferredSize(new Dimension(150, 40)); 
        
        // ⭐⭐⭐ จุดที่ 2: แก้ไข ActionListener เพื่อกลับไปหน้าหลัก (TripParent) ⭐⭐⭐
        doneButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, isThai ? 
                "การจองและการชำระเงินเสร็จสมบูรณ์" : "Booking and payment complete.",
                isThai ? "เสร็จสิ้น" : "Done", JOptionPane.INFORMATION_MESSAGE);
            
            // ดึงหน้าหลัก (TripParent) ผ่าน Reference ของ Booking
            if (bookingSource != null) {
                // สมมติว่ามีเมธอด getTripParent() ในคลาส Booking
                JFrame tripParent = bookingSource.getTripParent(); 
                if (tripParent != null) {
                    tripParent.setVisible(true);
                }
            }
            dispose(); 
        });
        
        wrapper.add(doneButton);
        return wrapper;
    }
    
    private void updateDetailsLabels() {
        // อัปเดตชื่อรายการย่อยทั้งหมด
        for (DetailLabelItem item : detailLabels) {
            item.updateLanguage(isThai);
        }

        // อัปเดต 'สรุปรายการ'
        if (totalDescLabel != null) {
            totalDescLabel.setText(isThai ? "สรุปรายการ" : "Total Summary");
        }
        
        // อัปเดตจำนวน (Amount) ในกรณีที่มีการแสดงผลแบบมีภาษา
        // *Note:* การอัปเดต Label 'Amount' (เช่น '3 คน' หรือ '3 Pax') นั้นซับซ้อนกว่า
        // เนื่องจากเราไม่ได้เก็บ Reference ของ JLabel 'Amount' ไว้ทั้งหมด
        // หากต้องการอัปเดต 'Amount' Label ด้วย ต้องมีการเก็บ Reference ของ JLabel นั้นๆ ด้วย
        // แต่ในโค้ดนี้จะเน้นที่การอัปเดตชื่อรายการ
        
        revalidate();
    }

    private void updateLanguage() {
        setTitle(isThai ? "หลักฐานการชำระเงิน" : "Payment Confirmation");
        
        // แก้ไขให้สลับ TH | EN และ EN | TH
        langLabel.setText(isThai ? "TH | EN" : "EN | TH");
        
        titleLabel.setText(isThai ? "หลักฐานการชำระเงิน" : "Payment Confirmation");
        detailTitle.setText(isThai ? "รายละเอียด" : "Details");
        doneButton.setText(isThai ? "เสร็จสิ้น" : "Done");
        
        updateDetailsLabels();
        
        repaint();
    }
}