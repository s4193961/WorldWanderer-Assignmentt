import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import static org.junit.jupiter.api.Assertions.*;


class FlightSearchTest {
    private FlightSearch flightSearch;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final String futureDate = LocalDate.now().plusDays(10).format(formatter);
    private final String futureReturnDate = LocalDate.now().plusDays(20).format(formatter);

    @BeforeEach
    void setUp() {
        flightSearch = new FlightSearch();
    }



    // ###  VALID CASES ###

    @Test
    @DisplayName("VALID CASE 1: Minimum passengers (1 adult)")
    void valid_MinPassengers() {
        assertTrue(flightSearch.runFlightSearch(1, 0, 0, futureDate, futureReturnDate, "syd", "mel", "economy", false));
    }

    @Test
    @DisplayName("VALID CASE 2: Maximum passengers (9 adults)")
    void valid_MaxPassengers() {
        assertTrue(flightSearch.runFlightSearch(9, 0, 0, futureDate, futureReturnDate, "lax", "cdg", "business", false));
    }

    @Test
    @DisplayName("VALID CASE 3: Family with valid ratios and max children")
    void valid_FamilyWithRatios() {
        assertTrue(flightSearch.runFlightSearch(2, 4, 2, futureDate, futureReturnDate, "del", "pvg", "economy", false));
    }

    @Test
    @DisplayName("VALID CASE 4: Same-day return trip")
    void valid_SameDayReturn() {
        assertTrue(flightSearch.runFlightSearch(1, 0, 0, futureDate, futureDate, "doh", "syd", "first", false));
    }



    // ###  INVALID BOUNDARY & LOGICAL CASES ###

    @Test @DisplayName("INVALID 1 (C1): Passenger count is zero (min - 1)")
    void invalid_BoundaryZeroPassengers() {
        assertFalse(flightSearch.runFlightSearch(0, 0, 0, futureDate, futureReturnDate, "syd", "mel", "economy", false));
    }

    @Test @DisplayName("INVALID 2 (C1): Passenger count is ten (max + 1)")
    void invalid_BoundaryTenPassengers() {
        assertFalse(flightSearch.runFlightSearch(9, 1, 0, futureDate, futureReturnDate, "syd", "mel", "economy", false));
    }

    @Test @DisplayName("INVALID 3 (C2): Child in first class")
    void invalid_ChildInFirstClass() {
        assertFalse(flightSearch.runFlightSearch(1, 1, 0, futureDate, futureReturnDate, "syd", "mel", "first", false));
    }

    @Test @DisplayName("INVALID 4 (C2): Child in emergency row")
    void invalid_ChildInEmergencyRow() {
        assertFalse(flightSearch.runFlightSearch(1, 1, 0, futureDate, futureReturnDate, "syd", "mel", "economy", true));
    }

    @Test @DisplayName("INVALID 5 (C3): Infant in business class")
    void invalid_InfantInBusinessClass() {
        assertFalse(flightSearch.runFlightSearch(1, 0, 1, futureDate, futureReturnDate, "syd", "mel", "business", false));
    }

    @Test @DisplayName("INVALID 6 (C3): Infant in emergency row")
    void invalid_InfantInEmergencyRow() {
        assertFalse(flightSearch.runFlightSearch(1, 0, 1, futureDate, futureReturnDate, "syd", "mel", "economy", true));
    }

    @Test @DisplayName("INVALID 7 (C4): Child ratio just over limit")
    void invalid_BoundaryChildRatio() {
        assertFalse(flightSearch.runFlightSearch(1, 3, 0, futureDate, futureReturnDate, "syd", "mel", "economy", false));
    }

    @Test @DisplayName("INVALID 8 (C4): Child present without an adult")
    void invalid_ChildWithoutAdult() {
        assertFalse(flightSearch.runFlightSearch(0, 1, 0, futureDate, futureReturnDate, "syd", "mel", "economy", false));
    }

    @Test @DisplayName("INVALID 9 (C5): Infant ratio just over limit")
    void invalid_BoundaryInfantRatio() {
        assertFalse(flightSearch.runFlightSearch(1, 0, 2, futureDate, futureReturnDate, "syd", "mel", "economy", false));
    }
    
    @Test @DisplayName("INVALID 10 (C5): Infant present without an adult")
    void invalid_InfantWithoutAdult() {
        assertFalse(flightSearch.runFlightSearch(0, 0, 1, futureDate, futureReturnDate, "syd", "mel", "economy", false));
    }

    @Test @DisplayName("INVALID 11 (C6): Departure date is yesterday")
    void invalid_BoundaryDeparturePast() {
        String yesterday = LocalDate.now().minusDays(1).format(formatter);
        assertFalse(flightSearch.runFlightSearch(1, 0, 0, yesterday, futureDate, "syd", "mel", "economy", false));
    }

    @Test @DisplayName("INVALID 12 (C7): Invalid date format (YYYY-MM-DD)")
    void invalid_DateFormat() {
        assertFalse(flightSearch.runFlightSearch(1, 0, 0, "2025-12-25", "2025-12-26", "syd", "mel", "economy", false));
    }
    
    @Test @DisplayName("INVALID 13 (C7): Non-existent date (31st April)")
    void invalid_DateCombination() {
        assertFalse(flightSearch.runFlightSearch(1, 0, 0, "31/04/2026", "01/05/2026", "syd", "mel", "economy", false));
    }

    @Test @DisplayName("INVALID 14 (C7): Invalid leap year date (29/02/2025)")
    void invalid_LeapYear() {
        assertFalse(flightSearch.runFlightSearch(1, 0, 0, "29/02/2025", "01/03/2025", "syd", "mel", "economy", false));
    }

    @Test @DisplayName("INVALID 15 (C8): Return date is one day before departure")
    void invalid_BoundaryReturnBeforeDeparture() {
        String dayBefore = LocalDate.parse(futureDate, formatter).minusDays(1).format(formatter);
        assertFalse(flightSearch.runFlightSearch(1, 0, 0, futureDate, dayBefore, "syd", "mel", "economy", false));
    }

    @Test @DisplayName("INVALID 16 (C9): Unrecognized seating class")
    void invalid_UnknownSeatingClass() {
        assertFalse(flightSearch.runFlightSearch(1, 0, 0, futureDate, futureReturnDate, "syd", "mel", "unknown", false));
    }

    @Test @DisplayName("INVALID 17 (C10): Emergency row in business class")
    void invalid_EmergencyRowInBusiness() {
        assertFalse(flightSearch.runFlightSearch(1, 0, 0, futureDate, futureReturnDate, "syd", "mel", "business", true));
    }
    
    @Test @DisplayName("INVALID 18 (C10): Emergency row in first class")
    void invalid_EmergencyRowInFirst() {
        assertFalse(flightSearch.runFlightSearch(1, 0, 0, futureDate, futureReturnDate, "syd", "mel", "first", true));
    }

    @Test @DisplayName("INVALID 19 (C11): Unrecognized departure airport")
    void invalid_UnknownDepartureAirport() {
        assertFalse(flightSearch.runFlightSearch(1, 0, 0, futureDate, futureReturnDate, "xyz", "mel", "economy", false));
    }

    @Test @DisplayName("INVALID 20 (C11): Unrecognized destination airport")
    void invalid_UnknownDestinationAirport() {
        assertFalse(flightSearch.runFlightSearch(1, 0, 0, futureDate, futureReturnDate, "syd", "abc", "economy", false));
    }
    
    @Test @DisplayName("INVALID 21 (C11): Same departure and destination airports")
    void invalid_SameAirports() {
        assertFalse(flightSearch.runFlightSearch(1, 0, 0, futureDate, futureReturnDate, "syd", "syd", "economy", false));
    }
    
    @Test @DisplayName("INVALID 22 (COMBO): Null seating class input")
    void invalid_NullSeatingClass() {
        assertFalse(flightSearch.runFlightSearch(1, 0, 0, futureDate, futureReturnDate, "syd", "mel", null, false));
    }
}
