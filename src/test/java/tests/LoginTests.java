package tests;

import models.login.*;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import tools.jackson.dataformat.xml.XmlMapper;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static tests.TestData.*;

@Tag("qa.guru")
public class LoginTests extends TestBase {

    @Test
    public void successfulLoginTest() {
        SuccessfulLoginRsModel loginResponse = step("Успешный логин пользователя", () -> {
            LoginBodyModel loginData = new LoginBodyModel(LOGIN_USERNAME, LOGIN_PASSWORD);
            return api.auth.login(loginData);
        });

        step("Проверка корректности токенов", () -> {
            String actualAccess = loginResponse.access();
            String actualRefresh = loginResponse.refresh();
            step("Проверка access токена", () ->
                assertThat(actualAccess).startsWith(LOGIN_TOKEN_PREFIX));
            step("Проверка refresh токена", () ->
                assertThat(actualRefresh).startsWith(LOGIN_TOKEN_PREFIX));
            step("Проверка, что токены не равны", () ->
                assertThat(actualAccess).isNotEqualTo(actualRefresh));
        });
    }

    @Test
    public void credentialsWithWrongPasswordLoginTest() {
        WrongCredentialsLoginRsModel loginResponse = step("Логин пользователя с некорректным паролем", () -> {
            LoginBodyModel loginData = new LoginBodyModel(LOGIN_USERNAME, LOGIN_WRONG_PASSWORD);
            return api.auth.loginWrongCredentials(loginData);
        });

        step("Проверка обработки ошибки", () -> {
            String actualDetailError = loginResponse.detail();
            step("Проверка поля detail", () ->
                assertThat(actualDetailError).isEqualTo(LOGIN_WRONG_CREDENTIALS_ERROR));
        });
    }

    // todo add more negative tests
    @Test
    public void credentialsWithNotExistUserLoginTest() {
        WrongCredentialsLoginRsModel loginResponse = step("Логин пользователя с несуществующим пользователем",
                () -> {
                    LoginBodyModel loginData = new LoginBodyModel(LOGIN_NOT_EXIST_USER, LOGIN_PASSWORD);
                    return api.auth.loginWrongCredentials(loginData);
                });

        step("Проверка обработки ошибки", () -> {
            String actualDetailError = loginResponse.detail();
            step("Проверка поля detail", () ->
                assertThat(actualDetailError).isEqualTo(LOGIN_WRONG_CREDENTIALS_ERROR));
        });
    }

    @Test
    public void credentialsWithBlankUserLoginTest() {
        WrongBodyLoginRsModel loginResponse = step("Логин пользователя с пустым пользователем", () -> {
            LoginAnyBodyModel loginData = new LoginAnyBodyModel("", LOGIN_PASSWORD);
            return api.auth.loginWrongBody(loginData);
        });

        step("Проверка обработки ошибки", () -> {
            String actualDetailError = loginResponse.username().getFirst();
            step("Проверка поля username", () ->
                assertThat(actualDetailError).isEqualTo(FIELD_IS_BLANK_ERROR));
        });
    }

    @Test
    public void credentialsWithIncorrectUserTypeLoginTest() {
        WrongBodyLoginRsModel loginResponse = step("Логин пользователя с некорректным пользователем", () -> {
            LoginAnyBodyModel loginData = new LoginAnyBodyModel(true, LOGIN_PASSWORD);
            return api.auth.loginWrongBody(loginData);
        });

        step("Проверка обработки ошибки", () -> {
            String actualDetailError = loginResponse.username().getFirst();
            step("Проверка поля username", () ->
                assertThat(actualDetailError).isEqualTo(WRONG_FIELD_TYPE_NOT_VALID));
        });
    }

    @Test
    public void credentialsWithWrongContentTypeLoginTest() {
        WrongCredentialsLoginRsModel loginResponse = step("Логин пользователя с некорректным пользователем", () -> {
            LoginBodyModel loginData = new LoginBodyModel(LOGIN_USERNAME, LOGIN_PASSWORD);
            String xmlData = new XmlMapper().writeValueAsString(loginData);

            return api.auth.loginXmlContentType(xmlData);
        });

        step("Проверка обработки ошибки", () -> {
            String actualDetailError = loginResponse.detail();
            step("Проверка поля detail", () ->
                assertThat(actualDetailError).matches(PATTERN_WRONG_CONTENT_TYPE));
        });
    }
}
