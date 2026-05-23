package travel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.*;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ManageBookingPage extends JFrame {

    private final String CSV_FILE = "bookings.csv";
    private final JFrame parentFrame;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<BookingModel> allBookings = new ArrayList<>();
    private String currentFilter = "ทั้งหมด";
    
    // ลบ btnHotel ออก
    private JButton btnAll, btnPackage, btnTour;

    public ManageBookingPage(JFrame parentFrame) {
        this.parentFrame = parentFrame;
        
        loadDataFromCSV();

        setTitle("Trip TH - จัดการการจอง (แอดมิน)");
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(225, 230, 255));
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        contentPanel.add(createTabsPanel(), BorderLayout.NORTH);
        contentPanel.add(createTablePanel(), BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);
        
        filterData("ทั้งหมด");
    }

    private void loadDataFromCSV() {
        allBookings.clear();
        File file = new File(CSV_FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                if (parts.length >= 6) {
                    String username = parts[0].trim();
                    String id = parts[1].trim();
                    String itemName = parts[2].replaceAll("^\"|\"$", "").trim();
                    String details = parts[3].replaceAll("^\"|\"$", "").trim();
                    String price = parts[4].trim();
                    String date = parts[5].trim();
                    String status = (parts.length >= 7) ? parts[6].trim() : "รอดำเนินการ";
                    
                    String type;
                    // ลบเงื่อนไขเช็คโรงแรมออก หากเจอทัวร์ให้เป็นทัวร์ นอกนั้นเป็นแพ็กเกจ
                    if (itemName.contains("ทัวร์") || itemName.contains("Tour")) {
                        type = "ทัวร์";
                    } else {
                        type = "แพ็กเกจกิจกรรม";
                    }
                    
                    allBookings.add(new BookingModel(username, id, type, itemName, details, date, price, status));
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void saveAllToCSV() {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(CSV_FILE), StandardCharsets.UTF_8))) {
            for (BookingModel b : allBookings) {
                pw.println(String.format("%s,%s,\"%s\",\"%s\",%s,%s,%s",
                    b.username, b.id, b.itemName, b.details, b.displayPrice, b.bookingDate, b.status));
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(150, 180, 255));
        header.setPreferredSize(new Dimension(getWidth(), 80));
        header.setBorder(new EmptyBorder(10, 20, 10, 20));

        JButton backBtn = new JButton("←");
        backBtn.setFont(new Font("Tahoma", Font.BOLD, 30));
        backBtn.setContentAreaFilled(false);
        backBtn.setBorderPainted(false);
        backBtn.addActionListener(e -> {
            this.dispose();
            if (parentFrame != null) parentFrame.setVisible(true);
        });

        JLabel title = new JLabel("จัดการการจอง (แอดมิน)", SwingConstants.CENTER);
        title.setFont(new Font("Tahoma", Font.BOLD, 24));

        header.add(backBtn, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);
        header.add(new JPanel(){{setOpaque(false); setPreferredSize(new Dimension(60,0));}}, BorderLayout.EAST);

        return header;
    }

    private JPanel createTabsPanel() {
        // ปรับเป็น 1 แถว 3 คอลัมน์ (ทั้งหมด, แพ็กเกจ, ทัวร์)
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 0));
        panel.setBackground(new Color(225, 230, 255));
        panel.setBorder(new EmptyBorder(0, 0, 10, 0));

        btnAll = createTabButton("ทั้งหมด", true);
        btnPackage = createTabButton("แพ็กเกจกิจกรรม", false);
        btnTour = createTabButton("ทัวร์", false);

        btnAll.addActionListener(e -> { setActiveTab(btnAll); filterData("ทั้งหมด"); });
        btnPackage.addActionListener(e -> { setActiveTab(btnPackage); filterData("แพ็กเกจกิจกรรม"); });
        btnTour.addActionListener(e -> { setActiveTab(btnTour); filterData("ทัวร์"); });

        panel.add(btnAll); panel.add(btnPackage); panel.add(btnTour);
        return panel;
    }

    private JButton createTabButton(String text, boolean isActive) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Tahoma", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBackground(isActive ? Color.WHITE : new Color(240, 240, 240));
        return btn;
    }

    private void setActiveTab(JButton activeBtn) {
        // ลบ btnHotel ออกจากรายการจัดการสถานะปุ่ม
        JButton[] btns = {btnAll, btnPackage, btnTour};
        for (JButton btn : btns) {
            btn.setBackground(btn == activeBtn ? Color.WHITE : new Color(240, 240, 240));
        }
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new LineBorder(new Color(200, 200, 200), 1));

        String[] columnNames = {"รหัสจอง", "ประเภท", "รายการ", "วันที่จอง", "ราคารวม (THB)", "สถานะ", "การจัดการ"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int col) { return col == 6; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(50);
        table.setFont(new Font("Tahoma", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 14));
        
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new ActionButtonRenderer());
        table.getColumnModel().getColumn(6).setCellEditor(new ActionButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void filterData(String type) {
        currentFilter = type;
        tableModel.setRowCount(0);
        List<BookingModel> filtered = allBookings.stream()
            .filter(b -> type.equals("ทั้งหมด") || b.type.equals(type))
            .collect(Collectors.toList());

        for (BookingModel b : filtered) {
            tableModel.addRow(new Object[]{ b.id, b.type, b.itemName, b.bookingDate, b.displayPrice, b.status, b });
        }
    }

    class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            String status = (String) value;
            if ("รอดำเนินการ".equals(status)) label.setForeground(new Color(200, 100, 0));
            else if (status.equalsIgnoreCase("Pending") || status.equals("รออนุมัติยกเลิก")) label.setForeground(Color.RED);
            else if (status.equalsIgnoreCase("Cancelled") || status.equals("ยกเลิกสำเร็จ")) label.setForeground(Color.GRAY);
            else if (status.equalsIgnoreCase("Success") || status.equals("สำเร็จ")) label.setForeground(new Color(0, 150, 0));
            return label;
        }
    }

    class ActionButtonRenderer extends JPanel implements TableCellRenderer {
        public ActionButtonRenderer() { setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5)); setBackground(Color.WHITE); }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            removeAll();
            BookingModel b = (BookingModel) value;
            if (b.status.equalsIgnoreCase("Pending") || b.status.equals("รออนุมัติยกเลิก")) {
                JButton btn = new JButton("อนุมัติยกเลิก");
                btn.setFont(new Font("Tahoma", Font.BOLD, 12));
                btn.setBackground(new Color(255, 150, 150));
                add(btn);
            } else if (b.status.equals("รอดำเนินการ")) {
                JButton btn = new JButton("ยืนยันสำเร็จ");
                btn.setFont(new Font("Tahoma", Font.BOLD, 12));
                btn.setBackground(new Color(150, 255, 150));
                add(btn);
            } else {
                JLabel lbl = new JLabel("จัดการแล้ว");
                lbl.setFont(new Font("Tahoma", Font.ITALIC, 12));
                lbl.setForeground(Color.GRAY);
                add(lbl);
            }
            return this;
        }
    }

    class ActionButtonEditor extends DefaultCellEditor {
        private JPanel panel;
        private JButton actionBtn;
        private BookingModel currentBooking;

        public ActionButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            panel.setBackground(Color.WHITE);
            actionBtn = new JButton();
            actionBtn.setFont(new Font("Tahoma", Font.BOLD, 12));
            
            actionBtn.addActionListener(e -> {
                fireEditingStopped(); 
                if (currentBooking.status.equalsIgnoreCase("Pending") || currentBooking.status.equals("รออนุมัติยกเลิก")) {
                    int confirm = JOptionPane.showConfirmDialog(null, "อนุมัติการยกเลิกการจองนี้ใช่หรือไม่?", "ยืนยันการอนุมัติ", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        currentBooking.status = "ยกเลิกสำเร็จ"; 
                        saveAllToCSV();
                        JOptionPane.showMessageDialog(null, "อนุมัติการยกเลิกเรียบร้อยแล้ว");
                    }
                } else if (currentBooking.status.equals("รอดำเนินการ")) {
                    currentBooking.status = "Success";
                    saveAllToCSV();
                }
                filterData(currentFilter);
            });
            panel.add(actionBtn);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int col) {
            currentBooking = (BookingModel) value;
            if (currentBooking.status.equalsIgnoreCase("Success") || currentBooking.status.equals("ยกเลิกสำเร็จ")) {
                actionBtn.setVisible(false);
            } else {
                actionBtn.setVisible(true);
                actionBtn.setText(currentBooking.status.equalsIgnoreCase("Pending") || currentBooking.status.equals("รออนุมัติยกเลิก") ? "อนุมัติยกเลิก" : "ยืนยันสำเร็จ");
            }
            return panel;
        }
        @Override public Object getCellEditorValue() { return currentBooking; }
    }

    class BookingModel {
        String username, id, type, itemName, details, bookingDate, displayPrice, status;
        public BookingModel(String u, String id, String t, String n, String d, String date, String p, String s) {
            this.username = u; this.id = id; this.type = t; this.itemName = n; this.details = d;
            this.bookingDate = date; this.displayPrice = p; this.status = s;
        }
    }
}