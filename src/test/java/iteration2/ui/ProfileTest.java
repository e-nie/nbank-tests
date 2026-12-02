package iteration2.ui;

import api.enums.AlertMessage;
import api.generators.TestDataGenerator;
import api.models.ChangeProfileRequest;
import api.models.CreateUserRequest;
import api.models.GetProfileResponse;
import api.specs.ResponseSpecs;
import api.steps.AdminSteps;
import api.steps.UserSteps;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import iteration1.ui.BaseUiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ui.components.HeaderComponent;
import ui.pages.ProfilePage;
import ui.pages.UserDashboardPage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static ui.pages.BasePage.authAsUser;

@UserSession
public class ProfileTest extends BaseUiTest {

    private static final String DEFAULT_USER_NAME = "Noname";

    @DisplayName("TC-07: Successful profile name update")
    @Test
    public void userCanUpdateProfileNameViaUiTest() {
        GetProfileResponse userProfileBeforeUpdate = UserSteps.getProfile(SessionStorage.getUser());

        assertNull(userProfileBeforeUpdate.getName());

        String newProfileName = TestDataGenerator.generateProfileName();

        new UserDashboardPage().open()
                .getHeader()
                .shouldSeeUserName(DEFAULT_USER_NAME)
                .openProfile()
                .enterName(newProfileName)
                .shouldHaveName(newProfileName)
                .saveChanges()
                .checkAlertMessageAndAccept(AlertMessage.PROFILE_NAME_UPDATED_SUCCESSFULLY.getMessage());

        //verify the name is also updated in API
        GetProfileResponse userProfileAfterUpdate = UserSteps.getProfile(SessionStorage.getUser());

        assertEquals(newProfileName, userProfileAfterUpdate.getName());
    }

    @DisplayName("TC-08: Profile name with invalid number of words")
    @ParameterizedTest
    @ValueSource(strings = {"Anna", "Anna Maria Schmidt"})
    public void userCannotUpdateProfileNameWithInvalidNumberOfWordsViaUiTest(String invalidName) {
        GetProfileResponse userProfileBeforeUpdate = UserSteps.getProfile(SessionStorage.getUser());

        assertNull(userProfileBeforeUpdate.getName());

        new UserDashboardPage().open()
                .getHeader()
                .shouldSeeUserName(DEFAULT_USER_NAME)
                .openProfile()
                .enterName(invalidName)
                .saveChanges()
                .checkAlertMessageAndAccept(AlertMessage.INVALID_PROFILE_NAME.getMessage());

        //verify the name was NOT updated in API
        GetProfileResponse userProfileAfterUpdate = UserSteps.getProfile(SessionStorage.getUser());

        assertNull(userProfileAfterUpdate.getName());
    }

    @DisplayName("TC-09: Profile name is empty")
    @Test
    public void userCannotUpdateProfileNameWithEmptyNameViaUiTest() {

        GetProfileResponse userProfileBeforeUpdate = UserSteps.getProfile(SessionStorage.getUser());

        assertNull(userProfileBeforeUpdate.getName());


        String newEmptyProfileName = "";

        new UserDashboardPage()
                .open()
                .getHeader()
                .shouldSeeUserName(DEFAULT_USER_NAME)
                .openProfile()
                .enterName(newEmptyProfileName)
                .saveChanges()
                .checkAlertMessageAndAccept(AlertMessage.INVALID_PROFILE_NAME_INPUT.getMessage());

        //verify the name was not updated in API
        GetProfileResponse userProfileAfterUpdate = UserSteps.getProfile(SessionStorage.getUser());

        assertNull(userProfileAfterUpdate.getName());
    }

    @DisplayName("TC-10: New profile name is the same as the current name")
    @Test
    public void userCannotUpdateProfileWithSameNameViaUiTest() {
        CreateUserRequest user = SessionStorage.getUser();

        String profileName = TestDataGenerator.generateProfileName();
        ChangeProfileRequest changeProfileRequest = ChangeProfileRequest.builder()
                .name(profileName)
                .build();

        //set new name via API
        UserSteps.updateProfile(user, changeProfileRequest, ResponseSpecs.requestReturnsOK());

        //comparing with api
        GetProfileResponse userProfileBeforeSecondUpdate = UserSteps.getProfile(user);
        assertEquals(profileName, userProfileBeforeSecondUpdate.getName());

        new UserDashboardPage().open()
                .getHeader()
                .shouldSeeUserName(profileName)
                .openProfile()
                .enterName(profileName)
                .shouldHaveName(profileName)
                .saveChanges()
                .checkAlertMessageAndAccept(AlertMessage.SAME_PROFILE_NAME.getMessage());

        // Verify that the profile name has not changed
        GetProfileResponse userProfileAfterUpdate = UserSteps.getProfile(user);
        assertEquals(profileName, userProfileAfterUpdate.getName());
    }

    @DisplayName("TC-11: Profile name contains invalid characters")
    @ParameterizedTest
    @ValueSource(strings = {"Anna123 Schmidt", "Anna@ Schmidt", "$nn% Schm_dt"})
    public void userCannotUpdateProfileNameWithInvalidCharactersViaUiTest(String invalidName) {
        CreateUserRequest userRequest = SessionStorage.getUser();
        GetProfileResponse userProfileBeforeUpdate = UserSteps.getProfile(userRequest);

        assertNull(userProfileBeforeUpdate.getName());


        new UserDashboardPage()
                .open()
                .getHeader()
                .shouldSeeUserName(DEFAULT_USER_NAME)
                .openProfile()
                .enterName(invalidName)
                .saveChanges()
                .checkAlertMessageAndAccept(AlertMessage.INVALID_PROFILE_NAME.getMessage());

        //verify the name was NOT updated in API
        GetProfileResponse userProfileAfterUpdate = UserSteps.getProfile(userRequest);

        assertNull(userProfileAfterUpdate.getName());
    }

}



