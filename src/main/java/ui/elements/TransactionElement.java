package ui.elements;

import com.codeborne.selenide.SelenideElement;
import lombok.Getter;
import org.openqa.selenium.By;

@Getter
public class TransactionElement extends BaseElement {
    private final String transactionText;
    private final SelenideElement repeatButton;

    public TransactionElement(SelenideElement element) {
        super(element);
        transactionText = element.getText().split("\n")[0];
        repeatButton = find(By.tagName("button"));
    }

    public TransactionElement repeat() {
        repeatButton.click();
        return this;
    }
}