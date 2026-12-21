package ui.pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import common.utils.RetryUtils;
import lombok.Getter;
import ui.elements.UserBadge;

import java.util.List;

import static com.codeborne.selenide.Selenide.$;

@Getter
public class AdminPanel extends BasePage<AdminPanel> {
    private SelenideElement adminPanelText = $(Selectors.byText("Admin Panel"));
    private SelenideElement addUserButton = $(Selectors.byText("Add User"));


    @Override
    public String url() {
        return "/admin";
    }

    ;


    public AdminPanel createUser(String usernme, String password) {
        usernameInput.sendKeys(usernme);
        passwordInput.sendKeys(password);
        addUserButton.click();
        return this;
    }

    public List<UserBadge> getAllUsers() {
        ElementsCollection elementsCollection = $(Selectors.byText("All Users")).parent().findAll("li");
        return generatePageElements(elementsCollection, UserBadge::new);
    }

    public UserBadge findUserByUsername(String username) {
        return RetryUtils.retry(
                ()-> getAllUsers().stream().filter(it -> it.getUsername().equals(username)).findAny().orElse(null),
                result-> result != null,
                3,
                1000
        );

    }

    /**
     public AdminPanel shouldContainUser(String username) {
     $(Selectors.byText("All Users")).parent().findAll("li")
     .findBy(Condition.text(username)).shouldBe(Condition.visible);
     return this;
     }
     **/



    public AdminPanel shouldContainUser(String username) {
        $(Selectors.byText("All Users")).parent()
                .$(Selectors.byXpath("./li[text() = '" + username + "']"))
                .shouldBe(Condition.visible);
        return this;
    }
}
