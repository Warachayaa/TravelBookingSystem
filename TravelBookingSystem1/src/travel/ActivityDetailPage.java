package travel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.net.URL;
import java.awt.image.BufferedImage;
import java.util.Locale;

// Import คลาสโปรเจกต์
import travel.Discount;
import travel.PromotionManager;
import travel.GroupDiscount;
import travel.HotelPage; 
import travel.Booking;
import travel.PackageTravel;
import travel.UserType;
import travel.UserTypeManager;

public class ActivityDetailPage extends JFrame {
    
    // Class Variables
    private boolean isThai = true;
    private JFrame parent; 
    private String username;
    private PackageTravel selectedPackage;
    
    // รายการ Add-Ons ที่เลือก
    private List<AddOnService> bookedAddOns = new ArrayList<>();
    
    // ⭐ ข้อมูลประเภทผู้ใช้แบบ Dynamic
    private List<UserType> availableUserTypes;
    private Map<String, Integer> userTypeCounts = new HashMap<>();
    private Map<String, JLabel> userTypeCountLabels = new HashMap<>();
    
    // ข้อมูลการจอง
    private String selectedDate = ""; 
    private String selectedTime = "15:00 น.";
    
    // UI Components
    private JTextField dateTextField; 
    private JTextField timeTextField; 
    private JTextField totalPriceField;
    private JLabel langLabel;
    private JButton backButton, confirmBtn, bookBtn;
    private JPanel bookingDynamicPanel; // Panel สำหรับใส่ Passenger Counters
    
    // ตัวแปรสำหรับ Compatibility
    private int adultCount = 0;
    private int childCount = 0;
    private int promoCount = 0;
    
    // ข้อมูลโรงแรม
    private double bookedHotelPrice = 0.0;
    private String bookedHotelName = null;
    private boolean isNewUser;

    private final int SLIDER_WIDTH = 500; 
    private final int SLIDER_HEIGHT = 250; 
    
    private final Color BG_DARK_BLUE = new Color(66, 139, 202);
    private final Color BG_SECTION = new Color(230, 230, 255);

    // Inner Class สำหรับบริการเสริม
    public static class AddOnService {
        private String name;
        private double price;
        private String subInfo = ""; 
        public AddOnService(String name, double price, String subInfo) {
            this.name = name; this.price = price; this.subInfo = subInfo;
        }
        public double getPrice() { return price; }
        public String getName() { return name; }
        public String getSubInfo() { return subInfo; } 
    }

    public ActivityDetailPage(JFrame parent, String username, PackageTravel selectedPackage, boolean isUserNew) {
        this.parent = parent;
        this.username = username;
        this.selectedPackage = selectedPackage;
        this.isNewUser = isUserNew;
        
        UserTypeManager.loadTypes();
        this.availableUserTypes = UserTypeManager.getAllTypes();
        for(UserType type : availableUserTypes) {
            userTypeCounts.put(type.getTypeName(), 0);
        }

        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        if (isThai) {
             if (year < 2400) year += 543;
             selectedDate = String.format("%02d/%02d/%d", cal.get(Calendar.DAY_OF_MONTH), (cal.get(Calendar.MONTH) + 1), year);
        } else {
             selectedDate = String.format("%02d/%02d/%d", cal.get(Calendar.DAY_OF_MONTH), (cal.get(Calendar.MONTH) + 1), year);
        }

        setTitle(isThai ? "รายละเอียดแพ็กเกจ" : "Package Details");
        setMinimumSize(new Dimension(700, 800));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Color headerFooterColor = new Color(204, 204, 255); 
        
        // --- HEADER ---
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBackground(headerFooterColor); 
        topHeader.setBorder(new EmptyBorder(10, 15, 10, 15));
        
        backButton = new JButton(isThai ? "ย้อนกลับ" : "Back");
        backButton.setPreferredSize(new Dimension(90, 30));
        backButton.addActionListener(e -> { parent.setVisible(true); dispose(); });
        
        JPanel langPanel = new JPanel();
        langPanel.setBackground(Color.WHITE);
        langPanel.setBorder(new LineBorder(Color.LIGHT_GRAY, 1, true));
        langLabel = new JLabel(isThai ? " TH | EN " : " EN | TH ");
        langLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
        langLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        langLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) { isThai = !isThai; updateLanguage(); }
        });
        langPanel.add(langLabel);
        topHeader.add(backButton, BorderLayout.WEST);
        topHeader.add(langPanel, BorderLayout.EAST);

        // --- CONTENT ---
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(BG_SECTION);
        
        String pkgImg = "Logo.png";
        try { pkgImg = selectedPackage.getImageName(); } catch (Exception e) {}
        
        // 1. Image Slider Section
        JPanel sliderSection = createImageSliderSection(pkgImg);
        sliderSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(sliderSection);

        // 2. Description Section
        JPanel descSection = createDescriptionSection(selectedPackage.getName(), selectedPackage.getDescription());
        descSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(descSection);
        
        contentPanel.add(Box.createVerticalStrut(20));

        // 3. Add-Ons Section
        JPanel addOnsSection = createAddOnsSection();
        addOnsSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(addOnsSection);

        // 4. Booking Section
        JPanel bookingSection = createBookingSection();
        bookingSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(bookingSection);
        
        contentPanel.add(Box.createVerticalGlue()); 
        
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        
        // --- FOOTER ---
        JPanel footerPanel = new JPanel(new BorderLayout(15, 0));
        footerPanel.setBackground(headerFooterColor); 
        footerPanel.setBorder(new EmptyBorder(15, 20, 20, 20)); 

        JLabel totalLabel = new JLabel(isThai ? "สรุปราคา" : "Total Price:");
        totalLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        
        totalPriceField = new JTextField();
        totalPriceField.setEditable(false);
        totalPriceField.setHorizontalAlignment(SwingConstants.RIGHT);
        totalPriceField.setFont(new Font("Tahoma", Font.BOLD, 14));
        totalPriceField.setBackground(new Color(245, 245, 245));
        totalPriceField.setBorder(new LineBorder(Color.LIGHT_GRAY));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        
        confirmBtn = new JButton(isThai ? "เสร็จสิ้น" : "Confirm");
        confirmBtn.setFont(new Font("Tahoma", Font.BOLD, 14));
        confirmBtn.setBackground(new Color(40, 180, 99)); 
        confirmBtn.setForeground(Color.WHITE);
        confirmBtn.setPreferredSize(new Dimension(110, 40));
        
        bookBtn = new JButton(isThai ? "จองโรงแรม" : "Book Hotel");
        bookBtn.setFont(new Font("Tahoma", Font.BOLD, 14));
        bookBtn.setBackground(BG_DARK_BLUE); 
        bookBtn.setForeground(Color.WHITE);
        bookBtn.setPreferredSize(new Dimension(130, 40));

        bookBtn.addActionListener(e -> { new HotelPage(parent, username, this); this.setVisible(false); });
        confirmBtn.addActionListener(e -> {
            int totalPax = userTypeCounts.values().stream().mapToInt(Integer::intValue).sum();
            if (totalPax == 0 && bookedHotelPrice == 0.0) {
                JOptionPane.showMessageDialog(this, isThai ? "กรุณาเลือกจำนวนผู้โดยสาร" : "Please select passengers", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // ส่งค่า 'this' ไปยัง Booking เพื่อให้ดึงข้อมูล Dynamic User Type ได้
            Booking bookingPage = new Booking(parent, this, this.isNewUser); 
            bookingPage.setVisible(true); 
            dispose();
        });
        
        buttonPanel.add(confirmBtn);
        buttonPanel.add(bookBtn);
        footerPanel.add(totalLabel, BorderLayout.WEST);
        footerPanel.add(totalPriceField, BorderLayout.CENTER);
        footerPanel.add(buttonPanel, BorderLayout.EAST);

        add(topHeader, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);

        updateTotalPrice();
        updateLanguage();
        setVisible(true);
    }

    // --- Core Logic Methods ---

    private JPanel createBookingSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 30, 10, 30));
        
        JPanel dateRow = createInputRow("Date", "ปฎิทิน.png", selectedDate);
        dateRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(dateRow);
        
        panel.add(Box.createVerticalStrut(10));
        
        JPanel timeRow = createInputRow("Time", "นาฬิกา1.png", selectedTime);
        timeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(timeRow);
        
        panel.add(Box.createVerticalStrut(25));
        
        JLabel header = new JLabel(isThai ? "ระบุจำนวนผู้โดยสาร" : "Specify Number of Passengers");
        header.setFont(new Font("Tahoma", Font.BOLD, 14));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(header);
        
        panel.add(Box.createVerticalStrut(15));

        bookingDynamicPanel = new JPanel();
        bookingDynamicPanel.setLayout(new BoxLayout(bookingDynamicPanel, BoxLayout.Y_AXIS));
        bookingDynamicPanel.setOpaque(false);
        bookingDynamicPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        for (UserType type : availableUserTypes) {
            JPanel row = createCounterRow(type);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            bookingDynamicPanel.add(row);
            bookingDynamicPanel.add(Box.createVerticalStrut(10));
        }
        panel.add(bookingDynamicPanel);
        
        return panel;
    }

    private JPanel createCounterRow(UserType type) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(10, 15, 10, 15));
        card.setMaximumSize(new Dimension(1000, 70));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        JLabel tLabel = new JLabel(type.getTypeName());
        tLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
        String ageRange = isThai ? 
            ("อายุ " + type.getMinAge() + " - " + type.getMaxAge() + " ปี") : 
            ("Age " + type.getMinAge() + " - " + type.getMaxAge());
        JLabel sLabel = new JLabel(ageRange);
        sLabel.setFont(new Font("Tahoma", Font.PLAIN, 11));
        sLabel.setForeground(Color.GRAY);
        textPanel.add(tLabel);
        textPanel.add(sLabel);
        
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        controlPanel.setOpaque(false);
        DecimalFormat df = new DecimalFormat("#,##0");
        JLabel priceLabel = new JLabel(df.format(type.getPrice()));
        priceLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
        
        JButton minusBtn = new JButton("-");
        styleCounterBtn(minusBtn);
        JButton plusBtn = new JButton("+");
        styleCounterBtn(plusBtn);
        
        JLabel countLabel = new JLabel("0");
        countLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        countLabel.setPreferredSize(new Dimension(30, 25));
        countLabel.setHorizontalAlignment(SwingConstants.CENTER);

        userTypeCountLabels.put(type.getTypeName(), countLabel);

        minusBtn.addActionListener(e -> updateCount(type, -1));
        plusBtn.addActionListener(e -> updateCount(type, 1));

        controlPanel.add(priceLabel);
        controlPanel.add(minusBtn);
        controlPanel.add(countLabel);
        controlPanel.add(plusBtn);

        card.add(textPanel, BorderLayout.WEST);
        card.add(controlPanel, BorderLayout.EAST);
        return card;
    }

    private void updateCount(UserType type, int delta) {
        String key = type.getTypeName();
        int currentCount = userTypeCounts.getOrDefault(key, 0);
        int newCount = Math.max(0, currentCount + delta);
        userTypeCounts.put(key, newCount);
        
        if (userTypeCountLabels.containsKey(key)) {
            userTypeCountLabels.get(key).setText(String.valueOf(newCount));
        }
        
        syncLegacyCounts();
        updateTotalPrice();
    }

    private void syncLegacyCounts() {
        adultCount = 0;
        childCount = 0;
        promoCount = 0;
        for (Map.Entry<String, Integer> entry : userTypeCounts.entrySet()) {
            String name = entry.getKey().toLowerCase();
            int val = entry.getValue();
            if (name.contains("ผู้ใหญ่") || name.contains("adult")) adultCount += val;
            else if (name.contains("เด็ก") || name.contains("child")) childCount += val;
            else if (name.contains("promo") || name.contains("โปร")) promoCount += val;
        }
    }

    private void updateTotalPrice() {
        double ticketTotal = 0.0;
        int totalPassengers = 0;
        for (UserType type : availableUserTypes) {
            int count = userTypeCounts.getOrDefault(type.getTypeName(), 0);
            ticketTotal += (count * type.getPrice());
            totalPassengers += count;
        }

        double baseTotal = (selectedPackage != null ? selectedPackage.getBasePrice() : 0) + ticketTotal;
        
        PromotionManager manager = new PromotionManager();
        manager.addDiscount(new GroupDiscount(totalPassengers));
        double discountAmount = manager.calculateTotalDiscount(baseTotal);
        
        double addOnTotal = bookedAddOns.stream().mapToDouble(AddOnService::getPrice).sum();
        double finalTotal = baseTotal - discountAmount + addOnTotal + bookedHotelPrice;
        
        DecimalFormat df = new DecimalFormat("#,##0.00");
        String unit = isThai ? " บาท" : " THB";
        String text = df.format(finalTotal) + unit;
        
        if (discountAmount > 0) text += (isThai ? " (ลด: " : " (Disc: ") + df.format(discountAmount) + ")";
        if (totalPriceField != null) totalPriceField.setText(text);
    }

    private void updateLanguage() {
        if (selectedPackage != null) setTitle(isThai ? selectedPackage.getName() : selectedPackage.getName());
        langLabel.setText(isThai ? " TH | EN " : " EN | TH "); 
        backButton.setText(isThai ? "ย้อนกลับ" : "Back");
        confirmBtn.setText(isThai ? "เสร็จสิ้น" : "Confirm");
        bookBtn.setText(isThai ? "จองโรงแรม" : "Book Hotel");
        
        if (bookingDynamicPanel != null) {
            bookingDynamicPanel.removeAll();
            for (UserType type : availableUserTypes) {
                JPanel row = createCounterRow(type);
                row.setAlignmentX(Component.LEFT_ALIGNMENT);
                int current = userTypeCounts.getOrDefault(type.getTypeName(), 0);
                userTypeCountLabels.get(type.getTypeName()).setText(String.valueOf(current));
                bookingDynamicPanel.add(row);
                bookingDynamicPanel.add(Box.createVerticalStrut(10));
            }
        }
        updateTotalPrice();
        revalidate(); repaint();
    }

    // --- UI Helper Methods ---

    private JPanel createImageSliderSection(String imageName) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(SLIDER_WIDTH, SLIDER_HEIGHT));
        panel.setMaximumSize(new Dimension(SLIDER_WIDTH, SLIDER_HEIGHT));
        
        ImageIcon icon = null;
        try {
            URL url = getClass().getResource("/travel/images/" + imageName);
            if (url != null) icon = new ImageIcon(url);
        } catch (Exception e) {}
        if (icon == null) {
            BufferedImage b = new BufferedImage(SLIDER_WIDTH, SLIDER_HEIGHT, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = b.createGraphics(); g.setColor(Color.LIGHT_GRAY); g.fillRect(0,0,SLIDER_WIDTH,SLIDER_HEIGHT); g.dispose();
            icon = new ImageIcon(b);
        }
        Image img = icon.getImage().getScaledInstance(SLIDER_WIDTH, SLIDER_HEIGHT, Image.SCALE_SMOOTH);
        JLabel imgLabel = new JLabel(new ImageIcon(img));
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER); 
        panel.add(imgLabel, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel createDescriptionSection(String title, String desc) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_SECTION);
        panel.setBorder(new EmptyBorder(20, 30, 10, 30));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Tahoma", Font.BOLD, 20));
        headerPanel.add(titleLbl, BorderLayout.CENTER);

        JTextArea descText = new JTextArea(desc);
        descText.setFont(new Font("Tahoma", Font.PLAIN, 12));
        descText.setLineWrap(true);
        descText.setWrapStyleWord(true);
        descText.setEditable(false);
        descText.setOpaque(false);
        descText.setAlignmentX(Component.LEFT_ALIGNMENT);
        descText.setBorder(BorderFactory.createEmptyBorder(5,0,5,0));

        panel.add(headerPanel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(descText);

        return panel;
    }

    private JPanel createAddOnsSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 30, 10, 30));
        
        JLabel header = new JLabel(isThai ? "บริการเสริม (Add-Ons)" : "Optional Services (Add-Ons)");
        header.setFont(new Font("Tahoma", Font.BOLD, 14));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(header);
        
        panel.add(Box.createVerticalStrut(15));

        AddOnService addOn1 = new AddOnService(isThai ? "บริการรับส่งโรงแรม" : "Hotel Transfer Service", 500.0, isThai ? "ต่อเที่ยว" : "Per Trip");
        AddOnService addOn2 = new AddOnService(isThai ? "ไวน์พรีเมียม" : "Premium Wine Bottle", 1200.0, isThai ? "ต่อขวด" : "Per Bottle");

        JPanel row1 = createAddOnRow(addOn1);
        row1.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(row1);
        
        panel.add(Box.createVerticalStrut(10));
        
        JPanel row2 = createAddOnRow(addOn2);
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(row2);
        
        panel.add(Box.createVerticalStrut(25));
        
        return panel;
    }

    private JPanel createAddOnRow(AddOnService addOn) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(Color.WHITE);
        row.setBorder(new EmptyBorder(10, 15, 10, 15));
        row.setMaximumSize(new Dimension(1000, 55));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        JLabel nameLabel = new JLabel(addOn.getName());
        nameLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
        
        DecimalFormat df = new DecimalFormat("#,##0");
        JLabel subInfoLabel = new JLabel(addOn.getSubInfo() + " (" + df.format(addOn.getPrice()) + (isThai ? " บาท" : " THB") + ")");
        subInfoLabel.setFont(new Font("Tahoma", Font.PLAIN, 11));
        subInfoLabel.setForeground(Color.GRAY);
        
        textPanel.add(nameLabel);
        textPanel.add(subInfoLabel);

        JCheckBox checkBox = new JCheckBox();
        checkBox.setBackground(Color.WHITE);
        checkBox.addActionListener(e -> {
            if (checkBox.isSelected()) {
                if (!bookedAddOns.contains(addOn)) bookedAddOns.add(addOn);
            } else {
                bookedAddOns.remove(addOn);
            }
            updateTotalPrice();
        });

        row.add(textPanel, BorderLayout.WEST);
        row.add(checkBox, BorderLayout.EAST);
        return row;
    }

    private JPanel createInputRow(String type, String iconName, String val) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(1000, 35));

        String labelText = isThai ? (type.equals("Date") ? "วันที่เริ่มทริป:" : "เวลาเดินทาง:") : type + ":";
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Tahoma", Font.PLAIN, 14));
        row.add(lbl, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(new LineBorder(new Color(200, 200, 200), 1));
        rightPanel.setPreferredSize(new Dimension(150, 30));

        JTextField tf = new JTextField(val);
        tf.setEditable(false);
        tf.setHorizontalAlignment(SwingConstants.CENTER);
        tf.setBorder(null);
        tf.setBackground(Color.WHITE);
        tf.setFont(new Font("Tahoma", Font.BOLD, 12));

        String fallbackText = type.equals("Date") ? "📅" : "🕒";
        JButton btn = createIconButton(iconName, fallbackText);

        if(type.equals("Date")) {
            dateTextField = tf;
            btn.addActionListener(e -> {
                new ActivityDatePicker(this, dateTextField, dateTextField.getText()).setVisible(true);
                selectedDate = dateTextField.getText();
            });
        } else {
            timeTextField = tf;
            btn.addActionListener(e -> {
                TimeChooser tc = new TimeChooser(this);
                tc.setVisible(true);
                if(tc.getSelectedTime() != null) { 
                    selectedTime = tc.getSelectedTime(); 
                    timeTextField.setText(selectedTime); 
                }
            });
        }

        rightPanel.add(tf, BorderLayout.CENTER);
        rightPanel.add(btn, BorderLayout.EAST);
        row.add(rightPanel, BorderLayout.EAST);
        
        return row;
    }

    private JButton createIconButton(String iconName, String fallbackText) {
        JButton btn = new JButton();
        try {
            URL url = getClass().getResource("/travel/images/" + iconName);
            if (url != null) {
                ImageIcon icon = new ImageIcon(url);
                Image img = icon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
                btn.setIcon(new ImageIcon(img));
            } else { 
                btn.setText(fallbackText); 
                btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
            }
        } catch (Exception e) { 
            btn.setText(fallbackText); 
        }
        
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(30, 30));
        return btn;
    }

    private void styleCounterBtn(JButton b) {
        b.setPreferredSize(new Dimension(35, 30));
        b.setMargin(new Insets(0,0,0,0));
        b.setBackground(new Color(230, 230, 240));
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setFont(new Font("Tahoma", Font.BOLD, 14));
    }

    // --- Setters / Getters ---
    public void setIsThai(boolean isThai) { this.isThai = isThai; updateLanguage(); }
    public void setBookedHotelPrice(double p) { this.bookedHotelPrice = p; updateTotalPrice(); }
    public void setBookedHotelName(String n) { this.bookedHotelName = n; }
    public JFrame getParentFrame() { return this.parent; }
    public int getAdultCount() { return adultCount; }
    public int getChildCount() { return childCount; }
    public int getPromoCount() { return promoCount; }
    public String getSelectedDate() { return selectedDate; }
    public boolean getIsThai() { return isThai; }
    public double getBookedHotelPrice() { return bookedHotelPrice; }
    public String getBookedHotelName() { return bookedHotelName; }
    public List<AddOnService> getSelectedAddOns() { return bookedAddOns; }
    public PackageTravel getSelectedPackage() { return selectedPackage; }
    
    // ⭐ New Methods for Dynamic Booking ⭐
    public Map<String, Integer> getUserTypeCounts() { return userTypeCounts; }
    public List<UserType> getUserTypes() { return availableUserTypes; }

    // --- Calendar & Time Chooser Classes ---
    class ActivityDatePicker extends JDialog {
        private JTextField targetField;
        private Calendar currentCalendar;
        private JPanel dayPanel;
        private JLabel monthLabel;
        private final String[] THAI_MONTHS = {
            "มกราคม", "กุมภาพันธ์", "มีนาคม", "เมษายน", "พฤษภาคม", "มิถุนายน",
            "กรกฎาคม", "สิงหาคม", "กันยายน", "ตุลาคม", "พฤศจิกายน", "ธันวาคม"
        };
        
        public ActivityDatePicker(JFrame parent, JTextField targetField, String initialDateStr) {
            super(parent, isThai ? "ปฏิทิน" : "Calendar", true);
            this.targetField = targetField;
            setSize(420, 320);
            setLayout(new BorderLayout());
            setLocationRelativeTo(targetField);
            setResizable(false);
            currentCalendar = Calendar.getInstance();
            parseInitialDate(initialDateStr);
            
            JPanel headerPanel = new JPanel(new GridLayout(1, 7));
            headerPanel.setBackground(Color.WHITE);
            headerPanel.setBorder(new EmptyBorder(10, 0, 5, 0)); 
            String[] thaiDays = isThai ? new String[]{"อา", "จ", "อ", "พ", "พฤ", "ศ", "ส"} : 
                                         new String[]{"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
            for (String d : thaiDays) {
                JLabel l = new JLabel(d, SwingConstants.CENTER);
                l.setFont(new Font("Tahoma", Font.BOLD, 14));
                l.setForeground(Color.DARK_GRAY);
                headerPanel.add(l);
            }
            add(headerPanel, BorderLayout.NORTH);
            
            dayPanel = new JPanel(new GridLayout(6, 7));
            dayPanel.setBackground(Color.WHITE);
            add(dayPanel, BorderLayout.CENTER);
            
            JPanel footerPanel = new JPanel(new BorderLayout());
            footerPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
            footerPanel.setBackground(new Color(230, 230, 230));
            
            JButton prevBtn = new JButton(isThai ? "<< ก่อนหน้า" : "<< Prev");
            JButton nextBtn = new JButton(isThai ? "ถัดไป >>" : "Next >>");
            styleNavButton(prevBtn);
            styleNavButton(nextBtn);
            
            monthLabel = new JLabel("", SwingConstants.CENTER);
            monthLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
            monthLabel.setForeground(BG_DARK_BLUE);
            
            prevBtn.addActionListener(e -> { currentCalendar.add(Calendar.MONTH, -1); updateCalendar(); });
            nextBtn.addActionListener(e -> { currentCalendar.add(Calendar.MONTH, 1); updateCalendar(); });
            
            footerPanel.add(prevBtn, BorderLayout.WEST);
            footerPanel.add(monthLabel, BorderLayout.CENTER);
            footerPanel.add(nextBtn, BorderLayout.EAST);
            add(footerPanel, BorderLayout.SOUTH);
            
            updateCalendar();
        }
        
        private void parseInitialDate(String dateStr) {
            try {
                if (dateStr == null || dateStr.isEmpty()) return;
                String[] parts = dateStr.split("/");
                int d = Integer.parseInt(parts[0]);
                int m = Integer.parseInt(parts[1]) - 1;
                int y = Integer.parseInt(parts[2]);
                if (isThai && y > 2400) y -= 543;
                currentCalendar.set(y, m, d);
            } catch (Exception e) {}
        }
        
        private void styleNavButton(JButton btn) {
            btn.setFont(new Font("Tahoma", Font.PLAIN, 12));
            btn.setFocusPainted(false);
            btn.setContentAreaFilled(false);
            btn.setOpaque(false);
            btn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        
        private void updateCalendar() {
            dayPanel.removeAll();
            int yearAD = currentCalendar.get(Calendar.YEAR);
            int yearDisplay = isThai ? (yearAD + 543) : yearAD;
            int monthIdx = currentCalendar.get(Calendar.MONTH);
            
            if (isThai) {
                monthLabel.setText(THAI_MONTHS[monthIdx] + " " + yearDisplay);
            } else {
                SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.ENGLISH);
                monthLabel.setText(sdf.format(currentCalendar.getTime()));
            }
            
            Calendar temp = (Calendar) currentCalendar.clone();
            temp.set(Calendar.DAY_OF_MONTH, 1);
            int startDay = temp.get(Calendar.DAY_OF_WEEK) - 1; 
            int maxDay = temp.getActualMaximum(Calendar.DAY_OF_MONTH);
            
            for (int i = 0; i < 42; i++) {
                int dayNumber = i - startDay + 1;
                if (i < startDay || dayNumber > maxDay) {
                    JLabel empty = new JLabel("");
                    empty.setOpaque(true);
                    empty.setBackground(Color.WHITE);
                    empty.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
                    dayPanel.add(empty);
                } else {
                    JButton btn = new JButton(String.valueOf(dayNumber));
                    btn.setFocusPainted(false);
                    btn.setFont(new Font("Tahoma", Font.PLAIN, 16));
                    btn.setBackground(Color.WHITE);
                    btn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
                    
                    if (dayNumber == currentCalendar.get(Calendar.DAY_OF_MONTH)) {
                        btn.setBackground(new Color(220, 230, 255));
                        btn.setBorder(BorderFactory.createLineBorder(BG_DARK_BLUE, 2));
                    }
                    
                    btn.addActionListener(e -> {
                        currentCalendar.set(Calendar.DAY_OF_MONTH, Integer.parseInt(btn.getText()));
                        int d = currentCalendar.get(Calendar.DAY_OF_MONTH);
                        int m = currentCalendar.get(Calendar.MONTH) + 1;
                        int y = currentCalendar.get(Calendar.YEAR);
                        if (isThai) y += 543;
                        targetField.setText(String.format("%02d/%02d/%d", d, m, y));
                        dispose();
                    });
                    
                    btn.addMouseListener(new MouseAdapter() {
                        public void mouseEntered(MouseEvent evt) {
                             if(!btn.getBackground().equals(new Color(220, 230, 255))) btn.setBackground(new Color(245, 245, 245));
                        }
                        public void mouseExited(MouseEvent evt) {
                             if(!btn.getBackground().equals(new Color(220, 230, 255))) btn.setBackground(Color.WHITE);
                        }
                    });
                    dayPanel.add(btn);
                }
            }
            dayPanel.revalidate();
            dayPanel.repaint();
        }
    }

    class TimeChooser extends JDialog {
        JSpinner hourSpinner, minSpinner;
        String finalTime = null;

        public TimeChooser(JFrame parent) {
            super(parent, isThai ? "เลือกเวลา" : "Select Time", true);
            setLayout(new BorderLayout());
            setSize(320, 200);
            setLocationRelativeTo(parent);
            setResizable(false);

            JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 30));
            centerPanel.setBackground(Color.WHITE);

            hourSpinner = new JSpinner(new SpinnerNumberModel(12, 0, 23, 1));
            styleSpinner(hourSpinner);
            JLabel sep = new JLabel(":");
            sep.setFont(new Font("Tahoma", Font.BOLD, 30));
            minSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
            styleSpinner(minSpinner);

            centerPanel.add(hourSpinner);
            centerPanel.add(sep);
            centerPanel.add(minSpinner);

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            btnPanel.setBackground(new Color(240, 240, 240));

            JButton okBtn = new JButton(isThai ? "ตกลง" : "OK");
            okBtn.setPreferredSize(new Dimension(80, 30));
            okBtn.addActionListener(e -> {
                int h = (int) hourSpinner.getValue();
                int m = (int) minSpinner.getValue();
                finalTime = String.format("%02d:%02d%s", h, m, isThai ? " น." : "");
                dispose();
            });

            JButton cancelBtn = new JButton(isThai ? "ยกเลิก" : "Cancel");
            cancelBtn.setPreferredSize(new Dimension(80, 30));
            cancelBtn.addActionListener(e -> dispose());

            btnPanel.add(okBtn);
            btnPanel.add(cancelBtn);

            add(centerPanel, BorderLayout.CENTER);
            add(btnPanel, BorderLayout.SOUTH);
        }

        private void styleSpinner(JSpinner spinner) {
            JComponent editor = spinner.getEditor();
            JSpinner.DefaultEditor spinnerEditor = (JSpinner.DefaultEditor)editor;
            spinnerEditor.getTextField().setHorizontalAlignment(JTextField.CENTER);
            spinnerEditor.getTextField().setFont(new Font("Tahoma", Font.BOLD, 30));
            spinnerEditor.getTextField().setEditable(false);
            spinner.setPreferredSize(new Dimension(80, 60));
            spinner.setBorder(null);
        }

        public String getSelectedTime() {
            return finalTime;
        }
    }
}