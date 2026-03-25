package Oltotoi_Project;

public class AdultGuest extends Guest {

    private String vehicleMake;
    private String vehicleNumber;
    private String payment;

    public AdultGuest(String names, String id, String contact, String email,
                      String vehicleMake, String vehicleNumber, String payment) {
        super(names, id, contact, email);
        this.vehicleMake = vehicleMake;
        this.vehicleNumber = vehicleNumber;
        this.payment = payment;
    }

    public String getVehicleMake() {
        return vehicleMake;
    }

    public void setVehicleMake(String vehicleMake) {
        this.vehicleMake = vehicleMake;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getPayment() {
        return payment;
    }

    public void setPayment (String pay) {
        payment = pay;
    }

    @Override
    public String toString() {
        return super.toString() + " | Vehicle: " + vehicleMake + " " + vehicleNumber + " | M_O_P: " + payment;
    }
}

