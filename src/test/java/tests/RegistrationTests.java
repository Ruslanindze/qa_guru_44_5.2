package tests;

import models.registration.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static tests.TestData.*;

@Tag("qa.guru")
public class RegistrationTests extends TestBase {

    String username;
    String password;

    @BeforeEach
    public void prepareTestData() {
        // оставляем генерацию данных в тесте, чтобы каждый запуск был с новыми пользователями
        username = "user_" + System.currentTimeMillis();
        password = "pass_" + System.currentTimeMillis();
    }

    @Test
    public void successfulRegistrationTest() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);

        SuccessfulRegistrationResponseModel registrationResponse = api.users.register(registrationData);

        assertThat(registrationResponse.id()).isGreaterThan(0);
        assertThat(registrationResponse.username()).isEqualTo(username);
        assertThat(registrationResponse.firstName()).isEqualTo("");
        assertThat(registrationResponse.lastName()).isEqualTo("");
        assertThat(registrationResponse.email()).isEqualTo("");

        assertThat(registrationResponse.remoteAddr()).matches(REGISTRATION_IP_REGEXP);
    }

    @Test
    public void existingUserWrongRegistrationTest() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);

        SuccessfulRegistrationResponseModel firstRegistrationResponse = api.users.register(registrationData);

        assertThat(firstRegistrationResponse.username()).isEqualTo(username);

        ExistingUserResponseModel secondRegistrationResponse = api.users.registerExistingUser(registrationData);

        String actualError = secondRegistrationResponse.username().getFirst();
        assertThat(actualError).isEqualTo(REGISTRATION_EXISTING_USER_ERROR);
    }

    // todo add more negative
    @Test
    public void errorWithVeryBigUserRegistrationTest() {
        RegistrationAnyBodyModel registrationData = new RegistrationAnyBodyModel(REGISTRATION_VERY_BIG_NAME, password);

        WrongBodyRegistrationRsModel registrationResponse = api.users.registerWithWrongBody(registrationData);

        String actualDetailError = registrationResponse.username().getFirst();
        assertThat(actualDetailError).matches(PATTERN_VERY_BIG_FIELD);
    }

    @Test
    public void errorWithIncorrectTypePasswordRegistrationTest() {
        RegistrationAnyBodyModel registrationData = new RegistrationAnyBodyModel(username, false);

        WrongBodyRegistrationRsModel registrationResponse = api.users.registerWithWrongBody(registrationData);

        String actualDetailError = registrationResponse.password().getFirst();
        assertThat(actualDetailError).isEqualTo(WRONG_FIELD_TYPE_NOT_VALID);
    }

    @Test
    public void errorWithVeryBigPasswordRegistrationTest() {
        RegistrationAnyBodyModel registrationData = new RegistrationAnyBodyModel(username, REGISTRATION_VERY_BIG_PASSWORD);

        WrongBodyRegistrationRsModel registrationResponse = api.users.registerWithWrongBody(registrationData);

        String actualDetailError = registrationResponse.password().getFirst();
        assertThat(actualDetailError).matches(PATTERN_VERY_BIG_FIELD);
    }
}
