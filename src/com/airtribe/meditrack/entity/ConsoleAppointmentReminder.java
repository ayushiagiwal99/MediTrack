package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constant.AppointmentStatus;
import com.airtribe.meditrack.entity.Appointment;

public class ConsoleAppointmentReminder implements AppointmentObserver {

    @Override
    public void onAppointmentEvent(AppointmentStatus eventType, Appointment appointment) {
        System.out.printf(
                "[REMINDER - %s] Appointment %s | Patient: %s | Doctor: %s | Time: %s | Status: %s%n",
                eventType,
                appointment.getId(),
                appointment.getPatient().getName(),
                appointment.getDoctor().getName(),
                appointment.getAppointmentTime(),
                appointment.getStatus()
        );
    }
}