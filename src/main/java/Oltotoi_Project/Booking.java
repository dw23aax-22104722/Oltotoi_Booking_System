package Oltotoi_Project;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

public class Booking {

    private int bookingId;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private boolean breakfast;
    private int roomId;
    private ArrayList<Guest> guests;
    private String specialRequest;

    public Booking(int bookingId, LocalDate checkIn, LocalDate checkOut,
                   boolean breakfast, int roomId) {
        this.bookingId = bookingId;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.breakfast = breakfast;
        this.roomId = roomId;
        this.guests = new ArrayList<>();
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId ( int id) {
        bookingId = id;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId ( int rid ) {
        roomId = rid;
    }

    public void addGuest(Guest guest) {
        guests.add(guest);
    }

    public void removeGuest(int index) {
        guests.remove(index);
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public boolean isBreakfast() {
        return breakfast;
    }

    public void setBreakfast ( boolean breakfast){
        this.breakfast = breakfast;
    }

    public long getNumberOfNights() {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        return Math.max(nights, 0);
    }


    public int getPricePerNight(Room room) {
        if (room == null) {
            return 0;
        }
        return room.getPrice(breakfast);
    }

    public int getTotalPrice(Room room) {
        if (room == null) {
            return 0;
        }

        long nights = getNumberOfNights();
        int pricePerNight = getPricePerNight(room);

        return (int) (nights * pricePerNight);
    }


    public ArrayList<Guest> getGuests() {
        return guests;
    }

    public String getSpecialRequest() {
        return specialRequest;
    }

    public void setSpecialRequest(String specialRequest) {
        this.specialRequest = specialRequest;
    }

    @Override
    public String toString() {
        return "Booking #" + bookingId +
                " | Room: " + roomId +
                " | Check-in: " + checkIn +
                " | Check-out: " + checkOut +
                " | Guests: " + guests.size();
    }

}

