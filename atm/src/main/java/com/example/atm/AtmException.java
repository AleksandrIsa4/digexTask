package com.example.atm;

/**
 * Исключение для операций банкомата.
 */
public class AtmException extends Exception {
    public AtmException(String message) {
        super(message);
    }
}
