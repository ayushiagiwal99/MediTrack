package com.airtribe.meditrack.interfaces;

public interface Payable {

    double calculateTotalAmount();

    boolean isPaid();

    void markPaid();
}