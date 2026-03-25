package Oltotoi_Project;

import java.time.LocalDate;
import java.util.ArrayList;
import java.sql.*;

public class Booking_System {
    private ArrayList <Room> roomCache = new ArrayList<>();

    public Booking_System() {
        loadRoomsIntoCache();
    }

    public Booking addBooking(LocalDate checkIn, LocalDate checkOut,
                              boolean breakfast, int roomId,
                              int staffId, String specialRequest) {

        if (checkIn == null || checkOut == null) {
            return null;
        }

        if (!checkOut.isAfter(checkIn)) {
            return null;
        }

        if (checkIn.isBefore(LocalDate.now())) {
            return null;
        }

        Room room = getRoomById(roomId);

        if (room == null) {
            return null;
        }

        if (!isRoomAvailable(roomId, checkIn, checkOut)) {
            return null;
        }

        try (Connection conn = Oltotoi_Connection.connect()) {

            Booking temp = new Booking(0, checkIn, checkOut, breakfast, roomId);

            int pricePerNight = temp.getPricePerNight(room);
            int totalPrice = temp.getTotalPrice(room);

            String sql =
                    "INSERT INTO booking (room_id, staff_id, check_in, check_out, breakfast, price_per_night, total_price, special_request) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING booking_id";

            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setInt(1, roomId);
            stmt.setInt(2, staffId);
            stmt.setDate(3, Date.valueOf(checkIn));
            stmt.setDate(4, Date.valueOf(checkOut));
            stmt.setBoolean(5, breakfast);
            stmt.setInt(6, pricePerNight);
            stmt.setInt(7, totalPrice);
            stmt.setString(8, specialRequest);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {

                int bookingId = rs.getInt("booking_id");

                Booking booking =
                        new Booking(bookingId, checkIn, checkOut, breakfast, roomId);

                booking.setSpecialRequest(specialRequest);

                return booking;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }



    public boolean addGuestsToBooking(int bookingId, Guest guest1, Guest guest2) {

        try (Connection conn = Oltotoi_Connection.connect()) {

            conn.setAutoCommit(false); // ONE transaction for both guests

            // max 2 guests check
            String countSql = "SELECT COUNT(*) FROM booking_guest WHERE booking_id=?";
            PreparedStatement countStmt = conn.prepareStatement(countSql);
            countStmt.setInt(1, bookingId);
            ResultSet countRs = countStmt.executeQuery();

            if (countRs.next() && countRs.getInt(1) > 0) {
                conn.rollback();
                return false;
            }


            if (guest1 != null && guest2 != null) {
                if (guest1 instanceof ChildGuest && guest2 instanceof AdultGuest) {
                    Guest temp = guest1;
                    guest1 = guest2;
                    guest2 = temp;
                }
            }

            // insert first guest
            if (!insertGuest(conn, bookingId, guest1)) {
                conn.rollback();
                return false;
            }

            // insert second guest (if exists)
            if (guest2 != null) {
                if (!insertGuest(conn, bookingId, guest2)) {
                    conn.rollback();
                    return false;
                }
            }

            conn.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }




    public boolean adultExists(String adultId) {

        try (Connection conn = Oltotoi_Connection.connect()) {

            String sql =
                    "SELECT guest_id FROM guest WHERE id_or_passport=? AND is_adult=TRUE";

            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setString(1, adultId);

            ResultSet rs = stmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }



    public void deleteBooking(int bookingId) {

        try (Connection conn = Oltotoi_Connection.connect()) {

            PreparedStatement stmt =
                    conn.prepareStatement("DELETE FROM booking WHERE booking_id=?");

            stmt.setInt(1, bookingId);

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteBookingWithGuests(int bookingId) {

        Connection conn = null;

        try {
            conn = Oltotoi_Connection.connect();
            conn.setAutoCommit(false);

            String guestSql =
                    "SELECT guest_id FROM booking_guest WHERE booking_id=?";
            PreparedStatement guestStmt = conn.prepareStatement(guestSql);
            guestStmt.setInt(1, bookingId);
            ResultSet rs = guestStmt.executeQuery();

            ArrayList<Integer> guestIds = new ArrayList<>();

            while (rs.next()) {
                guestIds.add(rs.getInt("guest_id"));
            }

            String deleteLinksSql =
                    "DELETE FROM booking_guest WHERE booking_id=?";
            PreparedStatement deleteLinksStmt =
                    conn.prepareStatement(deleteLinksSql);
            deleteLinksStmt.setInt(1, bookingId);
            deleteLinksStmt.executeUpdate();

            String deleteBookingSql =
                    "DELETE FROM booking WHERE booking_id=?";
            PreparedStatement deleteBookingStmt =
                    conn.prepareStatement(deleteBookingSql);
            deleteBookingStmt.setInt(1, bookingId);
            deleteBookingStmt.executeUpdate();

            String orphanCheckSql =
                    "SELECT COUNT(*) FROM booking_guest WHERE guest_id=?";
            PreparedStatement orphanCheckStmt =
                    conn.prepareStatement(orphanCheckSql);

            String deleteGuestSql =
                    "DELETE FROM guest WHERE guest_id=?";
            PreparedStatement deleteGuestStmt =
                    conn.prepareStatement(deleteGuestSql);

            for (int guestId : guestIds) {

                orphanCheckStmt.setInt(1, guestId);
                ResultSet orphanRs = orphanCheckStmt.executeQuery();

                if (orphanRs.next() && orphanRs.getInt(1) == 0) {
                    // Guest has no other bookings → safe to delete
                    deleteGuestStmt.setInt(1, guestId);
                    deleteGuestStmt.executeUpdate();
                }
            }

            conn.commit();

        } catch (SQLException e) {

            e.printStackTrace();

            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

        } finally {

            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }


    public boolean isRoomAvailable(int roomId,
                                   LocalDate checkIn,
                                   LocalDate checkOut) {

        try (Connection conn = Oltotoi_Connection.connect()) {

            String sql =
                    "SELECT COUNT(*) FROM booking "
                            + "WHERE room_id=? "
                            + "AND check_in < ? "
                            + "AND check_out > ?";

            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setInt(1, roomId);
            stmt.setDate(2, Date.valueOf(checkOut));
            stmt.setDate(3, Date.valueOf(checkIn));

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) == 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }



    public Room getRoomById(int roomId) {

        for (Room room : roomCache) {
            if (room.getRoomId() == roomId) {
                return room;
            }
        }

        return null;
    }



    private boolean insertGuest(Connection conn, int bookingId, Guest guest) throws SQLException {

        // Check if ID already exists
        String existingSql = "SELECT guest_id, names, is_adult FROM guest WHERE id_or_passport=?";
        PreparedStatement existingStmt = conn.prepareStatement(existingSql);
        existingStmt.setString(1, guest.getIdOrPassport());
        ResultSet existingRs = existingStmt.executeQuery();

        int guestId;

        if (existingRs.next()) {

            String existingName = existingRs.getString("names");

            if (!existingName.equalsIgnoreCase(guest.getNames())) {
                return false; // ID exists but different name
            }

            guestId = existingRs.getInt("guest_id");

            // UPDATE guest details with latest info
            String updateSql =
                    "UPDATE guest SET contact=?, email=?, age=?, vehicle_make=?, vehicle_number=?, payment=?, adult_id=? "
                            + "WHERE guest_id=?";

            PreparedStatement updateStmt = conn.prepareStatement(updateSql);

            boolean isAdult = guest instanceof AdultGuest;
            int age = 0;
            String vehicleMake = null;
            String vehicleNumber = null;
            String payment = null;
            String adultId = null;

            if (guest instanceof AdultGuest) {
                AdultGuest adult = (AdultGuest) guest;
                vehicleMake = adult.getVehicleMake();
                vehicleNumber = adult.getVehicleNumber();
                payment = adult.getPayment();


                if(!"Cash".equalsIgnoreCase(payment) && !"Card".equalsIgnoreCase(payment)){
                    return false;
                }

            }

            if (guest instanceof ChildGuest) {
                ChildGuest child = (ChildGuest) guest;
                age = child.getAge();
                adultId = child.getAdultId();


                if (!adultExistsInSystemOrBooking(conn, bookingId, adultId)) {
                    return false;
                }
            }

            updateStmt.setString(1, guest.getContact());
            updateStmt.setString(2, guest.getEmail());
            updateStmt.setInt(3, age);
            updateStmt.setString(4, vehicleMake);
            updateStmt.setString(5, vehicleNumber);
            updateStmt.setString(6, payment);
            updateStmt.setString(7, adultId);
            updateStmt.setInt(8, guestId);

            updateStmt.executeUpdate();

        } else {

            // No existing guest — proceed with insert

            boolean isAdult = false;
            int age = 0;
            String vehicleMake = null;
            String vehicleNumber = null;
            String payment = null;
            String adultId = null;

            if (guest instanceof AdultGuest) {
                isAdult = true;
                AdultGuest adult = (AdultGuest) guest;
                vehicleMake = adult.getVehicleMake();
                vehicleNumber = adult.getVehicleNumber();
                payment = adult.getPayment();


                if(!"Cash".equalsIgnoreCase(payment) && !"Card".equalsIgnoreCase(payment)){
                    return false;
                }
            }

            if (guest instanceof ChildGuest) {
                ChildGuest child = (ChildGuest) guest;
                age = child.getAge();
                adultId = child.getAdultId();


                if (!adultExistsInSystemOrBooking(conn, bookingId, adultId)) {
                    return false;
                }
            }

            String insertSql =
                    "INSERT INTO guest (names,id_or_passport,contact,email,is_adult,age,vehicle_make,vehicle_number,payment,adult_id) "
                            + "VALUES (?,?,?,?,?,?,?,?,?,?) RETURNING guest_id";

            PreparedStatement insertStmt = conn.prepareStatement(insertSql);

            insertStmt.setString(1, guest.getNames());
            insertStmt.setString(2, guest.getIdOrPassport());
            insertStmt.setString(3, guest.getContact());
            insertStmt.setString(4, guest.getEmail());
            insertStmt.setBoolean(5, isAdult);
            insertStmt.setInt(6, age);
            insertStmt.setString(7, vehicleMake);
            insertStmt.setString(8, vehicleNumber);
            insertStmt.setString(9, payment);
            insertStmt.setString(10, adultId);

            ResultSet rs = insertStmt.executeQuery();

            if (!rs.next()) return false;

            guestId = rs.getInt("guest_id");
        }

        // Prevent same guest twice in same booking
        String alreadyLinkedSql =
                "SELECT 1 FROM booking_guest WHERE booking_id=? AND guest_id=?";
        PreparedStatement checkLinkStmt = conn.prepareStatement(alreadyLinkedSql);
        checkLinkStmt.setInt(1, bookingId);
        checkLinkStmt.setInt(2, guestId);
        ResultSet linkRs = checkLinkStmt.executeQuery();

        if (linkRs.next()) {
            return false;
        }

        // Link guest to booking
        String linkSql = "INSERT INTO booking_guest (booking_id,guest_id) VALUES (?,?)";
        PreparedStatement linkStmt = conn.prepareStatement(linkSql);
        linkStmt.setInt(1, bookingId);
        linkStmt.setInt(2, guestId);
        linkStmt.executeUpdate();

        return true;
    }


    public ArrayList<Booking> getAllBookings() {
        ArrayList<Booking> bookings = new ArrayList<>();

        String sql = """
        SELECT booking_id, check_in, check_out, breakfast, 
               room_id, special_request
        FROM booking
        ORDER BY booking_id
    """;

        try (Connection conn = Oltotoi_Connection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                int id = rs.getInt("booking_id");
                LocalDate checkIn = rs.getDate("check_in").toLocalDate();
                LocalDate checkOut = rs.getDate("check_out").toLocalDate();
                boolean breakfast = rs.getBoolean("breakfast");
                int roomId = rs.getInt("room_id");

                Booking booking =
                        new Booking(id, checkIn, checkOut, breakfast, roomId);

                booking.setSpecialRequest(rs.getString("special_request"));

                bookings.add(booking);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bookings;
    }

    private void loadRoomsIntoCache() {

        String sql = "SELECT * FROM room";

        try (Connection conn = Oltotoi_Connection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int roomId = rs.getInt("room_id");
                Suite suite = Suite.valueOf(rs.getString("suite_type"));
                roomCache.add(new Room(roomId, suite));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean adultExistsInSystemOrBooking(Connection conn, int bookingId, String adultId) throws SQLException {


        String sql = "SELECT guest_id FROM guest WHERE id_or_passport=? AND is_adult=TRUE";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, adultId);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            return true;
        }

        // 2. Check if adult is being added in SAME booking (transaction)
        String bookingSql =
                "SELECT g.guest_id FROM guest g " +
                        "JOIN booking_guest bg ON g.guest_id = bg.guest_id " +
                        "WHERE bg.booking_id=? AND g.id_or_passport=? AND g.is_adult=TRUE";

        PreparedStatement bookingStmt = conn.prepareStatement(bookingSql);
        bookingStmt.setInt(1, bookingId);
        bookingStmt.setString(2, adultId);

        ResultSet bookingRs = bookingStmt.executeQuery();

        return bookingRs.next();
    }

    public Staff validateStaff(String name, int staffId) {

        try (Connection conn = Oltotoi_Connection.connect()) {

            String sql = "SELECT name, role FROM staff WHERE staff_id=? AND name=?";
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setInt(1, staffId);
            stmt.setString(2, name);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");
                return new Staff(name, staffId, role);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
}

