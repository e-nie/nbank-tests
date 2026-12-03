package iteration1.ui;

import common.annotations.UiEnvironment;
import common.extensions.AdminSessionExtension;
import common.extensions.BrowserMatchExtension;
import common.extensions.UiEnvironmentExtension;
import common.extensions.UserSessionExtension;
import iteration1.api.BaseTest;
import org.junit.jupiter.api.extension.ExtendWith;

@UiEnvironment
@ExtendWith(AdminSessionExtension.class)
@ExtendWith(UserSessionExtension.class)
@ExtendWith(BrowserMatchExtension.class)
@ExtendWith(UiEnvironmentExtension.class)
public class BaseUiTest extends BaseTest {
    @BeforeAll
    public static void setupSelenoid() {
        Configuration.remote = Config.getProperty("uiRemote");
        Configuration.baseUrl = Config.getProperty("uiBaseUrl");
        Configuration.browser = Config.getProperty("browser");
        Configuration.browserSize = Config.getProperty("browserSize");
        Configuration.proxyEnabled = true;

        Configuration.browserCapabilities.setCapability("selenoid:options",
                Map.of("enableVNC", true, "enableLog", true));
    }

    @AfterEach
    void tearDown() {
        closeWebDriver();
    }


    public void authAsUser(String username, String password){
        Selenide.open("/");
        String userAuthHeader = RequestSpecs.getUserAuthHeader(username, password);
        //save the token in localstorage
        executeJavaScript("localStorage.setItem('authToken', arguments[0])", userAuthHeader);
    }

    public void authAsUser(CreateUserRequest createUserRequest){
        authAsUser(createUserRequest.getUsername(), createUserRequest.getPassword());
    }

}
