package com.example.atm;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Банкомат (ATM).
 * Основной класс, предоставляющий публичный интерфейс для работы с банкоматом.
 */
public class Atm {
    private final CashStorage cashStorage;

    /**
     * Создать банкомат с заданными номиналами банкнот.
     * @param nominals поддерживаемые номиналы
     */
    public Atm(Collection<Integer> nominals) {
        if (nominals == null || nominals.isEmpty()) {
            throw new IllegalArgumentException("Nominals cannot be empty");
        }
        this.cashStorage = new CashStorage(nominals);
    }

    /**
     * Создать банкомат с заданными номиналами банкнот.
     * @param nominals поддерживаемые номиналы
     */
    public Atm(int... nominals) {
        this(Arrays.stream(nominals).boxed().toList());
    }

    /**
     * Принять банкноты в банкомат.
     * @param banknotes список банкнот для внесения
     * @throws IllegalArgumentException если банкнота неподдерживаемого номинала
     */
    public void accept(List<Banknote> banknotes) {
        if (banknotes == null || banknotes.isEmpty()) {
            return;
        }
        cashStorage.accept(banknotes);
    }

    /**
     * Принять одну банкноту.
     */
    public void accept(Banknote banknote) {
        accept(List.of(banknote));
    }

    /**
     * Выдать запрошенную сумму.
     * @param amount запрашиваемая сумма
     * @return список выданных банкнот
     * @throws AtmException если сумму невозможно выдать
     */
    public List<Banknote> withdraw(int amount) throws AtmException {
        return cashStorage.withdraw(amount);
    }

    /**
     * Получить текущий баланс банкомата.
     * @return сумма всех денежных средств
     */
    public int getBalance() {
        return cashStorage.getBalance();
    }

    /**
     * Получить состояние хранилища (номинал -> количество).
     */
    public java.util.Map<Integer, Integer> getState() {
        return cashStorage.getState();
    }

    @Override
    public String toString() {
        return "Atm{balance=" + getBalance() + ", state=" + getState() + "}";
    }
}
