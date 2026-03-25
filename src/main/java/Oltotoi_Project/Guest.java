package Oltotoi_Project;

public class Guest {

    private String names;
    private String idOrPassport;
    private String contact;
    private String email;

    public Guest(String names, String idOrPassport, String contact, String email) {
        this.names = names;
        this.idOrPassport = idOrPassport;
        this.contact = contact;
        this.email = email;
    }

    public String getNames() {
        return names;
    }

    public void setNames(String names) {
        this.names = names;
    }

    public String getIdOrPassport() {
        return idOrPassport;
    }

    public void setIdOrPassport(String idOrPassport) {
        this.idOrPassport = idOrPassport;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return "Guest: " + names + " | ID: " + idOrPassport + " | Email: " + email;
    }
}

