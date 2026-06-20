package com.example.atm;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Хранилище денежных средств банкомата.
 * Содержит ячейки для каждого номинала.
 */
public class CashStorage {
    private final Map<Integer, BanknoteCell> cells;

    public CashStorage(Collection<Integer> nominals) {
        this.cells = new TreeMap<>(Comparator.reverseOrder()); // Сортировка по убыванию номинала
        for (int nominal : nominals) {
            cells.put(nominal, new BanknoteCell(nominal));
        }
    }

    /**
     * Принять банкноты.
     */
    public void accept(List<Banknote> banknotes) {
        for (Banknote banknote : banknotes) {
            BanknoteCell cell = cells.get(banknote.getNominal());
            if (cell == null) {
                throw new IllegalArgumentException("Unsupported nominal: " + banknote.getNominal());
            }
            cell.add(1);
        }
    }

    /**
     * Выдать сумму минимальным количеством банкнот.
     * Использует greedy-алгоритм (сначала крупные номиналы).
     * @param amount запрашиваемая сумма
     * @return список выданных банкнот
     * @throws AtmException если сумму невозможно выдать
     */
    public List<Banknote> withdraw(int amount) throws AtmException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive: " + amount);
        }

        if (amount > getBalance()) {
            throw new AtmException("Insufficient funds. Requested: " + amount + ", available: " + getBalance());
        }

        List<Banknote> result = new ArrayList<>();
        int remaining = amount;

        // Проходим по номиналам от большего к меньшему
        for (BanknoteCell cell : cells.values()) {
            if (remaining == 0) {
                break;
            }

            int nominal = cell.getNominal();
            int maxCount = remaining / nominal;
            int availableCount = cell.getCount();
            int countToWithdraw = Math.min(maxCount, availableCount);

            if (countToWithdraw > 0) {
                cell.withdraw(countToWithdraw);
                for (int i = 0; i < countToWithdraw; i++) {
                    result.add(new Banknote(nominal));
                }
                remaining -= countToWithdraw * nominal;
            }
        }

        if (remaining != 0) {
            // Не удалось выдать сумму - возвращаем банкноты обратно
            rollbackWithdraw(result);
            throw new AtmException("Cannot dispense amount " + amount + ". Remaining: " + remaining);
        }

        return result;
    }

    /**
     * Вернуть банкноты обратно в хранилище (откат операции).
     */
    private void rollbackWithdraw(List<Banknote> banknotes) {
        for (Banknote banknote : banknotes) {
            BanknoteCell cell = cells.get(banknote.getNominal());
            if (cell != null) {
                cell.add(1);
            }
        }
    }

    /**
     * Получить общий баланс.
     */
    public int getBalance() {
        return cells.values().stream()
                .mapToInt(BanknoteCell::getTotalAmount)
                .sum();
    }

    /**
     * Получить состояние всех ячеек.
     */
    public Map<Integer, Integer> getState() {
        return cells.values().stream()
                .collect(Collectors.toMap(
                        BanknoteCell::getNominal,
                        BanknoteCell::getCount
                ));
    }

    @Override
    public String toString() {
        return "CashStorage{balance=" + getBalance() + ", cells=" + cells + "}";
    }
}
