package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constant.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Payable;

import java.util.Objects;

public class Bill extends MedicalEntity implements Payable {
    private String appointmentId;
    private double consultationFee;
    private boolean paid;
    private double taxRate;

    public Bill(String appointmentId, double consultationFee, boolean paid, double taxRate) {
        super(Constants.BILL_PREFIX);
        this.appointmentId = appointmentId;
        this.consultationFee = consultationFee;
        this.paid = paid;
        this.taxRate = taxRate;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = consultationFee;
    }

    @Override
    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public double getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(double taxRate) {
        this.taxRate = taxRate;
    }

    public double getTaxAmount() {
        return consultationFee * taxRate;
    }

    // Overridable hook to demonstrate runtime polymorphism in billing subclasses
    public double generateBill() {
        return consultationFee + getTaxAmount();
    }

    @Override
    public double calculateTotalAmount() {
        return generateBill();
    }

    @Override
    public void markPaid() {
        if (this.paid) {
            throw new InvalidDataException("Bill is already paid: " + getId());
        }
        this.paid = true;
    }

    @Override
    public String getSummary() {
        return super.getSummary()
                + String.format(
                ", AppointmentId=%s, Subtotal=%.2f, Tax=%.2f, Total=%.2f, Paid=%s",
                appointmentId,
                consultationFee,
                getTaxAmount(),
                generateBill(),
                paid
        );
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Bill bill = (Bill) o;
        return Double.compare(consultationFee, bill.consultationFee) == 0
                && paid == bill.paid
                && Double.compare(taxRate, bill.taxRate) == 0
                && Objects.equals(appointmentId, bill.appointmentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), appointmentId, consultationFee, paid, taxRate);
    }

    @Override
    public Bill clone() {
        return (Bill) super.clone();
    }
}