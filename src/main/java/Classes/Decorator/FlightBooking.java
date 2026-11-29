package Classes.Decorator;

public class FlightBooking implements BookingInter {

    private final double price;

    public FlightBooking() {
        this(150);
    }

    // Base price of the selected ticket, so the extras are added on top of it
    public FlightBooking(double price) {
        this.price = price;
    }

    @Override
    public double getPrice() {
        return price;
    }

    @Override
    public String getDescription() {
        return "Basic flight";
    }
}