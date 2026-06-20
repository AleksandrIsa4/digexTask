package com.example.atm;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для банкомата.
 */
class AtmTest {

    @Test
    void testAcceptAndBalance() {
        Atm atm = new Atm(100, 500, 1000, 5000);

        atm.accept(new Banknote(100));
        atm.accept(new Banknote(100));
        atm.accept(new Banknote(500));
        atm.accept(List.of(new Banknote(1000), new Banknote(5000)));

        assertEquals(6700, atm.getBalance());
    }

    @Test
    void testWithdrawMinimalBanknotes() {
        Atm atm = new Atm(100, 500, 1000, 5000);

        for (int i = 0; i < 10; i++) atm.accept(new Banknote(100));
        for (int i = 0; i < 5; i++) atm.accept(new Banknote(500));
        for (int i = 0; i < 3; i++) atm.accept(new Banknote(1000));
        for (int i = 0; i < 2; i++) atm.accept(new Banknote(5000));

        List<Banknote> withdrawn;
        try {
            withdrawn = atm.withdraw(6200);
        } catch (AtmException e) {
            fail("Should not throw: " + e.getMessage());
            return;
        }

        assertEquals(4, withdrawn.size());
    }

    @Test
    void testWithdrawInsufficientFunds() {
        Atm atm = new Atm(100, 500, 1000);
        atm.accept(new Banknote(100));
        atm.accept(new Banknote(500));

        assertThrows(AtmException.class, () -> atm.withdraw(1000));
    }

    @Test
    void testWithdrawImpossibleAmount() {
        Atm atm = new Atm(500, 1000);
        atm.accept(new Banknote(500));
        atm.accept(new Banknote(1000));

        assertThrows(AtmException.class, () -> atm.withdraw(300));
    }

    @Test
    void testWithdrawExactAmount() {
        Atm atm = new Atm(100, 500, 1000);
        atm.accept(new Banknote(100));
        atm.accept(new Banknote(500));
        atm.accept(new Banknote(1000));

        List<Banknote> withdrawn;
        try {
            withdrawn = atm.withdraw(600);
        } catch (AtmException e) {
            fail("Should not throw: " + e.getMessage());
            return;
        }

        assertEquals(2, withdrawn.size());
    }

    @Test
    void testWithdrawAfterWithdraw() {
        Atm atm = new Atm(100, 500, 1000);

        // Вносим: 3×100 + 2×500 + 1×1000 = 2300
        atm.accept(List.of(new Banknote(100), new Banknote(100), new Banknote(100)));
        atm.accept(List.of(new Banknote(500), new Banknote(500)));
        atm.accept(new Banknote(1000));

        assertEquals(2300, atm.getBalance());

        // Выдаём 700 (500 + 100 + 100) → остаток 1600
        List<Banknote> first;
        try {
            first = atm.withdraw(700);
        } catch (AtmException e) {
            fail("Should not throw: " + e.getMessage());
            return;
        }
        assertEquals(3, first.size());
        assertEquals(1600, atm.getBalance());

        // Выдаём 500 → остаток 1100
        List<Banknote> second;
        try {
            second = atm.withdraw(500);
        } catch (AtmException e) {
            fail("Should not throw: " + e.getMessage());
            return;
        }
        assertEquals(1, second.size());
        assertEquals(1100, atm.getBalance());
    }

    @Test
    void testGetState() {
        Atm atm = new Atm(100, 500, 1000);

        atm.accept(List.of(new Banknote(100), new Banknote(100), new Banknote(100)));
        atm.accept(List.of(new Banknote(500), new Banknote(500)));

        var state = atm.getState();

        assertEquals(3, state.get(100));
        assertEquals(2, state.get(500));
        assertEquals(0, state.get(1000));
    }

    @Test
    void testInvalidNominal() {
        assertThrows(IllegalArgumentException.class, () -> new Banknote(0));
        assertThrows(IllegalArgumentException.class, () -> new Banknote(-100));
    }

    @Test
    void testUnsupportedNominal() {
        Atm atm = new Atm(100, 500, 1000);
        assertThrows(IllegalArgumentException.class, () -> atm.accept(new Banknote(50)));
    }

    @Test
    void testWithdrawZeroAmount() {
        Atm atm = new Atm(100, 500);
        atm.accept(new Banknote(100));
        assertThrows(IllegalArgumentException.class, () -> atm.withdraw(0));
    }

    @Test
    void testComplexWithdraw() {
        Atm atm = new Atm(50, 100, 200, 500, 1000, 2000, 5000);

        for (int i = 0; i < 20; i++) atm.accept(new Banknote(50));
        for (int i = 0; i < 20; i++) atm.accept(new Banknote(100));
        for (int i = 0; i < 20; i++) atm.accept(new Banknote(200));
        for (int i = 0; i < 10; i++) atm.accept(new Banknote(500));
        for (int i = 0; i < 10; i++) atm.accept(new Banknote(1000));
        for (int i = 0; i < 5; i++) atm.accept(new Banknote(2000));
        for (int i = 0; i < 3; i++) atm.accept(new Banknote(5000));

        int initialBalance = atm.getBalance();

        try {
            atm.withdraw(12750);
            atm.withdraw(3450);
            atm.withdraw(8900);
        } catch (AtmException e) {
            fail("Should not throw: " + e.getMessage());
            return;
        }

        assertTrue(atm.getBalance() < initialBalance);
    }
}
