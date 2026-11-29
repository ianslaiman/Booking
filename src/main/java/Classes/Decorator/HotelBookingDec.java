package Classes.Decorator;

public class HotelBookingDec implements BookingInter {

    private final double price;

    public HotelBookingDec() {
        this(250);
    }

    // Base price of the selected ticket, so the extras are added on top of it
    public HotelBookingDec(double price) {
        this.price = price;
    }

    @Override
    public double getPrice()
    {
        return price;
    }

    @Override
    public String getDescription()
    {
        return "Basic Hotel";
    }
}
