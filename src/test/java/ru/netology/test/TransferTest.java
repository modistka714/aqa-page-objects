package ru.netology.test;

import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.netology.page.DashboardPage;
import ru.netology.page.LoginPage;
import ru.netology.page.TransferPage;

import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TransferTest {
    private static final String LOGIN = "vasya";
    private static final String PASSWORD = "qwerty123";
    private static final String VERIFICATION_CODE = "12345";
    private static final String FIRST_CARD = "5559 0000 0000 0001";
    private static final String SECOND_CARD = "5559 0000 0000 0002";

    @BeforeEach
    void setUp() {
        Configuration.browserSize = "1280x800";
        open("http://localhost:9999");
    }

    @Test
    void shouldTransferFromSecondToFirstCard() {
        DashboardPage dashboardPage = new LoginPage()
                .validLogin(LOGIN, PASSWORD)
                .validVerify(VERIFICATION_CODE);

        int initialFirstBalance = dashboardPage.getCardBalanceByLastFourDigits("0001");
        int initialSecondBalance = dashboardPage.getCardBalanceByLastFourDigits("0002");
        int amount = 5000;

        TransferPage transferPage = dashboardPage.selectCardToTransferByLastFourDigits("0001");
        DashboardPage updatedDashboard = transferPage.makeValidTransfer(amount, SECOND_CARD);

        int expectedFirstBalance = initialFirstBalance + amount;
        int expectedSecondBalance = initialSecondBalance - amount;

        assertEquals(expectedFirstBalance, updatedDashboard.getCardBalanceByLastFourDigits("0001"));
        assertEquals(expectedSecondBalance, updatedDashboard.getCardBalanceByLastFourDigits("0002"));
    }

    @Test
    void shouldTransferFromFirstToSecondCard() {
        DashboardPage dashboardPage = new LoginPage()
                .validLogin(LOGIN, PASSWORD)
                .validVerify(VERIFICATION_CODE);

        int initialFirstBalance = dashboardPage.getCardBalanceByLastFourDigits("0001");
        int initialSecondBalance = dashboardPage.getCardBalanceByLastFourDigits("0002");
        int amount = 5000;

        TransferPage transferPage = dashboardPage.selectCardToTransferByLastFourDigits("0002");
        DashboardPage updatedDashboard = transferPage.makeValidTransfer(amount, FIRST_CARD);

        assertEquals(initialFirstBalance - amount, updatedDashboard.getCardBalanceByLastFourDigits("0001"));
        assertEquals(initialSecondBalance + amount, updatedDashboard.getCardBalanceByLastFourDigits("0002"));
    }

    @Test
    void shouldShowErrorWhenTransferExceedsBalance() {
        DashboardPage dashboardPage = new LoginPage()
                .validLogin(LOGIN, PASSWORD)
                .validVerify(VERIFICATION_CODE);

        int initialSecondBalance = dashboardPage.getCardBalanceByLastFourDigits("0002");
        int amount = initialSecondBalance + 1000;

        TransferPage transferPage = dashboardPage.selectCardToTransferByLastFourDigits("0001");
        transferPage.makeTransfer(amount, SECOND_CARD);
        transferPage.shouldShowError();
    }
}