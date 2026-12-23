package tests;

import models.registration.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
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
        SuccessfulRegistrationRsModel registrationResponse = step("Успешная регистрация пользователя", () -> {
            RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);
            return api.users.register(registrationData);
        });

        step("Проверка успешной регистрации пользователя", () -> {
            step("Проверка поля id", () ->
                assertThat(registrationResponse.id()).isGreaterThan(0));
            step("Проверка поля username", () ->
                assertThat(registrationResponse.username()).isEqualTo(username));
            step("Проверка поля firstName", () ->
                assertThat(registrationResponse.firstName()).isEqualTo(""));
            step("Проверка поля lastName", () ->
                assertThat(registrationResponse.lastName()).isEqualTo(""));
            step("Проверка поля email", () ->
                assertThat(registrationResponse.email()).isEqualTo(""));
            step("Проверка поля remoteAddr", () ->
                assertThat(registrationResponse.remoteAddr()).matches(REGISTRATION_IP_REGEXP));
        });
    }

    @Test
    public void existingUserWrongRegistrationTest() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);

        SuccessfulRegistrationRsModel firstRegistrationResponse = step("Первая успешная регистрация пользователя", () -> {
            return api.users.register(registrationData);
        });

        step("Проверка 1-й успешной регистрации пользователя", () -> {
            step("Проверка поля username", () ->
                assertThat(firstRegistrationResponse.username()).isEqualTo(username));
        });

        ExistingUserRsModel secondRegistrationResponse = step("Попытка повторной регистрации пользователя", () -> {
            return api.users.registerExistingUser(registrationData);
        });

        step("Проверка обработки ошибки", () -> {
            String actualError = secondRegistrationResponse.username().getFirst();
            step("Проверка поля username", () ->
                assertThat(actualError).isEqualTo(REGISTRATION_EXISTING_USER_ERROR));
        });
    }

    // todo add more negative
    @Test
    public void errorWithVeryBigUserRegistrationTest() {
        WrongBodyRegistrationRsModel registrationResponse = step("Регистрация пользователя с очень большим именем", () -> {
            RegistrationAnyBodyModel registrationData = new RegistrationAnyBodyModel(REGISTRATION_VERY_BIG_NAME, password);
            return api.users.registerWithWrongBody(registrationData);
        });

        step("Проверка обработки ошибки", () -> {
            String actualDetailError = registrationResponse.username().getFirst();
            step("Проверка поля username", () ->
                assertThat(actualDetailError).matches(PATTERN_VERY_BIG_FIELD));
        });
    }

    @Test
    public void errorWithIncorrectTypePasswordRegistrationTest() {
        WrongBodyRegistrationRsModel registrationResponse = step("Регистрация пользователя без пароля", () -> {
            RegistrationAnyBodyModel registrationData = new RegistrationAnyBodyModel(username, false);
            return api.users.registerWithWrongBody(registrationData);
        });

        step("Проверка обработки ошибки", () -> {
            String actualDetailError = registrationResponse.password().getFirst();
            step("Проверка поля password", () ->
                assertThat(actualDetailError).isEqualTo(WRONG_FIELD_TYPE_NOT_VALID));
        });
    }

    @Test
    public void errorWithVeryBigPasswordRegistrationTest() {
        WrongBodyRegistrationRsModel registrationResponse = step("Регистрация пользователя с очень большим паролем", () -> {
            RegistrationAnyBodyModel registrationData = new RegistrationAnyBodyModel(username, REGISTRATION_VERY_BIG_PASSWORD);
            return api.users.registerWithWrongBody(registrationData);
        });

        step("Проверка обработки ошибки", () -> {
            String actualDetailError = registrationResponse.password().getFirst();
            step("Проверка поля password", () ->
                assertThat(actualDetailError).matches(PATTERN_VERY_BIG_FIELD));
        });
    }
}
