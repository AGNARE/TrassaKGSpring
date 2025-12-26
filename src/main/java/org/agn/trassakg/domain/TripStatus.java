package org.agn.trassakg.domain;

public enum TripStatus {
    SCHEDULED,  // A trip that is planned and has available seats.
    IN_PROGRESS, // A trip that has started.
    COMPLETED,  // A trip that has finished.
    CANCELED    // A trip that was canceled by the driver.
}
