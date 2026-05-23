package travel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import travel.HotelPage.HotelInfo;
import travel.ActivityDetailPage; 

public class HotelBookingDetail extends JFrame {

    private HotelPage parentPage;
    private String username;
    private HotelInfo selectedHotel;
    private String tripDate;
    private boolean isThai;

    private ActivityDetailPage activitySource; 

    private JLabel langLabel;
    private JButton confirmButton;
    private JButton backButton;

    private JTextField checkInField, checkOutField;
    private JRadioButton studioDouble, studioTwin, juniorSuite;

    private JLabel checkInLabel, checkOutLabel, roomTypeLabel, guestsLabel, roomsCountLabel, priceSummaryLabel;
    private JComboBox<String> guestsComboBox, roomsCountComboBox; 
    
    private JTextField priceField;
    private JLabel hotelNameLabel;

    private double finalCalculatedPrice = 0.0;

    // ⭐ ส่วนที่แก้ไข: ราคาจะเปลี่ยนไปตามโรงแรมที่เลือก (Dynamic Prices)
    private int dynamicPriceDouble;
    private int dynamicPriceTwin;
    private int dynamicPriceSuite;
    private final int PRICE_EXTRA_GUEST = 500;

    private final Color BG_MAIN_WHITE = new Color(230, 230, 255);
    private final Color BG_CALENDAR_FOOTER = new Color(230, 230, 230);
    private final Color BG_DARK_BUTTON = new Color(66, 139, 202); 

    private final Font HEADER_FONT = new Font("Tahoma", Font.BOLD, 22);
    private final Font SUBHEADER_FONT = new Font("Tahoma", Font.BOLD, 16);
    private final Font NORMAL_FONT = new Font("Tahoma", Font.PLAIN, 14);

    public HotelBookingDetail(HotelPage parentPage, String username, HotelInfo selectedHotel, String tripDate, boolean isThai, ActivityDetailPage activitySource) {
        this.parentPage = parentPage;
        this.username = username;
        this.selectedHotel = selectedHotel;
        this.tripDate = tripDate;
        this.isThai = isThai;
        this.activitySource = activitySource; 

        // ⭐ คำนวณราคาห้องพักจากราคาฐานของโรงแรม (selectedHotel.pricePerNight)
        this.dynamicPriceDouble = selectedHotel.pricePerNight;
        this.dynamicPriceTwin = selectedHotel.pricePerNight + 200;
        this.dynamicPriceSuite = selectedHotel.pricePerNight + 1100;

        setTitle(selectedHotel.name);
        setSize(800, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_MAIN_WHITE);

        JPanel detailContent = createDetailPanel();
        JScrollPane scrollPane = new JScrollPane(detailContent);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        setupLanguageToggle();
        updateDetailsLanguage();
        calculateTotalPrice();

        add(mainPanel);
        setVisible(true);
    }

    private JPanel createDetailPanel() {
        JPanel detailPanel = new JPanel();
        detailPanel.setLayout(new BoxLayout(detailPanel, BoxLayout.Y_AXIS));
        detailPanel.setBackground(BG_MAIN_WHITE); 
        detailPanel.setBorder(new EmptyBorder(20, 30, 30, 30));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BG_MAIN_WHITE);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        backButton = new JButton(isThai ? "ย้อนกลับ" : "Back");
        backButton.setPreferredSize(new Dimension(80, 30)); 
        backButton.addActionListener(e -> {
            parentPage.setVisible(true);
            dispose();
        });
        
        langLabel = new JLabel(isThai ? "TH | EN" : "EN | TH");
        langLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
        
        headerPanel.add(backButton, BorderLayout.WEST);
        headerPanel.add(langLabel, BorderLayout.EAST);

        detailPanel.add(headerPanel);
        detailPanel.add(Box.createVerticalStrut(15));

        // Image Loading
        JLabel mainImage = new JLabel();
        mainImage.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainImage.setHorizontalAlignment(SwingConstants.CENTER);
        mainImage.setPreferredSize(new Dimension(720, 300));

        try {
            String path = selectedHotel.imagePath;
            ImageIcon icon = null;
            if (path != null && !path.isEmpty()) {
                File imgFile = new File(path);
                if (imgFile.exists()) {
                    icon = new ImageIcon(path);
                } else {
                    URL imgUrl = getClass().getResource(path);
                    if (imgUrl != null) icon = new ImageIcon(imgUrl);
                }
            }

            if (icon != null) {
                Image scaled = icon.getImage().getScaledInstance(720, 300, Image.SCALE_SMOOTH);
                mainImage.setIcon(new ImageIcon(scaled));
            } else {
                mainImage.setText("[Image: " + selectedHotel.name + "]");
                mainImage.setBorder(new LineBorder(Color.GRAY));
            }
        } catch (Exception e) {
            mainImage.setText("[Image Error]");
            mainImage.setBorder(new LineBorder(Color.GRAY));
        }

        detailPanel.add(mainImage);
        detailPanel.add(Box.createVerticalStrut(15));

        hotelNameLabel = new JLabel(selectedHotel.name);
        hotelNameLabel.setFont(HEADER_FONT);
        hotelNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailPanel.add(hotelNameLabel);
        detailPanel.add(Box.createVerticalStrut(10));

        JPanel infoSection = createInfoSection();
        detailPanel.add(infoSection);
        detailPanel.add(Box.createVerticalStrut(20));
        
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        detailPanel.add(sep);
        detailPanel.add(Box.createVerticalStrut(20));

        JPanel formPanel = createBookingForm();
        detailPanel.add(formPanel);
        
        return detailPanel;
    }

    private JPanel createInfoSection() {
        JPanel infoSection = new JPanel();
        infoSection.setLayout(new BoxLayout(infoSection, BoxLayout.Y_AXIS));
        infoSection.setOpaque(false);
        infoSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextArea hotelDetails = new JTextArea();
        hotelDetails.setFont(NORMAL_FONT);
        hotelDetails.setLineWrap(true);
        hotelDetails.setWrapStyleWord(true);
        hotelDetails.setEditable(false);
        hotelDetails.setOpaque(false);
        hotelDetails.setBorder(null);
        hotelDetails.setForeground(new Color(60, 60, 60));
        hotelDetails.setName("hotelDetailsArea");
        infoSection.add(hotelDetails);
        return infoSection;
    }

    private JPanel createBookingForm() {
        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setOpaque(false);
        formContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Date Picker
        JPanel datePanel = new JPanel(new GridLayout(1, 2, 20, 0)); 
        datePanel.setOpaque(false);
        datePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        datePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel checkInWrapper = new JPanel(new BorderLayout(0, 5));
        checkInWrapper.setOpaque(false);
        checkInLabel = new JLabel("Check-in Date");
        checkInLabel.setFont(SUBHEADER_FONT);
        checkInField = createClickableDateField(tripDate);
        checkInWrapper.add(checkInLabel, BorderLayout.NORTH);
        checkInWrapper.add(checkInField, BorderLayout.CENTER);
        
        JPanel checkOutWrapper = new JPanel(new BorderLayout(0, 5));
        checkOutWrapper.setOpaque(false);
        checkOutLabel = new JLabel("Check-out Date");
        checkOutLabel.setFont(SUBHEADER_FONT);
        checkOutField = createClickableDateField(tripDate);
        checkOutWrapper.add(checkOutLabel, BorderLayout.NORTH);
        checkOutWrapper.add(checkOutField, BorderLayout.CENTER);
        
        datePanel.add(checkInWrapper);
        datePanel.add(checkOutWrapper);
        formContainer.add(datePanel);
        formContainer.add(Box.createVerticalStrut(20));

        // Room Type
        roomTypeLabel = new JLabel("Room Type");
        roomTypeLabel.setFont(SUBHEADER_FONT);
        roomTypeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formContainer.add(roomTypeLabel);
        formContainer.add(Box.createVerticalStrut(10));
        
        ButtonGroup roomGroup = new ButtonGroup();
        studioDouble = createStyledRadioButton("Studio Double (" + dynamicPriceDouble + " THB)");
        studioTwin = createStyledRadioButton("Studio Twin (" + dynamicPriceTwin + " THB)");
        juniorSuite = createStyledRadioButton("Junior Suite (" + dynamicPriceSuite + " THB)");
        
        ActionListener roomTypeListener = e -> calculateTotalPrice();
        studioDouble.addActionListener(roomTypeListener);
        studioTwin.addActionListener(roomTypeListener);
        juniorSuite.addActionListener(roomTypeListener);
        
        roomGroup.add(studioDouble); roomGroup.add(studioTwin); roomGroup.add(juniorSuite);
        studioDouble.setSelected(true);
        formContainer.add(studioDouble);
        formContainer.add(Box.createVerticalStrut(5));
        formContainer.add(studioTwin);
        formContainer.add(Box.createVerticalStrut(5));
        formContainer.add(juniorSuite);
        formContainer.add(Box.createVerticalStrut(20));

        // Rooms & Guests
        JPanel gridDetails = new JPanel(new GridLayout(2, 2, 20, 15)); 
        gridDetails.setOpaque(false);
        gridDetails.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140)); 
        gridDetails.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        roomsCountLabel = new JLabel("No. of Rooms");
        roomsCountComboBox = new JComboBox<>(new String[]{"1", "2", "3", "4", "5"});
        styleComboBox(roomsCountComboBox);
        roomsCountComboBox.addActionListener(e -> calculateTotalPrice()); 
        gridDetails.add(createFieldWrapper(roomsCountLabel, roomsCountComboBox));
        
        guestsLabel = new JLabel("Guests (Per Room)");
        guestsComboBox = new JComboBox<>(new String[]{"1", "2", "3"});
        styleComboBox(guestsComboBox);
        guestsComboBox.addActionListener(e -> calculateTotalPrice());
        gridDetails.add(createFieldWrapper(guestsLabel, guestsComboBox));
        
        priceSummaryLabel = new JLabel("Total Price");
        priceField = createStyledTextField("...");
        priceField.setFont(new Font("Tahoma", Font.BOLD, 14));
        priceField.setForeground(new Color(0, 100, 0));
        gridDetails.add(createFieldWrapper(priceSummaryLabel, priceField));
        
        gridDetails.add(new JLabel("")); 
        formContainer.add(gridDetails);
        formContainer.add(Box.createVerticalStrut(30));

        // Confirm Button
        confirmButton = new JButton("Confirm Booking");
        confirmButton.setFont(new Font("Tahoma", Font.BOLD, 16));
        styleButton(confirmButton, BG_DARK_BUTTON, Color.WHITE);
        confirmButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        confirmButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        confirmButton.addActionListener(e -> {
            if (activitySource != null) {
                activitySource.setBookedHotelName(selectedHotel.name);
                activitySource.setBookedHotelPrice(finalCalculatedPrice);
                
                // ⭐ บรรทัดแก้ไข: เปลี่ยนจาก getParent() เป็น getParentFrame() เพื่อให้เป็น JFrame
                Booking bookingPage = new Booking(activitySource.getParentFrame(), activitySource, true);
                bookingPage.setVisible(true);
                this.setVisible(false);
            } else {
                Booking bookingPage = new Booking(parentPage, selectedHotel.name, finalCalculatedPrice, isThai);
                bookingPage.setVisible(true);
                this.setVisible(false);
            }
        });

        formContainer.add(confirmButton);
        formContainer.add(Box.createVerticalStrut(20));

        return formContainer;
    }

    public void calculateTotalPrice() {
        int roomPrice = 0;
        if (studioDouble.isSelected()) roomPrice = dynamicPriceDouble;
        else if (studioTwin.isSelected()) roomPrice = dynamicPriceTwin;
        else if (juniorSuite.isSelected()) roomPrice = dynamicPriceSuite;

        int guests = 1;
        try {
            String guestStr = (String) guestsComboBox.getSelectedItem();
            if (guestStr != null) {
                String numPart = guestStr.split(" ")[0];
                guests = Integer.parseInt(numPart);
            }
        } catch (Exception e) { guests = 1; }
        
        int extraCharge = (guests > 1) ? (guests - 1) * PRICE_EXTRA_GUEST : 0;

        int roomCount = 1;
        try {
            String roomCountStr = (String) roomsCountComboBox.getSelectedItem();
            if (roomCountStr != null) {
                String numPart = roomCountStr.split(" ")[0];
                roomCount = Integer.parseInt(numPart);
            }
        } catch (Exception e) { roomCount = 1; }

        long nights = 1;
        try {
            Date d1 = parseThaiDate(checkInField.getText());
            Date d2 = parseThaiDate(checkOutField.getText());
            if (d1 != null && d2 != null) {
                long diff = d2.getTime() - d1.getTime();
                nights = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
                if (nights < 1) nights = 1;
            }
        } catch (Exception e) { nights = 1; }

        long total = (roomPrice + extraCharge) * nights * roomCount;
        this.finalCalculatedPrice = (double) total;
        priceField.setText(String.format("%,d THB", total));
    }
    
    private Date parseThaiDate(String dateStr) {
        try {
            String[] parts = dateStr.split("/");
            int d = Integer.parseInt(parts[0]);
            int m = Integer.parseInt(parts[1]) - 1;
            int y = Integer.parseInt(parts[2]);
            if (y > 2400) y -= 543;
            Calendar c = Calendar.getInstance();
            c.set(y, m, d, 0, 0, 0);
            return c.getTime();
        } catch (Exception e) { return null; }
    }

    private JTextField createClickableDateField(String initialDate) {
        JTextField tf = new JTextField(initialDate);
        tf.setEditable(false);
        tf.setBackground(Color.WHITE);
        tf.setFont(NORMAL_FONT);
        tf.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tf.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(200, 200, 200)), new EmptyBorder(8, 10, 8, 10)));
        tf.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                String currentDateText = tf.getText();
                new ThaiDatePicker(HotelBookingDetail.this, tf, currentDateText).setVisible(true);
            }
        });
        return tf;
    }

    private JPanel createFieldWrapper(JLabel label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        label.setFont(NORMAL_FONT);
        p.add(label, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JTextField createStyledTextField(String text) {
        JTextField tf = new JTextField(text);
        tf.setEditable(false);
        tf.setFont(NORMAL_FONT);
        tf.setBackground(new Color(245, 245, 245));
        tf.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(200, 200, 200)), new EmptyBorder(5, 10, 5, 10)));
        return tf;
    }

    private JRadioButton createStyledRadioButton(String text) {
        JRadioButton rb = new JRadioButton(text);
        rb.setFont(NORMAL_FONT);
        rb.setOpaque(false);
        rb.setFocusPainted(false);
        return rb;
    }

    private void styleComboBox(JComboBox<?> box) {
        box.setFont(NORMAL_FONT);
        box.setBackground(Color.WHITE);
        ((JComponent) box.getRenderer()).setOpaque(true);
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Color.GRAY, 1), new EmptyBorder(5, 10, 5, 10)));
    }

    private void setupLanguageToggle() {
        if (langLabel != null) {
            langLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            langLabel.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    isThai = !isThai;
                    updateDetailsLanguage();
                }
            });
        }
    }

    private void updateDetailsLanguage() {
        setTitle(selectedHotel.name);
        if (langLabel != null) langLabel.setText(isThai ? "TH | EN" : "EN | TH");
        if (backButton != null) backButton.setText(" < "); 
        updateHotelDetailsArea();
        updateBookingFormLabels();
        revalidate(); repaint();
    }

    private JTextArea findTextAreaByName(Container container, String name) {
        for (Component comp : container.getComponents()) {
            if (comp instanceof JTextArea && name.equals(comp.getName())) return (JTextArea) comp;
            else if (comp instanceof Container) {
                JTextArea found = findTextAreaByName((Container) comp, name);
                if (found != null) return found;
            }
        }
        return null;
    }

    private void updateHotelDetailsArea() {
        JTextArea hotelDetailsArea = findTextAreaByName(this.getContentPane(), "hotelDetailsArea");
        if (hotelDetailsArea != null) {
            String detailsText;
            if (isThai) {
                detailsText = "ที่อยู่: " + selectedHotel.address + "\n" +
                              "เบอร์โทรศัพท์: +66 (0)39-510-711-4\n" +
                              "จำนวนชั้น / ห้องพัก: 5 ชั้น มีห้องพักทั้งหมด 71 ห้อง\n\n" +
                              "สิ่งอำนวยความสะดวก:\n" +
                              "- ฟรี Wi-Fi ทั่วห้องพักและพื้นที่สาธารณะ\n" +
                              "- ที่จอดรถกว้างขวาง รองรับรถขนาดใหญ่ได้\n" +
                              "- สระว่ายน้ำกลางแจ้ง และฟิตเนส\n" +
                              "- รูมเซอร์วิส, ห้องอาหารในโรงแรม";
            } else {
                detailsText = "Address: " + selectedHotel.address + "\n" +
                              "Phone: +66 (0)39-510-711-4\n" +
                              "Floors / Rooms: 5 Floors, 71 Rooms Total\n\n" +
                              "Facilities:\n" +
                              "- Free Wi-Fi in rooms and public areas\n" +
                              "- Large parking space available\n" +
                              "- Outdoor swimming pool and Fitness center\n" +
                              "- Room service, On-site restaurant";
            }
            hotelDetailsArea.setText(detailsText);
        }
    }

    private void updateBookingFormLabels() {
        if (confirmButton != null) confirmButton.setText(isThai ? "ยืนยันการจอง" : "Confirm Booking");
        if (checkInLabel != null) {
            checkInLabel.setText(isThai ? "วันที่เช็คอิน 📅" : "Check-in Date 📅");
            checkOutLabel.setText(isThai ? "วันที่เช็คเอาท์ 📅" : "Check-out Date 📅");
            roomTypeLabel.setText(isThai ? "ประเภทห้องพัก" : "Room Type");
            roomsCountLabel.setText(isThai ? "จำนวนห้อง" : "No. of Rooms");
            guestsLabel.setText(isThai ? "ผู้เข้าพัก (ต่อห้อง)" : "Guests (Per Room)");
            priceSummaryLabel.setText(isThai ? "ราคารวม" : "Total Price");
        }
        if (studioDouble != null) {
            String curr = isThai ? " ฿" : " THB";
            studioDouble.setText("Studio Double (" + String.format("%,d", dynamicPriceDouble) + curr + ")");
            studioTwin.setText("Studio Twin (" + String.format("%,d", dynamicPriceTwin) + curr + ")");
            juniorSuite.setText("Junior Suite (" + String.format("%,d", dynamicPriceSuite) + curr + ")");
        }
        if (guestsComboBox != null) {
             int idx = guestsComboBox.getSelectedIndex();
             String[] guests = isThai ? new String[]{"1 คน", "2 คน", "3 คน"} : new String[]{"1 Person", "2 People", "3 People"};
             guestsComboBox.setModel(new DefaultComboBoxModel<>(guests));
             if(idx >= 0 && idx < guests.length) guestsComboBox.setSelectedIndex(idx);
        }
        if (roomsCountComboBox != null) {
             int idx = roomsCountComboBox.getSelectedIndex();
             String[] rooms = isThai ? new String[]{"1 ห้อง", "2 ห้อง", "3 ห้อง", "4 ห้อง", "5 ห้อง"} : new String[]{"1 Room", "2 Rooms", "3 Rooms", "4 Rooms", "5 Rooms"};
             roomsCountComboBox.setModel(new DefaultComboBoxModel<>(rooms));
             if(idx >= 0 && idx < rooms.length) roomsCountComboBox.setSelectedIndex(idx);
        }
        calculateTotalPrice();
    }
    
    class ThaiDatePicker extends JDialog {
        private JTextField targetField;
        private Calendar currentCalendar;
        private JPanel dayPanel;
        private JLabel monthLabel;
        private HotelBookingDetail parent;
        private final String[] THAI_MONTHS = {
            "มกราคม", "กุมภาพันธ์", "มีนาคม", "เมษายน", "พฤษภาคม", "มิถุนายน",
            "กรกฎาคม", "สิงหาคม", "กันยายน", "ตุลาคม", "พฤศจิกายน", "ธันวาคม"
        };
        
        public ThaiDatePicker(HotelBookingDetail parent, JTextField targetField, String initialDateStr) {
            super(parent, "ปฏิทิน", true);
            this.parent = parent;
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
            String[] thaiDays = {"อา", "จ", "อ", "พ", "พฤ", "ศ", "ส"};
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
            footerPanel.setBackground(BG_CALENDAR_FOOTER);
            
            JButton prevBtn = new JButton("<< ก่อนหน้า");
            JButton nextBtn = new JButton("ถัดไป >>");
            styleNavButton(prevBtn);
            styleNavButton(nextBtn);
            
            monthLabel = new JLabel("", SwingConstants.CENTER);
            monthLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
            monthLabel.setForeground(BG_DARK_BUTTON);
            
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
                if (y > 2400) y -= 543;
                currentCalendar.set(y, m, d);
            } catch (Exception e) {}
        }
        
        private void styleNavButton(JButton btn) {
            btn.setFont(new Font("Tahoma", Font.PLAIN, 12));
            btn.setFocusPainted(false);
            btn.setContentAreaFilled(false);
            btn.setOpaque(false);
            btn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            btn.setForeground(Color.BLACK);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        
        private void updateCalendar() {
            dayPanel.removeAll();
            int yearAD = currentCalendar.get(Calendar.YEAR);
            int yearTH = yearAD + 543;
            int monthIdx = currentCalendar.get(Calendar.MONTH);
            monthLabel.setText(THAI_MONTHS[monthIdx] + " " + yearTH);
            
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
                    btn.setForeground(Color.BLACK);
                    btn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
                    
                    if (dayNumber == currentCalendar.get(Calendar.DAY_OF_MONTH)) {
                        btn.setBackground(new Color(220, 230, 255));
                        btn.setBorder(BorderFactory.createLineBorder(BG_DARK_BUTTON, 2));
                    }
                    
                    btn.addActionListener(e -> {
                        currentCalendar.set(Calendar.DAY_OF_MONTH, Integer.parseInt(btn.getText()));
                        Date selected = currentCalendar.getTime();
                        int y = currentCalendar.get(Calendar.YEAR) + 543;
                        SimpleDateFormat dayMonthFmt = new SimpleDateFormat("dd/MM", Locale.US);
                        String finalDateStr = dayMonthFmt.format(selected) + "/" + y;
                        targetField.setText(finalDateStr);
                        parent.calculateTotalPrice(); 
                        dispose();
                    });
                    
                    btn.addMouseListener(new MouseAdapter() {
                        public void mouseEntered(MouseEvent evt) {
                             if(btn.getBackground() == Color.WHITE) btn.setBackground(new Color(245, 245, 245));
                        }
                        public void mouseExited(MouseEvent evt) {
                             if(btn.getBackground() != new Color(220, 230, 255)) btn.setBackground(Color.WHITE);
                        }
                    });
                    dayPanel.add(btn);
                }
            }
            dayPanel.revalidate();
            dayPanel.repaint();
        }
    }
}