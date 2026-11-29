package Classes.Service;

import Classes.Decorator.*;
import Classes.TicketFolder.*;
import Classes.Profile.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.Arrays;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class BookingApplicationService {

    public static final String[] AIRLINES = {"Ryanair", "Iberia", "Lufthansa"};
    public static final String[] CITIES = {"Berlin, Germany", "Venice, Italy", "Paris, France", "Brussels, Belgium", "Lisbon, Portugal", "Madrid, Spain"};
    public static final String[] TERMINALS = {"Terminal 1", "Terminal 2", "Terminal 3", "Terminal 4", "Terminal 4-S"};
    public static final String[] HOTEL_BRANDS = {"IHG Hotels", "Accor Hotels", "Choice Hotels", "Hyatt Hotels", "Hilton Hotels"};
    public static final String[] TIMES = {"12:00", "18:30", "22:45"};

    // Booking options, same as Main (each one is a decorator)
    public static final String[] FLIGHT_CLASSES = {"Standard", "Business", "First Class"};
    public static final String[] ROOM_TYPES = {"Standard", "Larger room", "VIP room"};
    public static final String[] FLIGHT_EXTRAS = {"Extra Luggage", "Rent a car"};
    public static final String[] HOTEL_EXTRAS = {"Breakfast", "Spa access"};

    public static final DateTimeFormatter TICKET_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter FLIGHT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd 'at' HH:mm");

    private static final Set<Integer> usedTicketIds = new HashSet<>();
    private static final Random RANDOM = new Random();

    private boolean createdProfile = false;
    private final ArrayList<Ticket> reservations = new ArrayList<>();

    public int Random8Digit() {
        int number;
        do {
            number = 10000000 + RANDOM.nextInt(90000000);
        } while (!usedTicketIds.add(number));
        return number;
    }

    public ArrayList<Ticket> buildFlightTickets(LocalDate Date, String Origin, String Destination) {
        final ArrayList<Ticket> tickets = new ArrayList<>();

        if (!Arrays.asList(CITIES).contains(Origin) || !Arrays.asList(CITIES).contains(Destination)) {
            throw new IllegalArgumentException("Origin or Destination not recognized.");
        }
        if (Date == null || LocalDate.now().isAfter(Date)) {
            throw new IllegalArgumentException("Choose a date after today.");
        }

        // Only flights that haven't left yet (same times as Main)
        final ArrayList<LocalDateTime> departures = new ArrayList<>();
        for (String time : TIMES) {
            LocalDateTime departure = Date.atTime(LocalTime.parse(time));
            if (departure.isAfter(LocalDateTime.now())) {
                departures.add(departure);
            }
        }
        if (departures.isEmpty()) {
            throw new IllegalArgumentException("No more flights today, choose a later date.");
        }

        for (int i = 0; i < 5; i++) {
            TicketBuilder ticketBuilder;
            ticketBuilder = new TransportTicketBuilder();
            ticketBuilder.buildTicketBrand(AIRLINES[RANDOM.nextInt(AIRLINES.length)]);
            ticketBuilder.buildTicketType("Transport");
            ticketBuilder.buildTicketIdentifier(Random8Digit());
            ticketBuilder.buildTicketPrice(RANDOM.nextInt(1000));
            ticketBuilder.buildTicketDate(departures.get(RANDOM.nextInt(departures.size())).format(FLIGHT_DATE));
            ticketBuilder.buildTicketOrigin(Origin);
            ticketBuilder.buildTicketDestination(Destination);
            Ticket ticket = ticketBuilder.getTicket(); 
            tickets.add(ticket);
        }
        return tickets;
    }

    public ArrayList<Ticket> buildHotelTickets(String Destination, LocalDate CheckIn, LocalDate CheckOut) {
        final ArrayList<Ticket> tickets = new ArrayList<>();

        if (!Arrays.asList(CITIES).contains(Destination)) {
            throw new IllegalArgumentException("Destination not recognized.");
        }
        if (CheckIn == null || LocalDate.now().isAfter(CheckIn)) {
            throw new IllegalArgumentException("Choose a valid Check-In date");

        }
        if (CheckOut == null || CheckIn.isAfter(CheckOut)) {
            throw new IllegalArgumentException("Choose a valid Check-Out date");
        }

        String checkInString = CheckIn.format(TICKET_DATE);
        String checkOutString = CheckOut.format(TICKET_DATE);

        for (int i = 0; i < 5; i++) {
            TicketBuilder ticketBuilder;
            ticketBuilder = new HotelTicketBuilder();
            ticketBuilder.buildTicketBrand(HOTEL_BRANDS[RANDOM.nextInt(HOTEL_BRANDS.length)]);
            ticketBuilder.buildTicketType("Hotel");
            ticketBuilder.buildTicketIdentifier(Random8Digit());
            ticketBuilder.buildTicketPrice(RANDOM.nextInt(1000));
            ticketBuilder.buildTicketDate(checkOutString);
            ticketBuilder.buildTicketOrigin(checkInString);
            ticketBuilder.buildTicketDestination(Destination);
            Ticket ticket = ticketBuilder.getTicket(); 
            tickets.add(ticket);
        }
        return tickets;
    }

    public ProfilePrimary buildProfile(String FullName, String Email, String PhoneNumber, String Address,
                                       LocalDate DateOfBirth, String Gender, String Nationality, String PassportNumber) {

        if (FullName == null || FullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter your full name.");
        }
        if (Email == null || !Email.trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Please insert a valid email (e.g. name@example.com)");
        }
        String phone = PhoneNumber == null ? "" : PhoneNumber.replaceAll("[\\s-]", "");
        if (!phone.matches("\\+?[0-9]{9,15}")) {
            throw new IllegalArgumentException("Not a valid phone number (9-15 digits, optional leading +)");
        }
        if (Address == null || Address.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter your address.");
        }
        if (DateOfBirth == null || !DateOfBirth.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth must be in the past.");
        }
        if (DateOfBirth.isBefore(LocalDate.now().minusYears(130))) {
            throw new IllegalArgumentException("Please insert a realistic date of birth.");
        }
        if (Gender == null || Gender.trim().isEmpty()) {
            throw new IllegalArgumentException("Please select your gender.");
        }
        if (Nationality == null || Nationality.trim().isEmpty()) {
            throw new IllegalArgumentException("Please select your nationality.");
        }
        String passport = PassportNumber == null ? "" : PassportNumber.trim().toUpperCase();
        if (!passport.matches("[0-9]{8}[A-Z]")) {
            throw new IllegalArgumentException("Please insert a valid passport (8 numbers and 1 letter).");
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        ProfileBuilder profileBuilder = new ProfileBuilder();
        profileBuilder.setFullName(FullName.trim());
        profileBuilder.setEmail(Email.trim());
        profileBuilder.setPhoneNumber(phone);
        profileBuilder.setAddress(Address.trim());
        profileBuilder.setDateOfBirth(DateOfBirth.format(formatter));
        profileBuilder.setGender(Gender);
        profileBuilder.setNationality(Nationality);
        profileBuilder.setPassportNumber(passport);
        createdProfile = true;
        return profileBuilder.getProfile();
    }

    public boolean hasProfile() {
        return createdProfile;
    }

    public List<Ticket> getReservations() {
        return reservations;
    }

    // ------------------------------------------------------------------ bookings

    public Ticket bookTicket(Ticket ticket, String TicketClass, List<String> Extras, String CreditCard) {
        if (!createdProfile) {
            throw new IllegalArgumentException("Please Create a Profile first before continuing.");
        }
        if (TicketClass == null) {
            throw new IllegalArgumentException("Please select a ticket class.");
        }
        String card = validCreditCard(CreditCard);

        boolean transport = ticket instanceof TransportTicket;
        Ticket clash = findClash(transport, transport ? ticket.getTicketDate() : ticket.getTicketOrigin(), null);
        if (clash != null) {
            throw new IllegalArgumentException(clashMessage(clash));
        }

        BookingInter booking = calculatePrice(ticket, basePriceOf(ticket), TicketClass, Extras);
        ticket.setTicketPrice((int) Math.round(booking.getPrice()));
        ticket.setTicketClass(TicketClass);
        ticket.setTicketExtras(Extras);
        ticket.setTicketDocumentRequired(ProfilePrimary.getProfile().getPassportNumber());
        ticket.setCreditCard(card);

        reservations.add(ticket);
        return ticket;
    }

    // ------------------------------------------------------------------ reservations: cancel, change

    public String cancelReservation(Ticket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Please select a booking first.");
        }
        reservations.remove(ticket);
        return "Reservation #" + ticket.getTicketIdentifier() + " cancelled. "
                + ticket.getTicketPrice() + "€ will be refunded to card " + ticket.getMaskedCreditCard() + ".";
    }

    /**
     * Changes a reservation with the same options Main offered: date (and time), brand,
     * origin/destination, class and extras, and credit card (left empty = keep the current card).
     * Returns a message with the price difference.
     */
    public String modifyReservation(Ticket ticket, LocalDate Date, String Time, LocalDate CheckOut, String Brand,
                                    String Origin, String Destination, String TicketClass, List<String> Extras, String CreditCard) {
        boolean transport = ticket instanceof TransportTicket;

        if (Date == null || LocalDate.now().isAfter(Date)) {
            throw new IllegalArgumentException(transport ? "Choose a date after today." : "Choose a valid Check-In date");
        }
        final String when;
        if (transport) {
            if (Time == null) {
                throw new IllegalArgumentException("Please select a departure time.");
            }
            LocalDateTime departure = Date.atTime(LocalTime.parse(Time));
            if (!departure.isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException("That time has already passed today. Please choose another date or time.");
            }
            when = departure.format(FLIGHT_DATE);
        } else {
            if (CheckOut == null || Date.isAfter(CheckOut)) {
                throw new IllegalArgumentException("Choose a valid Check-Out date");
            }
            when = Date.format(TICKET_DATE);
        }
        if (Brand == null || Destination == null || (transport && Origin == null)) {
            throw new IllegalArgumentException("Please fill in every field.");
        }
        if (TicketClass == null) {
            throw new IllegalArgumentException("Please select a ticket class.");
        }
        String card = (CreditCard == null || CreditCard.isBlank()) ? ticket.getCreditCard() : validCreditCard(CreditCard);

        Ticket clash = findClash(transport, when, ticket);
        if (clash != null) {
            throw new IllegalArgumentException(clashMessage(clash));
        }

        // Everything is valid, apply the changes

        int oldPrice = ticket.getTicketPrice();
        int newPrice = (int) Math.round(calculatePrice(ticket, basePriceOf(ticket), TicketClass, Extras).getPrice());

        ticket.setTicketBrand(Brand);
        ticket.setTicketDestination(Destination);
        if (transport) {
            ticket.setTicketDate(when);
            ticket.setTicketOrigin(Origin);
        } else {
            ticket.setTicketOrigin(when);
            ticket.setTicketDate(CheckOut.format(TICKET_DATE));
        }
        ticket.setTicketClass(TicketClass);
        ticket.setTicketExtras(Extras);
        ticket.setCreditCard(card);
        ticket.setTicketPrice(newPrice);

        String priceMessage;
        if (newPrice > oldPrice) {
            priceMessage = "You will be charged " + (newPrice - oldPrice) + "€ more.";
        } else if (newPrice < oldPrice) {
            priceMessage = (oldPrice - newPrice) + "€ will be refunded to your card.";
        } else {
            priceMessage = "The price has not changed.";
        }
        return "Reservation #" + ticket.getTicketIdentifier() + " updated. " + priceMessage;
    }

    // ------------------------------------------------------------------ pricing (decorators)

    public BookingInter calculatePrice(Ticket ticket, double BasePrice, String TicketClass, List<String> Extras) {
        BookingInter booking = ticket instanceof TransportTicket ? new FlightBooking(BasePrice) : new HotelBookingDec(BasePrice);
        booking = decorate(booking, TicketClass);
        for (String extra : Extras) {
            booking = decorate(booking, extra);
        }
        return booking;
    }

    /** Ticket price without its current class and extras (a ticket from the search has none yet). */
    public double basePriceOf(Ticket ticket) {
        double extrasPrice = calculatePrice(ticket, 0, ticket.getTicketClass(), ticket.getTicketExtras()).getPrice();
        return ticket.getTicketPrice() - extrasPrice;
    }

    private BookingInter decorate(BookingInter booking, String option) {
        if (option == null) {
            return booking;
        }
        switch (option) {
            case "Business":      return new BusinessClass(booking);
            case "First Class":   return new FirstClass(booking);
            case "Larger room":   return new LargerRoom(booking);
            case "VIP room":      return new VIPRoom(booking);
            case "Extra Luggage": return new ExtraLuggage(booking);
            case "Rent a car":    return new RentACar(booking);
            case "Breakfast":     return new Breakfast(booking);
            case "Spa access":    return new SpaAccess(booking);
            default:              return booking; // "Standard"
        }
    }

    // ------------------------------------------------------------------ duplicate / clash detection

    /**
     * Same rule as Main: a flight at the exact same date and time, or a hotel checking in on the same day.
     *
     * @param when   departure ("yyyy-MM-dd 'at' HH:mm") for flights, check-in ("yyyy-MM-dd") for hotels
     * @param ignore the reservation being changed (so it doesn't clash with itself), or null
     */
    private Ticket findClash(boolean transport, String when, Ticket ignore) {
        for (Ticket other : reservations) {
            if (other == ignore || (other instanceof TransportTicket) != transport) {
                continue;
            }
            String otherWhen = transport ? other.getTicketDate() : other.getTicketOrigin();
            if (otherWhen.equals(when)) {
                return other;
            }
        }
        return null;
    }

    private String clashMessage(Ticket clash) {
        return clash instanceof TransportTicket
                ? "You already have a flight booked at that date and time (#" + clash.getTicketIdentifier() + ")."
                : "You already have a hotel booked with check-in on that day (#" + clash.getTicketIdentifier() + ").";
    }

    // ------------------------------------------------------------------ payment data

    private String validCreditCard(String CreditCard) {
        String card = CreditCard == null ? "" : CreditCard.replaceAll("[\\s-]", "");
        if (!card.matches("[0-9]{13,19}") || !isValidCreditCard(card)) {
            throw new IllegalArgumentException("Please put a valid card (13-19 digits)");
        }
        return card;
    }

    public static boolean isValidCreditCard(String cardNumber) {
        if (cardNumber == null || cardNumber.isEmpty()) {
            return false;
        }
        int sum = 0;
        boolean alternate = false;

        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            char c = cardNumber.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
            int digit = c - '0';

            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }

            sum += digit;
            alternate = !alternate;
        }

        return sum % 10 == 0;
    }
}
