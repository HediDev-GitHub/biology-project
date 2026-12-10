package com.endlosoft.biolab.model;

public class Technician extends Person {

    private final String specialization;

    public Technician(String firstName, String lastName, String phone, String specialization) {
        super(firstName, lastName, phone);
        this.specialization = specialization;
    }

    public Technician(int id, String firstName, String lastName, String phone, String specialization) {
        super(id, firstName, lastName, phone);
        this.specialization = specialization;
    }

    public String getSpecialization() {
        return specialization;
    }
}
