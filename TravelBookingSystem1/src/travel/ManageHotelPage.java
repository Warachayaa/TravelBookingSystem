package travel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*; // เพิ่มสำหรับการจัดการไฟล์
import java.net.URL;
import java.nio.file.*; // เพิ่มสำหรับการ Copy รูปภาพ
import java.util.ArrayList;
import java.util.List;

public class ManageHotelPage extends JFrame {

    private final JFrame parentFrame;
    private JPanel listPanel;
    private final List<HotelModel> hotelList; 
    private final String DATA_FILE = "hotels_data.txt"; // ไฟล์เก็บข้อมูล
    private final String IMAGE_DIR = "hotel_images";    // โฟลเดอร์เก็บรูป

    public ManageHotelPage(JFrame parentFrame) {
        this.parentFrame = parentFrame;
        this.hotelList = new ArrayList<>();

        // สร้างโฟลเดอร์เก็บรูปถ้ายังไม่มี
        try { Files.createDirectories(Paths.get(IMAGE_DIR)); } catch (IOException e) {}

        // โหลดข้อมูลจากไฟล์ก่อนเริ่ม
        loadDataFromFile();
        refreshLocalDataFromCentral();

        setTitle("Trip TH - จัดการโรงแรม");
        setSize(1000, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(225, 230, 255));
        contentPanel.setBorder(new EmptyBorder(20, 40, 20, 40));

        contentPanel.add(createActionButtons(), BorderLayout.NORTH);

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(new Color(225, 230, 255));

        refreshList();

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        scrollPane.setBackground(new Color(225, 230, 255));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);
    }
    
    // --- 📥 ระบบโหลดข้อมูลจากไฟล์ ---
    private void loadDataFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            HotelData.centralList.clear();
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|"); // ใช้ | เป็นตัวคั่นป้องกันปัญหา comma ในที่อยู่
                if (p.length >= 7) {
                    HotelData.centralList.add(new HotelData.MasterHotel(
                        p[0], p[1], p[2], Integer.parseInt(p[3]), 
                        Double.parseDouble(p[4]), p[5], p[6]
                    ));
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading data: " + e.getMessage());
        }
    }

    // --- 📤 ระบบบันทึกข้อมูลลงไฟล์ ---
    private void saveDataToFile() {
        try (PrintWriter out = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (HotelData.MasterHotel h : HotelData.centralList) {
                out.println(String.join("|", 
                    h.name, h.address, h.imagePath, 
                    String.valueOf(h.price), String.valueOf(h.rating), 
                    h.description, h.roomType
                ));
            }
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    private void refreshLocalDataFromCentral() {
        hotelList.clear();
        for (HotelData.MasterHotel master : HotelData.centralList) {
            hotelList.add(new HotelModel(
                master.name,
                master.description,
                master.address,
                master.rating,
                master.price, 
                master.imagePath,
                master.roomType
            ));
        }
    }

    private JPanel createHeader() {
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
            }
        } catch (Exception e) { e.printStackTrace(); }

        JLabel title = new JLabel("จัดการโรงแรม");
        title.setFont(new Font("Tahoma", Font.PLAIN, 28));
        title.setForeground(Color.BLACK);

        titleContainer.add(logo);
        titleContainer.add(title);
        header.add(titleContainer, BorderLayout.WEST);

        return header;
    }

    private JPanel createActionButtons() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JButton backBtn = new JButton("←");
        backBtn.setFont(new Font("Tahoma", Font.BOLD, 30));
        backBtn.setContentAreaFilled(false);
        backBtn.setBorderPainted(false);
        backBtn.addActionListener(e -> {
            this.dispose();
            if (parentFrame != null) parentFrame.setVisible(true);
        });

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBtns.setOpaque(false);
        
        JButton addBtn = createStyledButton("+ เพิ่มข้อมูล", new Color(130, 160, 255));
        addBtn.addActionListener(e -> openHotelDialog(null));
        
        rightBtns.add(addBtn);

        panel.add(backBtn, BorderLayout.WEST);
        panel.add(rightBtns, BorderLayout.EAST);
        return panel;
    }

    private void refreshList() {
        listPanel.removeAll();
        for (HotelModel hotel : hotelList) {
            listPanel.add(createHotelCard(hotel));
            listPanel.add(Box.createVerticalStrut(15));
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel createHotelCard(HotelModel hotel) {
        JPanel card = new JPanel(new BorderLayout(15, 0));
        card.setBackground(Color.WHITE);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true),
            new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel imgLabel = new JLabel();
        imgLabel.setOpaque(true);
        imgLabel.setBackground(new Color(245, 245, 245));
        imgLabel.setPreferredSize(new Dimension(220, 160));
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        try {
            String path = hotel.getImagePath();
            ImageIcon icon = null;

            if (path != null && !path.isEmpty()) {
                File imgFile = new File(path);
                if (imgFile.exists()) {
                    icon = new ImageIcon(path);
                } else {
                    URL imgUrl = getClass().getResource(path);
                    if (imgUrl != null) {
                        icon = new ImageIcon(imgUrl);
                    }
                }
            }

            if (icon != null && icon.getImage() != null) {
                Image scaledImg = icon.getImage().getScaledInstance(220, 160, Image.SCALE_SMOOTH);
                imgLabel.setIcon(new ImageIcon(scaledImg));
            } else {
                imgLabel.setText("No Image");
            }
        } catch (Exception e) {
            imgLabel.setText("Error");
        }
        card.add(imgLabel, BorderLayout.WEST);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(new EmptyBorder(5, 0, 5, 0));

        JLabel nameLabel = new JLabel(hotel.getName());
        nameLabel.setFont(new Font("Tahoma", Font.BOLD, 18));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        StringBuilder stars = new StringBuilder();
        for(int i=0; i < (int)Math.round(hotel.getRating()); i++) stars.append("⭐");
        
        JLabel starLabel = new JLabel(stars.toString() + " (" + hotel.getRating() + ")");
        starLabel.setForeground(new Color(255, 200, 0));
        starLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        starLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel priceLabel = new JLabel("ราคา: " + String.format("%,d", hotel.getPrice()) + " THB");
        priceLabel.setFont(new Font("Tahoma", Font.BOLD, 15));
        priceLabel.setForeground(new Color(0, 150, 0));
        priceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel typeLabel = new JLabel("ประเภทห้อง: " + hotel.getRoomType());
        typeLabel.setFont(new Font("Tahoma", Font.PLAIN, 12));
        typeLabel.setForeground(Color.GRAY);
        typeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel addrLabel = new JLabel("<html><body style='width: 400px;'>" + hotel.getAddress() + "</body></html>");
        addrLabel.setFont(new Font("Tahoma", Font.PLAIN, 13));
        addrLabel.setForeground(Color.DARK_GRAY);
        addrLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        infoPanel.add(nameLabel);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(starLabel);
        infoPanel.add(priceLabel);
        infoPanel.add(typeLabel);
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(addrLabel);
        
        card.add(infoPanel, BorderLayout.CENTER);

        JLabel moreDetail = new JLabel("แก้ไขข้อมูล > ");
        moreDetail.setForeground(new Color(100, 150, 255));
        moreDetail.setFont(new Font("Tahoma", Font.BOLD, 12));
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(moreDetail);
        card.add(bottomPanel, BorderLayout.SOUTH);

        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openHotelDialog(hotel);
            }
        });

        return card;
    }

    private void openHotelDialog(HotelModel hotel) {
        boolean isEditMode = (hotel != null);
        JDialog dialog = new JDialog(this, isEditMode ? "แก้ไขข้อมูล" : "เพิ่มข้อมูล", true);
        dialog.setSize(750, 750);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        JLabel title = new JLabel(isEditMode ? "แก้ไขข้อมูล" : "เพิ่มข้อมูล");
        title.setFont(new Font("Tahoma", Font.BOLD, 24));
        title.setBorder(new EmptyBorder(20, 30, 10, 10));
        header.add(title, BorderLayout.WEST);
        dialog.add(header, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(10, 40, 10, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 5, 0);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.2;
        formPanel.add(new JLabel("ชื่อโรงแรม"), gbc);
        JTextField nameField = new JTextField(isEditMode ? hotel.getName() : "");
        nameField.setFont(new Font("Tahoma", Font.PLAIN, 14));
        nameField.setBackground(new Color(240, 240, 240));
        nameField.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        gbc.gridx = 1; gbc.weightx = 0.8;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.2;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("ที่อยู่/รายละเอียด"), gbc);
        
        JTextArea descArea = new JTextArea(5, 20);
        if (isEditMode) {
            String combined = hotel.getAddress() + (hotel.getDescription().isEmpty() ? "" : "\n" + hotel.getDescription());
            descArea.setText(combined);
        }
        descArea.setFont(new Font("Tahoma", Font.PLAIN, 14));
        descArea.setLineWrap(true);
        descArea.setBackground(new Color(240, 240, 240));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(null);
        gbc.gridx = 1; gbc.weightx = 0.8;
        formPanel.add(descScroll, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.2;
        formPanel.add(new JLabel("รูป"), gbc);
        
        JPanel imgPanel = new JPanel(new BorderLayout());
        imgPanel.setBackground(new Color(240, 240, 240));
        imgPanel.setPreferredSize(new Dimension(0, 100));
        JLabel fileLabel = new JLabel(isEditMode ? "Current: " + new File(hotel.getImagePath()).getName() : "Select File...");
        fileLabel.setHorizontalAlignment(SwingConstants.CENTER);
        JButton selectFileBtn = new JButton("Select Files");
        
        final String[] selectedPath = {isEditMode ? hotel.getImagePath() : ""};
        selectFileBtn.addActionListener(ev -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter("Images", "jpg", "png"));
            if (fc.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                selectedPath[0] = fc.getSelectedFile().getAbsolutePath();
                fileLabel.setText(fc.getSelectedFile().getName());
            }
        });
        
        JPanel btnWrap = new JPanel(); btnWrap.setOpaque(false); btnWrap.add(selectFileBtn);
        imgPanel.add(fileLabel, BorderLayout.CENTER);
        imgPanel.add(btnWrap, BorderLayout.SOUTH);
        gbc.gridx = 1; gbc.weightx = 0.8;
        formPanel.add(imgPanel, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.insets = new Insets(15, 0, 5, 0);
        formPanel.add(new JLabel("ประเภทห้องพัก"), gbc);
        String[] roomTypes = {"Studio Double", "Studio Twin", "Junior Suite"};
        JComboBox<String> roomTypeCombo = new JComboBox<>(roomTypes);
        roomTypeCombo.setEditable(true);
        if(isEditMode) roomTypeCombo.setSelectedItem(hotel.getRoomType());
        gbc.gridx = 1;
        formPanel.add(roomTypeCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        JPanel bottomRow = new JPanel(new GridLayout(1, 2, 20, 0));
        bottomRow.setBackground(Color.WHITE);
        
        JPanel pricePanel = new JPanel(new BorderLayout(0, 5));
        pricePanel.setBackground(Color.WHITE);
        pricePanel.add(new JLabel("ราคา (บาท/คืน)"), BorderLayout.NORTH);
        JTextField priceField = new JTextField(isEditMode ? String.valueOf(hotel.getPrice()) : "0");
        pricePanel.add(priceField, BorderLayout.CENTER);
        
        JPanel ratePanel = new JPanel(new BorderLayout(0, 5));
        ratePanel.setBackground(Color.WHITE);
        ratePanel.add(new JLabel("คะแนนดาว (เช่น 4.5)"), BorderLayout.NORTH);
        JTextField rateField = new JTextField(isEditMode ? String.valueOf(hotel.getRating()) : "4.0");
        ratePanel.add(rateField, BorderLayout.CENTER);
        
        bottomRow.add(pricePanel);
        bottomRow.add(ratePanel);
        formPanel.add(bottomRow, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(Color.WHITE);
        footer.setBorder(new EmptyBorder(10, 30, 20, 30));

        if (isEditMode) {
            JButton delBtn = createStyledButton("ลบข้อมูล", new Color(255, 80, 80));
            delBtn.addActionListener(ev -> {
                if(JOptionPane.showConfirmDialog(dialog, "ยืนยันลบ?", "Warning", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION){
                	HotelData.centralList.removeIf(h -> h.name.equals(hotel.getName()));
                    saveDataToFile(); // บันทึกหลังลบ
                    refreshLocalDataFromCentral();
                    refreshList();
                    dialog.dispose();
                }
            });
            footer.add(delBtn);
        }
        
        JButton saveBtn = createStyledButton("บันทึกข้อมูล", new Color(46, 204, 113));
        saveBtn.addActionListener(ev -> {
            String name = nameField.getText();
            String fullDetail = descArea.getText();
            String imgPath = selectedPath[0];
            String rt = (String) roomTypeCombo.getSelectedItem();

            // ⭐ ส่วนการ Copy รูปภาพมาเก็บในโปรเจกต์
            if (imgPath != null && !imgPath.isEmpty()) {
                File source = new File(imgPath);
                // ถ้าเป็นรูปจากข้างนอก (ไม่ได้อยู่ใน IMAGE_DIR) ให้ Copy เข้ามา
                if (source.exists() && !imgPath.contains(IMAGE_DIR)) {
                    File dest = new File(IMAGE_DIR, source.getName());
                    try {
                        Files.copy(source.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        imgPath = dest.getPath(); // เปลี่ยนไปใช้ Path ที่ก๊อปมาแล้ว
                    } catch (IOException e) { e.printStackTrace(); }
                }
            }
            
            String newAddress, newDesc;
            if (fullDetail.contains("\n")) {
                int firstBreak = fullDetail.indexOf("\n");
                newAddress = fullDetail.substring(0, firstBreak).trim();
                newDesc = fullDetail.substring(firstBreak + 1).trim();
            } else {
                newAddress = fullDetail.trim();
                newDesc = "";
            }

            int price = 0;
            try { price = Integer.parseInt(priceField.getText()); } catch(Exception ex) {}
            double rating = 0.0;
            try { rating = Double.parseDouble(rateField.getText()); } catch(Exception ex) {}

            if(isEditMode) {
                for(HotelData.MasterHotel h : HotelData.centralList) {
                    if(h.name.equals(hotel.getName())) { 
                         h.name = name; h.address = newAddress; h.description = newDesc;
                         h.imagePath = imgPath; h.roomType = rt; h.price = price; h.rating = rating;
                         break;
                    }
                }
            } else {
                HotelData.centralList.add(new HotelData.MasterHotel(name, newAddress, imgPath, price, rating, newDesc, rt));
            }
            
            saveDataToFile(); // บันทึกข้อมูลลงไฟล์ทุกครั้งที่ Save
            refreshLocalDataFromCentral();
            refreshList();
            dialog.dispose();
        });
        footer.add(saveBtn);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Tahoma", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setMargin(new Insets(8,15,8,15));
        return btn;
    }

    class HotelModel {
        private String name, description, address, imagePath, roomType;
        private double rating;
        private int price; 

        public HotelModel(String name, String description, String address, double rating, int price, String imagePath, String roomType) {
            this.name = name; this.description = description; this.address = address;
            this.rating = rating; this.price = price; this.imagePath = imagePath; this.roomType = roomType;
        }
        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getAddress() { return address; }
        public String getImagePath() { return imagePath; }
        public double getRating() { return rating; }
        public int getPrice() { return price; } 
        public String getRoomType() { return roomType; }
    }
}