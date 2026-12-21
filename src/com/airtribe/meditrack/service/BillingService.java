package com.airtribe.meditrack.service;

import com.airtribe.meditrack.constant.AppointmentStatus;
import com.airtribe.meditrack.constant.BillType;
import com.airtribe.meditrack.constant.Constants;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillFactory;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.repository.Repository;
import com.airtribe.meditrack.validator.Validator;

import java.util.List;
import java.util.Objects;

public class BillingService {

    private final Repository<Bill> billRepository;
    private final Repository<Appointment> appointmentRepository;

    public BillingService(Repository<Bill> billRepository, Repository<Appointment> appointmentRepository) {
        this.billRepository = Objects.requireNonNull(billRepository, "Bill repository must not be null");
        this.appointmentRepository = Objects.requireNonNull(appointmentRepository, "Appointment repository must not be null");
    }

    public Bill generateBill(String appointmentId) {
        return generateBill(appointmentId, BillType.STANDARD);
    }

    public Bill generateBill(String appointmentId, BillType billType) {
        String cleanId = Validator.requireNonBlank(appointmentId, "Appointment ID");
        if (billType == null) {
            throw new InvalidDataException("Bill type must not be null");
        }

        Appointment appointment = appointmentRepository.findById(cleanId)
                .orElseThrow(() -> new AppointmentNotFoundException("No appointment found with ID: " + cleanId));

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidDataException("Cannot generate bill for a cancelled appointment: " + cleanId);
        }

        boolean alreadyExists = !billRepository.filter(b -> b.getAppointmentId().equals(cleanId)).isEmpty();
        if (alreadyExists) {
            throw new InvalidDataException("Bill already exists for appointment ID: " + cleanId);
        }

        double consultationFee = appointment.getDoctor().getConsultationFees();
        Bill bill = BillFactory.createBill(billType, cleanId, consultationFee, Constants.TAX_RATE);
        return billRepository.add(bill);
    }

    public Bill payBill(String billId) {
        String cleanBillId = Validator.requireNonBlank(billId, "Bill ID");
        Bill bill = billRepository.findById(cleanBillId)
                .orElseThrow(() -> new InvalidDataException("No bill found with ID: " + cleanBillId));

        bill.markPaid();
        return bill;
    }

    public Bill getBillById(String billId) {
        String cleanBillId = Validator.requireNonBlank(billId, "Bill ID");
        return billRepository.findById(cleanBillId)
                .orElseThrow(() -> new InvalidDataException("No bill found with ID: " + cleanBillId));
    }

    public List<Bill> getAllBills() {
        return billRepository.findAll();
    }

    public double getTotalCollectedRevenue() {
        return billRepository.findAll().stream()
                .filter(Bill::isPaid)
                .mapToDouble(Bill::calculateTotalAmount)
                .sum();
    }

    public double getPendingAmount() {
        return billRepository.findAll().stream()
                .filter(bill -> !bill.isPaid())
                .mapToDouble(Bill::calculateTotalAmount)
                .sum();
    }
}