package iteration1.ui;

import api.models.CreateAccountResponse;
import api.models.CreateUserRequest;
import api.steps.AdminSteps;
import api.steps.UserSteps;
import com.codeborne.selenide.Selenide;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import org.junit.jupiter.api.Test;
import ui.pages.BankAlerts;
import ui.pages.UserDashboardPage;

import java.util.List;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

public class CreateAccountTest extends BaseUiTest {
    @Test
    @UserSession
    public void userCanCreateAccountTest() {

        //save page instance in a variable
        UserDashboardPage dashboardPage =  new UserDashboardPage().open().createNewAccount();

        List<CreateAccountResponse> createdAccounts = SessionStorage.getSteps()
                .getAllAccounts();

        assertThat(createdAccounts).hasSize(1);

        //assert alert in the same object
        dashboardPage.checkAlertMessageAndAccept(BankAlerts.NEW_ACCOUNT_CREATED.getMessage() + createdAccounts.getFirst().getAccountNumber());

        assertThat(createdAccounts.getFirst().getBalance()).isZero();
    }


}
