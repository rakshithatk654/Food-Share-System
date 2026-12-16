/** Donor role; inherits common user details from User. */
public class Donor extends User {

    public Donor(String name, String phone) {
        super(name, phone);
    }

    @Override
    public String getRole() {
        return "Donor";
    }
}