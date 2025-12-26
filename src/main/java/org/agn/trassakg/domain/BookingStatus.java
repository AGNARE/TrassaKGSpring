package org.agn.trassakg.domain;

public enum BookingStatus {
    PENDING,    // Request sent by passenger, awaiting driver approval
    CONFIRMED,  // Driver has approved the request
    REJECTED,   // Driver has rejected the request
    CANCELED    // Canceled by the passenger
}
