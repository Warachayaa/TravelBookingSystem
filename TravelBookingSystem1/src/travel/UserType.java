package travel;

import java.io.Serializable;

public class UserType implements Serializable {
    private String typeName; // เช่น "ผู้ใหญ่", "เด็ก"
    private int minAge;      // เช่น 16
    private int maxAge;      // เช่น 99
    private double price;    // เช่น 3000

    public UserType(String typeName, int minAge, int maxAge, double price) {
        this.typeName = typeName;
        this.minAge = minAge;
        this.maxAge = maxAge;
        this.price = price;
    }

    // Getters and Setters
    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }

    public int getMinAge() { return minAge; }
    public void setMinAge(int minAge) { this.minAge = minAge; }

    public int getMaxAge() { return maxAge; }
    public void setMaxAge(int maxAge) { this.maxAge = maxAge; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    @Override
    public String toString() {
        return typeName + "," + minAge + "," + maxAge + "," + price;
    }
}