package com.airtribe.meditrack.entity;

public interface Payable {

    double calculateTotalAmount();

    boolean isPaid();

    void markPaid();
}