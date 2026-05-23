package travel;

import java.util.ArrayList;
import java.util.List;

// PromotionManager HAS-A List of Discount
public class PromotionManager {

    private final List<Discount> activeDiscounts = new ArrayList<>();
    
    public void addDiscount(Discount discount) {
        activeDiscounts.add(discount);
    }
    
    /**
     * คำนวณส่วนลดรวมทั้งหมดโดยเรียกใช้ applyDiscount() ของทุกส่วนลด
     * @param basePrice ราคาฐานก่อนหักส่วนลด
     * @return จำนวนเงินส่วนลดรวมเป็นบาท
     */
    public double calculateTotalDiscount(double basePrice) {
        double totalDiscountAmount = 0.0;
        
        // Polymorphism: วนลูปเรียกเมธอด applyDiscount() 
        // ของอ็อบเจกต์ที่สืบทอดมาจาก Discount
        for (Discount discount : activeDiscounts) {
            totalDiscountAmount += discount.applyDiscount(basePrice);
        }
        
        return totalDiscountAmount;
    }
    
    /**
     * ดึงรายการส่วนลดที่ถูกนำมาใช้จริง (isApplicable() เป็น true)
     */
    public List<Discount> getAppliedDiscounts() {
        List<Discount> applied = new ArrayList<>();
        for (Discount d : activeDiscounts) {
            if (d.isApplicable()) {
                 applied.add(d);
            }
        }
        return applied;
    }
}