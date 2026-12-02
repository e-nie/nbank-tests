package iteration1.ui;

import common.annotations.Environments;
import common.extensions.*;
import iteration1.api.BaseTest;
import org.junit.jupiter.api.extension.ExtendWith;

@Environments({"desktop", "mobile"})
@ExtendWith(AdminSessionExtension.class)
@ExtendWith(UserSessionExtension.class)
@ExtendWith(BrowserMatchExtension.class)
@ExtendWith(EnvironmentExtension.class)
@ExtendWith(MockResponseExtension.class)

public class BaseUiTest extends BaseTest {

}
