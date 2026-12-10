package com.endlosoft.biolab.model;

public abstract class Person {

    private int id;
    private final String firstName;
    private final String lastName;
    private final String phone;

    protected Person(String firstName, String lastName, String phone) {
        this(0, firstName, lastName, phone);
    }

    protected Person(int id, String firstName, String lastName, String phone) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhone() {
        return phone;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return getFullName();
    }
}
