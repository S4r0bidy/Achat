package com.sarobidy.achat.service;

/** Violation d'une regle metier ou d'une habilitation. */
public class MetierException extends RuntimeException {

    public MetierException(String message) {
        super(message);
    }
}
