package Classes.Decorator;

public class BusinessClass extends BookingDecorator {

    public BusinessClass(BookingInter booking) {
        super(booking);
    }

    public double getPrice() {
        return booking.getPrice() + 60;
    }

    public String getDescription() {
        return booking.getDescription() + " + BusinessClass";
    }
}

