package ru.netology.page;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

public class TransferPage {
    private final SelenideElement amountInput = $("[data-test-id=amount] input");
    private final SelenideElement fromInput = $("[data-test-id=from] input");
    private final SelenideElement transferButton = $("[data-test-id=action-transfer]");
    private final SelenideElement cancelButton = $("[data-test-id=action-cancel]");
    private final SelenideElement errorNotification = $("[data-test-id=error-notification]");

    public TransferPage() {
        amountInput.shouldBe(visible);
    }

    public DashboardPage makeValidTransfer(int amount, String fromCardNumber) {
        makeTransfer(amount, fromCardNumber);
        return new DashboardPage();
    }

    public void makeTransfer(int amount, String fromCardNumber) {
        amountInput.setValue(String.valueOf(amount));
        fromInput.setValue(fromCardNumber);
        transferButton.click();
    }

    public void shouldShowError(String expectedText) {
        errorNotification.shouldBe(visible).shouldHave(text(expectedText));
    }

    public DashboardPage cancelTransfer() {
        cancelButton.click();
        return new DashboardPage();
    }
}