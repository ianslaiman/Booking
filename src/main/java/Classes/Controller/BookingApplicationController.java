package Classes.Controller;

import org.controlsfx.control.textfield.TextFields; // For autocomplete 

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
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

import java.util.ArrayList;

import Classes.Service.BookingApplicationService;
import Classes.TicketFolder.*;


public class BookingApplicationController {

    @FXML private TabPane tabPane;
    
    // Variables for Flight Tab

    @FXML private ComboBox<String> flightClass; 
    @FXML private CheckBox flightChildBonus;
    @FXML private CheckBox flightDisabilityBonus;
    @FXML private CheckBox flightUsePoints;
    @FXML private CheckBox flightExtraBaggage;
    @FXML private TextField flightOrigin;
    @FXML private Button flightSwap;
    @FXML private TextField flightDestination;
    @FXML private DatePicker flightDeparture;
    @FXML private Button flightSearch;

    // Variables for Hotel Tab

    @FXML private ComboBox<String> hotelClass; 
    @FXML private CheckBox hotelChildBonus;
    @FXML private CheckBox hotelDisabilityBonus;
    @FXML private CheckBox hotelUsePoints;
    @FXML private CheckBox hotelExtraBaggage;
    @FXML private TextField hotelDestination;
    @FXML private DatePicker hotelCheckIn;
    @FXML private DatePicker hotelCheckOut;
    @FXML private Button hotelSearch;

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

    // Variables for Settings Tab

    @FXML private ComboBox<String> language;
    @FXML private Slider fontSize;
    @FXML private ColorPicker backgroundColor;
    @FXML private ColorPicker textColor;
    @FXML private Button applyLayout;

    // Variables for Search Tab

    @FXML private Tab searchTab;
    @FXML private ListView<Ticket> bookingList;
    @FXML private Label searchLabel;

    // Variables for Booking Tab

    @FXML private Tab bookingTab;

    BookingApplicationService bookingService = new BookingApplicationService();

    @FXML 
    private ObservableList<Ticket> tickets = FXCollections.observableArrayList();

    @FXML  
    private void initialize() {
       

        // Setup

        searchTab.setDisable(true); // Only visible when the user searches for Hotel/Flights
        bookingTab.setDisable(true);

        flightClass.getItems().addAll("Economy", "Business", "FirstClass", "VIP");
        
        ObservableList<String> flightSuggestions = FXCollections.observableArrayList("Madrid");
        TextFields.bindAutoCompletion(flightOrigin, flightSuggestions); // Autocomplete

        // Ticket selector

        bookingList.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Ticket>() {
            @Override 
            public void changed(ObservableValue<? extends Ticket> observable, Ticket oldValue, Ticket newValue) {

                if (newValue != null) {
                    System.out.println("Selected Ticket: " + newValue.toString());
                }
            }
        });

        // When switching out of search clear search tab

        tabPane.getSelectionModel().selectedItemProperty().addListener(
            (ObservableValue<? extends Tab> observable, Tab oldTab, Tab newTab) -> {
                if (oldTab == searchTab) {
                    clearSearch();
                }
            }
        );
    }

    @FXML 
    public void searchFlightTickets() {
        // Load Randomized Flight Tickets
        searchTab.setDisable(false);
        searchLabel.setText("Flights");

        String origin = flightOrigin.getText();
        String destination = flightDestination.getText();

        final ArrayList<Ticket> flightTickets = bookingService.buildTickets("Transport", "11/29/2026", origin, destination);
        
        for (Ticket ticket: flightTickets) {
            tickets.add(ticket);
        }
        bookingList.setItems(tickets);

        // Swap to Search tab

        tabPane.getSelectionModel().select(searchTab);
    }

    public void clearSearch() {
        tickets.clear();
        bookingList.setItems(tickets);
    }

   
}
