package com.endlosoft.biolab.model;

import java.time.LocalDateTime;
import java.util.Locale;

public class Measurement {

    private int id;
    private final int patientId;
    private final int technicianId;
    private final MeasurementType type;
    private final double value;
    private final String unit;
    private final LocalDateTime date;
    private final String notes;

    public Measurement(int patientId, int technicianId, MeasurementType type, double value,
                       String unit, LocalDateTime date, String notes) {
        this(0, patientId, technicianId, type, value, unit, date, notes);
    }

    public Measurement(int id, int patientId, int technicianId, MeasurementType type, double value,
                       String unit, LocalDateTime date, String notes) {
        this.id = id;
        this.patientId = patientId;
        this.technicianId = technicianId;
        this.type = type;
        this.value = value;
        this.unit = unit;
        this.date = date;
        this.notes = notes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPatientId() {
        return patientId;
    }

    public int getTechnicianId() {
        return technicianId;
    }

    public MeasurementType getType() {
        return type;
    }

    public double getValue() {
        return value;
    }

    public String getUnit() {
        return unit;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getNotes() {
        return notes;
    }

    public String getFormattedResult() {
        String unitText = unit == null ? "" : " " + unit;
        return String.format(Locale.ROOT, "%s: %.2f%s", type, value, unitText);
    }
}
