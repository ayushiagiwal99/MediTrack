package com.airtribe.meditrack.entity;
import  com.airtribe.meditrack.validator.Validator;

import java.util.List;
import java.util.Objects;

public final class BillSummary {

    private final String billId;
    private final String appointmentId;
    private final double subtotal;
    private final double tax;
    private final double total;
    private final List<String> lineItems;

    public BillSummary(
            String billId,
            String appointmentId,
            double subtotal,
            double tax,
            double total,
            List<String> lineItems
    ) {
        this.billId = Validator.requireNonBlank(billId, "Bill ID");
        this.appointmentId = Validator.requireNonBlank(appointmentId, "Appointment ID");
        this.subtotal = Validator.requireNonNegative(subtotal, "Subtotal");
        this.tax = Validator.requireNonNegative(tax, "Tax");
        this.total = Validator.requireNonNegative(total, "Total");
        this.lineItems = (lineItems == null) ? List.of() : List.copyOf(lineItems);
    }

    public String getBillId() {
        return billId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getTax() {
        return tax;
    }

    public double getTotal() {
        return total;
    }

    public List<String> getLineItems() {
        return lineItems;
    }

    @Override
    public String toString() {
        return String.format(
                "BillSummary[billId=%s, appointmentId=%s, subtotal=%.2f, tax=%.2f, total=%.2f, items=%s]",
                billId,
                appointmentId,
                subtotal,
                tax,
                total,
                lineItems
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BillSummary that)) return false;
        return Double.compare(that.subtotal, subtotal) == 0
                && Double.compare(that.tax, tax) == 0
                && Double.compare(that.total, total) == 0
                && Objects.equals(billId, that.billId)
                && Objects.equals(appointmentId, that.appointmentId)
                && Objects.equals(lineItems, that.lineItems);
    }

    @Override
    public int hashCode() {
        return Objects.hash(billId, appointmentId, subtotal, tax, total, lineItems);
    }
}
