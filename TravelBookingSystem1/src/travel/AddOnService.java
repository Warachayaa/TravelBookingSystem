package travel;

public class AddOnService {
    private String name;
    private String subInfo; // เช่น "5 วัน 4 คืน" หรือข้อความย่อย
    private double price;

    public AddOnService(String name, String subInfo, double price) {
        this.name = name;
        this.subInfo = subInfo;
        this.price = price;
    }

    public String getName() { return name; }
    public String getSubInfo() { return subInfo; }
    public double getPrice() { return price; }
}