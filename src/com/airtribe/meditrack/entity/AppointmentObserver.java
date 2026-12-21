package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constant.AppointmentStatus;

public interface AppointmentObserver {

    void onAppointmentEvent(AppointmentStatus eventType, Appointment appointment);
}