package travel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class ManageUserType extends JDialog {

    // ไม่ต้องประกาศ List เองแล้ว ให้ดึงจาก Manager แทน
    
    public ManageUserType(JFrame parent) {
        super(parent, "Trip TH - จัดการผู้ใช้บริการ", true);
        
        setSize(600, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        
        // โหลดข้อมูลล่าสุดเสมอเมื่อเปิดหน้านี้
        UserTypeManager.loadTypes(); 
        
        // เริ่มต้นด้วยการโชว์หน้ารายการ (List View)
        switchToList();
    }

    // --- VIEW 1: หน้ารายการ (List) ---
    private void switchToList() {
        getContentPane().removeAll();
        
        // 1. Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(225, 230, 255));
        header.setBorder(new EmptyBorder(15, 20, 10, 20));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        left.setOpaque(false);
        
        JLabel arrow = new JLabel("←");
        arrow.setFont(new Font("Tahoma", Font.BOLD, 24));
        arrow.setCursor(new Cursor(Cursor.HAND_CURSOR));
        arrow.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { dispose(); }
        });

        JLabel title = new JLabel("จัดการผู้ใช้บริการ");
        title.setFont(new Font("Tahoma", Font.BOLD, 22));

        left.add(arrow);
        left.add(title);
        
        JButton addBtn = new JButton("+ เพิ่มผู้ใช้");
        addBtn.setBackground(new Color(100, 150, 255));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFont(new Font("Tahoma", Font.BOLD, 14));
        addBtn.setFocusPainted(false);
        addBtn.setBorderPainted(false);
        addBtn.addActionListener(e -> switchToEditor(null, -1)); // ส่ง -1 เพื่อบอกว่าเป็นการเพิ่มใหม่

        header.add(left, BorderLayout.WEST);
        header.add(addBtn, BorderLayout.EAST);
        
        add(header, BorderLayout.NORTH);

        // 2. List Content
        JPanel listContent = new JPanel();
        listContent.setLayout(new BoxLayout(listContent, BoxLayout.Y_AXIS));
        listContent.setBackground(new Color(225, 230, 255));

        // ดึงข้อมูลจริงจาก Manager มาแสดง
        List<UserType> types = UserTypeManager.getAllTypes();
        for (int i = 0; i < types.size(); i++) {
            listContent.add(createCard(types.get(i), i)); // ส่ง index ไปด้วยเพื่อใช้ตอนแก้ไข/ลบ
            listContent.add(Box.createVerticalStrut(15));
        }

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(new Color(225, 230, 255));
        wrapper.setBorder(new EmptyBorder(0, 30, 20, 30));
        
        JScrollPane scroll = new JScrollPane(listContent);
        scroll.setBorder(null);
        scroll.setBackground(new Color(225, 230, 255));
        
        wrapper.add(scroll, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);
        
        revalidate();
        repaint();
    }

    // --- VIEW 2: หน้าเพิ่ม/แก้ไข (Editor) ---
    private void switchToEditor(UserType type, int index) {
        getContentPane().removeAll();
        boolean isEdit = (type != null);
        
        // 1. Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        header.setBackground(new Color(225, 230, 255));
        
        JLabel title = new JLabel(isEdit ? "←  แก้ไขผู้ใช้บริการ" : "←  เพิ่มผู้ใช้บริการ");
        title.setFont(new Font("Tahoma", Font.BOLD, 22));
        title.setCursor(new Cursor(Cursor.HAND_CURSOR));
        title.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { switchToList(); } 
        });
        header.add(title);
        add(header, BorderLayout.NORTH);

        // 2. Form Content
        JPanel outerPanel = new JPanel(new BorderLayout());
        outerPanel.setBackground(new Color(225, 230, 255));
        outerPanel.setBorder(new EmptyBorder(10, 40, 40, 40));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        // สร้าง Input Fields
        JTextField nameField = createStyledField(isEdit ? type.getTypeName() : "");
        JTextField minAgeField = createStyledField(isEdit ? String.valueOf(type.getMinAge()) : "");
        JTextField maxAgeField = createStyledField(isEdit ? String.valueOf(type.getMaxAge()) : "");
        JTextField priceField = createStyledField(isEdit ? String.valueOf((int)type.getPrice()) : ""); // แสดงเป็นจำนวนเต็มสวยๆ

        // จัดหน้าจอ Form
        // Row 1: ประเภท
        gbc.gridx=0; gbc.gridy=0; gbc.weightx=0.3;
        form.add(createLabel("ประเภท"), gbc);
        gbc.gridx=1; gbc.weightx=0.7;
        form.add(nameField, gbc);

        // Row 2: อายุ (Split เป็น Min/Max เพื่อความแม่นยำในการคำนวณ)
        gbc.gridx=0; gbc.gridy=1;
        form.add(createLabel("อายุ (เริ่ม - ถึง)"), gbc);
        
        JPanel agePanel = new JPanel(new GridLayout(1, 2, 10, 0)); // แบ่ง 2 ช่อง
        agePanel.setBackground(Color.WHITE);
        agePanel.add(minAgeField);
        agePanel.add(maxAgeField);
        
        gbc.gridx=1;
        form.add(agePanel, gbc);

        // Row 3: ราคา
        gbc.gridx=0; gbc.gridy=2;
        form.add(createLabel("ราคา (บาท)"), gbc);
        gbc.gridx=1;
        form.add(priceField, gbc);

        outerPanel.add(form, BorderLayout.CENTER);
        add(outerPanel, BorderLayout.CENTER);

        // 3. Footer Buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        footer.setBackground(new Color(225, 230, 255));

        JButton cancelBtn = new JButton("ยกเลิก");
        cancelBtn.setBackground(new Color(220, 220, 220));
        cancelBtn.setBorderPainted(false);
        cancelBtn.addActionListener(e -> switchToList());

        JButton saveBtn = new JButton("บันทึกข้อมูล");
        saveBtn.setBackground(new Color(46, 204, 113));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setBorderPainted(false);
        
        // --- LOGIC การบันทึก ---
        saveBtn.addActionListener(e -> {
            try {
                String n = nameField.getText();
                int min = Integer.parseInt(minAgeField.getText());
                int max = Integer.parseInt(maxAgeField.getText());
                double p = Double.parseDouble(priceField.getText());

                UserType newTypeData = new UserType(n, min, max, p);

                if(isEdit) {
                    // อัปเดตข้อมูลเดิมที่ index
                    UserTypeManager.updateType(index, newTypeData);
                } else {
                    // เพิ่มใหม่
                    UserTypeManager.addType(newTypeData);
                }
                
                switchToList(); // กลับไปหน้า List
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "กรุณากรอกอายุและราคาเป็นตัวเลขเท่านั้น");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "เกิดข้อผิดพลาด: " + ex.getMessage());
            }
        });

        footer.add(cancelBtn);
        footer.add(saveBtn);
        add(footer, BorderLayout.SOUTH);

        revalidate();
        repaint();
    }

    // --- Components Helpers ---
    
    private JPanel createCard(UserType type, int index) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        
        // ใส่ Border ให้การ์ดดูมีมิติและระยะห่างสวยงาม
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true), 
            new EmptyBorder(15, 20, 15, 20)
        ));

        // --- ฝั่งซ้าย: ข้อมูลชื่อและอายุ ---
        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setBackground(Color.WHITE);
        
        JLabel nameLbl = new JLabel(type.getTypeName());
        nameLbl.setFont(new Font("Tahoma", Font.BOLD, 16));
        
        String ageText = "อายุ " + type.getMinAge() + " - " + type.getMaxAge() + " ปี";
        JLabel ageLbl = new JLabel(ageText);
        ageLbl.setFont(new Font("Tahoma", Font.PLAIN, 14));
        ageLbl.setForeground(Color.DARK_GRAY);
        
        info.add(nameLbl);
        info.add(ageLbl);
        
        // --- ฝั่งขวา: ราคา และ ปุ่ม ---
        // ใช้ GridBagLayout เพื่อให้ทุกอย่างอยู่ "ตรงกลางแนวตั้ง" เป๊ะๆ
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.CENTER; // สั่งให้จัดกึ่งกลาง
        gbc.fill = GridBagConstraints.NONE;
        
        // 1. ส่วนแสดงราคา
        JLabel priceLabel = new JLabel(String.format("%,.0f บ.", type.getPrice()));
        priceLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        priceLabel.setForeground(new Color(0, 100, 0));
        
        gbc.gridx = 0; // คอลัมน์แรก
        gbc.insets = new Insets(0, 0, 0, 20); // เว้นระยะห่างจากปุ่ม 20px
        rightPanel.add(priceLabel, gbc);

        // 2. ส่วนปุ่มกด
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setBackground(Color.WHITE);

        JButton editBtn = createMiniButton("แก้ไข", new Color(241, 196, 15));
        editBtn.addActionListener(e -> switchToEditor(type, index));

        JButton delBtn = createMiniButton("ลบ", new Color(231, 76, 60));
        delBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "ต้องการลบ '" + type.getTypeName() + "' ใช่หรือไม่?", "ยืนยันการลบ", JOptionPane.YES_NO_OPTION);
            if(confirm == JOptionPane.YES_OPTION) {
                UserTypeManager.removeType(index);
                switchToList();
            }
        });

        btns.add(editBtn);
        btns.add(delBtn);
        
        gbc.gridx = 1; // คอลัมน์สอง
        gbc.insets = new Insets(0, 0, 0, 0); // ไม่ต้องเว้นขวาแล้ว
        rightPanel.add(btns, gbc);

        // นำซ้ายและขวามาประกอบกัน
        card.add(info, BorderLayout.WEST);
        card.add(rightPanel, BorderLayout.EAST);

        return card;
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Tahoma", Font.BOLD, 16));
        return l;
    }

    private JTextField createStyledField(String text) {
        JTextField tf = new JTextField(text);
        tf.setFont(new Font("Tahoma", Font.PLAIN, 14));
        tf.setBackground(new Color(230, 230, 230));
        tf.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        return tf;
    }

    private JButton createMiniButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Tahoma", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.BLACK);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        return btn;
    }
}