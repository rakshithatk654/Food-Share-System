/** Receiver role; inherits common user details from User. */
public class Receiver extends User {

    public Receiver(String name, String phone) {
        super(name, phone);
    }

    @Override
    public String getRole() {
        return "Receiver";
    }
}
