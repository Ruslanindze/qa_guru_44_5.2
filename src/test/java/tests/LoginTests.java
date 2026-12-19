package tests;

import models.login.*;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import tools.jackson.dataformat.xml.XmlMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static tests.TestData.*;

@Tag("qa.guru")
public class LoginTests extends TestBase {

    @Test
    public void successfulLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel(LOGIN_USERNAME, LOGIN_PASSWORD);

        SuccessfulLoginResponseModel loginResponse = api.auth.login(loginData);

        String actualAccess = loginResponse.access();
        String actualRefresh = loginResponse.refresh();
        assertThat(actualAccess).startsWith(LOGIN_TOKEN_PREFIX);
        assertThat(actualRefresh).startsWith(LOGIN_TOKEN_PREFIX);
        assertThat(actualAccess).isNotEqualTo(actualRefresh);
    }

    @Test
    public void credentialsWithWrongPasswordLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel(LOGIN_USERNAME, LOGIN_WRONG_PASSWORD);

        WrongCredentialsLoginResponseModel loginResponse = api.auth.loginWrongCredentials(loginData);

        String actualDetailError = loginResponse.detail();
        assertThat(actualDetailError).isEqualTo(LOGIN_WRONG_CREDENTIALS_ERROR);
    }

    // todo add more negative tests
    @Test
    public void credentialsWithNotExistUserLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel(LOGIN_NOT_EXIST_USER, LOGIN_PASSWORD);

        WrongCredentialsLoginResponseModel loginResponse = api.auth.loginWrongCredentials(loginData);

        String actualDetailError = loginResponse.detail();
        assertThat(actualDetailError).isEqualTo(LOGIN_WRONG_CREDENTIALS_ERROR);
    }

    @Test
    public void credentialsWithBlankUserLoginTest() {
        LoginAnyBodyModel loginData = new LoginAnyBodyModel("", LOGIN_PASSWORD);

        WrongBodyLoginResponseModel loginResponse = api.auth.loginWrongBody(loginData);

        String actualDetailError = loginResponse.username().getFirst();
        assertThat(actualDetailError).isEqualTo(FIELD_IS_BLANK_ERROR);
    }

    @Test
    public void credentialsWithIncorrectUserTypeLoginTest() {
        LoginAnyBodyModel loginData = new LoginAnyBodyModel(true, LOGIN_PASSWORD);

        WrongBodyLoginResponseModel loginResponse = api.auth.loginWrongBody(loginData);

        String actualDetailError = loginResponse.username().getFirst();
        assertThat(actualDetailError).isEqualTo(WRONG_FIELD_TYPE_NOT_VALID);
    }

    @Test
    public void credentialsWithWrongContentTypeLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel(LOGIN_USERNAME, LOGIN_PASSWORD);
        String xmlData = new XmlMapper().writeValueAsString(loginData);

        WrongCredentialsLoginResponseModel loginResponse = api.auth.loginXmlContentType(xmlData);

        String actualDetailError = loginResponse.detail();
        assertThat(actualDetailError).matches(PATTERN_WRONG_CONTENT_TYPE);
    }
}
