package Classes.Service;

import Classes.TicketFolder.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class BookingApplicationService {

    static final String[] AIRLINES = {"Ryanair", "Iberia", "Lufthansa"};
    static final String[] CITIES = {"Berlin, Germany", "Venice, Italy", "Paris, France", "Brussels, Belgium", "Lisbon, Portugal"};
    static final String[] TERMINALS = {"Terminal 1", "Terminal 2", "Terminal 3", "Terminal 4", "Terminal 4-S"};
    static final String[] HOTEL_BRANDS = {"IHG Hotels", "Accor Hotels", "Choice Hotels", "Hyatt Hotels", "Hilton Hotels"};

    private static final Set<Integer> usedTicketIds = new HashSet<>();
    private static final Random RANDOM = new Random();

    public int Random8Digit() {
        int number;
        do {
            number = 10000000 + RANDOM.nextInt(90000000);
        } while (!usedTicketIds.add(number));
        return number;
    }

    public ArrayList<Ticket> buildTickets(String type, String Date, String Origin, String Destination) {
        final ArrayList<Ticket> tickets = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            TicketBuilder ticketBuilder;
            if (type == "Transport") {
                ticketBuilder = new TransportTicketBuilder();
                ticketBuilder.buildTicketBrand(AIRLINES[RANDOM.nextInt(AIRLINES.length)]);
                ticketBuilder.buildTicketType("Transport");
            } else {
                ticketBuilder = new HotelTicketBuilder();
                ticketBuilder.buildTicketBrand(HOTEL_BRANDS[RANDOM.nextInt(HOTEL_BRANDS.length)]);
                ticketBuilder.buildTicketType("Hotel");
            }
            ticketBuilder.buildTicketIdentifier(Random8Digit());
            ticketBuilder.buildTicketPrice(RANDOM.nextInt(1000));
            ticketBuilder.buildTicketDate(Date);
            Ticket ticket = ticketBuilder.getTicket(); 
            tickets.add(ticket);
        }
        return tickets;
    }
}
