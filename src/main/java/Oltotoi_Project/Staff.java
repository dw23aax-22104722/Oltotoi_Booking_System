package Oltotoi_Project;

public class Staff {

    private String name;
    private int staffID;
    private String role;

    public Staff(String name, int staffID, String role) {
        this.name = name;
        this.staffID = staffID;
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public void setName( String nme) {
        name = nme;
    }

    public int getStaffID () {
        return staffID;
    }

    public void setStaffID (int id) {
        staffID = id;
    }

    public String getRole(){
        return role;
    }

    public void setRole(String role){
        this.role = role;
    }

    public String toString() {
        return "Staff name: " + name + " | ID: " + staffID + " | Role: " + role;
    }
}

