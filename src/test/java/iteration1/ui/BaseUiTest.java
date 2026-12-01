package iteration1.ui;

import common.annotations.Environments;
import common.extensions.AdminSessionExtension;
import common.extensions.BrowserMatchExtension;
import common.extensions.EnvironmentExtension;
import common.extensions.UserSessionExtension;
import iteration1.api.BaseTest;
import org.junit.jupiter.api.extension.ExtendWith;

@Environments({"desktop", "mobile"})
@ExtendWith(AdminSessionExtension.class)
@ExtendWith(UserSessionExtension.class)
@ExtendWith(BrowserMatchExtension.class)
@ExtendWith(EnvironmentExtension.class)
public class BaseUiTest extends BaseTest {

}
