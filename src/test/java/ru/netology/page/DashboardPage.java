package ru.netology.page;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class DashboardPage {
    private final SelenideElement header = $("[data-test-id=dashboard]");
    private final ElementsCollection cards = $$(".list__item");
    private final SelenideElement reloadButton = $("[data-test-id=action-reload]");

    private final String balanceStart = "баланс: ";
    private final String balanceFinish = " р.";

    public DashboardPage() {
        header.shouldBe(visible);
    }

    public int getCardBalance(int index) {
        String text = cards.get(index).getText();
        return extractBalance(text);
    }

    public int getCardBalanceByLastFourDigits(String lastFourDigits) {
        SelenideElement card = cards.findBy(com.codeborne.selenide.Condition.text(lastFourDigits))
                .shouldBe(com.codeborne.selenide.Condition.visible);
        return extractBalance(card.getText());

    }

    public TransferPage selectCardToTransfer(int index) {
        cards.get(index).$("[data-test-id=action-deposit]").click();
        return new TransferPage();
    }

    public TransferPage selectCardToTransferByLastFourDigits(String lastFourDigits) {
        cards.findBy(com.codeborne.selenide.Condition.text(lastFourDigits))
                .$("[data-test-id=action-deposit]")
                .click();
        return new TransferPage();
    }

    public DashboardPage reload() {
        reloadButton.click();
        header.shouldBe(visible);
        return this;
    }

    private int extractBalance(String text) {
        int start = text.indexOf(balanceStart);
        int finish = text.indexOf(balanceFinish);
        String value = text.substring(start + balanceStart.length(), finish);
        return Integer.parseInt(value);
    }
}