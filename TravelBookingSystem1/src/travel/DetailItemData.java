package travel;

public class DetailItemData {
    public final String descTH;
    public final String descEN;
    public final String amountText; // จำนวน เช่น "3 คน/3 Pax" หรือ "5 คืน/5 Nights"
    public final double price;      // ราคา (Double)
    
    public DetailItemData(String descTH, String descEN, String amountText, double price) {
        this.descTH = descTH;
        this.descEN = descEN;
        this.amountText = amountText;
        this.price = price;
    }

    public String getAmountDisplay(boolean isThai) {
        if (amountText == null || !amountText.contains("/")) return amountText;
        String[] parts = amountText.split("/");
        return isThai ? parts[0] : (parts.length > 1 ? parts[1] : parts[0]);
    }
}