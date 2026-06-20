package com.example.atm;

/**
 * Банкнота определённого номинала.
 * Value object - неизменяемый.
 */
public class Banknote {
    private final int nominal;

    public Banknote(int nominal) {
        if (nominal <= 0) {
            throw new IllegalArgumentException("Nominal must be positive: " + nominal);
        }
        this.nominal = nominal;
    }

    public int getNominal() {
        return nominal;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Banknote banknote = (Banknote) o;
        return nominal == banknote.nominal;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(nominal);
    }

    @Override
    public String toString() {
        return "Banknote{" + nominal + "}";
    }
}
