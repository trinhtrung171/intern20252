package practice3.management;

import java.util.regex.Pattern;

public class Owner {
    private String cmndNumber;
    private String fullName;
    private String email;

    public Owner(String cmndNumber, String fullName, String email) {
        setCmndNumber(cmndNumber);
        this.fullName = fullName;
        setEmail(email);
    }

    public String getCmndNumber() { return cmndNumber; }
    public void setCmndNumber(String cmndNumber) {
        if (cmndNumber == null || !cmndNumber.matches("\\d{12}"))
            throw new IllegalArgumentException("CMND must be exactly 12 digits");
        this.cmndNumber = cmndNumber;
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (email == null || !Pattern.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", email))
            throw new IllegalArgumentException("Invalid email format");
        this.email = email;
    }

    public void displayInfo() {
        System.out.printf("CMND: %s, Name: %s, Email: %s%n", cmndNumber, fullName, email);
    }
}