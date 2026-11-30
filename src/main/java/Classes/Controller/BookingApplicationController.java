package Classes.Controller;

import org.controlsfx.control.textfield.TextFields; // For autocomplete 

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.Tab;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ComboBox;   
import javafx.scene.control.Slider;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ListView;
import javafx.scene.control.TabPane;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

import Classes.Decorator.BookingInter;
import Classes.Service.BookingApplicationService;
import Classes.TicketFolder.*;
import Classes.Profile.*;


public class BookingApplicationController {

    @FXML private TabPane tabPane;
    
    // Variables for Flight Tab

    @FXML private TextField flightOrigin;
    @FXML private Button flightSwap;
    @FXML private TextField flightDestination;
    @FXML private DatePicker flightDeparture;
    @FXML private Button flightSearch;
    @FXML private Label flightError;

    // Variables for Hotel Tab

    @FXML private ComboBox<String> hotelClass; 
    @FXML private TextField hotelDestination;
    @FXML private DatePicker hotelCheckIn;
    @FXML private DatePicker hotelCheckOut;
    @FXML private Button hotelSearch;
    @FXML private Label hotelError;

    // Variables for Profile Tab

    @FXML private TextField fullName;
    @FXML private TextField email;
    @FXML private TextField phoneNumber;
    @FXML private TextField address;
    @FXML private DatePicker dateOfBirth;
    @FXML private ComboBox<String> gender;
    @FXML private ComboBox<String> nationality;
    @FXML private TextField passportNumber;
    @FXML private Label loyaltyPoints;
    @FXML private Button saveProfile;
    @FXML private Label profileError;
    @FXML private Tab profileTab;
    @FXML private ScrollPane profileScroll;
    @FXML private ListView<Ticket> reservationList;
    @FXML private Label reservationMessage;

    // Variables for Search Tab

    @FXML private Tab searchTab;
    @FXML private ListView<Ticket> bookingList;
    @FXML private Label searchLabel;
    @FXML private Label searchError;

    // Variables for Booking Tab

    @FXML private Tab bookingTab;
    @FXML private Text bookingTitle;
    @FXML private Label ticketInformation;
    @FXML private VBox modifyFields; // Only shown when modifying a reservation
    @FXML private Label modifyDateLabel;
    @FXML private DatePicker modifyDate;
    @FXML private HBox modifyTimeRow;
    @FXML private ComboBox<String> modifyTime;
    @FXML private HBox modifyCheckOutRow;
    @FXML private DatePicker modifyCheckOut;
    @FXML private Label modifyBrandLabel;
    @FXML private ComboBox<String> modifyBrand;
    @FXML private HBox modifyOriginRow;
    @FXML private ComboBox<String> modifyOrigin;
    @FXML private Label modifyDestinationLabel;
    @FXML private ComboBox<String> modifyDestination;
    @FXML private Label ticketClassLabel;
    @FXML private ComboBox<String> ticketClass;
    @FXML private CheckBox extraOne;
    @FXML private CheckBox extraTwo;
    @FXML private TextField creditCard;
    @FXML private Label price;
    @FXML private Label priceDescription;
    @FXML private Button processBooking;
    @FXML private Label bookingError;

    private Ticket selectedTicket; // Ticket shown in the Booking tab
    private boolean modifying;     // True when the Booking tab is changing an existing reservation

    BookingApplicationService bookingService = new BookingApplicationService();

    @FXML
    private ObservableList<Ticket> tickets = FXCollections.observableArrayList();
    private ObservableList<Ticket> reservations = FXCollections.observableArrayList();

    @FXML  
    private void initialize() {
    
        // Setup

        searchTab.setDisable(true); // Only visible when the user searches for Hotel/Flights
        bookingTab.setDisable(true);

        gender.getItems().addAll("Male", "Female", "Other");
        nationality.getItems().addAll("German", "Italian", "French", "Belgian", "Portuguese", "Spanish", "Other");
        
        ObservableList<String> destinationSuggestions = FXCollections.observableArrayList("Berlin, Germany", "Venice, Italy", "Paris, France", "Brussels, Belgium", "Lisbon, Portugal", "Madrid, Spain");
        TextFields.bindAutoCompletion(flightOrigin, destinationSuggestions); // Autocomplete
        TextFields.bindAutoCompletion(flightDestination, destinationSuggestions);
        TextFields.bindAutoCompletion(hotelDestination, destinationSuggestions);

        modifyTime.getItems().addAll(BookingApplicationService.TIMES);
        modifyOrigin.getItems().addAll(BookingApplicationService.CITIES);
        modifyDestination.getItems().addAll(BookingApplicationService.CITIES);
        reservationList.setItems(reservations);

        // Ticket selector

        bookingList.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Ticket>() {
            @Override
            public void changed(ObservableValue<? extends Ticket> observable, Ticket oldValue, Ticket newValue) {

                if (newValue != null) {
                    System.out.println("Selected Ticket: " + newValue.toString());
                    // Run after the selection finishes, switching tabs clears the list we are selecting from
                    Platform.runLater(() -> onTicketSelected(newValue));
                }
            }
        });

        // Update the price whenever the class or extras change

        ticketClass.valueProperty().addListener((observable, oldValue, newValue) -> updatePrice());
        extraOne.selectedProperty().addListener((observable, oldValue, newValue) -> updatePrice());
        extraTwo.selectedProperty().addListener((observable, oldValue, newValue) -> updatePrice());

        // When switching out of search/booking clear that tab

        tabPane.getSelectionModel().selectedItemProperty().addListener(
            (ObservableValue<? extends Tab> observable, Tab oldTab, Tab newTab) -> {
                if (oldTab == searchTab) {
                    clearSearch();
                }
                if (oldTab == bookingTab) {
                    clearBooking();
                }
            }
        );
    }

    @FXML 
    public void searchFlightTickets() {

        String origin = flightOrigin.getText();
        String destination = flightDestination.getText();
        LocalDate date = flightDeparture.getValue();

        // Load Randomized Flight Tickets

        final ArrayList<Ticket> flightTickets;

        try {
            flightTickets = bookingService.buildFlightTickets(date, origin, destination);
        } catch (Exception x) {
            flightError.setText(x.getMessage());
            return;
        }

        searchTab.setDisable(false);
        searchLabel.setText("Flights");

        for (Ticket ticket: flightTickets) {
            tickets.add(ticket);
        }
        bookingList.setItems(tickets);

        // Swap to Search tab

        tabPane.getSelectionModel().select(searchTab);
    }
    @FXML 
    public void searchHotelTickets() {

        String destination = hotelDestination.getText();
        LocalDate checkInDate = hotelCheckIn.getValue();
        LocalDate checkOutDate = hotelCheckOut.getValue();

        // Load Randomized Hotel Tickets

        final ArrayList<Ticket> hotelTickets;

        try {
            hotelTickets = bookingService.buildHotelTickets(destination, checkInDate, checkOutDate);
        } catch (Exception x) {
            hotelError.setText(x.getMessage());
            return;
        }

        searchTab.setDisable(false);
        searchLabel.setText("Hotels");

        for (Ticket ticket: hotelTickets) {
            tickets.add(ticket);
        }
        bookingList.setItems(tickets);

        // Swap to Search tab

        tabPane.getSelectionModel().select(searchTab);
    }

    @FXML 
    public void onFlightSwap() {
        String origin = flightOrigin.getText();
        String destination = flightDestination.getText();

        flightDestination.setText(origin);
        flightOrigin.setText(destination);
    }

    @FXML
    public void onProfileSave() {
        String name = fullName.getText();
        String mail = email.getText();
        String phone = phoneNumber.getText();
        String home = address.getText();
        LocalDate birth = dateOfBirth.getValue();
        String gen = gender.getValue();
        String nation = nationality.getValue();
        String passport = passportNumber.getText();

        // Check and save the Profile

        final ProfilePrimary profile;

        try {
            profile = bookingService.buildProfile(name, mail, phone, home, birth, gen, nation, passport);
        } catch (Exception x) {
            profileError.setText(x.getMessage());
            return;
        }

        profileError.setText("Profile saved!");
        System.out.println(profile);
    }

    public void clearSearch() {
        tickets.clear();
        bookingList.setItems(tickets);
        searchError.setText("");
        searchTab.setDisable(true);
    }

    // ------------------------------------------------------------------ booking

    private void onTicketSelected(Ticket ticket) {
        if (!bookingService.hasProfile()) {
            searchError.setText("Please Create a Profile first before booking a ticket (Profile tab).");
            bookingList.getSelectionModel().clearSelection();
            return;
        }
        openBooking(ticket, false);
    }

    /** Fills the Booking tab with the ticket and opens it, for a new booking or to modify a reservation. */
    private void openBooking(Ticket ticket, boolean modify) {
        selectedTicket = ticket;
        modifying = modify;
        boolean transport = ticket instanceof TransportTicket;

        bookingTitle.setText(modify ? "Modify Booking" : "Booking");
        ticketInformation.setText(ticket.toString());
        processBooking.setText(modify ? "SAVE CHANGES" : "PURCHASE");
        bookingError.setText("");

        // Class and extras (decorators), same options as Main

        String[] classes = transport ? BookingApplicationService.FLIGHT_CLASSES : BookingApplicationService.ROOM_TYPES;
        String[] extras = transport ? BookingApplicationService.FLIGHT_EXTRAS : BookingApplicationService.HOTEL_EXTRAS;

        ticketClassLabel.setText(transport ? "Ticket Class" : "Room Type");
        ticketClass.getItems().setAll(classes);
        ticketClass.setValue(ticket.getTicketClass() == null ? classes[0] : ticket.getTicketClass());
        extraOne.setText(extras[0]);
        extraTwo.setText(extras[1]);
        extraOne.setSelected(ticket.getTicketExtras().contains(extras[0]));
        extraTwo.setSelected(ticket.getTicketExtras().contains(extras[1]));

        creditCard.clear();
        creditCard.setPromptText(modify ? "Leave empty to keep " + ticket.getMaskedCreditCard() : "Card number");

        // Date, brand and destination can only be changed when modifying

        show(modifyFields, modify);
        if (modify) {
            show(modifyTimeRow, transport);
            show(modifyOriginRow, transport);
            show(modifyCheckOutRow, !transport);

            modifyDateLabel.setText(transport ? "Departure Date" : "Check-in Date");
            modifyBrandLabel.setText(transport ? "Airline" : "Hotel Brand");
            modifyDestinationLabel.setText(transport ? "Destination" : "Location");
            modifyBrand.getItems().setAll(transport ? BookingApplicationService.AIRLINES : BookingApplicationService.HOTEL_BRANDS);
            modifyBrand.setValue(ticket.getTicketBrand());
            modifyDestination.setValue(ticket.getTicketDestination());

            if (transport) {
                LocalDateTime departure = LocalDateTime.parse(ticket.getTicketDate(), BookingApplicationService.FLIGHT_DATE);
                modifyDate.setValue(departure.toLocalDate());
                modifyTime.setValue(departure.toLocalTime().toString());
                modifyOrigin.setValue(ticket.getTicketOrigin());
            } else {
                modifyDate.setValue(LocalDate.parse(ticket.getTicketOrigin(), BookingApplicationService.TICKET_DATE));
                modifyCheckOut.setValue(LocalDate.parse(ticket.getTicketDate(), BookingApplicationService.TICKET_DATE));
            }
        }

        updatePrice();

        // Swap to Booking tab

        bookingTab.setDisable(false);
        tabPane.getSelectionModel().select(bookingTab);
    }

    private void updatePrice() {
        if (selectedTicket == null) {
            return;
        }
        BookingInter booking = bookingService.calculatePrice(selectedTicket, bookingService.basePriceOf(selectedTicket),
                ticketClass.getValue(), selectedExtras());
        String text = "Price: " + Math.round(booking.getPrice()) + "€";
        if (modifying) {
            text += " (currently " + selectedTicket.getTicketPrice() + "€)";
        }
        price.setText(text);
        priceDescription.setText(booking.getDescription());
    }

    private ArrayList<String> selectedExtras() {
        ArrayList<String> extras = new ArrayList<>();
        if (extraOne.isSelected()) {
            extras.add(extraOne.getText());
        }
        if (extraTwo.isSelected()) {
            extras.add(extraTwo.getText());
        }
        return extras;
    }

    @FXML
    public void onProcessBooking() {

        // Book the ticket or save the changes

        final String message;

        try {
            if (modifying) {
                message = bookingService.modifyReservation(selectedTicket, modifyDate.getValue(), modifyTime.getValue(),
                        modifyCheckOut.getValue(), modifyBrand.getValue(), modifyOrigin.getValue(), modifyDestination.getValue(),
                        ticketClass.getValue(), selectedExtras(), creditCard.getText());
            } else {
                Ticket booked = bookingService.bookTicket(selectedTicket, ticketClass.getValue(), selectedExtras(), creditCard.getText());
                message = "Booking confirmed! Ticket #" + booked.getTicketIdentifier() + ", " + booked.getTicketPrice()
                        + "€ charged to card " + booked.getMaskedCreditCard() + ".";
            }
        } catch (Exception x) {
            bookingError.setText(x.getMessage());
            return;
        }

        System.out.println(message);
        showReservations(message);
    }

    public void clearBooking() {
        selectedTicket = null;
        modifying = false;
        creditCard.clear();
        bookingError.setText("");
        bookingTab.setDisable(true);
    }

    // ------------------------------------------------------------------ reservations: view, cancel, change

    /** Refreshes "My Bookings" and swaps to the Profile tab to show the message. */
    private void showReservations(String message) {
        reservations.setAll(bookingService.getReservations());
        reservationList.refresh(); // Modified tickets are the same objects, so redraw them
        tabPane.getSelectionModel().select(profileTab);
        reservationMessage.setText(message);
        profileScroll.setVvalue(1.0); // Scroll down to My Bookings
    }

    @FXML
    public void onModifyReservation() {
        Ticket ticket = reservationList.getSelectionModel().getSelectedItem();
        if (ticket == null) {
            reservationMessage.setText("Please select a booking first.");
            return;
        }
        reservationMessage.setText("");
        openBooking(ticket, true);
    }

    @FXML
    public void onCancelReservation() {
        Ticket ticket = reservationList.getSelectionModel().getSelectedItem();
        if (ticket == null) {
            reservationMessage.setText("Please select a booking first.");
            return;
        }

        Alert confirm = new Alert(AlertType.CONFIRMATION, ticket.toString(), ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Are you sure you want to cancel this reservation?");
        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            reservationMessage.setText("Nothing was cancelled.");
            return;
        }

        final String message;

        try {
            message = bookingService.cancelReservation(ticket);
        } catch (Exception x) {
            reservationMessage.setText(x.getMessage());
            return;
        }

        System.out.println(message);
        showReservations(message);
    }

    private void show(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible); // Hidden rows don't take up space
    }
}
