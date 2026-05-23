package travel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class HistoryPage extends JFrame {
    private final String CSV_FILE = "bookings.csv"; 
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
    private JPanel listPanel;
    private JLabel titleLabel;

    private List<BookingHistory> bookingList = new ArrayList<>();
    private List<BookingHistory> allBookings = new ArrayList<>(); 
    private final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss", Locale.US);
    
    class BookingHistory {
        private final String bookingId;
        private final String packageName;
        private final String details;
        private final double finalTotal;
        private final LocalDateTime dateRecorded;
        private String status;

        public BookingHistory(String bookingId, String packageName, String details, double finalTotal, String dateRecordedStr, String status) {
            this.bookingId = bookingId;
            this.packageName = packageName;
            this.details = details;
            this.finalTotal = finalTotal;
            this.status = (status == null || status.isEmpty()) ? "Success" : status;
            
            LocalDateTime parsedDate = null;
            try {
                if (dateRecordedStr.contains("/256")) {
                    dateRecordedStr = dateRecordedStr.replace("/2568", "/2025");
                }
                parsedDate = LocalDateTime.parse(dateRecordedStr, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                parsedDate = LocalDateTime.now(); 
            }
            this.dateRecorded = parsedDate;
        }

        public String getBookingId() { return bookingId; }
        public String getPackageName() { return packageName; }
        public String getDetails() { return details; }
        public double getFinalTotal() { return finalTotal; }
        public LocalDateTime getDateRecorded() { return dateRecorded; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getDateRecordedDisplay() { return dateRecorded.format(DATE_FORMATTER); }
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
        public RoundedButton(String text) { this(text, 30, 160, 45); }
        public RoundedButton(String text, Color activeColor) { this(text, 30, 160, 45); this.activeColor = activeColor; }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(); int h = getHeight();
            Color defaultColor = activeColor;
            if (btnHistory != null && this == btnHistory && activeColor.getRGB() != Color.WHITE.getRGB()) defaultColor = activeColor;
            Color fillColor = getModel().isRollover() ? new Color(230, 230, 230) : (getModel().isPressed() ? new Color(200, 200, 200) : defaultColor);
            g2.setColor(fillColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, cornerRadius, cornerRadius));
            g2.setColor(new Color(150, 150, 150));
            g2.draw(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, cornerRadius, cornerRadius));
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    public HistoryPage(JFrame parent, String username) {
        this.parent = parent;
        this.username = username;
        try {
            Font thaiFont = new Font("Tahoma", Font.PLAIN, 12);
            UIManager.put("Menu.font", new Font("Tahoma", Font.BOLD, 12));
            UIManager.put("MenuItem.font", thaiFont);
            UIManager.put("Button.font", thaiFont);
            UIManager.put("Label.font", thaiFont);
        } catch (Exception e) {}

        setTitle("Booking History");
        setSize(1000, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Color topPanelColor = new Color(204, 204, 255);
        Color contentBgColor = new Color(230, 230, 255);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(topPanelColor);
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(topPanelColor);
        leftPanel.setPreferredSize(new Dimension(150, 80));
        URL imgURL = getClass().getResource("/travel/images/Logo.png");
        JLabel logoLabel = (imgURL != null) ? new JLabel(new ImageIcon(new ImageIcon(imgURL).getImage().getScaledInstance(-1, 60, Image.SCALE_SMOOTH))) : new JLabel("TRIP TH");
        leftPanel.add(logoLabel);

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        centerPanel.setBackground(topPanelColor);
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        searchRow.setBackground(topPanelColor);
        this.searchField = new JTextField(25);
        searchBtn = new JButton(isThai ? "ค้นหา" : "Search");
        searchRow.add(this.searchField); searchRow.add(searchBtn);

        JPanel menuRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        menuRow.setBackground(topPanelColor);
        btnActivity = new RoundedButton(isThai ? "แพ็กเกจกิจกรรม" : "Activities");
        btnTravel = new RoundedButton(isThai ? "ทัวร์ท่องเที่ยว" : "Travel Tours");
        btnHistory = new RoundedButton(isThai ? "ประวัติการจอง" : "Booking History", new Color(220, 220, 220)); 
        menuRow.add(btnActivity); menuRow.add(btnTravel); menuRow.add(btnHistory);
        centerPanel.add(searchRow); centerPanel.add(menuRow);

        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(topPanelColor);
        langBtn = new RoundedButton("TH | EN", 20, 100, 30);
        langBtn.addActionListener(e -> { isThai = !isThai; updateLanguage(); });
        rightPanel.add(langBtn);

        topPanel.add(leftPanel, BorderLayout.WEST); topPanel.add(centerPanel, BorderLayout.CENTER); topPanel.add(rightPanel, BorderLayout.EAST);

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(contentBgColor);
        listPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(contentBgColor);
        JPanel titleAndFilterPanel = new JPanel(new BorderLayout());
        titleAndFilterPanel.setBackground(contentBgColor);
        titleAndFilterPanel.setBorder(BorderFactory.createEmptyBorder(10, 50, 0, 50));
        this.titleLabel = new JLabel(isThai ? "รายการจองของฉัน" : "My Bookings");
        this.titleLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        
        filterMenu = new JMenu(isThai ? "เรียงตามวันที่ ↓ ↑" : "Sort by Date ↓ ↑");
        lowToHighItem = new JMenuItem(isThai ? "วันที่: ใหม่ไปเก่า (↓)" : "Date: Newest to Oldest (↓)");
        highToLowItem = new JMenuItem(isThai ? "วันที่: เก่าไปใหม่ (↑)" : "Date: Oldest to Newest (↑)");
        filterMenu.add(lowToHighItem); filterMenu.add(highToLowItem);
        JMenuBar menuBar = new JMenuBar(); menuBar.setOpaque(false); menuBar.add(filterMenu);
        titleAndFilterPanel.add(this.titleLabel, BorderLayout.WEST);
        titleAndFilterPanel.add(menuBar, BorderLayout.EAST);
        
        centerWrapper.add(titleAndFilterPanel, BorderLayout.NORTH); centerWrapper.add(scrollPane, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH); add(centerWrapper, BorderLayout.CENTER);

        allBookings = loadHistoryData();
        bookingList = new ArrayList<>(allBookings);
        refreshBookingList();

        searchBtn.addActionListener(e -> filterBookings(searchField.getText()));
        lowToHighItem.addActionListener(e -> { bookingList.sort(Comparator.comparing(BookingHistory::getDateRecorded).reversed()); refreshBookingList(); });
        highToLowItem.addActionListener(e -> { bookingList.sort(Comparator.comparing(BookingHistory::getDateRecorded)); refreshBookingList(); });
        btnActivity.addActionListener(e -> { parent.setVisible(true); dispose(); });
        btnTravel.addActionListener(e -> {
            try {
                JFrame travelPage = (JFrame) Class.forName("travel.TravelPage").getConstructor(JFrame.class, String.class).newInstance(this.parent, this.username);
                travelPage.setVisible(true); dispose();
            } catch (Exception ex) {}
        });
        
        setVisible(true);
    }

    private void updateBookingStatus(String bookingId, String newStatus) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(CSV_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                if (parts.length >= 2 && parts[1].trim().equals(bookingId)) {
                    StringBuilder newLine = new StringBuilder();
                    for (int i = 0; i < 6; i++) {
                        newLine.append(i < parts.length ? parts[i] : "").append(",");
                    }
                    newLine.append(newStatus);
                    lines.add(newLine.toString());
                } else {
                    lines.add(line);
                }
            }
        } catch (IOException e) { e.printStackTrace(); }

        try (PrintWriter pw = new PrintWriter(new FileWriter(CSV_FILE))) {
            for (String l : lines) pw.println(l);
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void filterBookings(String searchText) {
        String query = searchText.toLowerCase().trim();
        bookingList = new ArrayList<>();
        for (BookingHistory item : allBookings) {
            if (query.isEmpty() || item.getPackageName().toLowerCase().contains(query) || item.getBookingId().toLowerCase().contains(query)) {
                bookingList.add(item);
            }
        }
        refreshBookingList();
    }

    private List<BookingHistory> loadHistoryData() {
        List<BookingHistory> historyList = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(CSV_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                if (parts.length >= 6) {
                    try {
                        String bookingId = parts[1].trim();
                        String packageName = parts[2].replaceAll("^\"|\"$", "").trim();
                        String details = parts[3].replaceAll("^\"|\"$", "").trim();
                        double finalTotal = Double.parseDouble(parts[4].trim());
                        String dateRecorded = parts[5].trim();
                        String status = (parts.length >= 7) ? parts[6].trim() : "Success";
                        historyList.add(new BookingHistory(bookingId, packageName, details, finalTotal, dateRecorded, status));
                    } catch (Exception e) {}
                }
            }
        } catch (IOException e) {}
        return historyList;
    }

    private void refreshBookingList() {
        listPanel.removeAll();
        if (bookingList.isEmpty()) {
             JLabel emptyLabel = new JLabel(isThai ? "ไม่มีประวัติการจอง" : "No booking history found.");
             emptyLabel.setFont(new Font("Tahoma", Font.BOLD, 18));
             emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
             listPanel.add(Box.createVerticalStrut(80)); listPanel.add(emptyLabel);
        } else {
            for (BookingHistory item : bookingList) createBookingCard(item);
        }
        listPanel.revalidate(); listPanel.repaint();
    }

    private void updateLanguage() {
        if (isThai) {
            setTitle("ประวัติการจอง"); titleLabel.setText("รายการจองของฉัน");
            searchBtn.setText("ค้นหา"); btnActivity.setText("แพ็กเกจกิจกรรม");
            btnTravel.setText("ทัวร์ท่องเที่ยว"); btnHistory.setText("ประวัติการจอง");
            filterMenu.setText("เรียงตามวันที่ ↓ ↑"); lowToHighItem.setText("วันที่: ใหม่ไปเก่า (↓)");
            highToLowItem.setText("วันที่: เก่าไปใหม่ (↑)"); langBtn.setText("TH | EN");
        } else {
            setTitle("Booking History"); titleLabel.setText("My Bookings");
            searchBtn.setText("Search"); btnActivity.setText("Activities");
            btnTravel.setText("Travel Tours"); btnHistory.setText("Booking History");
            filterMenu.setText("Sort by Date ↓ ↑"); lowToHighItem.setText("Date: Newest to Oldest (↓)");
            highToLowItem.setText("Date: Oldest to Newest (↑)"); langBtn.setText("EN | TH");
        }
        refreshBookingList();
    }

    private void createBookingCard(BookingHistory history) {
        JPanel card = new JPanel(new BorderLayout());
        card.setMaximumSize(new Dimension(850, 100));
        card.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        card.setBackground(Color.WHITE);
        
        JPanel infoPanel = new JPanel(new GridLayout(2, 1));
        infoPanel.setBackground(Color.WHITE);
        
        JLabel nameLabel = new JLabel(history.getPackageName());
        nameLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
        
        String statusNote = "";
        if (history.getStatus().equalsIgnoreCase("Pending") || history.getStatus().equals("รออนุมัติยกเลิก")) {
            statusNote = isThai ? " [รออนุมัติยกเลิก]" : " [Pending Approval]";
        } else if (history.getStatus().equalsIgnoreCase("Cancelled") || history.getStatus().equals("ยกเลิกสำเร็จ")) {
            statusNote = isThai ? " [ยกเลิกแล้ว]" : " [Cancelled]";
        }

        JLabel detailLabel = new JLabel((isThai ? "รหัส: " : "ID: ") + history.getBookingId() + " | " + 
                                       (isThai ? "จองเมื่อ: " : "Date: ") + history.getDateRecordedDisplay() + statusNote);
        
        infoPanel.add(nameLabel); infoPanel.add(detailLabel);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton detailBtn = new JButton(isThai ? "รายละเอียด" : "Details");
        detailBtn.addActionListener(e -> showCustomDetailDialog(history));
        buttonPanel.add(detailBtn);

        // ⭐ ซ่อนปุ่มยกเลิกถ้าสถานะคือ "Cancelled" หรือ "ยกเลิกสำเร็จ"
        boolean isCancelled = history.getStatus().equalsIgnoreCase("Cancelled") || history.getStatus().equals("ยกเลิกสำเร็จ");
        if (!isCancelled) {
            JButton cancelBtn = new JButton();
            if (history.getStatus().equalsIgnoreCase("Pending") || history.getStatus().equals("รออนุมัติยกเลิก")) {
                cancelBtn.setText(isThai ? "รออนุมัติ" : "Pending");
                cancelBtn.setEnabled(false);
                cancelBtn.setBackground(new Color(255, 204, 0));
                cancelBtn.setForeground(Color.WHITE);
            } else {
                cancelBtn.setText(isThai ? "ยกเลิก" : "Cancel");
                cancelBtn.setBackground(new Color(255, 102, 102));
                cancelBtn.setForeground(Color.WHITE);
                cancelBtn.addActionListener(e -> {
                    int confirm = JOptionPane.showConfirmDialog(this, isThai ? "ต้องการยกเลิกการจองนี้ใช่หรือไม่?" : "Do you want to cancel this booking?", "Confirm", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        updateBookingStatus(history.getBookingId(), "Pending");
                        history.setStatus("Pending");
                        refreshBookingList();
                    }
                });
            }
            buttonPanel.add(cancelBtn);
        }
        
        card.add(infoPanel, BorderLayout.WEST); card.add(buttonPanel, BorderLayout.EAST);
        listPanel.add(card); listPanel.add(Box.createVerticalStrut(10));
    }

    private void showCustomDetailDialog(BookingHistory history) {
        JDialog dialog = new JDialog(this, (isThai ? "รายละเอียดข้อมูลการจอง" : "Booking Details"), true);
        dialog.setSize(420, 420); // ⭐ ปรับความสูงจาก 380 เป็น 420 เพื่อความโปร่ง
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER));
        header.setBackground(new Color(102, 102, 255));
        JLabel title = new JLabel(isThai ? "ข้อมูลการจอง" : "Booking Information");
        title.setFont(new Font("Tahoma", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        header.add(title);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));
        content.setBackground(new Color(245, 245, 255));

        String[][] info = {
            {isThai ? "รหัสการจอง:" : "Booking ID:", history.getBookingId()},
            {isThai ? "ชื่อแพ็กเกจ:" : "Package:", history.getPackageName()},
            {isThai ? "รายละเอียด:" : "Details:", history.getDetails().isEmpty() ? "-" : history.getDetails()},
            {isThai ? "วันที่จอง:" : "Booking Date:", history.getDateRecordedDisplay()},
            {isThai ? "ราคารวม:" : "Total Price:", String.format("%,.2f", history.getFinalTotal()) + (isThai ? " บาท" : " THB")},
            {isThai ? "สถานะ:" : "Status:", history.getStatus()}
        };

        for (String[] row : info) {
            JLabel lbl = new JLabel("<html><b>" + row[0] + "</b> " + row[1] + "</html>");
            lbl.setFont(new Font("Tahoma", Font.PLAIN, 14));
            content.add(lbl);
            content.add(Box.createVerticalStrut(12));
        }

        JPanel footer = new JPanel();
        footer.setBackground(new Color(245, 245, 255));
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0)); // ⭐ เพิ่มขอบล่าง 15px ไม่ให้กินขอบ
        JButton close = new JButton(isThai ? "ปิด" : "Close");
        close.setPreferredSize(new Dimension(100, 35));
        close.setBackground(new Color(102, 102, 255));
        close.setForeground(Color.WHITE);
        close.addActionListener(e -> dialog.dispose());
        footer.add(close);

        dialog.add(header, BorderLayout.NORTH);
        dialog.add(content, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}