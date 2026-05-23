package travel;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.text.DecimalFormat;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Calendar;

// Import Project Classes
import travel.UserType;
import travel.UserTypeManager;
import travel.Booking;
import travel.Discount;
import travel.GroupDiscount;
import travel.PackageTravel;

public class TravelDetailPage extends JFrame {

    // --- Dynamic User Type Data ---
    private List<UserType> availableUserTypes;
    private Map<String, Integer> userTypeCounts = new HashMap<>();
    private Map<String, JLabel> userTypeLabels = new HashMap<>(); // เก็บ Label เพื่ออัปเดตตัวเลข

    private boolean isThai = true;
    private JFrame parent;
    private String username;
    private PackageTravel selectedPackage; 

    // UI Components
    private JLabel langLabel;
    private JButton backBtn;
    private JLabel totalLabel;
    private JButton confirmBtn;
    
    // UI Description Section
    private JTextArea packageShortDescText;
    private JTextArea packageLongDescText;
    private JButton packageMoreBtn;
    private JLabel hotelTitleLbl;
    private JTextArea hotelShortDescText;
    private JTextArea hotelLongDescText;
    private JButton hotelMoreBtn;
    private JLabel seatLbl; 
    
    // UI Booking Section
    private JLabel tripDateLbl, tripEndDateLbl, tripTimeLbl;
    private JLabel passengerHeaderLbl;
    private JPanel dynamicBookingPanel; // Panel สำหรับใส่ Counter แบบ Dynamic

    // UI Input
    private JTextField dateTextField;
    private JTextField timeTextField;
    private JTextField totalPriceField;

    // Data
    private String selectedDate = "";
    private String selectedTime = "09:00 น.";
    
    private Discount appliedDiscount;

    // ข้อมูลสถานที่ (TH/EN)
    private String hotelTitle, hotelDesc, hotelLongDesc, packageLongDesc;
    private String hotelTitleEn, hotelDescEn, hotelLongDescEn, packageLongDescEn;
    private String hotelImageName;

    private final int SLIDER_HEIGHT = 400; 
    private final int CONTENT_HORIZONTAL_PADDING = 32;
    
    private JScrollPane mainScrollPane; 

    public TravelDetailPage(JFrame parent, String username, PackageTravel packageTravel) {
        this.parent = parent;
        this.username = username;
        this.selectedPackage = packageTravel;

        // ⭐ 1. โหลดข้อมูล User Types จาก Manager (Admin)
        UserTypeManager.loadTypes();
        this.availableUserTypes = UserTypeManager.getAllTypes();
        // กำหนดค่าเริ่มต้นเป็น 0 ทุกประเภท
        for (UserType type : availableUserTypes) {
            userTypeCounts.put(type.getTypeName(), 0);
        }

        updatePageData();

        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        if (year < 2400) year += 543; // แปลงเป็น พ.ศ.
        selectedDate = cal.get(Calendar.DAY_OF_MONTH) + "/" + (cal.get(Calendar.MONTH) + 1) + "/" + year;
        
        setTitle(selectedPackage.getName());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(760, 720); 
        setLocationRelativeTo(null);

        Color bgColor = new Color(230, 230, 255);

        // ===== HEADER =====
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBackground(new Color(204, 204, 255));
        topHeader.setBorder(new EmptyBorder(10, 16, 10, 16));

        backBtn = new JButton(isThai ? "ย้อนกลับ" : "Back");
        backBtn.setPreferredSize(new Dimension(80, 30)); 
        backBtn.addActionListener(e -> {
            parent.setVisible(true);
            dispose();
        });

        JPanel langPanel = new JPanel();
        langPanel.setBackground(Color.WHITE);
        langPanel.setBorder(new LineBorder(Color.LIGHT_GRAY, 1, true));
        langLabel = new JLabel(" TH | EN ");
        langLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
        langPanel.add(langLabel);
        
        langPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        langPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { toggleLanguage(); }
        });

        topHeader.add(backBtn, BorderLayout.WEST);
        topHeader.add(langPanel, BorderLayout.EAST);

        // ===== MAIN CONTENT =====
        ScrollablePanel contentPanel = new ScrollablePanel(); 
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(bgColor);
        contentPanel.setBorder(new EmptyBorder(0, 0, 40, 0)); 

        contentPanel.add(createImageSection(getSafeImageName(selectedPackage.getImageName())));
        contentPanel.add(createDescriptionSection(selectedPackage.getName(), selectedPackage.getDescription(), packageLongDesc, true, "package")); 
        contentPanel.add(Box.createVerticalStrut(20));
        
        contentPanel.add(createImageSection(hotelImageName));
        contentPanel.add(createDescriptionSection(hotelTitle, hotelDesc, hotelLongDesc, false, "hotel")); 
        contentPanel.add(Box.createVerticalStrut(20));
        
        contentPanel.add(createBookingSection());

        mainScrollPane = new JScrollPane(contentPanel);
        mainScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        mainScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        mainScrollPane.getVerticalScrollBar().setUnitIncrement(20);
        mainScrollPane.setBorder(null);
        mainScrollPane.getViewport().setBackground(bgColor);

        // ===== FOOTER =====
        JPanel footerPanel = new JPanel(new BorderLayout(10, 0));
        footerPanel.setBackground(new Color(204, 204, 255));
        footerPanel.setBorder(new EmptyBorder(12, 16, 12, 16));

        totalLabel = new JLabel("สรุปราคา");
        totalLabel.setFont(new Font("Tahoma", Font.BOLD, 16));

        totalPriceField = new JTextField("0.00 บาท");
        totalPriceField.setEditable(false);
        totalPriceField.setHorizontalAlignment(SwingConstants.RIGHT);
        totalPriceField.setFont(new Font("Tahoma", Font.BOLD, 16));
        totalPriceField.setBorder(new LineBorder(Color.LIGHT_GRAY));
        totalPriceField.setBackground(new Color(240, 240, 240));

        confirmBtn = new JButton("เสร็จสิ้น");
        confirmBtn.setFont(new Font("Tahoma", Font.BOLD, 14));
        confirmBtn.setForeground(Color.WHITE);
        confirmBtn.setBackground(new Color(40, 180, 99));
        confirmBtn.setBorderPainted(false);
        confirmBtn.setOpaque(true);
        confirmBtn.setPreferredSize(new Dimension(100, 36));
        confirmBtn.addActionListener(e -> onConfirm());

        JPanel rightBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightBtn.setOpaque(false);
        rightBtn.add(confirmBtn);

        footerPanel.add(totalLabel, BorderLayout.WEST);
        footerPanel.add(totalPriceField, BorderLayout.CENTER);
        footerPanel.add(rightBtn, BorderLayout.EAST);

        add(topHeader, BorderLayout.NORTH);
        add(mainScrollPane, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);

        calculateTotal(); 
        updateLabels(); 
        setVisible(true);
    }

    private void onConfirm() {
        // เช็คยอดรวมคนจอง
        int totalPax = userTypeCounts.values().stream().mapToInt(Integer::intValue).sum();
        
        if (totalPax == 0) {
            JOptionPane.showMessageDialog(this, isThai ? "กรุณาเลือกจำนวนผู้โดยสาร" : "Please select the number of passengers.", isThai ? "แจ้งเตือน" : "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            // ส่ง this (TravelDetailPage) ไปให้ Booking ซึ่งตอนนี้รองรับ Dynamic Data แล้ว
            Booking bookingPage = new Booking(this.parent, this, false); 
            bookingPage.setVisible(true);
            this.dispose();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "ไม่สามารถไปหน้า Booking ได้: " + e.getMessage());
        }
    }

    // --- Public Getters for Booking Page ---
    public boolean getIsThai() { return isThai; }
    public PackageTravel getSelectedPackage() { return selectedPackage; }
    
    // ⭐ Method ใหม่สำหรับส่งข้อมูล Dynamic
    public Map<String, Integer> getUserTypeCounts() { return userTypeCounts; }
    public List<UserType> getUserTypes() { return availableUserTypes; }

    // Legacy Getters (คืนค่าโดยรวมยอด หรือ 0) เพื่อไม่ให้ Code เก่าพังทันที
    public int getAdultCount() { return 0; }
    public int getChildCount() { return 0; }
    public String getBookedHotelName() { return "-"; }
    public double getBookedHotelPrice() { return 0.0; }

    private void toggleLanguage() {
        isThai = !isThai;
        updateLabels();
        
        // Refresh Booking Section to update dynamic texts
        if(dynamicBookingPanel != null) {
            dynamicBookingPanel.removeAll();
            for (UserType type : availableUserTypes) {
                // สร้างคำบรรยายอายุตามภาษา
                String sub = isThai ? "อายุ " + type.getMinAge() + " - " + type.getMaxAge() + " ปี" 
                                    : "Age " + type.getMinAge() + " - " + type.getMaxAge();
                
                JPanel row = createCounterRow(type.getTypeName(), sub, type.getPrice(), type.getTypeName());
                dynamicBookingPanel.add(row);
                dynamicBookingPanel.add(Box.createVerticalStrut(10));
            }
            dynamicBookingPanel.revalidate();
            dynamicBookingPanel.repaint();
        }
    }
    
    private void updateLabels() {
        langLabel.setText(" TH | EN ");
        backBtn.setText(isThai ? "ย้อนกลับ" : "Back");
        totalLabel.setText(isThai ? "สรุปราคา" : "Total Price");
        confirmBtn.setText(isThai ? "เสร็จสิ้น" : "Confirm");
        
        if (packageShortDescText != null) {
            packageShortDescText.setText(isThai ? selectedPackage.getDescription() : selectedPackage.getDescriptionEn());
            packageLongDescText.setText(isThai ? packageLongDesc : packageLongDescEn);
            packageMoreBtn.setText(packageLongDescText.isVisible() ? (isThai ? "ย่อ" : "Less") : (isThai ? "ดูเพิ่มเติม" : "More"));
            if(seatLbl != null) {
                seatLbl.setText((isThai ? "ที่นั่งคงเหลือ: " : "Remaining seats: ") + selectedPackage.getSeats());
            }
            
            hotelTitleLbl.setText(isThai ? hotelTitle : hotelTitleEn);
            hotelShortDescText.setText(isThai ? hotelDesc : hotelDescEn);
            hotelLongDescText.setText(isThai ? hotelLongDesc : hotelLongDescEn);
            hotelMoreBtn.setText(hotelLongDescText.isVisible() ? (isThai ? "ย่อ" : "Less") : (isThai ? "ดูเพิ่มเติม" : "More"));
        }
        
        if (tripDateLbl != null) {
            tripDateLbl.setText(isThai ? "วันที่เริ่มทริป:" : "Start Date:");
            tripEndDateLbl.setText(isThai ? "วันสิ้นสุดทริป:" : "End Date:");
            tripTimeLbl.setText(isThai ? "เวลาในการเดินทาง:" : "Travel Time:");
            passengerHeaderLbl.setText(isThai ? "ระบุจำนวนผู้โดยสาร" : "Specify Number of Passengers");
            
            if (dateTextField != null) dateTextField.setText(selectedDate);
            if (timeTextField != null) timeTextField.setText(selectedTime);
        }
        
        calculateTotal(); 
    }

    private void calculateTotal() {
        double basePackagePrice = selectedPackage.getPrice(); 
        double passengerTotal = 0;
        int totalPax = 0;

        // ⭐ คำนวณราคาแบบ Dynamic loop
        for (UserType type : availableUserTypes) {
            int count = userTypeCounts.getOrDefault(type.getTypeName(), 0);
            if (count > 0) {
                passengerTotal += (count * type.getPrice());
                totalPax += count;
            }
        }
        
        double baseForDiscount = basePackagePrice + passengerTotal;

        double discount = 0.0;
        try {
            this.appliedDiscount = new GroupDiscount(totalPax); 
            discount = appliedDiscount.applyDiscount(baseForDiscount);
        } catch (Exception e) {
            this.appliedDiscount = null;
        }

        double finalPrice = baseForDiscount - discount;
        
        DecimalFormat df = new DecimalFormat("#,##0.00");
        String currency = isThai ? " บาท" : " THB";
        
        if (totalPriceField != null) {
            String text = df.format(finalPrice) + currency;
            if (discount > 0) {
                text += " (" + (isThai ? "ส่วนลด" : "Discount") + ": -" + df.format(discount) + ")";
                totalPriceField.setForeground(new Color(0, 100, 0)); 
            } else {
                totalPriceField.setForeground(Color.BLACK);
            }
            totalPriceField.setText(text);
        }
    }

    private void updatePassengerCount(String typeName, int delta) {
        int current = userTypeCounts.getOrDefault(typeName, 0);
        int newVal = Math.max(0, current + delta);
        userTypeCounts.put(typeName, newVal);
        
        if (userTypeLabels.containsKey(typeName)) {
            userTypeLabels.get(typeName).setText(String.valueOf(newVal));
        }
        calculateTotal(); 
    }

    private void updatePageData() {
        this.hotelTitle = selectedPackage.getHotelName(); 
        this.hotelImageName = selectedPackage.getHotelImageName();
        this.packageLongDesc = selectedPackage.getDescription();
        this.packageLongDescEn = selectedPackage.getDescriptionEn();

        if (this.hotelTitle == null || this.hotelTitle.equals("โรงแรมมาตรฐาน") || this.hotelTitle.trim().isEmpty()) {
            this.hotelTitle = "";       
            this.hotelTitleEn = "";
            this.hotelDesc = "";        
            this.hotelLongDesc = "";
        } else {
            this.hotelTitleEn = "Selected Hotel"; 
            this.hotelDesc = selectedPackage.getHotelDescription(); 
            this.hotelLongDesc = selectedPackage.getHotelDescription(); 
        }

        if (this.hotelImageName == null || this.hotelImageName.equals("Logo.png") || this.hotelImageName.trim().isEmpty()) {
            this.hotelImageName = ""; 
        }
        
        if (this.packageLongDesc == null || this.packageLongDesc.isEmpty()) {
             // Fallback logic remains same if needed...
             this.packageLongDesc = selectedPackage.getDescription();
        }
    }

    private String getSafeImageName(String name) {
        if (name == null || name.trim().isEmpty()) return "Logo.png";
        return name;
    }

    // --- Image Section ---
    private JPanel createImageSection(String imageName) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(new EmptyBorder(10, CONTENT_HORIZONTAL_PADDING / 2, 10, CONTENT_HORIZONTAL_PADDING / 2));
        wrapper.setPreferredSize(new Dimension(100, SLIDER_HEIGHT + 20)); 
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, SLIDER_HEIGHT + 20));
        BufferedImage img = loadBufferedImage("/travel/images/" + imageName);
        ImagePanel imgPanel = new ImagePanel(img);
        imgPanel.setPreferredSize(new Dimension(100, SLIDER_HEIGHT));
        wrapper.add(imgPanel, BorderLayout.CENTER);
        return wrapper;
    }

    private BufferedImage loadBufferedImage(String resourcePath) {
        try {
            URL url = getClass().getResource(resourcePath);
            if (url != null) return ImageIO.read(url);
        } catch (IOException ignored) {}
        return null; 
    }

    private class ImagePanel extends JPanel {
        private BufferedImage img;
        public ImagePanel(BufferedImage img) {
            this.img = img;
            setBackground(Color.LIGHT_GRAY);
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (img == null) {
                g.setColor(Color.WHITE);
                g.drawString("No Image", getWidth()/2 - 20, getHeight()/2);
                return;
            }
            int panelW = getWidth(); int panelH = getHeight();
            int imgW = img.getWidth(); int imgH = img.getHeight();
            double panelRatio = (double) panelW / panelH;
            double imgRatio = (double) imgW / imgH;
            int drawW, drawH;
            if (imgRatio > panelRatio) { drawH = panelH; drawW = (int) (panelH * imgRatio); } 
            else { drawW = panelW; drawH = (int) (panelW / imgRatio); }
            int x = (panelW - drawW) / 2; int y = (panelH - drawH) / 2;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(img, x, y, drawW, drawH, null);
            g2.dispose();
        }
    }

    // --- Description Section ---
    private JPanel createDescriptionSection(String title, String shortDesc, String longDesc, boolean showSeats, String type) {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setBackground(new Color(230, 230, 255));
        wrapper.setBorder(new EmptyBorder(18, CONTENT_HORIZONTAL_PADDING, 18, CONTENT_HORIZONTAL_PADDING));
        wrapper.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Tahoma", Font.BOLD, 18));
        header.add(titleLbl, BorderLayout.WEST);
        
        if(type.equals("hotel")) hotelTitleLbl = titleLbl; 

        if (showSeats) {
            seatLbl = new JLabel((isThai ? "จำนวนที่นั่งคงเหลือ " : "Remaining seats: ") + selectedPackage.getSeats() + (isThai ? " ที่" : ""));
            seatLbl.setFont(new Font("Tahoma", Font.PLAIN, 12));
            seatLbl.setForeground(Color.RED);
            header.add(seatLbl, BorderLayout.EAST);
        }
        
        JTextArea shortDescText = new JTextArea(shortDesc);
        styleTextArea(shortDescText);
        
        JTextArea longDescText = new JTextArea(longDesc);
        styleTextArea(longDescText);
        longDescText.setVisible(false);

        JButton moreBtn = new JButton(isThai ? "ดูเพิ่มเติม" : "More");
        moreBtn.setBackground(Color.WHITE);
        moreBtn.setBorder(new LineBorder(Color.LIGHT_GRAY));
        moreBtn.setPreferredSize(new Dimension(85, 26));
        moreBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        if(type.equals("package")) {
            packageShortDescText = shortDescText;
            packageLongDescText = longDescText;
            packageMoreBtn = moreBtn;
        } else if (type.equals("hotel")) {
            hotelShortDescText = shortDescText;
            hotelLongDescText = longDescText;
            hotelMoreBtn = moreBtn;
        }
        
        moreBtn.addActionListener(e -> {
            boolean isVisible = longDescText.isVisible();
            longDescText.setVisible(!isVisible);
            moreBtn.setText(isVisible ? (isThai ? "ย่อ" : "Less") : (isThai ? "ดูเพิ่มเติม" : "More"));
            wrapper.revalidate();
            SwingUtilities.invokeLater(() -> {
                if (!isVisible && mainScrollPane != null) {
                     mainScrollPane.getViewport().revalidate();
                }
            });
        });

        wrapper.add(header);
        wrapper.add(Box.createVerticalStrut(8));
        wrapper.add(shortDescText);
        wrapper.add(longDescText); 
        wrapper.add(Box.createVerticalStrut(10));
        wrapper.add(moreBtn);
        return wrapper;
    }
    
    private void styleTextArea(JTextArea ta) {
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setEditable(false);
        ta.setBackground(new Color(230, 230, 255));
        ta.setBorder(null);
        ta.setFont(new Font("Tahoma", Font.PLAIN, 14));
    }

    // --- Booking Section (Dynamic) ---
    private JPanel createBookingSection() {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setBackground(new Color(230, 230, 255));
        wrapper.setBorder(new EmptyBorder(12, CONTENT_HORIZONTAL_PADDING, 12, CONTENT_HORIZONTAL_PADDING)); 
        wrapper.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel dateRow1 = createInputRow("วันที่เริ่มทริป:", "Date", selectedDate);
        tripDateLbl = (JLabel) dateRow1.getComponent(0); 
        wrapper.add(dateRow1);
        
        wrapper.add(Box.createVerticalStrut(8));
        
        JPanel dateRow2 = createInputRow("วันสิ้นสุดทริป:", "Date", selectedDate);
        tripEndDateLbl = (JLabel) dateRow2.getComponent(0);
        wrapper.add(dateRow2);
        
        wrapper.add(Box.createVerticalStrut(8));
        
        JPanel timeRow = createInputRow("เวลาในการเดินทาง:", "Time", selectedTime);
        tripTimeLbl = (JLabel) timeRow.getComponent(0);
        wrapper.add(timeRow);
        
        wrapper.add(Box.createVerticalStrut(18));
        
        JLabel header = new JLabel("ระบุจำนวนผู้โดยสาร");
        passengerHeaderLbl = header;
        header.setFont(new Font("Tahoma", Font.BOLD, 14));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerPanel.setBackground(new Color(230, 230, 255));
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        headerPanel.add(header);
        
        wrapper.add(headerPanel);
        wrapper.add(Box.createVerticalStrut(10));

        // ⭐ Create Dynamic Counter Panel
        dynamicBookingPanel = new JPanel();
        dynamicBookingPanel.setLayout(new BoxLayout(dynamicBookingPanel, BoxLayout.Y_AXIS));
        dynamicBookingPanel.setBackground(new Color(230, 230, 255));

        // Loop สร้างแถวตามประเภทผู้ใช้ที่มี (โหลดจาก DB/File)
        for (UserType type : availableUserTypes) {
            String sub = isThai ? "อายุ " + type.getMinAge() + " - " + type.getMaxAge() + " ปี" 
                                : "Age " + type.getMinAge() + " - " + type.getMaxAge();
            
            JPanel row = createCounterRow(type.getTypeName(), sub, type.getPrice(), type.getTypeName());
            dynamicBookingPanel.add(row);
            dynamicBookingPanel.add(Box.createVerticalStrut(10));
        }

        wrapper.add(dynamicBookingPanel);

        return wrapper;
    }

    private JPanel createInputRow(String labelText, String type, String initialValue) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(new Color(230, 230, 255));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Tahoma", Font.PLAIN, 14));

        JTextField tf = new JTextField(initialValue);
        tf.setEditable(false);
        tf.setHorizontalAlignment(SwingConstants.CENTER);
        tf.setFont(new Font("Tahoma", Font.BOLD, 12));

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(new LineBorder(new Color(200, 200, 200)));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setPreferredSize(new Dimension(160, 28));
        rightPanel.add(tf, BorderLayout.CENTER);

        String iconFileName = type.equals("Date") ? "ปฎิทิน.png" : "นาฬิกา1.png";
        String fallbackText = type.equals("Date") ? "📅" : "🕒";
        JButton iconBtn = createIconButton(iconFileName, fallbackText);

        if (type.equals("Date")) {
            dateTextField = tf;
            iconBtn.addActionListener(e -> {
                DateChooser chooser = new DateChooser(this);
                String pick = chooser.setPickedDate();
                if (pick != null && !pick.isEmpty()) tf.setText(pick);
            });
        } else {
            timeTextField = tf;
            iconBtn.addActionListener(e -> {
                TimeChooser chooser = new TimeChooser(this);
                chooser.setVisible(true);
                String t = chooser.getSelectedTime();
                if (t != null) {
                    timeTextField.setText(t);
                    selectedTime = t; 
                }

            });
        }

        rightPanel.add(iconBtn, BorderLayout.EAST);
        row.add(lbl, BorderLayout.WEST);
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
            } else { btn.setText(fallbackText); }
        } catch (Exception e) { btn.setText(fallbackText); }
        
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(30, 30));
        return btn;
    }
    
    private JPanel createCounterRow(String title, String subtitle, double price, String typeName) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Color.WHITE); 
        row.setBorder(new EmptyBorder(15, 20, 15, 20)); 
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 85));

        // --- ฝั่งซ้าย: ข้อความ ---
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        titleLabel.setForeground(Color.BLACK);
        
        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(new Font("Tahoma", Font.PLAIN, 12));
        subLabel.setForeground(Color.GRAY);
        subLabel.setBorder(new EmptyBorder(5, 0, 0, 0)); 
        
        textPanel.add(titleLabel);
        textPanel.add(subLabel);

        // --- ฝั่งขวา: ราคา และ ปุ่มกด ---
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        rightPanel.setOpaque(false);
        
        DecimalFormat df = new DecimalFormat("#,##0");
        JLabel priceLabel = new JLabel(df.format(price));
        priceLabel.setFont(new Font("Tahoma", Font.BOLD, 18));
        priceLabel.setForeground(new Color(50, 50, 50));
        
        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        btnGroup.setOpaque(false);
        
        JButton minusBtn = createSquareButton("-");
        
        JLabel countLabel = new JLabel("0", SwingConstants.CENTER);
        countLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        countLabel.setPreferredSize(new Dimension(40, 35));
        
        // ⭐ เก็บ Reference ของ Label ไว้ใน Map โดยใช้ typeName เป็น key
        userTypeLabels.put(typeName, countLabel);
        
        JButton plusBtn = createSquareButton("+");

        minusBtn.addActionListener(e -> updatePassengerCount(typeName, -1));
        plusBtn.addActionListener(e -> updatePassengerCount(typeName, 1));
        
        btnGroup.add(minusBtn);
        btnGroup.add(countLabel);
        btnGroup.add(plusBtn);
        
        rightPanel.add(priceLabel);
        rightPanel.add(btnGroup);

        row.add(textPanel, BorderLayout.WEST);
        row.add(rightPanel, BorderLayout.EAST);
        
        return row;
    }

    private JButton createSquareButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Tahoma", Font.BOLD, 16));
        btn.setPreferredSize(new Dimension(35, 35));
        btn.setBackground(new Color(235, 236, 240)); 
        btn.setForeground(Color.BLACK);
        btn.setBorder(null); 
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
    
    private class ScrollablePanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) { return 20; }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return (orientation == SwingConstants.VERTICAL) ? visibleRect.height : visibleRect.width;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() { return true; }

        @Override
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    class DateChooser extends JDialog {
        int month = Calendar.getInstance().get(Calendar.MONTH);
        int year = Calendar.getInstance().get(Calendar.YEAR);
        JLabel l = new JLabel("", JLabel.CENTER);
        String day = "";
        JDialog d;
        JButton[] button = new JButton[49];

        public DateChooser(JFrame parent) {
            d = new JDialog();
            d.setModal(true);
            String[] header = { isThai ? "อา" : "Sun", isThai ? "จ" : "Mon", isThai ? "อ" : "Tue", isThai ? "พ" : "Wed", isThai ? "พฤ" : "Thu", isThai ? "ศ" : "Fri", isThai ? "ส" : "Sat" };
            JPanel p1 = new JPanel(new GridLayout(7, 7));
            p1.setPreferredSize(new Dimension(430, 250));
            p1.setBackground(Color.WHITE);

            for (int x = 0; x < button.length; x++) {
                final int selection = x;
                button[x] = new JButton();
                button[x].setFocusPainted(false);
                button[x].setBackground(Color.WHITE);
                if (x > 6)
                    button[x].addActionListener(e -> { day = button[selection].getActionCommand(); d.dispose(); });
                if (x < 7) {
                    button[x].setText(header[x]);
                    button[x].setForeground(Color.RED);
                    button[x].setBorder(null);
                }
                p1.add(button[x]);
            }
            JPanel p2 = new JPanel(new GridLayout(1, 3));
            JButton previous = new JButton("<<");
            previous.addActionListener(e -> { month--; displayDate(); });
            p2.add(previous);
            l.setFont(new Font("Tahoma", Font.BOLD, 14));
            p2.add(l);
            JButton next = new JButton(">>");
            next.addActionListener(e -> { month++; displayDate(); });
            p2.add(next);
            d.add(p1, BorderLayout.CENTER);
            d.add(p2, BorderLayout.SOUTH);
            d.pack();
            d.setLocationRelativeTo(parent);
            displayDate();
            d.setTitle(isThai ? "เลือกวันที่" : "Select Date");
            d.setVisible(true);
        }

        public void displayDate() {
            for (int x = 7; x < button.length; x++) button[x].setText("");
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(year, month, 1);
            int displayYear = cal.get(Calendar.YEAR);
            if (isThai) { 
                if (displayYear < 2400) displayYear += 543;
            }
            String monthName = isThai ? getThaiMonth(cal.get(Calendar.MONTH)) : getEnglishMonth(cal.get(Calendar.MONTH));
            l.setText(monthName + " " + displayYear);
            int dayOfWeek = cal.get(java.util.Calendar.DAY_OF_WEEK);
            int daysInMonth = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
            for (int x = 6 + dayOfWeek, d = 1; d <= daysInMonth; x++, d++) {
                button[x].setText("" + d);
                Calendar today = Calendar.getInstance();
                if(d == today.get(Calendar.DAY_OF_MONTH) && month == today.get(Calendar.MONTH) && year == today.get(Calendar.YEAR)) {
                    button[x].setBackground(new Color(173, 216, 230));
                } else {
                    button[x].setBackground(Color.WHITE);
                }
            }
        }
        private String getThaiMonth(int m) {
            String[] thMonths = {"มกราคม", "กุมภาพันธ์", "มีนาคม", "เมษายน", "พฤษภาคม", "มิถุนายน", "กรกฎาคม", "สิงหาคม", "กันยายน", "ตุลาคม", "พฤศจิกายน", "ธันวาคม"};
            if (m >= 0 && m < 12) return thMonths[m];
            return "";
        }
        private String getEnglishMonth(int m) {
            String[] enMonths = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};
            if (m >= 0 && m < 12) return enMonths[m];
            return "";
        }
        public String setPickedDate() {
            if (day.equals("")) return day;
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(year, month, Integer.parseInt(day));
            int displayYear = cal.get(Calendar.YEAR);
            if (isThai) { 
                if (displayYear < 2400) displayYear += 543;
            }
            return Integer.parseInt(day) + "/" + (cal.get(Calendar.MONTH) + 1) + "/" + displayYear;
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