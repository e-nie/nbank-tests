package iteration2.ui;

import api.enums.AlertMessage;
import api.generators.TestDataGenerator;
import api.models.CreateAccountResponse;
import api.skeleton.Endpoint;
import api.steps.UserSteps;
import com.codeborne.selenide.WebDriverRunner;
import common.annotations.MockResponse;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import iteration1.ui.BaseUiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ui.pages.UserDashboardPage;

import java.util.concurrent.atomic.AtomicInteger;


import static com.codeborne.selenide.WebDriverRunner.getSelenideProxy;
import static com.codeborne.selenide.proxy.RequestMatcher.HttpMethod.POST;
import static com.codeborne.selenide.proxy.RequestMatchers.urlEndsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;

@UserSession(createAccount = true)
    /* Теперь перед каждым запуском этого параметризованного теста extension будет:
    очистить SessionStorage;
    создать пользователя;
    создать ему аккаунт;
    авторизовать этого пользователя.
    */
public class DepositTest extends BaseUiTest {
    private static final int INTERNAL_SERVER_ERROR = 500;
    private static final String INTERNAL_SERVER_ERROR_RESPONSE = "{\"error\":\"Internal Server Error\"}";

    @DisplayName("TC-01: Successful deposit with valid amounts")
    @ParameterizedTest
    @ValueSource(doubles = {5000, 0.01})
    public void userCanMakeDepositViaUiWithValidAmountTest(double amount) {
        //1 . Prepare the test data via API:

        CreateAccountResponse[] accountsBeforeDeposit = UserSteps.getAccounts(SessionStorage.getUser());
        assertEquals(1, accountsBeforeDeposit.length);
        assertEquals(0.0, accountsBeforeDeposit[0].getBalance());


        new UserDashboardPage()
                .open()
                .makeDeposit(amount)
                .checkAlertMessageAndAccept(String.format(AlertMessage.SUCCESSFUL_DEPOSIT.getMessage(), amount,
                        accountsBeforeDeposit[0].getAccountNumber()));


        CreateAccountResponse[] accountsAfterDeposit = UserSteps.getAccounts(SessionStorage.getUser());

        assertEquals(1, accountsAfterDeposit.length);

        assertEquals(accountsBeforeDeposit[0].getBalance() + amount,
                accountsAfterDeposit[0].getBalance());
    }

    @DisplayName("TC-02: Deposit amount exceeds 5000")
    @ParameterizedTest
    @ValueSource(doubles = {5000.01})
    public void userCannotMakeDepositAboveMaximumAmountViaUiTest(double amount) {
        CreateAccountResponse[] accountsBeforeDeposit = UserSteps.getAccounts(SessionStorage.getUser());
        assertEquals(1, accountsBeforeDeposit.length);
        assertEquals(0.0, accountsBeforeDeposit[0].getBalance());

        new UserDashboardPage()
                .open()
                .makeDeposit(amount)
                .checkAlertMessageAndAccept(AlertMessage.DEPOSIT_AMOUNT_TOO_HIGH_UI.getMessage());


        CreateAccountResponse[] accountsAfterDeposit = UserSteps.getAccounts(SessionStorage.getUser());

        assertEquals(1, accountsAfterDeposit.length);

        assertEquals(accountsBeforeDeposit[0].getBalance(),
                accountsAfterDeposit[0].getBalance());
    }

    @DisplayName("TC-03: Deposit with invalid amount")
    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", ""})
    public void userCannotMakeDepositWithInvalidAmountViaUiTest(String amount) {
        CreateAccountResponse[] accountsBeforeDeposit = UserSteps.getAccounts(SessionStorage.getUser());
        assertEquals(1, accountsBeforeDeposit.length);
        assertEquals(0.0, accountsBeforeDeposit[0].getBalance());

        new UserDashboardPage()
                .open()
                .makeDeposit(amount)
                .checkAlertMessageAndAccept(AlertMessage.INVALID_DEPOSIT_AMOUNT.getMessage());

        CreateAccountResponse[] accountsAfterDeposit = UserSteps.getAccounts(SessionStorage.getUser());

        assertEquals(1, accountsAfterDeposit.length);

        assertEquals(accountsBeforeDeposit[0].getBalance(), accountsAfterDeposit[0].getBalance());
    }

    @DisplayName("TC-04: Deposit without selecting an account")
    @Test
    public void userCannotMakeDepositWithoutSelectingAccountViaUiTest() {

        CreateAccountResponse[] accountsBeforeDeposit = UserSteps.getAccounts(SessionStorage.getUser());
        assertEquals(1, accountsBeforeDeposit.length);
        assertEquals(0.0, accountsBeforeDeposit[0].getBalance());

        double amount = TestDataGenerator.generateDepositAmount();

        new UserDashboardPage()
                .open()
                .makeDepositWithoutSelectingAccount(amount)
                .checkAlertMessageAndAccept(AlertMessage.ACCOUNT_NOT_SELECTED.getMessage());

        CreateAccountResponse[] accountsAfterDeposit = UserSteps.getAccounts(SessionStorage.getUser());

        assertEquals(1, accountsAfterDeposit.length);

        assertEquals(accountsBeforeDeposit[0].getBalance(),
                accountsAfterDeposit[0].getBalance());
    }

    @UserSession(value = 2, createAccount = true, auth = 1)
    @DisplayName("TC-05: User can see only the owned accounts")
    @Test
    public void userCanSeeOnlyOwnedAccountsViaUiTest() {
        CreateAccountResponse accountA =
                SessionStorage.getSteps(1).getAllAccounts().getFirst();

        CreateAccountResponse accountB =
                SessionStorage.getSteps(2).getAllAccounts().getFirst();


        new UserDashboardPage()
                .open()
                .openDepositForm()
                .shouldSeeAccount(accountA.getAccountNumber())
                .shouldNotSeeAccount(accountB.getAccountNumber());
    }

    @MockResponse("deposit-error")
    @DisplayName("TC-06: Error handling when deposit fails")
    @Test
    public void userSeesErrorWhenDepositFailsViaUiTest() {
        CreateAccountResponse[] accountsBeforeDeposit = UserSteps.getAccounts(SessionStorage.getUser());
        assertEquals(1, accountsBeforeDeposit.length);
        assertEquals(0.0, accountsBeforeDeposit[0].getBalance());


        double amount = TestDataGenerator.generateDepositAmount();

        UserDashboardPage dashboard = new UserDashboardPage()
                .open()
                .fillDepositForm(amount);

        //сохраняем URL до депозита
        String urlBeforeDeposit = WebDriverRunner.url();

        AtomicInteger mockedRequests = new AtomicInteger(0);

        // Mock server error
        getSelenideProxy().responseMocker().mockText(
                "deposit-error",
                urlEndsWith(POST, Endpoint.DEPOSIT.getUrl()),
                INTERNAL_SERVER_ERROR,
                () -> {
                    mockedRequests.incrementAndGet();
                    return INTERNAL_SERVER_ERROR_RESPONSE;
                }
        );
        //Submit deposit and verify error message
        dashboard.submitDeposit()
                .checkAlertMessageAndAccept(AlertMessage.DEPOSIT_UNSUCCESSFUL.getMessage());


        // Verify that Selenide Proxy intercepted the deposit request exactly once
        assertEquals(1, mockedRequests.get());

        //Verify that the user remains on the deposit page
        assertEquals(urlBeforeDeposit, WebDriverRunner.url());
        dashboard.shouldShowDepositForm();

        // Verify that account balance remains unchanged after failed deposit
        CreateAccountResponse[] accountsAfterDeposit = UserSteps.getAccounts(SessionStorage.getUser());

        assertEquals(1, accountsAfterDeposit.length);
        assertEquals(accountsBeforeDeposit[0].getBalance(), accountsAfterDeposit[0].getBalance());
    }
}