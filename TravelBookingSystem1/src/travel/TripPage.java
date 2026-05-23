package travel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.io.File;
import java.net.URL;

public class TripPage extends TripBasePage {

    private JPanel gridPanel;
    private JTextField searchField;
    private JButton searchBtn;
    private RoundedButton btnActivity, btnTravel, btnHistory; 
    private RoundedButton langBtn; 
    private RoundedButton logoutBtn; 
    private JMenu filterMenu;
    private JMenuItem lowToHighItem;
    private JMenuItem highToLowItem;

    private JFrame parent;
    private String username;
    
    // ⭐ เพิ่มตัวแปรเก็บสถานะการ Sort ปัจจุบัน
    // 0 = Default, 1 = Low to High, 2 = High to Low
    private int currentSortMode = 0;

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
            Color defaultColor = (activeColor.getRGB() != Color.WHITE.getRGB() && this == btnActivity) ? activeColor : Color.WHITE;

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

    public TripPage(JFrame parent, String username) {
        super(); 
        
        try {
            Font thaiFont = new Font("Tahoma", Font.PLAIN, 12);
            Font thaiBoldFont = new Font("Tahoma", Font.BOLD, 12);
            UIManager.put("Menu.font", thaiBoldFont);
            UIManager.put("MenuItem.font", thaiFont);
            UIManager.put("Button.font", thaiFont);
            UIManager.put("Label.font", thaiFont); 
        } catch (Exception e) {}

        this.parent = parent;
        this.username = username;

        setTitle("Trip Packages");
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
                Image scaledLogo = new ImageIcon(imgURL).getImage().getScaledInstance(-1, 60, Image.SCALE_SMOOTH);
                leftPanel.add(new JLabel(new ImageIcon(scaledLogo)));
            } else {
                JLabel logoLabel = new JLabel("TRIP TH");
                logoLabel.setFont(new Font("Tahoma", Font.BOLD, 20));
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
        btnActivity = new RoundedButton(isThai ? "แพ็กเกจกิจกรรม" : "Activities", new Color(220, 220, 220)); 
        btnTravel = new RoundedButton(isThai ? "ทัวร์ท่องเที่ยว" : "Travel Tours");
        btnHistory = new RoundedButton(isThai ? "ประวัติการจอง" : "Booking History");
        menuRow.add(btnActivity);
        menuRow.add(btnTravel);
        menuRow.add(btnHistory);

        centerPanel.add(searchRow);
        centerPanel.add(menuRow);

        JPanel rightPanel = new JPanel(); 
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS)); 
        rightPanel.setBackground(topPanelColor);
        rightPanel.setPreferredSize(new Dimension(100, 80)); 
        rightPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0)); 

        langBtn = new RoundedButton("TH | EN", 20, 100, 30); 
        langBtn.setFont(new Font("Tahoma", Font.BOLD, 12));
        langBtn.addActionListener(e -> {
            isThai = !isThai; 
            updateLanguage(); 
            applyFilterAndSort(); // เปลี่ยนเป็น Method กลาง
        });
        
        logoutBtn = new RoundedButton(isThai ? "ออกจากระบบ" : "Logout", 20, 100, 30);
        logoutBtn.setFont(new Font("Tahoma", Font.PLAIN, 12)); 
        logoutBtn.setForeground(Color.RED); 
        logoutBtn.addActionListener(e -> {
            setVisible(false);
            dispose(); 
            new LoginSystem(); 
        });

        langBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        rightPanel.add(langBtn);
        rightPanel.add(Box.createVerticalStrut(5)); 
        rightPanel.add(logoutBtn);

        topPanel.add(leftPanel, BorderLayout.WEST);
        topPanel.add(centerPanel, BorderLayout.CENTER);
        topPanel.add(rightPanel, BorderLayout.EAST);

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

        gridPanel = new JPanel();
        gridPanel.setLayout(new GridLayout(0, 3, 20, 20));
        gridPanel.setBackground(new Color(230, 230, 255));

        // ⭐ เรียกใช้ครั้งแรก
        applyFilterAndSort();

        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setBorder(null);

        add(topPanel, BorderLayout.NORTH);
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.add(filterPanel, BorderLayout.NORTH); 
        centerWrapper.add(scrollPane, BorderLayout.CENTER);
        add(centerWrapper, BorderLayout.CENTER);

        // ⭐ ปรับปรุง Action Listeners
        searchBtn.addActionListener(e -> applyFilterAndSort());
        searchField.addActionListener(e -> applyFilterAndSort()); // กด Enter ในช่อง search ได้ด้วย
        
        lowToHighItem.addActionListener(e -> { 
            currentSortMode = 1; 
            applyFilterAndSort(); 
        });
        highToLowItem.addActionListener(e -> { 
            currentSortMode = 2; 
            applyFilterAndSort(); 
        });

        btnActivity.addActionListener(e -> JOptionPane.showMessageDialog(this, isThai ? "คุณอยู่หน้า แพ็กเกจกิจกรรม อยู่แล้ว" : "You are already on the Activities page"));
        btnTravel.addActionListener(e -> { new TravelPage(this, username); setVisible(false); });
        btnHistory.addActionListener(e -> { new HistoryPage(this, username); setVisible(false); });

        setVisible(true);
    }

    // ⭐ สร้าง Method กลางสำหรับจัดการ Filter และ Sort พร้อมกัน
    private void applyFilterAndSort() {
        String keyword = searchField.getText().trim();
        ArrayList<PackageTravel> list;

        // 1. กรองด้วย Search Keyword ก่อน
        if (keyword.isEmpty()) {
            list = tripService.getAllPackages();
        } else {
            list = tripService.searchByKeyword(keyword);
        }

        // 2. กรองเฉพาะ ID ที่ขึ้นต้นด้วย P (ตาม Logic เดิมของคุณ)
        ArrayList<PackageTravel> resultList = new ArrayList<>();
        for (PackageTravel p : list) {
            if (p.getId() != null && p.getId().toUpperCase().startsWith("P")) {
                resultList.add(p);
            }
        }

        // 3. เรียงลำดับตามสถานะที่เลือกไว้
        if (currentSortMode == 1) {
            resultList.sort((p1, p2) -> Double.compare(p1.getPrice(), p2.getPrice()));
        } else if (currentSortMode == 2) {
            resultList.sort((p1, p2) -> Double.compare(p2.getPrice(), p1.getPrice()));
        }

        // 4. แสดงผล
        renderGrid(resultList);
    }

    // ⭐ แยก Method วาด Grid ออกมาเพื่อให้เรียกใช้ซ้ำได้ง่าย
    private void renderGrid(ArrayList<PackageTravel> list) {
        gridPanel.removeAll();
        for (PackageTravel p : list) {
            gridPanel.add(createTripCard(p));
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    @Override
    protected void updateLanguage() {
        if (isThai) {
            searchBtn.setText("ค้นหา");
            btnActivity.setText("แพ็กเกจกิจกรรม");
            btnTravel.setText("ทัวร์ท่องเที่ยว");
            btnHistory.setText("ประวัติการจอง");
            filterMenu.setText("เรียงตามราคา ↑ ↓");
            lowToHighItem.setText("ราคา: น้อยไปมาก (↑)");
            highToLowItem.setText("ราคา: มากไปน้อย (↓)");
            setTitle("แพ็กเกจทัวร์");
            logoutBtn.setText("ออกจากระบบ");
        } else {
            searchBtn.setText("Search");
            btnActivity.setText("Activities");
            btnTravel.setText("Travel Tours");
            btnHistory.setText("Booking History");
            filterMenu.setText("Sort by Price ↑ ↓");
            lowToHighItem.setText("Price: Low to High (↑)");
            highToLowItem.setText("Price: High to Low (↓)");
            setTitle("Trip Packages");
            logoutBtn.setText("Logout");
        }
        if (langBtn != null) langBtn.repaint(); 
        if (logoutBtn != null) logoutBtn.repaint();
        if (btnActivity != null) btnActivity.repaint();
        if (btnTravel != null) btnTravel.repaint();
        if (btnHistory != null) btnHistory.repaint();
    }

    private JPanel createTripCard(PackageTravel p) {
        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(250, 260));
        card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        card.setBackground(Color.WHITE);
        
        Dimension imgSize = new Dimension(240, 140); 
        Image cardImage = null;

        try {
            String imgName = (p.getImageName() == null || p.getImageName().isEmpty()) ? "Logo.png" : p.getImageName();
            
            File imgFile = new File("src/travel/images/" + imgName);
            if (imgFile.exists()) {
                cardImage = new ImageIcon(imgFile.getPath()).getImage();
            } else {
                URL url = getClass().getResource("/travel/images/" + imgName);
                if (url != null) {
                    cardImage = new ImageIcon(url).getImage();
                }
            }

            if (cardImage != null) {
                cardImage = cardImage.getScaledInstance(imgSize.width, imgSize.height, Image.SCALE_SMOOTH);
            }
        } catch (Exception ex) {}

        RoundedPanel imgPanel = new RoundedPanel(cardImage, new Dimension(250, 150));
        imgPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
        if (cardImage == null) {
              JLabel fallbackLabel = new JLabel(isThai ? "ไม่พบรูปภาพ" : "Image not found");
              fallbackLabel.setPreferredSize(imgSize);
              fallbackLabel.setHorizontalAlignment(SwingConstants.CENTER);
              imgPanel.add(fallbackLabel);
        }
        
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(Color.WHITE);
        info.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        info.add(new JLabel(p.getName()));
        info.add(new JLabel((isThai ? "สถานที่: " : "Location: ") + p.getLocation()));
        info.add(new JLabel((isThai ? "ราคา: " : "Price: ") + p.getPrice() + (isThai ? " บาท" : " THB")));

        JButton detailBtn = new JButton(isThai ? "รายละเอียดเพิ่มเติม" : "Details");
        detailBtn.addActionListener(e -> { setVisible(false); new ActivityDetailPage(this, username, p, false); });
        info.add(Box.createVerticalStrut(10));
        info.add(detailBtn);

        card.add(imgPanel, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);
        return card;
    }

    @Override
    protected void refreshCardGrid(ArrayList<PackageTravel> list) {
        // Method นี้ยังคงไว้ตามโครงสร้างเดิม แต่จะเรียก renderGrid แทนเพื่อให้โค้ดไม่งง
        renderGrid(list);
    }
}