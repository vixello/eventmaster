package com.vixprojects.tickets.exceptions;

public class OrganizerNotFoundException extends EventTicketException {
    public OrganizerNotFoundException() {
    }

    public OrganizerNotFoundException(String message) {
        super(message);
    }

    public OrganizerNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public OrganizerNotFoundException(Throwable cause) {
        super(cause);
    }

    public OrganizerNotFoundException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
