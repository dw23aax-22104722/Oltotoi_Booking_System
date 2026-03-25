package Oltotoi_Project;

public class Room {

    private int roomId;
    private Suite suite;

    public Room(int roomId, Suite suite) {
        this.roomId = roomId;
        this.suite = suite;
    }

    public int getRoomId() {
        return roomId;
    }

    public Suite getSuite() {
        return suite;
    }

    public int getPrice(boolean breakfast) {
        if (suite == Suite.SUPERIOR && !breakfast) return 3000;
        if (suite == Suite.SUPERIOR) return 3500;
        if (suite == Suite.DELUXE && !breakfast) return 4000;
        if (suite == Suite.DELUXE) return 4500;
        if (suite == Suite.TWIN && !breakfast) return 5000;
        if (suite == Suite.TWIN) return 6000;
        return 0;
    }

    @Override
    public String toString() {
        return "Room " + roomId + " (" + suite + ")";
    }
}
