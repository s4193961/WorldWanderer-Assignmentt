import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;


public class FlightSearch {
    // Attributes to hold flight search details
    private int adults;
    private int children;
    private int infants;
    private String departureDate;
    private String returnDate;
    private String departureAirport;
    private String destinationAirport;
    private String seatingClass;
    private boolean isEmergencyRow;

    // Allowed airports and seating classes for efficient lookup
    private static final Set<String> ALLOWED_AIRPORTS = new HashSet<>(Arrays.asList("syd", "mel", "lax", "cdg", "del", "pvg", "doh"));
    private static final Set<String> ALLOWED_SEATING_CLASSES = new HashSet<>(Arrays.asList("economy", "premium economy", "business", "first"));

   
    //  @return true if all conditions are met, otherwise false.
    
    public boolean runFlightSearch(int adults, int children, int infants, String departureDate, String returnDate,
                                   String departureAirport, String destinationAirport, String seatingClass, boolean isEmergencyRow) {
        // Condition 1: Validate total passenger count
        int totalPassengers = adults + children + infants;
        if (totalPassengers < 1 || totalPassengers > 9) {
            return false;
        }
        
        // Ensure string inputs are not null to prevent errors
        if (seatingClass == null || departureAirport == null || destinationAirport == null) {
            return false;
        }

        // Condition 2: Children seating restrictions
        if (children > 0 && (seatingClass.equals("first") || isEmergencyRow)) {
            return false;
        }

        // Condition 3: Infant seating restrictions
        if (infants > 0 && (seatingClass.equals("business") || isEmergencyRow)) {
            return false;
        }

        // Condition 4: Child-to-adult ratio
        if (children > adults * 2) {
            return false;
        }

        // Condition 5: Infant-to-adult ratio
        if (infants > adults) {
            return false;
        }

        // Conditions 6, 7, 8: Date validation
        LocalDate depDate, retDate;
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
            depDate = LocalDate.parse(departureDate, formatter);
            retDate = LocalDate.parse(returnDate, formatter);
        } catch (DateTimeParseException | NullPointerException e) {
            return false; // Handles incorrect format, invalid dates (e.g., 29/02/2026), and null strings
        }

        if (depDate.isBefore(LocalDate.now())) { // Condition 6
            return false;
        }
        if (retDate.isBefore(depDate)) { // Condition 8
            return false;
        }

        // Condition 9: Seating class validation
        if (!ALLOWED_SEATING_CLASSES.contains(seatingClass)) {
            return false;
        }

        // Condition 10: Emergency row validation
        if (isEmergencyRow && !seatingClass.equals("economy")) {
            return false;
        }

        // Condition 11: Airport validation
        if (!ALLOWED_AIRPORTS.contains(departureAirport) || !ALLOWED_AIRPORTS.contains(destinationAirport)) {
            return false;
        }
        if (departureAirport.equals(destinationAirport)) {
            return false;
        }

        // If all validations pass, initialize the attributes
        this.adults = adults;
        this.children = children;
        this.infants = infants;
        this.departureDate = departureDate;
        this.returnDate = returnDate;
        this.departureAirport = departureAirport;
        this.destinationAirport = destinationAirport;
        this.seatingClass = seatingClass;
        this.isEmergencyRow = isEmergencyRow;

        return true; // All checks passed
    }
    
    // Getter methods for JUnit tests to verify attribute initialization
    public int getAdults() { return adults; }
    public String getDepartureAirport() { return departureAirport; }
    public String getSeatingClass() { return seatingClass; }
}