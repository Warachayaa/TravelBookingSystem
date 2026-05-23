package travel;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.Border;
import java.awt.geom.RoundRectangle2D;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime; 
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Import Project Classes
import travel.ActivityDetailPage;
import travel.ActivityDetailPage.AddOnService;
import travel.TravelDetailPage; 
import travel.PackageTravel;
import travel.UserType;
import travel.PromotionManager;
import travel.GroupDiscount; 
import travel.Discount; 

public class Booking extends JFrame {
    private String username = "Guest"; 
    private boolean isThai; 
    
    private DateTimeFormatter dtf;
    private String dateRecorded;

    private PackageTravel selectedPackage;
    
    // Legacy counters (เผื่อไว้สำหรับ fallback)
    private int adultCount;
    private int childCount;
    private int promoCount;
    
    // ⭐ Dynamic User Types (ตัวแปรสำคัญสำหรับระบบใหม่)
    private Map<String, Integer> dynamicUserCounts;
    private List<UserType> dynamicUserTypes;

    private List<AddOnService> selectedAddOns = new ArrayList<>();
    
    private boolean isHotelMode = false;
    private String hotelNameVal;
    private double hotelPriceVal;

    private double calculatedSubtotal = 0.0;
    private double calculatedDiscount = 0.0; 
    
    private final JFrame tripParent; 
    
    private final double FIXED_DISCOUNT = 0.0; 
    
    // Legacy fixed prices (ใช้กรณีไม่มี Dynamic Data)
    private final double ADULT_PRICE_APPLIED = 1150.0; 
    private final double CHILD_PRICE_APPLIED = 618.0; 
    private final double PROMO_PRICE_APPLIED = 600.0; 
    
    private final String BOOKING_ID = "TRIP-" + System.currentTimeMillis();
    private final String CURRENCY_UNIT = ".-";
    
    private JLabel langLabel;
    private JLabel titleLabel;
    private JButton cancelBtn;
    private JButton paymentBtn;
    private JPanel detailPanel; 
    private JPanel centerPanel; 

    // --- Constructor 1 (ActivityDetailPage) ---
    public Booking(JFrame tripParent, ActivityDetailPage sourcePage, boolean isUserNew) {
        this.tripParent = tripParent; 
        this.isThai = sourcePage.getIsThai();
        
        this.dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss", Locale.US);
        this.dateRecorded = LocalDateTime.now().format(dtf);

        this.selectedPackage = sourcePage.getSelectedPackage(); 
        this.selectedAddOns = sourcePage.getSelectedAddOns(); 
        this.hotelNameVal = sourcePage.getBookedHotelName();    
        this.hotelPriceVal = sourcePage.getBookedHotelPrice();  
        this.isHotelMode = false;

        // รับข้อมูล Dynamic Types
        this.dynamicUserCounts = sourcePage.getUserTypeCounts();
        this.dynamicUserTypes = sourcePage.getUserTypes();

        this.adultCount = sourcePage.getAdultCount();
        this.childCount = sourcePage.getChildCount();
        this.promoCount = sourcePage.getPromoCount();

        calculateSubtotal();
        initUI(); 
    }

    // --- Constructor 2 (TravelDetailPage - Updated) ---
    public Booking(JFrame tripParent, TravelDetailPage sourcePage, boolean isUserNew) {
        this.tripParent = tripParent; 
        this.isThai = sourcePage.getIsThai();

        this.dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss", Locale.US);
        this.dateRecorded = LocalDateTime.now().format(dtf);

        this.selectedPackage = sourcePage.getSelectedPackage(); 
        this.hotelNameVal = sourcePage.getBookedHotelName();    
        this.hotelPriceVal = sourcePage.getBookedHotelPrice();
        this.promoCount = 0; 
        this.selectedAddOns = new ArrayList<>(); 
        this.isHotelMode = false;
        
        // ⭐ แก้ไขจุดนี้: ดึงข้อมูล Dynamic จาก TravelDetailPage
        this.dynamicUserCounts = sourcePage.getUserTypeCounts();
        this.dynamicUserTypes = sourcePage.getUserTypes();
        
        // ค่า Legacy จะเป็น 0 ก็ไม่เป็นไร เพราะเราใช้ Dynamic แล้ว
        this.adultCount = sourcePage.getAdultCount();
        this.childCount = sourcePage.getChildCount();
        
        calculateSubtotal(); 
        initUI(); 
    }
    
    // --- Constructor 3 (HotelPage - Only Hotel) ---
    public Booking(JFrame tripParent, String hotelName, double totalPrice, boolean isThai) {
        this.tripParent = tripParent;
        this.isThai = isThai;

        this.dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss", Locale.US);
        this.dateRecorded = LocalDateTime.now().format(dtf);

        this.hotelNameVal = hotelName;
        this.hotelPriceVal = totalPrice;
        this.isHotelMode = true;
        this.selectedPackage = null;
        this.adultCount = 0;
        this.childCount = 0;
        this.promoCount = 0;
        this.dynamicUserCounts = null;
        this.dynamicUserTypes = null;
        
        initUI();
        calculateSubtotal(); 
    }

    private void calculateSubtotal() {
        if (isHotelMode) {
            this.calculatedSubtotal = hotelPriceVal; 
            this.calculatedDiscount = 0.0;
        } else {
            double packageBasePrice = (selectedPackage != null) ? selectedPackage.getBasePrice() : 0.0;
            double passengerTotal = 0.0;
            int totalPax = 0;

            // ⭐ คำนวณราคาแบบ Dynamic (Logic หลัก)
            if (dynamicUserTypes != null && dynamicUserCounts != null) {
                for (UserType type : dynamicUserTypes) {
                    int count = dynamicUserCounts.getOrDefault(type.getTypeName(), 0);
                    if (count > 0) {
                        passengerTotal += count * type.getPrice();
                        totalPax += count;
                    }
                }
            } else {
                // Fallback แบบเก่า
                passengerTotal = (adultCount * ADULT_PRICE_APPLIED) + (childCount * CHILD_PRICE_APPLIED) + (promoCount * PROMO_PRICE_APPLIED);
                totalPax = adultCount + childCount + promoCount;
            }

            double baseForDiscount = packageBasePrice + passengerTotal;
            
            // คำนวณส่วนลด Group Discount
            try {
                Discount groupDisc = new GroupDiscount(totalPax); 
                this.calculatedDiscount = groupDisc.applyDiscount(baseForDiscount);
            } catch (Exception e) {
                this.calculatedDiscount = 0.0;
            }
            
            double addOnTotal = 0.0;
            for (AddOnService item : selectedAddOns) { addOnTotal += item.getPrice(); }
            
            this.calculatedSubtotal = baseForDiscount + addOnTotal + hotelPriceVal;
        }
    }

    public JFrame getTripParent() {
         return this.tripParent;
    }

    private JPanel createTopHeader() {
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBackground(new Color(230, 230, 255));
        topHeader.setBorder(new EmptyBorder(10, 20, 10, 20));
        JLabel logoLabel = new JLabel("Trip");
        logoLabel.setFont(new Font("Arial", Font.BOLD, 24));
        logoLabel.setForeground(new Color(66, 139, 202));
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoPanel.setBackground(new Color(230, 230, 255));
        logoPanel.add(logoLabel);
        langLabel = new JLabel(); 
        langLabel.setFont(new Font("Tahoma", Font.BOLD, 14)); 
        langLabel.setCursor(new Cursor(Cursor.HAND_CURSOR)); 
        langLabel.setOpaque(true); 
        langLabel.setBackground(Color.WHITE); 
        Border innerPadding = new EmptyBorder(5, 15, 5, 15); 
        Border roundedLine = new RoundedBorder(20); 
        langLabel.setBorder(BorderFactory.createCompoundBorder(roundedLine, innerPadding));
        langLabel.setMaximumSize(new Dimension(150, 40));
        langLabel.setHorizontalAlignment(SwingConstants.CENTER);
        langLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Booking.this.isThai = !Booking.this.isThai; 
                updateLanguage();
            }
        });
        topHeader.add(logoPanel, BorderLayout.WEST);
        JPanel langWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        langWrapper.setBackground(new Color(230, 230, 255)); 
        langWrapper.add(langLabel);
        topHeader.add(langWrapper, BorderLayout.EAST);
        return topHeader;
    }

    private static class RoundedBorder implements Border {
        private int radius;
        RoundedBorder(int radius) { this.radius = radius; }
        public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
        public boolean isBorderOpaque() { return true; }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(150, 150, 150)); 
            g2.draw(new RoundRectangle2D.Float(x, y, width - 1, height - 1, radius, radius));
            g2.dispose();
        }
    }

    private void recreateCenterContent(JPanel targetPanel) {
        targetPanel.removeAll(); 
        JPanel headerAndDetails = new JPanel();
        headerAndDetails.setLayout(new BoxLayout(headerAndDetails, BoxLayout.Y_AXIS));
        headerAndDetails.setBackground(Color.WHITE);
        JPanel resultHeader = new JPanel(new BorderLayout());
        resultHeader.setBackground(Color.WHITE);
        resultHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        titleLabel = new JLabel(isThai ? "รายละเอียดการจอง" : "Booking Details"); 
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 28));
        JLabel idLabel = new JLabel(BOOKING_ID);
        idLabel.setFont(new Font("Tahoma", Font.PLAIN, 20));
        resultHeader.add(titleLabel, BorderLayout.WEST);
        resultHeader.add(idLabel, BorderLayout.EAST);
        headerAndDetails.add(resultHeader);
        headerAndDetails.add(Box.createVerticalStrut(30));
        detailPanel = createDetailPanel(); 
        headerAndDetails.add(detailPanel);
        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonWrapper.setBackground(Color.WHITE);
        buttonWrapper.setBorder(new EmptyBorder(20, 0, 0, 0));
        buttonWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        cancelBtn = new JButton(isThai ? "ยกเลิกการจอง" : "Cancel Booking"); 
        cancelBtn.setPreferredSize(new Dimension(150, 35));
        cancelBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, isThai ? "ยกเลิกการจองแล้ว" : "Booking cancelled.");
            if(tripParent != null) tripParent.setVisible(true); 
            dispose(); 
        });
        paymentBtn = new JButton(isThai ? "เลือกวิธีชำระเงิน" : "Select Payment Method"); 
        paymentBtn.setPreferredSize(new Dimension(200, 35));
        paymentBtn.addActionListener(e -> {
            double finalTotal = calculatedSubtotal - calculatedDiscount - FIXED_DISCOUNT; 
            List<String[]> itemList = new ArrayList<>();
            DecimalFormat df = new DecimalFormat("#,##0.00");
            
            if (isHotelMode) {
                itemList.add(new String[]{ hotelNameVal, isThai ? "ห้องพัก" : "Room", df.format(hotelPriceVal) });
            } else {
                if (hotelNameVal != null && hotelPriceVal > 0.0) {
                    itemList.add(new String[]{ hotelNameVal, isThai ? "ห้องพัก" : "Room", df.format(hotelPriceVal) });
                }
                if(selectedPackage != null) {
                    itemList.add(new String[]{ selectedPackage.getName(), selectedPackage.getDurationDays() + (isThai ? " วัน" : " Days"), df.format(selectedPackage.getBasePrice()) });
                }
                
                // ⭐ สร้างรายการสรุปแบบ Dynamic
                if (dynamicUserTypes != null && dynamicUserCounts != null) {
                    for (UserType type : dynamicUserTypes) {
                        int count = dynamicUserCounts.getOrDefault(type.getTypeName(), 0);
                        if (count > 0) {
                            itemList.add(new String[]{ 
                                type.getTypeName(), 
                                count + (isThai ? " ท่าน" : " pax"), 
                                df.format(count * type.getPrice()) 
                            });
                        }
                    }
                } else {
                    // Legacy Fallback
                    if (adultCount > 0) itemList.add(new String[]{ isThai ? "ผู้ใหญ่" : "Adult", adultCount + " pax", df.format(adultCount * ADULT_PRICE_APPLIED) });
                    if (childCount > 0) itemList.add(new String[]{ isThai ? "เด็ก" : "Child", childCount + " pax", df.format(childCount * CHILD_PRICE_APPLIED) });
                    if (promoCount > 0) itemList.add(new String[]{ isThai ? "โปรโมชัน" : "Promo", promoCount + " pax", df.format(promoCount * PROMO_PRICE_APPLIED) });
                }

                for (AddOnService item : selectedAddOns) {
                    itemList.add(new String[]{ item.getName(), "Add-on", df.format(item.getPrice()) });
                }
            }
            
            if (calculatedDiscount > 0) {
                 int totalPax = (dynamicUserCounts != null) ? 
                     dynamicUserCounts.values().stream().mapToInt(Integer::intValue).sum() : 
                     (adultCount + childCount + promoCount);
                     
                 Discount groupDisc = new GroupDiscount(totalPax);
                 String desc = isThai ? groupDisc.getDescriptionTH() : groupDisc.getDescriptionEN();
                 itemList.add(new String[]{ desc, isThai ? "ส่วนลด" : "Discount", "-" + df.format(calculatedDiscount) });
            }
            
            if (FIXED_DISCOUNT > 0) {
                itemList.add(new String[]{ isThai ? "ส่วนลดพิเศษ" : "Special Discount", "Promo", "-" + df.format(FIXED_DISCOUNT) });
            }
            
            String[][] bookingItems = itemList.toArray(new String[0][]);
            PaymentPage paymentPage = new PaymentPage(this, finalTotal, BOOKING_ID, isThai, bookingItems);
            paymentPage.setVisible(true);
            this.setVisible(false);
        });
        buttonWrapper.add(cancelBtn);
        buttonWrapper.add(paymentBtn);
        headerAndDetails.add(buttonWrapper);
        targetPanel.add(headerAndDetails, BorderLayout.NORTH);
        targetPanel.revalidate();
        targetPanel.repaint();
    }

    private JPanel createDetailPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        JLabel detailTitle = new JLabel(isThai ? "รายละเอียด" : "Details");
        detailTitle.setFont(new Font("Tahoma", Font.BOLD, 18));
        detailTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(detailTitle);
        panel.add(Box.createVerticalStrut(10));
        
        if (isHotelMode) {
            addDetailLine(panel, isThai ? "โรงแรม" : "Hotel", hotelNameVal, hotelPriceVal, 0.0);
        } else {
            if (this.hotelNameVal != null && this.hotelPriceVal > 0.0) {
                addDetailLine(panel, isThai ? "โรงแรมที่พัก" : "Hotel Booking", hotelNameVal, hotelPriceVal, 0.0);
                panel.add(Box.createVerticalStrut(10));
            }
            if(selectedPackage != null) {
                addDetailLine(panel, selectedPackage.getName(), selectedPackage.getDurationDays() + (isThai ? " วัน" : " Days"), selectedPackage.getBasePrice(), 0.0);
            }
            
            // ⭐ แสดงรายการผู้โดยสารในหน้ารายละเอียดแบบ Dynamic
            if (dynamicUserTypes != null && dynamicUserCounts != null) {
                for (UserType type : dynamicUserTypes) {
                    int count = dynamicUserCounts.getOrDefault(type.getTypeName(), 0);
                    if (count > 0) {
                        addDetailLine(panel, 
                            type.getTypeName(), 
                            count + (isThai ? " คน" : " people"), 
                            count * type.getPrice(), 
                            type.getPrice()
                        );
                    }
                }
            } else {
                // Fallback
                if (adultCount > 0) addDetailLine(panel, isThai ? "ผู้ใหญ่" : "Adult", adultCount + " people", adultCount * ADULT_PRICE_APPLIED, ADULT_PRICE_APPLIED);
                if (childCount > 0) addDetailLine(panel, isThai ? "เด็ก" : "Child", childCount + " people", childCount * CHILD_PRICE_APPLIED, CHILD_PRICE_APPLIED);
                if (promoCount > 0) addDetailLine(panel, isThai ? "โปรโมชัน" : "Promo", promoCount + " people", promoCount * PROMO_PRICE_APPLIED, PROMO_PRICE_APPLIED);
            }

            if (!selectedAddOns.isEmpty()) {
                panel.add(Box.createVerticalStrut(10));
                for (AddOnService item : selectedAddOns) {
                    addDetailLine(panel, item.getName(), item.getSubInfo(), item.getPrice(), 0.0);
                }
            }
        }
        
        panel.add(Box.createVerticalStrut(20));
        addSummaryLine(panel, isThai ? "ยอดรวมก่อนส่วนลด" : "Subtotal", calculatedSubtotal, false, Color.GRAY);
        
        if (calculatedDiscount > 0) {
            int totalPax = (dynamicUserCounts != null) ? 
                     dynamicUserCounts.values().stream().mapToInt(Integer::intValue).sum() : 
                     (adultCount + childCount + promoCount);
            Discount groupDisc = new GroupDiscount(totalPax);
            String desc = isThai ? groupDisc.getDescriptionTH() : groupDisc.getDescriptionEN();
            addSummaryLine(panel, desc, -calculatedDiscount, false, new Color(100, 150, 255));
        }
        
        if (FIXED_DISCOUNT > 0) {
            addSummaryLine(panel, isThai ? "ส่วนลดพิเศษ" : "Special Discount", -FIXED_DISCOUNT, false, new Color(255, 100, 100));
        }
        
        double finalTotal = calculatedSubtotal - calculatedDiscount - FIXED_DISCOUNT;
        panel.add(Box.createVerticalStrut(5));
        addSummaryLine(panel, isThai ? "ราคาสุทธิที่ต้องชำระ" : "Net Payable", finalTotal, true, Color.BLACK);
        return panel;
    }
    
    private String formatPrice(double price) {
        DecimalFormat df = new DecimalFormat("#,##0");
        return df.format(price);
    }
    
    private void addDetailLine(JPanel parent, String item, String subInfo, double price, double unitPrice) {
        JPanel line = new JPanel(new BorderLayout(10, 0));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        line.setBackground(Color.WHITE);
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setBackground(Color.WHITE);
        JLabel itemLabel = new JLabel(item);
        itemLabel.setFont(new Font("Tahoma", Font.PLAIN, 16));
        leftPanel.add(itemLabel);
        String infoText = subInfo;
        if (unitPrice > 0.0) { infoText += (isThai ? " (@" : " (@") + formatPrice(unitPrice) + ")"; }
        if (infoText != null && !infoText.isEmpty()) {
             JLabel subInfoLabel = new JLabel("  " + infoText);
             subInfoLabel.setFont(new Font("Tahoma", Font.PLAIN, 14));
             subInfoLabel.setForeground(Color.GRAY);
             leftPanel.add(subInfoLabel);
        }
        JLabel priceLabel = new JLabel(formatPrice(price) + CURRENCY_UNIT);
        priceLabel.setFont(new Font("Tahoma", Font.PLAIN, 16));
        priceLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        line.add(leftPanel, BorderLayout.WEST);
        line.add(priceLabel, BorderLayout.EAST);
        parent.add(line);
    }
    
    private void addSummaryLine(JPanel parent, String item, double price, boolean isFinalTotal, Color textColor) {
        if (isFinalTotal) {
              JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
              separator.setForeground(Color.BLACK);
              separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
              parent.add(separator);
              parent.add(Box.createVerticalStrut(5));
        }
        JPanel line = new JPanel(new BorderLayout(10, 0));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, isFinalTotal ? 40 : 30));
        line.setBackground(Color.WHITE);
        JLabel itemLabel = new JLabel(item);
        itemLabel.setFont(new Font("Tahoma", isFinalTotal ? Font.BOLD : Font.PLAIN, isFinalTotal ? 20 : 16));
        itemLabel.setForeground(textColor);
        String priceText = (price < 0 ? "-" : "") + formatPrice(Math.abs(price)) + CURRENCY_UNIT;
        JLabel priceLabel = new JLabel(priceText);
        priceLabel.setFont(new Font("Tahoma", isFinalTotal ? Font.BOLD : Font.PLAIN, isFinalTotal ? 20 : 16));
        priceLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        priceLabel.setForeground(textColor);
        line.add(itemLabel, BorderLayout.WEST);
        line.add(priceLabel, BorderLayout.EAST);
        parent.add(line);
    }
    
    public void saveBookingToHistory(double finalTotal) {
        String filename = "bookings.csv";
        String user = "Guest"; 
        String packageName = isHotelMode ? hotelNameVal : (selectedPackage != null ? selectedPackage.getName() : "N/A");
        String details = "";
        
        if (!isHotelMode) {
            // ⭐ บันทึกข้อมูลแบบ Dynamic (ถ้ามี)
            if (dynamicUserTypes != null && dynamicUserCounts != null) {
                for (UserType type : dynamicUserTypes) {
                    int count = dynamicUserCounts.getOrDefault(type.getTypeName(), 0);
                    if (count > 0) {
                        details += " " + type.getTypeName() + ":" + count;
                    }
                }
            } else {
                details += (adultCount > 0 ? " ผู้ใหญ่:" + adultCount : "");
                details += (childCount > 0 ? " เด็ก:" + childCount : "");
                details += (promoCount > 0 ? " โปรโมชัน:" + promoCount : "");
            }
            if (!selectedAddOns.isEmpty()) { details += " AddOns:" + selectedAddOns.size(); }
        } else {
             details += isThai ? " ห้องพัก" : " Room";
        }
        
        String line = String.format("%s,%s,\"%s\",\"%s\",%.2f,%s\n", 
            user, BOOKING_ID, packageName, details.trim(), finalTotal, dateRecorded);
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename, true))) {
            writer.write(line);
            JOptionPane.showMessageDialog(this, isThai ? "บันทึกการจองสำเร็จ!" : "Booking successfully saved!");
        } catch (IOException ex) {
            System.err.println("Error writing to file: " + ex.getMessage());
        }
    }

    private void initUI() {
        setTitle(isThai ? "ผลการจอง" : "Booking Result");
        setSize(900, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        JPanel header = createTopHeader();  
        add(header, BorderLayout.NORTH);
        centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(new EmptyBorder(30, 50, 30, 50));
        add(centerPanel, BorderLayout.CENTER);
        recreateCenterContent(centerPanel); 
        updateLanguage(); 
    }

    public void updateLanguage() {
        if (langLabel != null) { langLabel.setText(isThai ? "English" : "ภาษาไทย"); }
        if (centerPanel != null) { recreateCenterContent(centerPanel); }
    }
}