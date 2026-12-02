package common.extensions;

import api.models.CreateUserRequest;
import api.steps.AdminSteps;
import api.steps.UserSteps;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import ui.pages.BasePage;

import java.util.LinkedList;
import java.util.List;

public class UserSessionExtension implements BeforeEachCallback {
    @Override
    public void beforeEach(ExtensionContext extensionContext) throws Exception {
        //проверить что есть у теста аннотация UserSession
        UserSession annotation = extensionContext
                .getRequiredTestMethod()
                .getAnnotation(UserSession.class);
        //Если над методом аннотации нет, попробуй найти её над классом.
        if (annotation == null) {
            annotation = extensionContext
                    .getRequiredTestClass()
                    .getAnnotation(UserSession.class);
        }

        //Если аннотация нашлась любым способом, выполни подготовку пользователя.
        if (annotation != null) {
            int userCount = annotation.value();

            SessionStorage.clear();

            List<CreateUserRequest> users = new LinkedList<>();

            for (int i = 0; i < userCount; i++) {
                CreateUserRequest user = AdminSteps.createUser();
                users.add(user);
            }

            SessionStorage.addUsers(users);

            if (annotation.createAccount()) {
                for (CreateUserRequest user : users) {
                    for (int i = 0; i < annotation.accounts(); i++) {
                        UserSteps.createAccount(user);
                    }
                }
            }

            int authAsUser = annotation.auth();

            BasePage.authAsUser(SessionStorage.getUser(authAsUser));
        }
    }
}
