package Oltotoi_Project;

import org.junit.jupiter.api.*;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class Booking_SystemTest {

    private Booking_System system;

    @BeforeEach
    void setup() {
        system = new Booking_System();
    }


    @Test
    @Order(1)
    void addBooking_shouldFail_whenDatesNull() {
        assertNull(system.addBooking(null, null, false, 101, 1, null));
    }

    @Test
    @Order(2)
    void addBooking_shouldFail_whenCheckoutBeforeCheckin() {
        LocalDate now = LocalDate.now().plusDays(1);
        assertNull(system.addBooking(now, now.minusDays(1), false, 101, 1, null));
    }

    @Test
    @Order(3)
    void addBooking_shouldFail_whenCheckinInPast() {
        LocalDate past = LocalDate.now().minusDays(1);
        LocalDate future = LocalDate.now().plusDays(2);
        assertNull(system.addBooking(past, future, false, 101, 1, null));
    }

    @Test
    @Order(4)
    void addBooking_shouldFail_whenRoomDoesNotExist() {
        LocalDate in = LocalDate.now().plusDays(1);
        LocalDate out = in.plusDays(2);
        assertNull(system.addBooking(in, out, false, 9999, 1, null));
    }

    @Test
    @Order(5)
    void addBooking_shouldSucceed_withValidData() {
        LocalDate in = LocalDate.now().plusDays(3);
        LocalDate out = in.plusDays(2);

        Booking booking = system.addBooking(in, out, false, 101, 1, "Test");

        assertNotNull(booking);
        assertEquals(in, booking.getCheckIn());

        system.deleteBooking(booking.getBookingId());
    }

    @Test
    @Order(6)
    void overlappingBooking_shouldBeRejected() {
        LocalDate in = LocalDate.now().plusDays(5);
        LocalDate out = in.plusDays(3);

        Booking b1 = system.addBooking(in, out, false, 102, 1, null);
        assertNotNull(b1);

        Booking b2 = system.addBooking(in.plusDays(1), out.minusDays(1), false, 102, 1, null);
        assertNull(b2);

        system.deleteBooking(b1.getBookingId());
    }



    @Test
    @Order(7)
    void adultGuest_shouldBeInsertedSuccessfully() {
        Booking booking = createValidBooking(103);

        AdultGuest adult = new AdultGuest(
                "Lee jr",
                "ID123",
                "0700000000",
                "Lee@gmail.com",
                "Toyota",
                "ABC",
                "Cash"
        );

        assertTrue(system.addGuestsToBooking(booking.getBookingId(), adult, null));

        system.deleteBookingWithGuests(booking.getBookingId());
    }

    @Test
    @Order(8)
    void adultGuest_shouldFail_withInvalidPayment() {
        Booking booking = createValidBooking(104);

        AdultGuest adult = new AdultGuest(
                "Mark Grayson",
                "ID124",
                "0710000000",
                "Markgrayson@gmail.com",
                "BMW",
                "XYZ",
                "Bitcoin"
        );

        assertFalse(system.addGuestsToBooking(booking.getBookingId(), adult, null));

        system.deleteBooking(booking.getBookingId());
    }

    @Test
    @Order(9)
    void duplicateGuestID_shouldFail() {
        Booking booking = createValidBooking(105);
        Booking booking_2 = createValidBooking(106);

        AdultGuest g1 = new AdultGuest("Jessie","223","0724","jes@gmail.com","Car","111","Card");
        AdultGuest g2 = new AdultGuest("Jassie","223","0738","jes@gmail.com","Car","111","Cash");

        assertTrue(system.addGuestsToBooking(booking.getBookingId(), g1, null));
        assertFalse(system.addGuestsToBooking(booking_2.getBookingId(), g2, null));

        system.deleteBookingWithGuests(booking.getBookingId());
        system.deleteBookingWithGuests(booking_2.getBookingId());
    }

    @Test
    @Order(10)
    void idNameMismatch_shouldFail() {
        Booking booking = createValidBooking(106);

        AdultGuest g1 = new AdultGuest("Real","ID999","0798","email","Car","111","Cash");
        system.addGuestsToBooking(booking.getBookingId(), g1, null);

        AdultGuest mismatch = new AdultGuest("Fake","ID999","0763","email","Car","111","Cash");

        assertFalse(system.addGuestsToBooking(booking.getBookingId(), mismatch, null));

        system.deleteBookingWithGuests(booking.getBookingId());
    }

    @Test
    @Order(11)
    void childWithoutAdult_shouldFail() {
        Booking booking = createValidBooking(107);

        ChildGuest child = new ChildGuest(
                "Donald dr",
                "6789",
                "07748494",
                "k@gmail.com",
                10,
                "60685940"
        );

        assertFalse(system.addGuestsToBooking(booking.getBookingId(), child, null));

        system.deleteBooking(booking.getBookingId());
    }

    @Test
    @Order(12)
    void adultAndChild_sameTransaction_shouldSucceed() {
        Booking booking = createValidBooking(108);

        AdultGuest adult = new AdultGuest("Parent","8888","07004554","p@gmail.com","Car","111","Card");
        ChildGuest child = new ChildGuest("Child","0099","078494","c@gmail.com",8,"8888");

        assertTrue(system.addGuestsToBooking(booking.getBookingId(), adult, child));

        system.deleteBookingWithGuests(booking.getBookingId());
    }

    @Test
    @Order(13)
    void maxTwoGuests_shouldBeEnforced() {
        Booking booking = createValidBooking(109);

        AdultGuest g1 = new AdultGuest("A1","G1","0700","a@gmail.com","Car","111","Cash");
        AdultGuest g2 = new AdultGuest("A2","G2","0700","a@gmail.com","Car","111","Cash");
        AdultGuest g3 = new AdultGuest("A3","G3","0700","a@gmail.com","Car","111","Cash");

        assertTrue(system.addGuestsToBooking(booking.getBookingId(), g1, g2));
        assertFalse(system.addGuestsToBooking(booking.getBookingId(), g3, null));

        system.deleteBookingWithGuests(booking.getBookingId());
    }

    @Test
    @Order(14)
    void rollback_whenSecondGuestInvalid() {
        Booking booking = createValidBooking(110);

        AdultGuest valid = new AdultGuest("Valid","VAL1","0700","v@gmail.cm","Car","111","Card");
        AdultGuest invalid = new AdultGuest("Invalid","VAL2","0700","v@gmail.com","Car","111","bills");

        assertFalse(system.addGuestsToBooking(booking.getBookingId(), valid, invalid));

        system.deleteBooking(booking.getBookingId());
    }

    @Test
    @Order(15)
    void deleteBookingWithGuests_shouldRemoveOrphans() {
        Booking booking = createValidBooking(101);

        AdultGuest adult = new AdultGuest("DeleteTest","64947897","0764784","d@gmail.com","Car","111","Cash");

        system.addGuestsToBooking(booking.getBookingId(), adult, null);

        system.deleteBookingWithGuests(booking.getBookingId());

        assertFalse(system.adultExists("64947897"));
    }

    @Test
    @Order(16)
    void getAllBookings_shouldReturnList() {
        ArrayList<Booking> bookings = system.getAllBookings();
        assertNotNull(bookings);
    }



    private Booking createValidBooking(int room) {
        LocalDate in = LocalDate.now().plusDays(20);
        LocalDate out = in.plusDays(2);
        Booking booking = system.addBooking(in, out, false, room, 1, null);
        assertNotNull(booking);
        return booking;
    }
}