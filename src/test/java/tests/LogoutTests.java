package tests;

import models.login.LoginBodyModel;
import models.logout.LogoutBodyModel;
import models.logout.WrongNonLoginUserLogoutRsModel;
import models.logout.WrongTokenLogoutRsModel;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static tests.TestData.*;

@Tag("qa.guru")
public class LogoutTests extends TestBase {

    @Test
    public void successfulLogoutTest() {
        LoginBodyModel loginData = new LoginBodyModel(LOGIN_USERNAME, LOGIN_PASSWORD);
        String refreshToken = api.auth.loginAndGetRefreshToken(loginData);

        LogoutBodyModel logoutData = new LogoutBodyModel(refreshToken);
        api.auth.logout(logoutData);
    }

    // todo add more negative tests
    @Test
    public void errorNotLoginUserLogoutTest() {
        LogoutBodyModel logoutData = new LogoutBodyModel(NOT_LOGIN_REFRESH_TOKEN);

        WrongNonLoginUserLogoutRsModel responseApi = api.auth.logoutWithNonLoginUser(logoutData);

        assertThat(responseApi.detail()).isEqualTo(LOGOUT_DETAIL_INVALID_TOKEN);
        assertThat(responseApi.code()).isEqualTo(LOGOUT_DETAIL_INVALID_CODE);
    }

    @Test
    public void errorBlankTokenLogoutTest() {
        LogoutBodyModel logoutData = new LogoutBodyModel("");

        WrongTokenLogoutRsModel responseApi = api.auth.logoutWithBlankToken(logoutData);

        String actualError = responseApi.refresh().getFirst();
        assertThat(actualError).isEqualTo(FIELD_IS_BLANK_ERROR);
    }

    @Test
    public void errorOtherFieldsLogoutTest() {
        LoginBodyModel loginData = new LoginBodyModel(LOGIN_USERNAME, LOGIN_PASSWORD);
        String refreshToken = api.auth.loginAndGetRefreshToken(loginData);

        Map<String, String> logoutData = Map.of(
                "nonRefresh", refreshToken,
                "constantToken", refreshToken
        );

        WrongTokenLogoutRsModel responseApi = api.auth.logoutBodyWithOtherFields(logoutData);

        String actualError = responseApi.refresh().getFirst();
        assertThat(actualError).isEqualTo(FIELD_IS_NOT_EXIST_ERROR);

        LogoutBodyModel logoutDataInTheEnd = new LogoutBodyModel(refreshToken);
        api.auth.logout(logoutDataInTheEnd);
    }
}
