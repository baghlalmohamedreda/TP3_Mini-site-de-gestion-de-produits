
package com.example.dao;

public class DonneesException extends RuntimeException {

    // Constructeur avec seulement un message
    public DonneesException(String message) {
        super(message);
    }

    // Constructeur avec message et cause
    public DonneesException(String message, Throwable cause) {
        super(message, cause);
    }
}
