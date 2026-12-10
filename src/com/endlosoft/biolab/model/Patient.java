package com.endlosoft.biolab.model;

import java.time.LocalDate;
import java.time.Period;

public class Patient extends Person {

    private final LocalDate dateOfBirth;
    private final String gender;
    private final String address;

    public Patient(String firstName, String lastName, String phone,
                   LocalDate dateOfBirth, String gender, String address) {
        super(firstName, lastName, phone);
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.address = address;
    }

    public Patient(int id, String firstName, String lastName, String phone,
                   LocalDate dateOfBirth, String gender, String address) {
        super(id, firstName, lastName, phone);
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.address = address;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public String getAddress() {
        return address;
    }

    public int getAge() {
        if (dateOfBirth == null) {
            return 0;
        }
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }
}
