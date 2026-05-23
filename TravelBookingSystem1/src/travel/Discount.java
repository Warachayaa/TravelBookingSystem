package travel;

// Abstract Class สำหรับส่วนลดทุกประเภท เป็น Parent Class
public abstract class Discount {
    
    // Abstract Method: บังคับให้คลาสลูกต้องเขียน Method นี้
    public abstract double applyDiscount(double basePrice);

    // Abstract Method: บังคับให้คลาสลูกต้องบอกได้ว่าส่วนลดนี้ถูกใช้หรือไม่
    public abstract boolean isApplicable();
    
    // Abstract Method: สำหรับคำอธิบายภาษาไทย
    public abstract String getDescriptionTH();
    
    // Abstract Method: สำหรับคำอธิบายภาษาอังกฤษ (เผื่อไว้)
    public abstract String getDescriptionEN();
}