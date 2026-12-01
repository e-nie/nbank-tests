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

}
