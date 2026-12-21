package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.validator.Validator;

public class DiscountedBill extends Bill {

    private final double discountRate;

    public DiscountedBill(String appointmentId, double consultationFee, boolean paid, double taxRate, double discountRate) {
        super(appointmentId, consultationFee, paid, taxRate);
        this.discountRate = Validator.requireNonNegative(discountRate, "Discount rate");
        if (this.discountRate >= 1.0) {
            throw new IllegalArgumentException("Discount rate must be less than 1.0");
        }
    }

    @Override
    public double calculateTotalAmount() {
        double discountedSubtotal = getConsultationFee() * (1.0 - discountRate);
        return discountedSubtotal + (discountedSubtotal * getTaxRate());
    }
}