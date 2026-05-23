package travel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

public class AdminAddEditDialog extends JDialog {

    private JTextField tourNameField, seatField, hotelNameField, tourIdField, priceField; 
    private JTextArea tourDescArea, hotelDescArea;
    private JLabel tourImageLbl, hotelImageLbl;
    private JButton saveBtn, deleteBtn;
    private PackageTravel selectedPackage; 
    private TripService tripService; 
    private JFrame parentFrame;
    
    private String selectedTourImagePath = "";
    private String selectedHotelImagePath = "";

    public AdminAddEditDialog(JFrame parentFrame, TripService service) {
        super(parentFrame, "เพิ่มข้อมูล", true);
        this.parentFrame = parentFrame;
        this.tripService = service;
        this.selectedPackage = null;
        setupUI();
        tourIdField.setText("T" + String.format("%02d", service.getAllPackages().size() + 1)); 
        deleteBtn.setVisible(false); 
    }

    public AdminAddEditDialog(JFrame parentFrame, TripService service, PackageTravel p) {
        super(parentFrame, "แก้ไขข้อมูล", true);
        this.parentFrame = parentFrame;
        this.tripService = service;
        this.selectedPackage = p;
        setupUI();
        loadPackageData(p);
        saveBtn.setText("บันทึกข้อมูล"); 
    }
    
    private void setupUI() {
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS)); 
        contentPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        contentPanel.setBackground(Color.WHITE); 
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false); 
        JLabel title = new JLabel(this.getTitle()); 
        title.setFont(new Font("Tahoma", Font.BOLD, 20));
        headerPanel.add(title, BorderLayout.CENTER);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        
        contentPanel.add(headerPanel);
        contentPanel.add(Box.createVerticalStrut(20));
        
        tourIdField = new JTextField();
        
        contentPanel.add(createInputSection("ชื่อทัวร์:", tourNameField = new JTextField(), false)); 
        contentPanel.add(Box.createVerticalStrut(10));

        contentPanel.add(createInputSection("ราคาแพ็กเกจ (บาท):", priceField = new JTextField("2800.0"), false));
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(createTextAreaSection("รายละเอียด:", tourDescArea = new JTextArea(4, 20))); 
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(createSeatSection("จำนวนที่นั่งคงเหลือ:", seatField = new JTextField("30"))); 
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(createImageUploadSection("รูป:", tourImageLbl = new JLabel("No Image"), true)); 
        contentPanel.add(Box.createVerticalStrut(20)); 
        
        contentPanel.add(createInputSection("ชื่อโรงแรม:", hotelNameField = new JTextField(), false)); 
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(createTextAreaSection("ประเภทห้องพัก:", hotelDescArea = new JTextArea(4, 20))); 
        contentPanel.add(Box.createVerticalStrut(10));
        
        contentPanel.add(createImageUploadSection("รูป:", hotelImageLbl = new JLabel("No Image"), false)); 
        contentPanel.add(Box.createVerticalStrut(30)); 
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0)); 
        buttonPanel.setOpaque(false); 
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        
        deleteBtn = createActionButton("ลบข้อมูล", new Color(255, 100, 100));
        deleteBtn.addActionListener(e -> onDelete()); 
        
        saveBtn = createActionButton("บันทึกข้อมูล", new Color(40, 180, 99)); 
        saveBtn.addActionListener(e -> onSave()); 
        
        buttonPanel.add(deleteBtn); 
        buttonPanel.add(saveBtn); 
        contentPanel.add(buttonPanel);

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane); 
        
        setSize(700, 850); 
        setLocationRelativeTo(parentFrame);
    }

    private JPanel createInputSection(String label, JTextField textField, boolean isTourId) {
        JPanel panel = new JPanel(new BorderLayout(15, 0));
        panel.setOpaque(false); 
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        JLabel lbl = new JLabel(label);
        lbl.setPreferredSize(new Dimension(180, 25));
        lbl.setFont(new Font("Tahoma", Font.PLAIN, 14));
        textField.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Color.LIGHT_GRAY, 1), BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        textField.setFont(new Font("Tahoma", Font.PLAIN, 14)); 
        panel.add(lbl, BorderLayout.WEST);
        panel.add(textField, BorderLayout.CENTER);
        if (isTourId) tourIdField = textField; 
        return panel;
    }

    private JPanel createTextAreaSection(String label, JTextArea textArea) {
        JPanel panel = new JPanel(new BorderLayout(15, 0));
        panel.setOpaque(false); 
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        JLabel lbl = new JLabel(label);
        lbl.setPreferredSize(new Dimension(180, 25));
        lbl.setFont(new Font("Tahoma", Font.PLAIN, 14));
        textArea.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Color.LIGHT_GRAY, 1), BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        textArea.setLineWrap(true); textArea.setWrapStyleWord(true);
        textArea.setFont(new Font("Tahoma", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(textArea); 
        scroll.setPreferredSize(new Dimension(300, 100)); 
        scroll.setBorder(new LineBorder(Color.LIGHT_GRAY, 1));
        panel.add(lbl, BorderLayout.WEST);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSeatSection(String label, JTextField textField) {
        JPanel panel = new JPanel(new BorderLayout(15, 0));
        panel.setOpaque(false); panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        JLabel lbl = new JLabel(label);
        lbl.setPreferredSize(new Dimension(180, 25));
        lbl.setFont(new Font("Tahoma", Font.PLAIN, 14)); 
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0)); 
        rightPanel.setOpaque(false); 
        JButton minusBtn = new JButton("-"); 
        minusBtn.addActionListener(e -> updateSeatCount(-1));
        minusBtn.setPreferredSize(new Dimension(40, 32)); minusBtn.setFont(new Font("Arial", Font.BOLD, 20));
        minusBtn.setBackground(new Color(240, 240, 240)); minusBtn.setFocusPainted(false); minusBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        textField.setHorizontalAlignment(SwingConstants.CENTER);
        textField.setPreferredSize(new Dimension(70, 32));
        textField.setFont(new Font("Tahoma", Font.BOLD, 16));
        textField.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Color.LIGHT_GRAY, 1), BorderFactory.createEmptyBorder(2, 5, 2, 5)));
        textField.setEditable(false); textField.setBackground(Color.WHITE);
        JButton plusBtn = new JButton("+");
        plusBtn.addActionListener(e -> updateSeatCount(1)); 
        plusBtn.setPreferredSize(new Dimension(40, 32)); plusBtn.setFont(new Font("Arial", Font.BOLD, 20));
        plusBtn.setBackground(new Color(240, 240, 240)); plusBtn.setFocusPainted(false); plusBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        rightPanel.add(minusBtn); rightPanel.add(textField); rightPanel.add(plusBtn); 
        panel.add(lbl, BorderLayout.WEST); panel.add(rightPanel, BorderLayout.CENTER); 
        return panel;
    }

    private JPanel createImageUploadSection(String label, JLabel imageLabel, boolean isTourImage) {
        JPanel panel = new JPanel(new BorderLayout(15, 0));
        panel.setOpaque(false); panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        JLabel lbl = new JLabel(label);
        lbl.setPreferredSize(new Dimension(180, 25));
        lbl.setFont(new Font("Tahoma", Font.PLAIN, 14)); 
        JPanel uploadArea = new JPanel(new BorderLayout()); 
        uploadArea.setPreferredSize(new Dimension(300, 120)); 
        uploadArea.setBorder(new LineBorder(Color.LIGHT_GRAY, 1)); 
        uploadArea.setBackground(new Color(250, 250, 250));
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setFont(new Font("Tahoma", Font.PLAIN, 12));
        imageLabel.setForeground(Color.GRAY);
        centerPanel.add(imageLabel, BorderLayout.CENTER);
        JButton selectBtn = new JButton("Select Files");
        selectBtn.setFont(new Font("Tahoma", Font.PLAIN, 12));
        selectBtn.setBackground(new Color(100, 130, 200));
        selectBtn.setForeground(Color.WHITE);
        selectBtn.setFocusPainted(false); selectBtn.setBorderPainted(false); selectBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        selectBtn.setPreferredSize(new Dimension(100, 30));
        selectBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new FileNameExtensionFilter("Images", "jpg", "jpeg", "png", "gif"));
            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                if (isTourImage) { selectedTourImagePath = file.getName(); imageLabel.setText(file.getName()); }
                else { selectedHotelImagePath = file.getName(); imageLabel.setText(file.getName()); }
            }
        });
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false); buttonPanel.add(selectBtn);
        uploadArea.add(centerPanel, BorderLayout.CENTER);
        uploadArea.add(buttonPanel, BorderLayout.SOUTH);
        panel.add(lbl, BorderLayout.WEST); panel.add(uploadArea, BorderLayout.CENTER);
        return panel; 
    }

    private JButton createActionButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Tahoma", Font.BOLD, 14)); btn.setForeground(Color.WHITE); btn.setBackground(bgColor); 
        btn.setBorderPainted(false); btn.setFocusPainted(false); btn.setOpaque(true); 
        btn.setPreferredSize(new Dimension(130, 40)); btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn; 
    }

    private void updateSeatCount(int delta) {
        try {
            int current = Integer.parseInt(seatField.getText());
            int newCount = Math.max(0, current + delta); 
            seatField.setText(String.valueOf(newCount));
        } catch (NumberFormatException e) { seatField.setText("30"); }
    }

    private void loadPackageData(PackageTravel p) {
        tourIdField.setText(p.getId()); 
        tourIdField.setEditable(false); 
        tourNameField.setText(p.getName()); 
        tourDescArea.setText(p.getDescription() != null ? p.getDescription() : ""); 
        seatField.setText(String.valueOf(p.getSeats())); 
        priceField.setText(String.valueOf(p.getPrice()));

        hotelNameField.setText(p.getHotelName() != null ? p.getHotelName() : "");
        
        // ⭐ โหลดข้อมูล "ประเภทห้องพัก" (รายละเอียดโรงแรม) มาแสดงในช่องพิมพ์
        hotelDescArea.setText(p.getHotelDescription() != null ? p.getHotelDescription() : "");
        
        selectedTourImagePath = p.getImageName();
        tourImageLbl.setText(p.getImageName());
        
        selectedHotelImagePath = p.getHotelImageName() != null ? p.getHotelImageName() : "";
        hotelImageLbl.setText(selectedHotelImagePath.isEmpty() ? "No Image" : selectedHotelImagePath);
    }

    private void onSave() {
        String id = tourIdField.getText().trim(); 
        String name = tourNameField.getText().trim(); 
        String desc = tourDescArea.getText().trim(); 
        
        String hName = hotelNameField.getText().trim();
        // ⭐ เก็บค่าจากช่อง "ประเภทห้องพัก" (รายละเอียดโรงแรม)
        String hDesc = hotelDescArea.getText().trim();
        
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "กรุณากรอกชื่อทัวร์", "ข้อมูลไม่ครบ", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        double price = 2800.0;
        try {
            price = Double.parseDouble(priceField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "กรุณากรอกราคาเป็นตัวเลข", "ราคาไม่ถูกต้อง", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int duration = (selectedPackage != null) ? selectedPackage.getDurationDays() : 2;
        String location = (selectedPackage != null) ? selectedPackage.getLocation() : "ไทย"; 
        
        String imageName = selectedTourImagePath.isEmpty() ? 
            (selectedPackage != null ? selectedPackage.getImageName() : "Logo.png") : 
            selectedTourImagePath;

        String hotelImageName = selectedHotelImagePath.isEmpty() ? 
            (selectedPackage != null ? selectedPackage.getHotelImageName() : "Logo.png") : 
            selectedHotelImagePath;
        
        int seats = 30; 
        try { seats = Integer.parseInt(seatField.getText()); } catch (Exception ignored) {}

        PackageTravel newPackage = new PackageTravel(id, name, location, desc, price, imageName, duration); 
        newPackage.setSeats(seats); 
        
        newPackage.setHotelName(hName);
        // ⭐ บันทึกรายละเอียดโรงแรมลงใน Object
        newPackage.setHotelDescription(hDesc); 
        newPackage.setHotelImageName(hotelImageName); 

        if (selectedPackage == null) {
            tripService.addPackage(newPackage); 
            JOptionPane.showMessageDialog(this, "เพิ่มข้อมูลทัวร์สำเร็จ", "สำเร็จ", JOptionPane.INFORMATION_MESSAGE); 
        } else {
            tripService.updatePackage(newPackage); 
            JOptionPane.showMessageDialog(this, "แก้ไขข้อมูลทัวร์สำเร็จ", "สำเร็จ", JOptionPane.INFORMATION_MESSAGE); 
        }
        
        if (parentFrame instanceof AdminTravelPage) {
            ((AdminTravelPage) parentFrame).refreshCardGrid(tripService.getAllPackages()); 
        }
        dispose();
    }
    
    private void onDelete() {
        if (selectedPackage != null) {
            String tourId = selectedPackage.getId(); 
            int confirm = JOptionPane.showConfirmDialog(this, "ยืนยันการลบ?", "ยืนยัน", JOptionPane.YES_NO_OPTION); 
            if (confirm == JOptionPane.YES_OPTION) { 
                tripService.deletePackage(tourId); 
                if (parentFrame instanceof AdminTravelPage) {
                    ((AdminTravelPage) parentFrame).refreshCardGrid(tripService.getAllPackages()); 
                }
                dispose(); 
            }
        }
    }
}