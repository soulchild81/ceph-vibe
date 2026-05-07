package com.okestro.cephvibe.common.exception;

public class CephDashboardException extends RuntimeException {

    public CephDashboardException(String message) {
        super(message);
    }

    public CephDashboardException(String message, Throwable cause) {
        super(message, cause);
    }
}
