package travel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class ManageTripPage extends JFrame {

    private final JFrame parentFrame; 
    private JPanel gridPanel;
    private TripService tripService; 

    public ManageTripPage(JFrame parentFrame, TripService service) {
        this.parentFrame = parentFrame;
        this.tripService = service; 

        setTitle("Trip TH - จัดการแพ็กเกจกิจกรรม");
        setSize(1000, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 1. Header Area
        add(createHeader(), BorderLayout.NORTH);

        // 2. Main Content
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(225, 230, 255)); 
        contentPanel.setBorder(new EmptyBorder(20, 40, 20, 40));

        contentPanel.add(createActionButtons(), BorderLayout.NORTH);

        gridPanel = new JPanel(new GridLayout(0, 3, 20, 20)); 
        gridPanel.setBackground(new Color(225, 230, 255));
        
        refreshGrid(); 

        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);
    }

    private void refreshGrid() {
        gridPanel.removeAll();
        for (PackageTravel trip : tripService.getAllPackages()) {
            if (trip.getId().toUpperCase().startsWith("P")) {
                gridPanel.add(createTripCard(trip));
            }
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private JPanel createTripCard(PackageTravel trip) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(250, 250)); 
        card.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true));

        JLabel imgLabel = new JLabel();
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        try {
            ImageIcon icon = null;
            String imgName = trip.getImageName();
            // ⭐ ปรับปรุง: ตรวจสอบในโฟลเดอร์โปรเจกต์ก่อน
            File imgFile = new File("src/travel/images/" + imgName);
            
            if(imgFile.exists()) {
                icon = new ImageIcon(new ImageIcon(imgFile.getPath()).getImage().getScaledInstance(280, 180, Image.SCALE_SMOOTH));
            } else {
                URL resUrl = getClass().getResource("/travel/images/" + imgName);
                if(resUrl != null) {
                    icon = new ImageIcon(new ImageIcon(resUrl).getImage().getScaledInstance(280, 180, Image.SCALE_SMOOTH));
                }
            }
            
            if(icon != null) imgLabel.setIcon(icon);
            else imgLabel.setText("ไม่พบรูปภาพ");
        } catch (Exception e) {
            imgLabel.setText("รูปภาพขัดข้อง");
        }

        JLabel nameLabel = new JLabel(trip.getName());
        nameLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
        nameLabel.setBorder(new EmptyBorder(10, 15, 10, 10));

        card.add(imgLabel, BorderLayout.CENTER);
        card.add(nameLabel, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { openTripDialog(trip); }
            @Override
            public void mouseEntered(MouseEvent e) { card.setBorder(BorderFactory.createLineBorder(new Color(100, 150, 255), 2, true)); }
            @Override
            public void mouseExited(MouseEvent e) { card.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true)); }
        });

        return card;
    }

    private void openTripDialog(PackageTravel trip) {
        boolean isEditMode = (trip != null);
        JDialog dialog = new JDialog(this, isEditMode ? "แก้ไขข้อมูลแพ็กเกจ" : "เพิ่มแพ็กเกจใหม่", true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 5, 0);
        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("ชื่อกิจกรรม:"), gbc);
        JTextField nameField = new JTextField(isEditMode ? trip.getName() : "");
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("ราคา (บาท):"), gbc);
        JTextField priceField = new JTextField(isEditMode ? String.valueOf(trip.getPrice()) : "");
        gbc.gridx = 1;
        formPanel.add(priceField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("รายละเอียด:"), gbc);
        JTextArea descArea = new JTextArea(5, 20);
        descArea.setText(isEditMode ? trip.getDescription() : "");
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(descArea), gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("รูปภาพ:"), gbc);
        
        // ⭐ selectedPath[0] จะเก็บ Absolute Path ตอนเลือกไฟล์เพื่อใช้ Copy
        final String[] selectedPath = {isEditMode ? trip.getImageName() : ""};
        JButton selectFileBtn = new JButton("เลือกไฟล์");
        JLabel fileLabel = new JLabel(isEditMode ? trip.getImageName() : "ยังไม่ได้เลือกไฟล์");
        fileLabel.setFont(new Font("Tahoma", Font.ITALIC, 11));
        
        selectFileBtn.addActionListener(ev -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                selectedPath[0] = fc.getSelectedFile().getAbsolutePath();
                fileLabel.setText(fc.getSelectedFile().getName());
            }
        });

        JPanel imgGroup = new JPanel(new FlowLayout(FlowLayout.LEFT));
        imgGroup.setOpaque(false);
        imgGroup.add(selectFileBtn); imgGroup.add(fileLabel);
        gbc.gridx = 1;
        formPanel.add(imgGroup, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        footer.setBackground(Color.WHITE);

        if (isEditMode) {
            JButton delBtn = createStyledButton("ลบข้อมูล", new Color(231, 76, 60));
            delBtn.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(dialog, "คุณต้องการลบแพ็กเกจนี้ใช่หรือไม่?", "ยืนยันการลบ", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    tripService.deletePackage(trip.getId());
                    refreshGrid();
                    dialog.dispose();
                }
            });
            footer.add(delBtn);
        }

        JButton saveBtn = createStyledButton("บันทึกข้อมูล", new Color(46, 204, 113));
        saveBtn.addActionListener(ev -> {
            try {
                String name = nameField.getText().trim();
                String desc = descArea.getText().trim();
                String priceStr = priceField.getText().trim();
                
                // ⭐ ส่วนสำคัญ: จัดการชื่อไฟล์และ Copy ไฟล์
                String sourceAbsPath = selectedPath[0];
                String fileName = fileLabel.getText(); 

                if (name.isEmpty() || priceStr.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "กรุณากรอกชื่อและราคาให้ครบถ้วน");
                    return;
                }

                // ⭐ Logic: Copy ไฟล์จากเครื่องเข้าโปรเจกต์
                File sourceFile = new File(sourceAbsPath);
                if (sourceFile.exists() && sourceFile.isAbsolute()) {
                    try {
                        File destDir = new File("src/travel/images/");
                        if (!destDir.exists()) destDir.mkdirs();
                        File destFile = new File(destDir, fileName);
                        
                        Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    } catch (Exception ex) {
                        System.err.println("Copy Image Error: " + ex.getMessage());
                    }
                }

                double price = Double.parseDouble(priceStr);

                if (isEditMode) {
                    trip.setName(name);
                    trip.setDescription(desc);
                    trip.setPrice(price);
                    trip.setBasePrice(price);
                    trip.setImageName(fileName); // ⭐ บันทึกแค่ชื่อไฟล์
                    tripService.updatePackage(trip);
                } else {
                    String newId = "P" + (System.currentTimeMillis() % 100000);
                    PackageTravel newTrip = new PackageTravel(newId, name, "Thailand", desc, price, fileName, 1); // ⭐ บันทึกแค่ชื่อไฟล์
                    tripService.addPackage(newTrip);
                }
                
                refreshGrid(); 
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "ดำเนินการเรียบร้อยแล้ว!");
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "กรุณากรอกราคาเป็นตัวเลขเท่านั้น");
            }
        });
        
        footer.add(saveBtn);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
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
                logo.setIcon(new ImageIcon(new ImageIcon(imgUrl).getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH)));
            }
        } catch (Exception e) {}
        
        JLabel title = new JLabel("จัดการแพ็กเกจกิจกรรม");
        title.setFont(new Font("Tahoma", Font.BOLD, 28));
        title.setForeground(Color.BLACK);

        titleContainer.add(logo);
        titleContainer.add(title);
        header.add(titleContainer, BorderLayout.CENTER);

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
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> {
            this.dispose();
            if (parentFrame != null) parentFrame.setVisible(true);
        });

        JButton addBtn = createStyledButton("+ เพิ่มข้อมูล", new Color(100, 149, 237));
        addBtn.addActionListener(e -> openTripDialog(null)); 

        panel.add(backBtn, BorderLayout.WEST);
        panel.add(addBtn, BorderLayout.EAST);

        return panel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Tahoma", Font.BOLD, 14));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}