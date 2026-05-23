package travel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.net.URL; 

public class TravelPage extends JFrame {

    private TripService tripService = new TripService();
    private JPanel gridPanel;
    private boolean isThai = true; 
    
    private JFrame parent; 
    private String username;
    
    private JTextField searchField; 
    private JButton searchBtn;
    
    private RoundedButton btnActivity, btnTravel, btnHistory; 
    private RoundedButton langBtn; 
    
    private JMenu filterMenu;
    private JMenuItem lowToHighItem;
    private JMenuItem highToLowItem;

    // ⭐ เพิ่มตัวแปรเก็บสถานะการ Sort ปัจจุบัน
    private int currentSortMode = 0; // 0: ปกติ, 1: น้อยไปมาก, 2: มากไปน้อย

    private class RoundedPanel extends JPanel {
        private int cornerRadius = 10; 
        private Image backgroundImage;

        public RoundedPanel(Image img, Dimension size) {
            this.backgroundImage = img;
            this.setPreferredSize(size);
            this.setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            RoundRectangle2D roundedRectangle = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, cornerRadius, cornerRadius);
            g2.setClip(roundedRectangle);
            if (backgroundImage != null) {
                g2.drawImage(backgroundImage, 0, 0, w, h, this);
            } else {
                g2.setColor(new Color(240, 240, 240));
                g2.fill(roundedRectangle);
            }
            g2.dispose();
        }
    }

    private class RoundedButton extends JButton {
        private int cornerRadius; 
        private Color activeColor = Color.WHITE;

        public RoundedButton(String text, int radius, int width, int height) {
            super(text);
            this.cornerRadius = radius;
            setContentAreaFilled(false); 
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(width, height)); 
        }
        
        public RoundedButton(String text) {
            this(text, 30, 160, 45);
        }
        
        public RoundedButton(String text, Color activeColor) {
            this(text, 30, 160, 45);
            this.activeColor = activeColor;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            Color fillColor;
            Color defaultColor = (activeColor.getRGB() != Color.WHITE.getRGB() && this == btnTravel) ? activeColor : Color.WHITE;
            if (getModel().isRollover()) {
                fillColor = new Color(230, 230, 230);
            } else if (getModel().isPressed()) {
                fillColor = new Color(200, 200, 200);
            } else {
                 fillColor = defaultColor;
            }
            g2.setColor(fillColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, cornerRadius, cornerRadius));
            g2.setColor(new Color(150, 150, 150));
            g2.draw(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, cornerRadius, cornerRadius));
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    public TravelPage(JFrame parent, String username) {
        this.parent = parent;
        this.username = username;

        try {
            Font thaiFont = new Font("Tahoma", Font.PLAIN, 12);
            Font thaiBoldFont = new Font("Tahoma", Font.BOLD, 12);
            UIManager.put("Menu.font", thaiBoldFont);
            UIManager.put("MenuItem.font", thaiFont);
            UIManager.put("Button.font", thaiFont);
            UIManager.put("Label.font", thaiFont); 
        } catch (Exception e) {}

        setTitle("Travel Tours");
        setSize(1000, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); 

        Color topPanelColor = new Color(204, 204, 255);
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(topPanelColor);
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JPanel leftPanel = new JPanel(new GridBagLayout()); 
        leftPanel.setBackground(topPanelColor);
        leftPanel.setPreferredSize(new Dimension(150, 80));
        
        try {
            URL imgURL = getClass().getResource("/travel/images/Logo.png");
            if (imgURL != null) {
                ImageIcon logoIcon = new ImageIcon(imgURL);
                Image scaledLogo = logoIcon.getImage().getScaledInstance(-1, 60, Image.SCALE_SMOOTH);
                leftPanel.add(new JLabel(new ImageIcon(scaledLogo)));
            } else {
                JLabel logoLabel = new JLabel("TRIP TH");
                logoLabel.setFont(new Font("Tahoma", Font.BOLD, 24));
                leftPanel.add(logoLabel);
            }
        } catch (Exception e) {}

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        centerPanel.setBackground(topPanelColor);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        searchRow.setBackground(topPanelColor);
        this.searchField = new JTextField(25); 
        searchBtn = new JButton(isThai ? "ค้นหา" : "Search");
        searchRow.add(this.searchField);
        searchRow.add(searchBtn);

        JPanel menuRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        menuRow.setBackground(topPanelColor);
        btnActivity = new RoundedButton(isThai ? "แพ็กเกจกิจกรรม" : "Activities");
        btnTravel = new RoundedButton(isThai ? "ทัวร์ท่องเที่ยว" : "Travel Tours", new Color(220, 220, 220)); 
        btnHistory = new RoundedButton(isThai ? "ประวัติการจอง" : "Booking History");
        menuRow.add(btnActivity);
        menuRow.add(btnTravel);
        menuRow.add(btnHistory);

        centerPanel.add(searchRow);
        centerPanel.add(menuRow);

        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(topPanelColor);
        rightPanel.setPreferredSize(new Dimension(100, 80));
        langBtn = new RoundedButton("TH | EN", 20, 100, 30);
        langBtn.setFont(new Font("Tahoma", Font.BOLD, 12));
        langBtn.addActionListener(e -> {
            isThai = !isThai;
            updateLanguage();
        });
        rightPanel.add(langBtn);
        
        topPanel.add(leftPanel, BorderLayout.WEST);
        topPanel.add(centerPanel, BorderLayout.CENTER);
        topPanel.add(rightPanel, BorderLayout.EAST);

        gridPanel = new JPanel();
        gridPanel.setLayout(new GridLayout(0, 3, 20, 20)); 
        gridPanel.setBackground(new Color(230, 230, 255));

        // ⭐ เปลี่ยนการเรียกครั้งแรกให้ใช้ฟังก์ชันรวม
        applyFilterAndSort();

        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        filterPanel.setOpaque(false); 

        JMenuBar menuBar = new JMenuBar();
        menuBar.setBorderPainted(false);
        menuBar.setOpaque(false);
        filterMenu = new JMenu(isThai ? "เรียงตามราคา ↑ ↓" : "Sort by Price ↑ ↓");
        lowToHighItem = new JMenuItem(isThai ? "ราคา: น้อยไปมาก (↑)" : "Price: Low to High (↑)");
        highToLowItem = new JMenuItem(isThai ? "ราคา: มากไปน้อย (↓)" : "Price: High to Low (↓)");
        filterMenu.add(lowToHighItem);
        filterMenu.add(highToLowItem);
        menuBar.add(filterMenu);
        filterPanel.add(menuBar);
        
        centerWrapper.add(filterPanel, BorderLayout.NORTH);
        centerWrapper.add(scrollPane, BorderLayout.CENTER); 

        add(topPanel, BorderLayout.NORTH);
        add(centerWrapper, BorderLayout.CENTER);

        // ⭐ ปรับปรุง Events
        btnActivity.addActionListener(e -> {
            if (parent != null) parent.setVisible(true);
            else new TripPage(null, username);
            dispose(); 
        });

        btnTravel.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, isThai ? "คุณอยู่หน้า ทัวร์ท่องเที่ยว อยู่แล้ว" : "You are already on the Travel Tours page");
        });

        btnHistory.addActionListener(e -> {
            new HistoryPage(this, username);
            this.setVisible(false);
        });

        // ⭐ ปรับปุ่ม Search ให้ไม่รีเซ็ต
        searchBtn.addActionListener(e -> applyFilterAndSort());
        searchField.addActionListener(e -> applyFilterAndSort()); // กด Enter ค้นหาได้เลย

        // ⭐ ปรับการ Sort ให้ทำงานร่วมกับ Search
        lowToHighItem.addActionListener(e -> {
            currentSortMode = 1;
            applyFilterAndSort();
        });

        highToLowItem.addActionListener(e -> {
            currentSortMode = 2;
            applyFilterAndSort();
        });

        setVisible(true);
    }

    // ⭐ สร้าง Method กลางเพื่อจัดการ Filter และ Sort พร้อมกัน
    private void applyFilterAndSort() {
        String key = searchField.getText().trim();
        ArrayList<PackageTravel> list;
        
        // 1. กรองคำค้นหา
        if (key.isEmpty()) {
            list = tripService.getAllPackages();
        } else {
            list = tripService.searchByKeyword(key);
        }

        // 2. กรองเฉพาะ ID ที่ขึ้นต้นด้วย T
        ArrayList<PackageTravel> filtered = new ArrayList<>();
        for (PackageTravel p : list) {
            if (p.getId() != null && p.getId().toUpperCase().startsWith("T")) {
                filtered.add(p);
            }
        }

        // 3. เรียงลำดับตามสถานะ
        if (currentSortMode == 1) {
            filtered.sort((p1, p2) -> Double.compare(p1.getPrice(), p2.getPrice()));
        } else if (currentSortMode == 2) {
            filtered.sort((p1, p2) -> Double.compare(p2.getPrice(), p1.getPrice()));
        }

        // 4. แสดงผล
        refreshGridUI(filtered);
    }

    // ⭐ แยก Method วาด UI เพื่อไม่ให้ Logic ซ้ำซ้อน
    private void refreshGridUI(ArrayList<PackageTravel> list) {
        gridPanel.removeAll();
        for (PackageTravel p : list) {
            gridPanel.add(createTripCard(p));
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }
    
    public void updateLanguage() {
        if (isThai) {
            searchBtn.setText("ค้นหา");
            btnActivity.setText("แพ็กเกจกิจกรรม");
            btnTravel.setText("ทัวร์ท่องเที่ยว");
            btnHistory.setText("ประวัติการจอง");
            filterMenu.setText("เรียงตามราคา ↑ ↓");
            lowToHighItem.setText("ราคา: น้อยไปมาก (↑)");
            highToLowItem.setText("ราคา: มากไปน้อย (↓)");
            setTitle("ทัวร์ท่องเที่ยว");
            langBtn.setText("TH | EN");
        } else {
            searchBtn.setText("Search");
            btnActivity.setText("Activities");
            btnTravel.setText("Travel Tours");
            btnHistory.setText("Booking History");
            filterMenu.setText("Sort by Price ↑ ↓");
            lowToHighItem.setText("Price: Low to High (↑)");
            highToLowItem.setText("Price: High to Low (↓)");
            setTitle("Travel Tours");
            langBtn.setText("EN | TH");
        }
        repaint();
        applyFilterAndSort(); // เปลี่ยนจาก refresh ทุกอย่างเป็นรักษา filter เดิมไว้
    }

    private JPanel createTripCard(PackageTravel p) {
        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(250, 280));
        card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        card.setBackground(Color.WHITE);

        Dimension imgSize = new Dimension(240, 140); 
        Image cardImage = null;
        try {
            URL imgUrl = getClass().getResource("/travel/images/" + p.getImageName());
            if (imgUrl != null) {
                cardImage = new ImageIcon(imgUrl).getImage().getScaledInstance(imgSize.width, imgSize.height, Image.SCALE_SMOOTH);
            }
        } catch (Exception ex) {}
        
        RoundedPanel imgPanel = new RoundedPanel(cardImage, new Dimension(250, 150));
        if (cardImage == null) {
            imgPanel.add(new JLabel(isThai ? "ไม่มีรูปภาพ" : "No Image"));
        }

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(Color.WHITE);
        info.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel name = new JLabel(p.getName());
        name.setFont(new Font("Tahoma", Font.BOLD, 13));
        JLabel loc = new JLabel((isThai ? "สถานที่: " : "Location: ") + p.getLocation());
        JLabel price = new JLabel((isThai ? "ราคา: " : "Price: ") + p.getPrice() + (isThai ? " บาท" : " THB"));
        
        JLabel seats = new JLabel((isThai ? "ที่นั่งคงเหลือ: " : "Seats Available: ") + p.getSeats());
        seats.setFont(new Font("Tahoma", Font.PLAIN, 12));
        seats.setForeground(new Color(0, 128, 0)); 

        JButton detailBtn = new JButton(isThai ? "รายละเอียดเพิ่มเติม" : "Details");
        detailBtn.addActionListener(e -> {
            setVisible(false);
            new TravelDetailPage(this, username, p); 
        });

        info.add(name);
        info.add(loc);
        info.add(price);
        info.add(seats);
        info.add(Box.createVerticalStrut(10));
        info.add(detailBtn);

        card.add(imgPanel, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);
        return card;
    }

    private void refreshCardGrid(ArrayList<PackageTravel> list) {
        // คง method นี้ไว้เผื่อ class อื่นเรียกใช้ แต่ข้างในใช้ logic เดียวกัน
        refreshGridUI(list);
    }
}