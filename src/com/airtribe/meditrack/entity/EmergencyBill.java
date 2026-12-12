package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.validator.Validator;

public class EmergencyBill extends Bill {

    private final double surchargeAmount;

    public EmergencyBill(String appointmentId, double consultationFee, boolean paid, double taxRate, double surchargeAmount) {
        super(appointmentId, consultationFee, paid, taxRate);
        this.surchargeAmount = Validator.requireNonNegative(surchargeAmount, "Emergency surcharge");
    }

    @Override
    public double calculateTotalAmount() {
        double subtotal = getConsultationFee() + surchargeAmount;
        return subtotal + (subtotal * getTaxRate());
    }
}