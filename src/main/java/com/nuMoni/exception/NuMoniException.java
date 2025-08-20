package com.nuMoni.exception;

public class NuMoniException extends RuntimeException {

    private static final long serialVersionUID = 1L;

	/**
     * OtpCache Exception with error message
     *
     * @param errorMessage error message
     */
    public NuMoniException(String errorMessage) {
        super(errorMessage);
    }

    /**
     * OtpCache Exception with error message and throwable
     *
     * @param errorMessage error message
     * @param throwable    error
     */
    public NuMoniException(String errorMessage, Throwable throwable) {
        super(errorMessage, throwable);
    }
}