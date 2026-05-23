package travel;

// GroupDiscount IS-A Discount
public class GroupDiscount extends Discount {
    
    private final double DISCOUNT_RATE = 0.05; // 5%
    private final int MIN_PASSENGERS = 10;
    private int totalPassengers;

    public GroupDiscount(int totalPassengers) {
        this.totalPassengers = totalPassengers;
    }

    // Method Overriding (Polymorphism)
    @Override
    public double applyDiscount(double basePrice) {
        if (isApplicable()) {
            return basePrice * DISCOUNT_RATE;
        }
        return 0.0;
    }

    @Override
    public boolean isApplicable() {
        return totalPassengers >= MIN_PASSENGERS;
    }

    @Override
    public String getDescriptionTH() {
        return String.format("ส่วนลดกลุ่ม 5%% (≥%d คน)", MIN_PASSENGERS);
    }

    @Override
    public String getDescriptionEN() {
        return String.format("Group Discount 5%% (≥%d pax)", MIN_PASSENGERS);
    }
}