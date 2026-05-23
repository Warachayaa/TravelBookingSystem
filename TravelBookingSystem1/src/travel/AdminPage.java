package travel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map; // เพิ่ม Import
import javax.swing.Timer;
import java.time.LocalDateTime;
import java.net.URL;

public class AdminPage extends JFrame {

    private final String loggedInUsername;
    private JLabel timeLabel;
    private LocalDate selectedDate = LocalDate.now();
    private YearMonth currentYearMonth = YearMonth.now();
    private JPanel calendarGrid;
    private JLabel monthYearLabel;
    
    private TripService tripService = new TripService();

    public AdminPage(JFrame parentFrame, String username) {
        this.loggedInUsername = username;
        setTitle("Trip TH - แผงควบคุมผู้ดูแลระบบ");
        setSize(1400, 850);
        setLocationRelativeTo(parentFrame);

        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        // Sidebar
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        // Main Content
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(230, 230, 250));
        
        JPanel headerPanel = createHeaderPanel(username);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel dashboard = createDashboardContent();
        JScrollPane scrollPane = new JScrollPane(dashboard);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleLogout();
            }
        });

        setVisible(true);
    }

    private JPanel createSidebar() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(200, 200, 240));
        panel.setPreferredSize(new Dimension(180, 800));
        
        JPanel logoPanel = new JPanel();
        logoPanel.setBackground(new Color(100, 100, 200));
        logoPanel.setMaximumSize(new Dimension(180, 80));
        logoPanel.setPreferredSize(new Dimension(180, 80));
        
        String logoPath = "/travel/images/Logo.png";
        URL imgURL = getClass().getResource(logoPath);
        
        if (imgURL != null) {
            try {
                ImageIcon logoIcon = new ImageIcon(imgURL);
                Image scaledLogo = logoIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
                JLabel logoLabel = new JLabel(new ImageIcon(scaledLogo));
                logoPanel.add(logoLabel);
            } catch (Exception e) {
                JLabel logo = new JLabel("Trip");
                logo.setFont(new Font("Tahoma", Font.BOLD, 24));
                logo.setForeground(Color.WHITE);
                logoPanel.add(logo);
            }
        } else {
            JLabel logo = new JLabel("Trip");
            logo.setFont(new Font("Tahoma", Font.BOLD, 24));
            logo.setForeground(Color.WHITE);
            logoPanel.add(logo);
        }
        
        panel.add(logoPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        String[] menuItems = {"Dashboard", "แพ็กเกจกิจกรรม", "ทัวร์ท่องเที่ยว", "โรงแรม", "จัดการการจอง", "จัดการประเภทผู้ใช้"};
        for (int i = 0; i < menuItems.length; i++) {
            JButton btn = createSidebarButton(menuItems[i], menuItems[i].equals("Dashboard"));

            if (menuItems[i].equals("จัดการการจอง")) {
                btn.addActionListener(e -> {
                    this.setVisible(false);
                    new ManageBookingPage(this).setVisible(true);
                });
            }
            else if (menuItems[i].equals("แพ็กเกจกิจกรรม")) {
                btn.addActionListener(e -> {
                    this.setVisible(false);
                    new ManageTripPage(this, tripService).setVisible(true);
                });
            }
            else if (menuItems[i].equals("ทัวร์ท่องเที่ยว")) {
                btn.addActionListener(e -> {
                    this.setVisible(false);
                    new AdminTravelPage(this, loggedInUsername).setVisible(true);
                });
            }
            else if (menuItems[i].equals("โรงแรม")) {
                btn.addActionListener(e -> {
                    this.setVisible(false);
                    new ManageHotelPage(this).setVisible(true);
                });
            }
            else if (menuItems[i].equals("จัดการประเภทผู้ใช้")) {
                btn.addActionListener(e -> {
                    new ManageUserType(this).setVisible(true); 
                });
            }
            
            panel.add(btn);
            panel.add(Box.createRigidArea(new Dimension(0, 5)));
        }
        
        panel.add(Box.createVerticalGlue());

        JButton logoutButton = createSidebarButton("ออกจากระบบ", false);
        logoutButton.setForeground(new Color(150, 50, 50));
        logoutButton.addActionListener(e -> handleLogout());
        panel.add(logoutButton);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        return panel;
    }
    
    private JButton createSidebarButton(String text, boolean selected) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(170, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        if (selected) {
            btn.setBackground(Color.WHITE);
            btn.setForeground(new Color(50, 50, 150));
        } else {
            btn.setBackground(new Color(200, 200, 240));
            btn.setForeground(new Color(60, 60, 100));
        }
        
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMargin(new Insets(8, 20, 8, 8));
        btn.setFont(new Font("Tahoma", Font.PLAIN, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return btn;
    }

    private JPanel createHeaderPanel(String username) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));
        panel.setBackground(new Color(230, 230, 250));

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Tahoma", Font.BOLD, 32));
        title.setForeground(new Color(40, 40, 80));
        panel.add(title, BorderLayout.WEST);

        return panel;
    }

    private JPanel createDashboardContent() {
        JPanel dashboard = new JPanel(new GridBagLayout());
        dashboard.setBackground(new Color(230, 230, 250));
        dashboard.setBorder(new EmptyBorder(20, 30, 30, 30));
      
        // ⭐ ส่วนที่แก้ไข: ดึงข้อมูลแบบ Dynamic Map เพื่อรองรับทุกประเภทผู้ใช้
        Map<String, Integer> passengerStats = tripService.getAllPassengerTypeCounts();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 0.25;
        gbc.gridy = 0;

        int packageCount = tripService.getBookingCountByKeyword("แพ็คเกจ");   
        int tourCount = tripService.getBookingCountByKeyword("ทัวร์"); 
        int successCount = tripService.getBookingStatusCount("Success");
        int cancelCount = tripService.getBookingStatusCount("ยกเลิกสำเร็จ");
        int pendingCount = 0; 

        gbc.gridx = 0;
        dashboard.add(createStatCard("จองแพ็คเกจ", String.valueOf(packageCount), "รายการ", "ข้อมูลจากประวัติการจอง", new Color(150, 150, 255)), gbc);
        
        gbc.gridx = 1;
        dashboard.add(createStatCard("จองทริปทัวร์", String.valueOf(tourCount), "รายการ", "ข้อมูลจากประวัติการจอง", new Color(100, 180, 255)), gbc);

        gbc.gridx = 2;
        dashboard.add(createStatCard("จองสำเร็จรวม", String.valueOf(successCount), "รายการ", "สถานะ Success", new Color(100, 220, 180)), gbc);

        gbc.weighty = 0.75;
        gbc.gridy = 1;
        
        gbc.gridx = 0;
        dashboard.add(createCalendarPanel(), gbc);
        
        gbc.gridx = 1;
        dashboard.add(createPieChartPanel(successCount, pendingCount, cancelCount), gbc);
        
        gbc.gridx = 2;
        // ⭐ ส่ง Map ข้อมูลผู้เดินทางเข้าไปในเมธอดกราฟแท่ง
        dashboard.add(createBarChartPanel(passengerStats), gbc);
        return dashboard;
    }

    private JPanel createPieChartPanel(int success, int pending, int cancel) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel("สัดส่วนสถานะการจองจริง");
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel chartPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int total = success + pending + cancel;
                if (total == 0) total = 1; 

                int size = Math.min(getWidth(), getHeight()) - 60;
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;
                
                int angleSuccess = (int) ((double) success / total * 360);
                int anglePending = (int) ((double) pending / total * 360);
                int angleCancel = 360 - angleSuccess - anglePending;

                g2d.setColor(new Color(100, 200, 100)); 
                g2d.fillArc(x, y, size, size, 90, -angleSuccess); 
                
                g2d.setColor(new Color(100, 150, 255)); 
                g2d.fillArc(x, y, size, size, 90 - angleSuccess, -anglePending); 
                
                g2d.setColor(new Color(255, 150, 100)); 
                g2d.fillArc(x, y, size, size, 90 - angleSuccess - anglePending, -angleCancel); 
                
                g2d.setColor(Color.WHITE);
                g2d.fillOval(x + size/4, y + size/4, size/2, size/2);
            }
        };
        chartPanel.setBackground(Color.WHITE);
        panel.add(chartPanel, BorderLayout.CENTER);

        JPanel legendPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        legendPanel.setBackground(Color.WHITE);
        legendPanel.add(createLegendItem("สำเร็จ", success + " รายการ", new Color(100, 200, 100)));
        legendPanel.add(createLegendItem("ยกเลิก", cancel + " รายการ", new Color(255, 150, 100)));
        panel.add(legendPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createStatCard(String title, String value, String unit, String subtitle, Color color) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, color,
                    getWidth(), getHeight(), color.brighter()
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };
        
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(new EmptyBorder(25, 25, 25, 25));
        card.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Tahoma", Font.PLAIN, 14));
        titleLabel.setForeground(Color.WHITE);
        card.add(titleLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Tahoma", Font.BOLD, 48));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel unitLabel = new JLabel(unit);
        unitLabel.setFont(new Font("Tahoma", Font.PLAIN, 12));
        unitLabel.setForeground(new Color(255, 255, 255, 200));
        unitLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        leftPanel.add(valueLabel);
        leftPanel.add(unitLabel);
        centerPanel.add(leftPanel, BorderLayout.WEST);
        
        JLabel waveLabel = new JLabel("");
        centerPanel.add(waveLabel, BorderLayout.EAST);
        
        card.add(centerPanel, BorderLayout.CENTER);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Tahoma", Font.PLAIN, 11));
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));
        card.add(subtitleLabel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createCalendarPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        
        monthYearLabel = new JLabel();
        monthYearLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        monthYearLabel.setHorizontalAlignment(SwingConstants.CENTER);
        updateMonthYearLabel();
        
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        navPanel.setBackground(Color.WHITE);
        
        JButton prevButton = new JButton("<");
        prevButton.setFont(new Font("Arial", Font.PLAIN, 12));
        prevButton.setFocusPainted(false);
        prevButton.setBorderPainted(false);
        prevButton.setBackground(Color.WHITE);
        prevButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        prevButton.addActionListener(e -> {
            currentYearMonth = currentYearMonth.minusMonths(1);
            updateCalendar();
        });
        
        JButton nextButton = new JButton(">");
        nextButton.setFont(new Font("Arial", Font.PLAIN, 12));
        nextButton.setFocusPainted(false);
        nextButton.setBorderPainted(false);
        nextButton.setBackground(Color.WHITE);
        nextButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        nextButton.addActionListener(e -> {
            currentYearMonth = currentYearMonth.plusMonths(1);
            updateCalendar();
        });
        
        navPanel.add(prevButton);
        navPanel.add(monthYearLabel);
        navPanel.add(nextButton);
        
        headerPanel.add(navPanel, BorderLayout.CENTER);
        
        timeLabel = new JLabel();
        timeLabel.setFont(new Font("Tahoma", Font.PLAIN, 12));
        timeLabel.setForeground(Color.GRAY);
        updateTime();
        headerPanel.add(timeLabel, BorderLayout.EAST);
        
        Timer timer = new Timer(1000, e -> updateTime());
        timer.start();
        
        panel.add(headerPanel, BorderLayout.NORTH);

        calendarGrid = new JPanel(new GridLayout(7, 7, 5, 5));
        calendarGrid.setBackground(Color.WHITE);
        
        updateCalendar();
        
        panel.add(calendarGrid, BorderLayout.CENTER);

        return panel;
    }

    private void updateMonthYearLabel() {
        String monthName = currentYearMonth.getMonth().getDisplayName(
            java.time.format.TextStyle.FULL, 
            new Locale("th", "TH")
        );
        int buddhistYear = currentYearMonth.getYear() + 543;
        monthYearLabel.setText(monthName + " " + buddhistYear);
    }

    private void updateCalendar() {
        calendarGrid.removeAll();
        updateMonthYearLabel();
        
        String[] days = {"อา", "จ", "อ", "พ", "พฤ", "ศ", "ส"};
        for (String day : days) {
            JLabel dayLabel = new JLabel(day, SwingConstants.CENTER);
            dayLabel.setFont(new Font("Tahoma", Font.BOLD, 11));
            dayLabel.setForeground(Color.GRAY);
            calendarGrid.add(dayLabel);
        }
        
        LocalDate firstDay = currentYearMonth.atDay(1);
        int firstDayOfWeek = firstDay.getDayOfWeek().getValue() % 7;
        
        for (int i = 0; i < firstDayOfWeek; i++) {
            calendarGrid.add(new JLabel(""));
        }
        
        LocalDate today = LocalDate.now();
        for (int day = 1; day <= currentYearMonth.lengthOfMonth(); day++) {
            final int dayOfMonth = day;
            JButton dateButton = new JButton(String.valueOf(day));
            dateButton.setFont(new Font("Tahoma", Font.PLAIN, 13));
            dateButton.setFocusPainted(false);
            dateButton.setBorderPainted(false);
            dateButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            LocalDate buttonDate = LocalDate.of(currentYearMonth.getYear(), currentYearMonth.getMonth(), day);
            
            if (buttonDate.equals(today)) {
                dateButton.setOpaque(true);
                dateButton.setBackground(new Color(100, 150, 255));
                dateButton.setForeground(Color.WHITE);
            } else {
                dateButton.setOpaque(false);
                dateButton.setBackground(Color.WHITE);
                dateButton.setForeground(Color.BLACK);
            }
            
            dateButton.addActionListener(e -> {
                selectedDate = LocalDate.of(currentYearMonth.getYear(), currentYearMonth.getMonth(), dayOfMonth);
                showDateInfo(selectedDate);
            });
            
            calendarGrid.add(dateButton);
        }
        
        calendarGrid.revalidate();
        calendarGrid.repaint();
    }

    private void showDateInfo(LocalDate date) {
        DateTimeFormatter csvFormatter = DateTimeFormatter.ofPattern("d/M/yyyy");
        String searchDate = date.format(csvFormatter);
        String info = tripService.getDailyBookingSummary(searchDate);
        DateTimeFormatter titleFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", new Locale("th", "TH"));
        String titleDate = date.format(titleFormatter);

        JTextArea textArea = new JTextArea(info);
        textArea.setEditable(false);
        textArea.setFont(new Font("Tahoma", Font.PLAIN, 14));
        textArea.setWrapStyleWord(true);
        textArea.setLineWrap(true);
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        
        JOptionPane.showMessageDialog(this, scrollPane, "ข้อมูลการจองวันที่ " + titleDate, JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateTime() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        if (timeLabel != null) timeLabel.setText(now.format(formatter));
    }

    private JPanel createLegendItem(String label, String value, Color color) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        item.setBackground(Color.WHITE);
        
        JPanel colorBox = new JPanel();
        colorBox.setPreferredSize(new Dimension(12, 12));
        colorBox.setBackground(color);
        item.add(colorBox);
        
        JLabel textLabel = new JLabel(value + " " + label);
        textLabel.setFont(new Font("Tahoma", Font.PLAIN, 12));
        item.add(textLabel);
        
        return item;
    }

    // ⭐ ส่วนที่แก้ไขใหม่: วาดกราฟแท่งแบบ Loop จาก Map
    private JPanel createBarChartPanel(Map<String, Integer> dataMap) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("สถิติประเภทผู้เดินทาง (เรียงลำดับมาก-น้อย)");
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel chartPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                // เปิดโหมดวาดภาพคมชัด
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                if (dataMap == null || dataMap.isEmpty()) {
                    g2d.drawString("ไม่มีข้อมูลสำหรับแสดงผล", getWidth()/2 - 70, getHeight()/2);
                    return;
                }

                // --- 1. กรองข้อมูลและเรียงลำดับ ---
                java.util.List<Map.Entry<String, Integer>> filteredList = new java.util.ArrayList<>();
                // รายการคำที่ห้ามโชว์บนกราฟ
                java.util.List<String> banList = java.util.Arrays.asList("AddOns", "ราคารวม", "Total", "ราคา", "booking");
                
                for (Map.Entry<String, Integer> entry : dataMap.entrySet()) {
                    String key = entry.getKey().trim();
                    // กรอง: ไม่ใช่คำต้องห้าม, ไม่ใช่เวลา (ไม่มี :), ไม่ใช่ตัวเลขล้วน
                    if (!banList.contains(key) && !key.contains(":") && !key.matches("\\d+")) {
                        filteredList.add(entry);
                    }
                }

                // ⭐ เรียงลำดับจากมากไปน้อย (Descending Order)
                filteredList.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

                if (filteredList.isEmpty()) {
                    g2d.drawString("ไม่มีข้อมูลที่ผ่านการกรอง", getWidth()/2 - 70, getHeight()/2);
                    return;
                }

                // --- 2. คำนวณขนาด (Dynamic Scaling) ---
                int n = filteredList.size();
                int chartWidth = getWidth() - 100; // เผื่อระยะขอบซ้ายขวา
                int barWidth = Math.min(60, chartWidth / (n + (n / 2)));
                if (barWidth < 25) barWidth = 25; 

                int spacing = barWidth / 2;
                int totalUsedWidth = (n * barWidth) + ((n - 1) * spacing);
                int startX = (getWidth() - totalUsedWidth) / 2;
                
                // ขยับ baseY ขึ้นสูงกว่าเดิมเพื่อให้มีพื้นที่วาดชื่อเอียงได้เต็มๆ
                int baseY = getHeight() - 110; 
                int maxBarArea = getHeight() - 190;
                
                // ค่าสูงสุดเพื่อใช้ทำอัตราส่วนความสูง
                int maxValue = filteredList.get(0).getValue();
                if (maxValue == 0) maxValue = 1;

                // --- 3. เริ่มวาดแต่ละแท่ง ---
                Color[] colors = {
                    new Color(100, 150, 255), // ฟ้า
                    new Color(255, 130, 130), // ชมพู
                    new Color(120, 200, 120), // เขียว
                    new Color(255, 180, 80),  // ส้ม
                    new Color(180, 130, 255)  // ม่วง
                };

                for (int i = 0; i < n; i++) {
                    String label = filteredList.get(i).getKey();
                    int value = filteredList.get(i).getValue();
                    int x = startX + (i * (barWidth + spacing));
                    int barHeight = (int) ((double) value / maxValue * maxBarArea);

                    // วาดแท่งกราฟ (ใส่ขอบมน)
                    g2d.setColor(colors[i % colors.length]);
                    g2d.fillRoundRect(x, baseY - barHeight, barWidth, barHeight, 10, 10);
                    
                    // วาดตัวเลขบอกจำนวน (บนหัวแท่ง)
                    g2d.setColor(Color.BLACK);
                    g2d.setFont(new Font("Tahoma", Font.BOLD, 14));
                    String valStr = String.valueOf(value);
                    int valWidth = g2d.getFontMetrics().stringWidth(valStr);
                    g2d.drawString(valStr, x + (barWidth - valWidth) / 2, baseY - barHeight - 10);
                    
                    // วาดชื่อประเภท (เอียง 45 องศาเพื่อให้อ่านได้ครบ ไม่ขาดหาย)
                    g2d.setFont(new Font("Tahoma", Font.PLAIN, 12));
                    java.awt.geom.AffineTransform oldTransform = g2d.getTransform();
                    
                    // ย้ายจุดไปที่จุดเริ่มวาดข้อความ แล้วหมุน 45 องศา
                    g2d.translate(x + (barWidth / 2), baseY + 15);
                    g2d.rotate(Math.toRadians(45));
                    
                    g2d.drawString(label, 0, 0); // วาดชื่อเต็ม
                    
                    g2d.setTransform(oldTransform); // คืนค่าแกนวาดปกติ
                }
                
                // วาดเส้นฐานสีเทาอ่อน
                g2d.setColor(new Color(220, 220, 220));
                g2d.drawLine(startX - 20, baseY, startX + totalUsedWidth + 20, baseY);
            }
        };
        chartPanel.setBackground(Color.WHITE);
        panel.add(chartPanel, BorderLayout.CENTER);
        return panel;
    }
    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "คุณต้องการออกจากระบบหรือไม่?",
            "ยืนยันการออกจากระบบ",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginSystem());
        }
    }
}