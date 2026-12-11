package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constant.BillType;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.validator.Validator;

import java.util.Objects;

public final class BillFactory {

    public static Bill createBill(
            BillType type,
            String appointmentId,
            double consultationFee,
            double taxRate
    ) {
        Objects.requireNonNull(type, "Bill type must not be null");
        String cleanAppointmentId = Validator.requireNonBlank(appointmentId, "Appointment ID");
        Validator.requirePositive(consultationFee, "Consultation fee");
        Validator.requireNonNegative(taxRate, "Tax rate");

        return switch (type) {
            case STANDARD -> new Bill(cleanAppointmentId, consultationFee, false, taxRate);
            case DISCOUNTED -> new DiscountedBill(cleanAppointmentId, consultationFee, false, taxRate, 0.10);
            case EMERGENCY -> new EmergencyBill(cleanAppointmentId, consultationFee, false, taxRate, 250.0);
        };
    }

    public static Bill createBill(String typeName, String appointmentId, double consultationFee, double taxRate) {
        String cleanType = Validator.requireNonBlank(typeName, "Bill type").toUpperCase();
        try {
            return createBill(BillType.valueOf(cleanType), appointmentId, consultationFee, taxRate);
        } catch (IllegalArgumentException ex) {
            throw new InvalidDataException("Unsupported bill type: '" + typeName + "'");
        }
    }
}