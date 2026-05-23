package travel;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.text.DecimalFormat; 
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
// ⭐ Import ที่จำเป็นสำหรับ Rounded Border
import javax.swing.border.Border;
import java.awt.geom.RoundRectangle2D;
import java.awt.RenderingHints;
// ⭐⭐⭐

// สมมติว่าคลาส Booking อยู่ใน package travel และมีเมธอด saveBookingToHistory(double finalTotal)
// สมมติว่าคลาส DetailItemData อยู่ใน package travel

public class PaymentPage extends JFrame {

    private boolean isThai; 
    // ⭐ จุดที่ 1: เปลี่ยนจาก JFrame previousPage เป็น Booking bookingSource
    private final Booking bookingSource; // เก็บ Reference ไปยังหน้า Booking
    private final double finalTotal; 
    private final String bookingId;
    private final String CURRENCY_UNIT = ".-"; 
    
    private final String[][] bookingItems;
    
    private JLabel langLabel;
    private JLabel titleLabel;
    private JLabel summaryLabel;
    private JButton payButton;
    private JPanel paymentOptionsPanel; 
    
    private JPanel detailContainerPanel; 
    private static final String BANK_TRANSFER = "BankTransfer";
    private static final String CREDIT_CARD = "CreditCard";

    // Constants for modern UI colors
    private static final Color PRIMARY_BLUE = new Color(66, 139, 202);
    private static final Color BG_LIGHT = new Color(245, 245, 245);
    // ⭐ สีม่วงอ่อนสำหรับ Header
    private static final Color PURPLE_BG_LIGHT = new Color(230, 230, 255); 
    private static final Color HOVER_COLOR = new Color(230, 230, 255);
    private static final Color DETAIL_BG_COLOR = Color.WHITE; 
    private static final int BORDER_RADIUS = 8; 

    // ⭐ จุดที่ 2: เปลี่ยน Parameter ตัวแรกจาก JFrame เป็น Booking
    public PaymentPage(Booking bookingSource, double finalTotal, String bookingId, boolean isThai, String[][] bookingItems) {
        this.bookingSource = bookingSource; // เก็บ Reference ของหน้า Booking
        this.finalTotal = finalTotal;
        this.bookingId = bookingId;
        this.isThai = isThai;
        this.bookingItems = bookingItems;

        setSize(800, 750); 
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_LIGHT); 

        // --- Top Header ---
        JPanel topHeader = createTopHeader();
        mainPanel.add(topHeader, BorderLayout.NORTH);

        // --- Center Panel ---
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(40, 100, 40, 100)); 
        
        JPanel contentWrapper = new JPanel();
        contentWrapper.setLayout(new BoxLayout(contentWrapper, BoxLayout.Y_AXIS));
        contentWrapper.setOpaque(false);
        
        // --- 1. Header (ปุ่มย้อนกลับ + หัวข้อ + ID) ---
        JPanel header = createMainHeader();
        contentWrapper.add(header);
        contentWrapper.add(Box.createVerticalStrut(40)); 
        
        // --- 2. Payment Options Panel ---
        paymentOptionsPanel = new JPanel(); 
        paymentOptionsPanel.setLayout(new BoxLayout(paymentOptionsPanel, BoxLayout.Y_AXIS));
        paymentOptionsPanel.setBackground(Color.WHITE);
        paymentOptionsPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1)); 
        paymentOptionsPanel.setMaximumSize(new Dimension(600, 200));
        contentWrapper.add(paymentOptionsPanel);
        
        // ⭐ เพิ่ม Detail Container
        detailContainerPanel = new JPanel(new CardLayout());
        detailContainerPanel.setOpaque(false);
        detailContainerPanel.setMaximumSize(new Dimension(600, 450)); 
        contentWrapper.add(Box.createVerticalStrut(20));
        contentWrapper.add(detailContainerPanel);
        
        // --- 3. Summary & Button ---
        JPanel summaryAndButtonWrapper = createSummaryAndButtonWrapper();
        contentWrapper.add(summaryAndButtonWrapper);
        contentWrapper.add(Box.createVerticalGlue()); 

        centerPanel.add(contentWrapper, BorderLayout.NORTH);
        
        JScrollPane scrollPane = new JScrollPane(centerPanel); 
        scrollPane.setBorder(null);

        mainPanel.add(scrollPane, BorderLayout.CENTER); 
        
        add(mainPanel);
        
        // ⭐ โหลดรายละเอียดการชำระเงินเริ่มต้น
        loadPaymentDetails(); 
        
        updateLanguage(); 
        setVisible(true);
    }
    
    // --- TOP HEADER: Logo + Lang Button ---
    private JPanel createTopHeader() {
        // ... (โค้ดเดิม) ...
        JPanel topHeader = new JPanel(new BorderLayout());
        // ⭐⭐⭐ แก้ไขสีพื้นหลังให้เป็นสีม่วงอ่อน (PURPLE_BG_LIGHT) ⭐⭐⭐
        topHeader.setBackground(PURPLE_BG_LIGHT); 
        topHeader.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        JLabel logoLabel = new JLabel("Trip");
        logoLabel.setFont(new Font("Arial", Font.BOLD, 24));
        logoLabel.setForeground(PRIMARY_BLUE);
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        // ⭐ แก้ไขสีพื้นหลังให้เป็นสีม่วงอ่อน
        logoPanel.setBackground(PURPLE_BG_LIGHT); 
        logoPanel.add(logoLabel);
        
        langLabel = new JLabel(); 
        langLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
        langLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // ⭐⭐⭐ จุดแก้ไขเพื่อทำปุ่มโค้งมน (อ้างอิงจาก Booking.java) ⭐⭐⭐
        langLabel.setOpaque(true);
        langLabel.setBackground(Color.WHITE); 
        langLabel.setForeground(Color.BLACK); // ใช้สีดำเพื่อเน้นตัวอักษร
        
        Border innerPadding = new EmptyBorder(5, 15, 5, 15); 
        Border roundedLine = new RoundedBorder(20, new Color(150, 150, 150)); // ใช้สีเทาอ่อนสำหรับเส้นขอบ

        langLabel.setBorder(BorderFactory.createCompoundBorder(
            roundedLine, 
            innerPadding 
        ));
        
        // ไม่ต้อง setPreferredSize เพราะจะทำให้มีขอบขาวใหญ่เกินไป
        langLabel.setHorizontalAlignment(SwingConstants.CENTER);
        // ⭐⭐⭐ สิ้นสุดจุดแก้ไข ⭐⭐⭐
        
        langLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                PaymentPage.this.isThai = !PaymentPage.this.isThai; 
                updateLanguage();
            }
        });
        
        topHeader.add(logoPanel, BorderLayout.WEST);
        
        // ห่อหุ้ม langLabel ใน JPanel ที่มี FlowLayout และ Background เดียวกัน
        JPanel langWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        // ⭐ แก้ไขสีพื้นหลังให้เป็นสีม่วงอ่อน
        langWrapper.setBackground(PURPLE_BG_LIGHT); 
        langWrapper.add(langLabel);
        
        topHeader.add(langWrapper, BorderLayout.EAST);
        return topHeader;
    }

    // --- Inner Class สำหรับ Rounded Border (คัดลอก/ปรับปรุงจาก Booking.java) ---
    private static class RoundedBorder implements Border {

        private int radius;
        private Color color;

        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        public Insets getBorderInsets(Component c) {
            // ปรับ Insets ให้มีระยะห่างรอบด้านเพียงพอสำหรับวาดเส้นขอบ
            return new Insets(1, 1, 1, 1); 
        }

        public boolean isBorderOpaque() {
            return true;
        }

        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            g2.setColor(color); 
            
            // วาดเส้นขอบโค้งมน 
            g2.draw(new RoundRectangle2D.Float(x, y, width - 1, height - 1, radius, radius));
            
            g2.dispose();
        }
    }
    // ⭐⭐⭐ สิ้นสุด Inner Class Rounded Border ⭐⭐⭐
    
    // --- Main Header: Back Button + Title + ID ---
    private JPanel createMainHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 0)); 
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(600, 40)); 
        
        JButton backButton = createBackButton();
        
        titleLabel = new JLabel(); 
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 24));
        
        JLabel idLabel = new JLabel("#" + bookingId);
        idLabel.setFont(new Font("Tahoma", Font.PLAIN, 18));
        
        JPanel titleArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        titleArea.setOpaque(false);
        titleArea.add(backButton);
        titleArea.add(titleLabel);

        header.add(titleArea, BorderLayout.WEST);
        header.add(idLabel, BorderLayout.EAST);
        return header;
    }

    // --- เมธอด: สร้างปุ่มย้อนกลับ ---
    private JButton createBackButton() {
        JButton backButton = new JButton("<"); 
        backButton.setFont(new Font("Arial", Font.BOLD, 16));
        backButton.setPreferredSize(new Dimension(30, 30));
        
        backButton.setBackground(Color.WHITE); 
        backButton.setForeground(PRIMARY_BLUE);
        backButton.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        backButton.setFocusPainted(false);
        
        backButton.addActionListener(e -> {
            // ใช้ bookingSource ในการกลับไปหน้า Booking
            bookingSource.setVisible(true); 
            dispose();
        });
        
        return backButton;
    }
    
    // --- Summary & Button Wrapper ---
    private JPanel createSummaryAndButtonWrapper() {
        // ... (โค้ดเดิม) ...
        JPanel summaryAndButtonWrapper = new JPanel(new BorderLayout());
        summaryAndButtonWrapper.setOpaque(false);
        summaryAndButtonWrapper.setBorder(new EmptyBorder(50, 0, 0, 0));
        
        JPanel summaryPanel = createSummaryPanel(); 
        summaryPanel.setOpaque(false);
        summaryPanel.setPreferredSize(new Dimension(300, 50)); 
        
        payButton = createPayButton(); 
        
        JPanel buttonHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonHolder.setOpaque(false);
        buttonHolder.add(payButton);
        
        summaryAndButtonWrapper.add(summaryPanel, BorderLayout.WEST); 
        summaryAndButtonWrapper.add(buttonHolder, BorderLayout.EAST); 
        
        return summaryAndButtonWrapper;
    }

    private List<DetailItemData> convertItemsToDetailData() {
        // ... (โค้ดเดิม) ...
        List<DetailItemData> dataList = new ArrayList<>();
        if (bookingItems == null) return dataList;

        for (String[] item : bookingItems) {
            if (item.length < 3) continue;
            
            String[] descs = item[0].split("/");
            String descTH = descs[0];
            String descEN = descs.length > 1 ? descs[1] : descs[0];
            
            String amountText = item[1];
            
            double price = 0.0;
            try {
                // ลบคอมม่าออกก่อนแปลงเป็น Double
                price = Double.parseDouble(item[2].replace(",", "")); 
            } catch (NumberFormatException e) {
                System.err.println("Error parsing price: " + item[2]);
            }
            
            dataList.add(new DetailItemData(descTH, descEN, amountText, price)); 
        }
        return dataList;
    }

    private void loadPaymentDetails() {
        // ... (โค้ดเดิม) ...
        detailContainerPanel.add(createBankTransferPanel(), BANK_TRANSFER);
        detailContainerPanel.add(createCreditCardPanel(), CREDIT_CARD);
        showPaymentDetail(BANK_TRANSFER); 
    }
    
    private void showPaymentDetail(String key) {
        // ... (โค้ดเดิม) ...
        CardLayout cl = (CardLayout)(detailContainerPanel.getLayout());
        cl.show(detailContainerPanel, key);
    }

    private void updateLanguage() {
        // ... (โค้ดเดิม) ...
        setTitle(isThai ? "เลือกวิธีชำระเงิน" : "Select Payment Method");
        
        // ⭐ แก้ไขให้ถูกต้องตามสถานะภาษา
        langLabel.setText(isThai ? "TH | EN" : "EN | TH");
        
        titleLabel.setText(isThai ? "เลือกวิธีชำระเงิน" : "Select Payment Method");
        summaryLabel.setText(isThai ? "สรุปรายการ" : "Summary"); 

        payButton.setText(isThai ? "ชำระเงิน" : "Pay Now");
        
        paymentOptionsPanel.removeAll(); 
        
        ButtonGroup paymentGroup = new ButtonGroup();
        
        JPanel bankTransfer = createPaymentOption(isThai ? "โอนผ่านธนาคาร" : "Bank Transfer", 
                                                "[ธนาคาร]", paymentGroup, true, BANK_TRANSFER);
        JPanel creditCard = createPaymentOption(isThai ? "บัตรเครดิต/เดบิต" : "Credit/Debit Card", 
                                                "[VISA/Mastercard]", paymentGroup, false, CREDIT_CARD);

        paymentOptionsPanel.add(bankTransfer);
        paymentOptionsPanel.add(creditCard);
        
        showPaymentDetail(BANK_TRANSFER);
        
        paymentOptionsPanel.revalidate();
        paymentOptionsPanel.repaint();
    }

    private JPanel createSummaryPanel() {
        // ... (โค้ดเดิม) ...
        JPanel summaryPanel = new JPanel(new BorderLayout());
        summaryPanel.setMaximumSize(new Dimension(400, 30));
        summaryPanel.setOpaque(false);
        
        summaryLabel = new JLabel(); 
        summaryLabel.setFont(new Font("Tahoma", Font.PLAIN, 16));
        
        DecimalFormat df = new DecimalFormat("#,##0"); 
        JLabel totalLabel = new JLabel(df.format(finalTotal) + CURRENCY_UNIT);
        totalLabel.setFont(new Font("Tahoma", Font.BOLD, 18));
        totalLabel.setForeground(new Color(210, 0, 0)); 
        
        summaryPanel.add(summaryLabel, BorderLayout.WEST);
        summaryPanel.add(totalLabel, BorderLayout.EAST);
        
        return summaryPanel;
    }
    
    private JButton createPayButton() {
        // ... (โค้ดเดิมสำหรับการสร้างปุ่ม) ...
        JButton payButton = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), BORDER_RADIUS, BORDER_RADIUS);
                super.paintComponent(g);
                g2.dispose();
            }
            @Override
            protected void paintBorder(Graphics g) {
                // Do not paint default border
            }
        }; 
        
        payButton.setBackground(PRIMARY_BLUE); 
        payButton.setForeground(Color.WHITE);
        payButton.setFont(new Font("Tahoma", Font.BOLD, 16));
        payButton.setPreferredSize(new Dimension(150, 40)); 
        payButton.setContentAreaFilled(false); 

        // ⭐ จุดที่ 3: แก้ไข ActionListener เพื่อเรียก saveBookingToHistory
        payButton.addActionListener(e -> {
            String message = this.isThai ? "กำลังดำเนินการชำระเงิน...\n(โปรดรอสักครู่)" : "Processing payment...\n(Please wait)";
            String title = this.isThai ? "ชำระเงิน" : "Payment";
            
            // 1. แสดงกล่องข้อความจำลองการประมวลผล
            JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
            
            // 2. ⭐ บันทึกประวัติการจองจริง (เรียกเมธอดจาก Booking object)
            //    ถ้าสำเร็จ เมธอด saveBookingToHistory จะแสดง Success Dialog
            this.bookingSource.saveBookingToHistory(this.finalTotal); 
            
            // 3. แปลงข้อมูลและเรียก ConfirmationPage
            List<DetailItemData> dataToSend = convertItemsToDetailData();
            
            // 4. สร้างหน้ายืนยัน (ส่ง bookingSource กลับไปเพื่อกลับหน้าหลัก)
            // Note: ต้องมั่นใจว่า ConfirmationPage รับ Booking เป็น Parameter ตัวแรกได้
            new ConfirmationPage(this.bookingSource, this.bookingId, this.finalTotal, this.isThai, dataToSend);
            
            dispose(); // ปิด PaymentPage
        });
        
        return payButton;
    }

    private JPanel createPaymentOption(String labelText, String iconText, ButtonGroup group, boolean isSelected, String detailKey) {
        // ... (โค้ดเดิม) ...
        JPanel panel = new JPanel(new BorderLayout(10, 10)); 
        panel.setMaximumSize(new Dimension(600, 60)); 
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(10, 15, 10, 15),
            BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY.brighter())
        )); 
        panel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel leftContent = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftContent.setBackground(Color.WHITE);
        
        JRadioButton radio = new JRadioButton("");
        radio.setBackground(Color.WHITE);
        radio.setSelected(isSelected);
        group.add(radio);
        
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Tahoma", Font.PLAIN, 16));
        
        leftContent.add(radio);
        leftContent.add(label);

        JPanel rightContent = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightContent.setBackground(Color.WHITE);
        
        JLabel iconLabel = new JLabel(iconText); 
        iconLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
        iconLabel.setForeground(Color.GRAY.darker());
        rightContent.add(iconLabel);
        
        panel.add(leftContent, BorderLayout.WEST);
        panel.add(rightContent, BorderLayout.EAST);
        
        // เพิ่ม MouseListener สำหรับ Hover Effect และการสลับ Detail Panel
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                radio.setSelected(true);
                showPaymentDetail(detailKey); 
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                panel.setBackground(HOVER_COLOR);
                leftContent.setBackground(HOVER_COLOR);
                rightContent.setBackground(HOVER_COLOR);
                radio.setBackground(HOVER_COLOR);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                panel.setBackground(Color.WHITE);
                leftContent.setBackground(Color.WHITE);
                rightContent.setBackground(Color.WHITE);
                radio.setBackground(Color.WHITE);
            }
        });
        
        radio.addActionListener(e -> showPaymentDetail(detailKey)); 

        return panel;
    }
    
    // --------------------------------------------------------------------------
    // เมธอด Panel สำหรับแสดงรายละเอียดการชำระเงิน (Bank Transfer / Credit Card)
    // --------------------------------------------------------------------------
    
    private JPanel createBankTransferPanel() {
        // ... (โค้ดเดิม) ...
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(DETAIL_BG_COLOR); 
        panel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        JLabel header = new JLabel(isThai ? "โอนเงินเข้าบัญชีธนาคาร" : "Bank Transfer Details");
        header.setFont(new Font("Tahoma", Font.BOLD, 18));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(header);
        panel.add(Box.createVerticalStrut(15));
        
        JPanel detailGrid = new JPanel(new GridLayout(3, 2, 10, 5));
        detailGrid.setBackground(DETAIL_BG_COLOR);
        detailGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        addDetailRow(detailGrid, isThai ? "ชื่อธนาคาร:" : "Bank:", "Trip Bank (TB)");
        addDetailRow(detailGrid, isThai ? "ชื่อบัญชี:" : "Account Name:", "Trip (Thailand) Co., Ltd.");
        addDetailRow(detailGrid, isThai ? "เลขที่บัญชี:" : "Account No.:", "123-4-56789-0");

        panel.add(detailGrid);
        panel.add(Box.createVerticalStrut(25));
        
        JLabel qrLabel = new JLabel(isThai ? "สแกนเพื่อชำระเงิน" : "Scan to Pay");
        qrLabel.setFont(new Font("Tahoma", Font.PLAIN, 16));
        qrLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(qrLabel);

        try {
            // โค้ดสำหรับแสดง QR Code
            ImageIcon qrIcon = new ImageIcon(getClass().getResource("/travel/images/Qr Code.png"));
            Image image = qrIcon.getImage();
            Image newimg = image.getScaledInstance(150, 150, java.awt.Image.SCALE_SMOOTH); 
            qrIcon = new ImageIcon(newimg);
            
            JLabel qrImageLabel = new JLabel(qrIcon);
            qrImageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(qrImageLabel);
            
        } catch (Exception e) {
            System.err.println("Error loading QR code image: " + e.getMessage());
            JLabel qrImagePlaceholder = new JLabel("QR CODE (Image Not Found)");
            qrImagePlaceholder.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(qrImagePlaceholder);
        }

        panel.add(Box.createVerticalStrut(10));
        JLabel amountLabel = new JLabel(String.format((isThai ? "ยอดรวม: %s%s" : "Total Amount: %s%s"), new DecimalFormat("#,##0").format(finalTotal), CURRENCY_UNIT));
        amountLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        amountLabel.setForeground(new Color(210, 0, 0));
        amountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(amountLabel);

        return panel;
    }

    private void addDetailRow(JPanel parent, String label, String value) {
        // ... (โค้ดเดิม) ...
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Tahoma", Font.BOLD, 14));
        
        JLabel valueComp = new JLabel(value);
        valueComp.setFont(new Font("Tahoma", Font.PLAIN, 14));
        
        parent.add(labelComp);
        parent.add(valueComp);
    }
    
    private JPanel createCreditCardPanel() {
        // ... (โค้ดเดิม) ...
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(DETAIL_BG_COLOR);
        panel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(DETAIL_BG_COLOR);
        
        JLabel header = new JLabel(isThai ? "กรอกรายละเอียดบัตร" : "Enter Card Details");
        header.setFont(new Font("Tahoma", Font.BOLD, 18));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(header);
        formPanel.add(Box.createVerticalStrut(15));
        
        formPanel.add(createFormField(isThai ? "หมายเลขบัตรเครดิต/เดบิต" : "Card Number", new JTextField(16)));
        formPanel.add(Box.createVerticalStrut(15));
        
        formPanel.add(createFormField(isThai ? "ชื่อบนบัตร" : "Name on Card", new JTextField(20)));
        formPanel.add(Box.createVerticalStrut(15));
        
        JPanel expiryCvvPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0)); 
        expiryCvvPanel.setBackground(DETAIL_BG_COLOR);
        expiryCvvPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel expiryPanel = createFormField(isThai ? "วันหมดอายุ (MM/YY)" : "Expiry Date (MM/YY)", new JTextField(5));
        expiryPanel.setMaximumSize(new Dimension(180, expiryPanel.getPreferredSize().height));
        
        JPanel cvvPanel = createFormField(isThai ? "CVV/CVC" : "CVV/CVC", new JTextField(3));
        cvvPanel.setMaximumSize(new Dimension(150, cvvPanel.getPreferredSize().height));
        
        expiryCvvPanel.add(expiryPanel);
        expiryCvvPanel.add(cvvPanel);

        formPanel.add(expiryCvvPanel);
        formPanel.add(Box.createVerticalGlue());
        
        panel.add(formPanel, BorderLayout.NORTH);

        return panel;
    }
    
    private JPanel createFormField(String labelText, JTextField textField) {
        // ... (โค้ดเดิม) ...
        JPanel fieldPanel = new JPanel();
        fieldPanel.setLayout(new BoxLayout(fieldPanel, BoxLayout.Y_AXIS));
        fieldPanel.setBackground(DETAIL_BG_COLOR);
        fieldPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Tahoma", Font.BOLD, 14)); 
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        textField.setFont(new Font("Tahoma", Font.PLAIN, 16));
        textField.setMaximumSize(new Dimension(500, 35)); 
        textField.setAlignmentX(Component.LEFT_ALIGNMENT);
        textField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(Color.LIGHT_GRAY, 1), 
            BorderFactory.createEmptyBorder(8, 8, 8, 8))); 
        
        fieldPanel.add(label);
        fieldPanel.add(Box.createVerticalStrut(5));
        fieldPanel.add(textField);
        
        return fieldPanel;
    }
}