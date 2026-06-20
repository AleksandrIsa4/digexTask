package com.example.atm;

import java.util.Objects;

/**
 * Ячейка для хранения банкнот одного номинала.
 * Инкапсулирует логику работы с банкнотами конкретного номинала.
 */
public class BanknoteCell {
    private final int nominal;
    private int count;

    public BanknoteCell(int nominal) {
        if (nominal <= 0) {
            throw new IllegalArgumentException("Nominal must be positive: " + nominal);
        }
        this.nominal = nominal;
        this.count = 0;
    }

    /**
     * Добавить банкноты в ячейку.
     */
    public void add(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Count cannot be negative: " + count);
        }
        this.count += count;
    }

    /**
     * Извлечь банкноты из ячейки.
     * @param count количество банкнот для извлечения
     * @return действительное количество извлечённых банкнот
     * @throws AtmException если запрошено больше банкнот, чем есть в ячейке
     */
    public int withdraw(int count) throws AtmException {
        if (count < 0) {
            throw new IllegalArgumentException("Count cannot be negative: " + count);
        }
        if (count > this.count) {
            throw new AtmException("Not enough banknotes in cell. Requested: " + count + ", available: " + this.count);
        }
        this.count -= count;
        return count;
    }

    /**
     * Получить количество банкнот в ячейке.
     */
    public int getCount() {
        return count;
    }

    /**
     * Получить общую сумму в ячейке.
     */
    public int getTotalAmount() {
        return nominal * count;
    }

    /**
     * Получить номинал ячейки.
     */
    public int getNominal() {
        return nominal;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BanknoteCell that = (BanknoteCell) o;
        return nominal == that.nominal;
    }

    @Override
    public int hashCode() {
        return Objects.hash(nominal);
    }

    @Override
    public String toString() {
        return "BanknoteCell{nominal=" + nominal + ", count=" + count + "}";
    }
}
