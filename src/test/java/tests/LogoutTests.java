package tests;

import models.login.LoginBodyModel;
import models.logout.LogoutBodyModel;
import models.logout.WrongNonLoginUserLogoutRsModel;
import models.logout.WrongTokenLogoutRsModel;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static tests.TestData.*;

@Tag("qa.guru")
public class LogoutTests extends TestBase {

    @Test
    public void successfulLogoutTest() {
        String refreshToken = step("Успешный логин пользователя с возвратом refresh", () -> {
            LoginBodyModel loginData = new LoginBodyModel(LOGIN_USERNAME, LOGIN_PASSWORD);
            return api.auth.loginAndGetRefreshToken(loginData);
        });

        step("Успешное разлогирование пользователя", () -> {
            LogoutBodyModel logoutData = new LogoutBodyModel(refreshToken);
            api.auth.logout(logoutData);
        });
    }

    // todo add more negative tests
    @Test
    public void errorNotLoginUserLogoutTest() {
        WrongNonLoginUserLogoutRsModel responseApi = step("Разлогирование незалогированного пользователя", () -> {
            LogoutBodyModel logoutData = new LogoutBodyModel(NOT_LOGIN_REFRESH_TOKEN);
            return api.auth.logoutWithNonLoginUser(logoutData);
        });

        step("Проверка обработки ошибки", () -> {
            step("Проверка поля detail", () ->
                assertThat(responseApi.detail()).isEqualTo(LOGOUT_DETAIL_INVALID_TOKEN));
            step("Проверка поля code", () ->
                assertThat(responseApi.code()).isEqualTo(LOGOUT_DETAIL_INVALID_CODE));
        });
    }

    @Test
    public void errorBlankTokenLogoutTest() {
        WrongTokenLogoutRsModel responseApi = step("Разлогирование пользователя без токена", () -> {
            LogoutBodyModel logoutData = new LogoutBodyModel("");
            return api.auth.logoutWithBlankToken(logoutData);
        });

        step("Проверка обработки ошибки", () -> {
            String actualError = responseApi.refresh().getFirst();
            step("Проверка поля refresh", () ->
                assertThat(actualError).isEqualTo(FIELD_IS_BLANK_ERROR));
        });
    }

    @Test
    public void errorOtherFieldsLogoutTest() {
        String refreshToken = step("Успешный логин пользователя с возвратом refresh", () -> {
            LoginBodyModel loginData = new LoginBodyModel(LOGIN_USERNAME, LOGIN_PASSWORD);
            return api.auth.loginAndGetRefreshToken(loginData);
        });

        WrongTokenLogoutRsModel responseApi = step("Разлогирование пользователя с другими полями в rqBody", () -> {
            Map<String, String> logoutData = Map.of(
                    "nonRefresh", refreshToken,
                    "constantToken", refreshToken
            );
            return api.auth.logoutBodyWithOtherFields(logoutData);
        });

        step("Проверка обработки ошибки", () -> {
            String actualError = responseApi.refresh().getFirst();
            step("Проверка поля refresh", () ->
                assertThat(actualError).isEqualTo(FIELD_IS_NOT_EXIST_ERROR));
        });

        step("Разлогирование пользователя (чистка данных)", () -> {
            LogoutBodyModel logoutDataInTheEnd = new LogoutBodyModel(refreshToken);
            api.auth.logout(logoutDataInTheEnd);
        });
    }
}
