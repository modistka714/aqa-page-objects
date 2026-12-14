package ru.netology.test;

import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.netology.data.DataHelper;
import ru.netology.page.DashboardPage;
import ru.netology.page.LoginPage;
import ru.netology.page.TransferPage;

import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TransferTest {

    @BeforeEach
    void setUp() {
        Configuration.browserSize = "1280x800";
        open("http://localhost:9999");
    }

    @Test
    void shouldTransferFromSecondToFirstCard() {
        var authInfo = DataHelper.getAuthInfo();
        var verificationCode = DataHelper.getVerificationCode();
        var firstCard = DataHelper.getFirstCardInfo();
        var secondCard = DataHelper.getSecondCardInfo();

        DashboardPage dashboardPage = new LoginPage()
                .validLogin(authInfo.getLogin(), authInfo.getPassword())
                .validVerify(verificationCode.getCode());

        int initialFirstBalance = dashboardPage.getCardBalanceByLastFourDigits(firstCard.getLastFourDigits());
        int initialSecondBalance = dashboardPage.getCardBalanceByLastFourDigits(secondCard.getLastFourDigits());
        int amount = DataHelper.generateValidAmount(initialSecondBalance);

        TransferPage transferPage = dashboardPage.selectCardToTransferByLastFourDigits(firstCard.getLastFourDigits());
        DashboardPage updatedDashboard = transferPage.makeValidTransfer(amount, secondCard.getCardNumber());

        int expectedFirstBalance = initialFirstBalance + amount;
        int expectedSecondBalance = initialSecondBalance - amount;

        assertEquals(expectedFirstBalance, updatedDashboard.getCardBalanceByLastFourDigits(firstCard.getLastFourDigits()));
        assertEquals(expectedSecondBalance, updatedDashboard.getCardBalanceByLastFourDigits(secondCard.getLastFourDigits()));
    }

    @Test
    void shouldTransferFromFirstToSecondCard() {
        var authInfo = DataHelper.getAuthInfo();
        var verificationCode = DataHelper.getVerificationCode();
        var firstCard = DataHelper.getFirstCardInfo();
        var secondCard = DataHelper.getSecondCardInfo();

        DashboardPage dashboardPage = new LoginPage()
                .validLogin(authInfo.getLogin(), authInfo.getPassword())
                .validVerify(verificationCode.getCode());

        int initialFirstBalance = dashboardPage.getCardBalanceByLastFourDigits(firstCard.getLastFourDigits());
        int initialSecondBalance = dashboardPage.getCardBalanceByLastFourDigits(secondCard.getLastFourDigits());
        int amount = DataHelper.generateValidAmount(initialFirstBalance);

        TransferPage transferPage = dashboardPage.selectCardToTransferByLastFourDigits(secondCard.getLastFourDigits());
        DashboardPage updatedDashboard = transferPage.makeValidTransfer(amount, firstCard.getCardNumber());

        assertEquals(initialFirstBalance - amount, updatedDashboard.getCardBalanceByLastFourDigits(firstCard.getLastFourDigits()));
        assertEquals(initialSecondBalance + amount, updatedDashboard.getCardBalanceByLastFourDigits(secondCard.getLastFourDigits()));
    }

    @Test
    void shouldShowErrorWhenTransferExceedsBalance() {
        var authInfo = DataHelper.getAuthInfo();
        var verificationCode = DataHelper.getVerificationCode();
        var firstCard = DataHelper.getFirstCardInfo();
        var secondCard = DataHelper.getSecondCardInfo();

        DashboardPage dashboardPage = new LoginPage()
                .validLogin(authInfo.getLogin(), authInfo.getPassword())
                .validVerify(verificationCode.getCode());

        int initialSecondBalance = dashboardPage.getCardBalanceByLastFourDigits(secondCard.getLastFourDigits());
        int amount = DataHelper.generateInvalidAmount(initialSecondBalance);

        TransferPage transferPage = dashboardPage.selectCardToTransferByLastFourDigits(firstCard.getLastFourDigits());
        transferPage.makeTransfer(amount, secondCard.getCardNumber());
        transferPage.shouldShowError("Ошибка!");
    }
}
