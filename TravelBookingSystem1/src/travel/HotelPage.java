package travel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.border.EmptyBorder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.awt.geom.RoundRectangle2D;
import java.util.Objects;
import java.io.File;
import java.io.BufferedReader;
import java.io.FileReader;
import java.net.URL;

public class HotelPage extends JFrame {

    private JFrame parent;
    private String username;
    
    // NOTE: Assuming ActivityDetailPage provides the necessary getters/setters
    private ActivityDetailPage activityParent; 
    
    // NOTE: PackageTravel and AddOnService assumed to be defined elsewhere
    private Object selectedPackage; // Changed to Object since the class definition isn't provided
    private List bookedAddOns; // Changed to raw List

    private String tripDate = "N/A";
    private int adults = 0;
    private int children = 0;
    private int rooms = 1; 
    private boolean isThai; 
    
    private JTextField searchField;
    private JButton searchButton;
    private JLabel headerLabel;
    private JButton backButton;
    private JPanel listPanel;
    private JButton destBtn;
    
    private RoundedButton dateBtn, guestBtn; 
    
    // ⭐ NEW: ปุ่มสำหรับเรียงลำดับ
    private RoundedButton sortButton;
    
    // List to hold the Detail buttons for language update
    private List<JButton> detailButtons = new ArrayList<>(); 
    
    private RoundedLabel langBtn; 
    
    // NEW: List for all hotels (Simulated Data)
    private List<HotelInfo> allHotels = new ArrayList<>();
    
    // NEW: List to hold the currently displayed hotels (for sorting)
    private List<HotelInfo> currentHotels = new ArrayList<>();

    // ⭐ เพิ่มตัวแปรสำหรับไฟล์ข้อมูล
    private final String DATA_FILE = "hotels_data.txt";
    
    // *************************************************************
    // FIX: Hotel Information Class (Nested Class) 
    // *************************************************************
    public static class HotelInfo {
        public String name;
        public String address;
        public String imagePath;
        public int pricePerNight = 2500; 
        public double rating = 4.5; 
        
        public HotelInfo(String name, String address, String imagePath) {
            this.name = name;
            this.address = address;
            this.imagePath = imagePath;
        }
        
        public HotelInfo(String name, String address, String imagePath, int price, double rating) {
            this.name = name;
            this.address = address;
            this.imagePath = imagePath;
            this.pricePerNight = price;
            this.rating = rating;
        }
    }
    

    // =================================================================
    private class RoundedLabel extends JLabel {
        private int cornerRadius = 20; 
        private Color bgColor = Color.WHITE; 

        public RoundedLabel(String text) {
            super(text, SwingConstants.CENTER); 
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setFont(new Font("Tahoma", Font.BOLD, 12));
            setPreferredSize(new Dimension(80, 30)); 
            setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, cornerRadius, cornerRadius));
            g2.setColor(new Color(150, 150, 150, 100));
            g2.draw(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, cornerRadius, cornerRadius));
            super.paintComponent(g2);
            g2.dispose();
        }
    }
    // =================================================================
    
    private class RoundedButton extends JButton {
        private int cornerRadius = 20; 
        public RoundedButton(String text) {
            super(text);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setFont(new Font("Tahoma", Font.PLAIN, 12));
            setContentAreaFilled(false); 
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 15)); 
            setForeground(Color.BLACK);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, cornerRadius, cornerRadius));
            g2.setColor(new Color(100, 100, 100));
            g2.draw(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, cornerRadius, cornerRadius));
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    // ********************************************
    // *** CONSTRUCTOR ***
    // ********************************************
    public HotelPage(JFrame parent, String username, ActivityDetailPage activityParent) {
        this.parent = parent;
        this.username = username;
        this.activityParent = activityParent;
        
        this.tripDate = activityParent.getSelectedDate();
        this.adults = activityParent.getAdultCount();
        this.children = activityParent.getChildCount();
        this.isThai = activityParent.getIsThai(); 
        
        // ⭐ เรียกโหลดข้อมูลจากไฟล์ก่อนสร้าง UI
        loadDataFromFile();
        initializeHotels();
        
        setTitle("Hotel Booking");
        setSize(1000, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        Color topPanelColor = new Color(178, 186, 250);
        Color bgColor = new Color(230, 230, 255); 

        JPanel mainPanel = new JPanel(new BorderLayout());
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(topPanelColor);
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel headerPanel = new JPanel(new BorderLayout(10, 0));
        headerPanel.setBackground(topPanelColor);

        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        logoPanel.setBackground(topPanelColor);
        
        backButton = new JButton("ย้อนกลับ"); 
        backButton.setPreferredSize(new Dimension(80, 30));
        backButton.addActionListener(e -> {
            activityParent.setVisible(true); 
            dispose(); 
        });
        
        JLabel logoLabel;
        String logoPath = "/travel/images/Logo.png"; 
        try {
            ImageIcon logoIcon = new ImageIcon(getClass().getResource(logoPath));
            Image scaledLogo = logoIcon.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
            logoLabel = new JLabel(new ImageIcon(scaledLogo));
        } catch (Exception e) {
            logoLabel = new JLabel("Trip"); 
            logoLabel.setFont(new Font("Tahoma", Font.BOLD, 18));
        }

        logoPanel.add(backButton);
        logoPanel.add(logoLabel);
        
        JPanel searchAndLang = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        searchAndLang.setBackground(topPanelColor);
        
        searchField = new JTextField(30);
        searchButton = new JButton(isThai ? "ค้นหา" : "Search");

        ActionListener searchAction = e -> filterHotelList(searchField.getText());
        searchButton.addActionListener(searchAction);
        searchField.addActionListener(searchAction);
        
        langBtn = new RoundedLabel(isThai ? "TH | EN" : "EN | TH"); 
        langBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                isThai = !isThai;
                if (activityParent != null) activityParent.setIsThai(isThai); 
                updateLanguage();
                filterHotelList(searchField.getText());
            }
        });
        
        JPanel searchBarPanel = new JPanel(new BorderLayout());
        searchBarPanel.setOpaque(false);
        searchBarPanel.add(searchField, BorderLayout.CENTER);
        searchBarPanel.add(searchButton, BorderLayout.EAST);
        
        headerPanel.add(logoPanel, BorderLayout.WEST);
        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        centerWrapper.setBackground(topPanelColor);
        centerWrapper.add(searchBarPanel);
        centerWrapper.add(langBtn);
        headerPanel.add(centerWrapper, BorderLayout.CENTER);
        
        JPanel filterBar = createFilterBar(topPanelColor);
        topPanel.add(headerPanel);
        topPanel.add(Box.createVerticalStrut(10));
        topPanel.add(filterBar);

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(bgColor);
        listPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        displayHotels(allHotels);

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        updateLanguage(); 
        add(mainPanel);
        setVisible(true);
    }
    
    // ⭐ NEW: ระบบโหลดข้อมูลจากไฟล์ txt เพื่อให้ข้อมูลไม่หาย
    private void loadDataFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            HotelData.centralList.clear(); 
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length >= 7) {
                    HotelData.centralList.add(new HotelData.MasterHotel(
                        p[0], p[1], p[2], Integer.parseInt(p[3]), 
                        Double.parseDouble(p[4]), p[5], p[6]
                    ));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public ActivityDetailPage getActivityParent() { return activityParent; }
    
    private void initializeHotels() {
        allHotels.clear();       
        for (HotelData.MasterHotel master : HotelData.centralList) {
            allHotels.add(new HotelInfo(master.name, master.address, master.imagePath, master.price, master.rating));
        }
        currentHotels.clear();
        currentHotels.addAll(allHotels); 
    }
    
    private void filterHotelList(String keyword) {
        String lowerCaseKeyword = keyword.toLowerCase();
        List<HotelInfo> filteredList = new ArrayList<>();
        for (HotelInfo hotel : allHotels) {
            if (hotel.name.toLowerCase().contains(lowerCaseKeyword) || hotel.address.toLowerCase().contains(lowerCaseKeyword)) {
                filteredList.add(hotel);
            }
        }
        currentHotels = filteredList;
        displayHotels(currentHotels);
    }

    private void displayHotels(List<HotelInfo> hotels) {
        listPanel.removeAll();
        detailButtons.clear();
        if (hotels.isEmpty()) {
             listPanel.add(new JLabel(isThai ? "ไม่พบโรงแรม" : "No hotels found"));
        } else {
            for (HotelInfo hotel : hotels) {
                listPanel.add(createHotelCard(hotel)); 
                listPanel.add(Box.createVerticalStrut(15));
            }
        }
        listPanel.revalidate();
        listPanel.repaint();
    }
    
    private JPanel createFilterBar(Color bgColor) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0)); 
        bar.setBackground(bgColor);
        String dateText = tripDate + " – " + tripDate; 
        dateBtn = new RoundedButton(dateText); 
        try {
            ImageIcon calIcon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/travel/images/ปฎิทิน.jpg")));
            dateBtn.setIcon(new ImageIcon(calIcon.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)));
        } catch (Exception e) {}
        
        guestBtn = new RoundedButton(""); 
        bar.add(dateBtn);
        bar.add(guestBtn);
        
        sortButton = new RoundedButton(isThai ? "เรียงตามราคา ↓" : "Sort by Price ↓");
        sortButton.addActionListener(e -> createSortMenu().show(sortButton, 0, sortButton.getHeight()));
        bar.add(sortButton);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return bar;
    }
    
    private JPopupMenu createSortMenu() {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem ascItem = new JMenuItem(isThai ? "ราคา: น้อยไปมาก (↑)" : "Price: Low to High (↑)");
        ascItem.addActionListener(e -> { sortHotels(true); sortButton.setText(isThai ? "เรียงตามราคา ↑" : "Sort by Price ↑"); });
        menu.add(ascItem);
        JMenuItem descItem = new JMenuItem(isThai ? "ราคา: มากไปน้อย (↓)" : "Price: High to Low (↓)");
        descItem.addActionListener(e -> { sortHotels(false); sortButton.setText(isThai ? "เรียงตามราคา ↓" : "Sort by Price ↓"); });
        menu.add(descItem);
        return menu;
    }
    
    private void sortHotels(boolean ascending) {
        Collections.sort(currentHotels, (h1, h2) -> ascending ? Integer.compare(h1.pricePerNight, h2.pricePerNight) : Integer.compare(h2.pricePerNight, h1.pricePerNight));
        displayHotels(currentHotels);
    }
    
    // ⭐ ส่วนที่แก้ไขเพื่อให้รูปภาพโชว์ถาวร
    private JPanel createHotelCard(HotelInfo hotel) { 
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1), new EmptyBorder(10, 10, 10, 10)));
        card.setBackground(Color.WHITE);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160)); 
        
        JPanel imgPanel = new JPanel(new BorderLayout());
        imgPanel.setPreferredSize(new Dimension(150, 130));
        imgPanel.setBackground(new Color(240, 240, 240));
        JLabel imgLabel = new JLabel();
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        try {
            ImageIcon icon = null;
            if (hotel.imagePath != null && !hotel.imagePath.isEmpty()) {
                File imgFile = new File(hotel.imagePath);
                // 1. ลองโหลดจากไฟล์ในเครื่อง (รูปที่ Admin เพิ่ม)
                if (imgFile.exists()) {
                    icon = new ImageIcon(new ImageIcon(hotel.imagePath).getImage().getScaledInstance(140, 120, Image.SCALE_SMOOTH));
                } else {
                    // 2. ถ้าไม่มีไฟล์ ให้ลองโหลดจาก Resource
                    URL imgUrl = getClass().getResource(hotel.imagePath);
                    if (imgUrl != null) {
                        icon = new ImageIcon(new ImageIcon(imgUrl).getImage().getScaledInstance(140, 120, Image.SCALE_SMOOTH));
                    }
                }
            }
            if (icon != null) imgLabel.setIcon(icon);
            else imgLabel.setText("No Image");
        } catch (Exception ex) { imgLabel.setText("Error"); }
        imgPanel.add(imgLabel, BorderLayout.CENTER);
        
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(new EmptyBorder(0, 15, 0, 10)); 

        JLabel hotelName = new JLabel(hotel.name);
        hotelName.setFont(new Font("Tahoma", Font.BOLD, 18)); 
        hotelName.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel rating = new JLabel(getStarRating(hotel.rating) + String.format(" (%.1f)", hotel.rating)); 
        rating.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        rating.setForeground(new Color(255, 180, 0)); 
        rating.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextArea addressArea = new JTextArea(hotel.address); 
        addressArea.setFont(new Font("Tahoma", Font.PLAIN, 13));
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        addressArea.setEditable(false);
        addressArea.setOpaque(false);
        addressArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        infoPanel.add(hotelName);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(rating);
        infoPanel.add(Box.createVerticalStrut(8));
        infoPanel.add(addressArea);
        
        JPanel buttonWrapper = new JPanel();
        buttonWrapper.setLayout(new BoxLayout(buttonWrapper, BoxLayout.Y_AXIS));
        buttonWrapper.setBackground(Color.WHITE);
        
        JLabel priceLabel = new JLabel(String.format("%,d THB / Night", hotel.pricePerNight));
        priceLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
        priceLabel.setForeground(new Color(255, 100, 0));
        priceLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        
        JButton detailBtn = new JButton(isThai ? "รายละเอียดเพิ่มเติม" : "Details");
        detailBtn.setBackground(new Color(100, 100, 255));
        detailBtn.setForeground(Color.WHITE);
        detailBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        detailBtn.setAlignmentX(Component.RIGHT_ALIGNMENT);
        
        detailBtn.addActionListener(e -> {
            this.setVisible(false);
             new HotelBookingDetail(this, username, hotel, tripDate, isThai, activityParent).setVisible(true);
        });
        
        detailButtons.add(detailBtn);
        buttonWrapper.add(Box.createVerticalGlue()); 
        buttonWrapper.add(priceLabel);
        buttonWrapper.add(Box.createVerticalStrut(5));
        buttonWrapper.add(detailBtn);
        buttonWrapper.add(Box.createVerticalGlue()); 

        card.add(imgPanel, BorderLayout.WEST);
        card.add(infoPanel, BorderLayout.CENTER);
        card.add(buttonWrapper, BorderLayout.EAST); 
        return card;
    }
    
    private String getStarRating(double rating) {
        int stars = (int) Math.round(rating);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < stars; i++) sb.append("⭐"); 
        return sb.toString();
    }

    private void updateLanguage() {
        String guestText = isThai ? String.format("ผู้ใหญ่ %d เด็ก %d ห้อง %d", adults, children, rooms) : String.format("Adults %d Children %d Room %d", adults, children, rooms);
        if (isThai) {
            setTitle("จองโรงแรม");
            searchButton.setText("ค้นหา");
            langBtn.setText("TH | EN");
            if (guestBtn != null) guestBtn.setText(guestText); 
            if (sortButton != null) sortButton.setText("เรียงตามราคา ↓");
            for (JButton btn : detailButtons) btn.setText("รายละเอียดเพิ่มเติม");
        } else {
            setTitle("Hotel Booking");
            searchButton.setText("Search");
            langBtn.setText("EN | TH");
            if (guestBtn != null) guestBtn.setText(guestText); 
            if (sortButton != null) sortButton.setText("Sort by Price ↓");
            for (JButton btn : detailButtons) btn.setText("Details");
        }
        revalidate(); 
        repaint();
    }
}