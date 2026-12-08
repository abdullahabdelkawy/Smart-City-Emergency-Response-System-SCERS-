package model;

public abstract class Person {
    private String FirstName;
    private String LastName;
    private String Email;
    private String phoneNumber;
    public Person(String FirstName, String LastName, String Email, String phoneNumber) {
        this.FirstName = FirstName;
        this.LastName = LastName;
        this.Email = Email;
        this.phoneNumber = phoneNumber;
    }
    public void  setFirstName(String FirstName) {
        this.FirstName = FirstName;
    }
    public String getFirstName() {
        return FirstName;
    }
    public void setLastName(String LastName) {
        this.LastName = LastName;
    }
    public String getLastName() {
        return LastName;
    }
    public void setEmail(String Email) {
        this.Email = Email;
    }
    public String getEmail() {
        return Email;
    }
    public void setPhoneNumber(String PhoneNumber) {
        this.phoneNumber = PhoneNumber;
    }
    public String getPhoneNumber() {
        return phoneNumber;
    }
}
