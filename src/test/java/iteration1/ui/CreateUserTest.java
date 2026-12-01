package iteration1.ui;

import api.generators.RandomModelGenerator;
import api.models.CreateUserRequest;
import api.models.CreateUserResponse;
import api.models.comparison.ModelAssertions;
import api.steps.AdminSteps;
import com.codeborne.selenide.Condition;
import common.annotations.AdminSession;
import common.extensions.AdminSessionExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ui.pages.AdminPanel;
import ui.pages.BankAlerts;

import static com.codeborne.selenide.Selenide.Wait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CreateUserTest extends BaseUiTest {

    @Test
    @AdminSession
    public void adminCanCreateUserTest() {
        CreateUserRequest newUser = RandomModelGenerator.generate(CreateUserRequest.class);

        AdminPanel adminPanel = new AdminPanel().open()
                .createUser(newUser.getUsername(), newUser.getPassword())
                .checkAlertMessageAndAccept(
                        BankAlerts.USER_CREATED_SUCCESSFULLY.getMessage());

        Wait().until(driver -> adminPanel.getAllUsers().stream()
                .anyMatch(userBadge ->
                        userBadge.getUsername().equals(newUser.getUsername())));


        //STEP 5: Verify that the user was also successfully created via the API
        CreateUserResponse createdUser = AdminSteps.getAllUsers().stream()
                .filter(user -> user.getUsername().equals(newUser.getUsername()))
                .findFirst().get();

        ModelAssertions.assertThatModels(newUser, createdUser).match();
    }

    @Test
    @AdminSession //JUnit Extension
    public void adminCannotCreateUserWithInvalidDataTest() {

        CreateUserRequest newUser = RandomModelGenerator.generate(CreateUserRequest.class);

        //create invalid userName
        newUser.setUsername("a");

        assertTrue(new AdminPanel().open().createUser(newUser.getUsername(), newUser.getPassword())
                .checkAlertMessageAndAccept(BankAlerts.USERNAME_MUST_BE_BETWEEN_3_AND_15_CHARACTERS.getMessage())
                .getAllUsers().stream().noneMatch(userBadge -> userBadge.getUsername().equals(newUser.getUsername())));

        //STEP 5: Verify that the user was also NOT created via the API


        long usersWithSameUsernameAsNewUser = AdminSteps.getAllUsers().stream()
                .filter(user -> user.getUsername().equals(newUser.getUsername()))
                .count();
        assertThat(usersWithSameUsernameAsNewUser).isZero();
    }
}
