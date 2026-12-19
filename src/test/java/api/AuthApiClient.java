package api;

import io.qameta.allure.Step;
import models.login.*;
import models.logout.LogoutBodyModel;
import models.logout.WrongNonLoginUserLogoutRsModel;
import models.logout.WrongTokenLogoutRsModel;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static specs.BaseSpec.baseRequestSpec;
import static specs.BaseSpec.baseRequestXmlSpec;
import static specs.login.LoginSpec.*;
import static specs.logout.LogoutSpec.*;

public class AuthApiClient {

    @Step("POST /auth/token/ | Авторизация и получение токенов")
    public SuccessfulLoginResponseModel login(LoginBodyModel loginBody) {
        return given(baseRequestSpec)
                .body(loginBody)
                .when()
                .post("/auth/token/")
                .then()
                .spec(successfulLoginResponseSpec)
                .extract()
                .as(SuccessfulLoginResponseModel.class);
    }

    @Step("POST /auth/token/ | Авторизация и получение токена access")
    public String loginAndGetAccessToken(LoginBodyModel loginBody) {
        return given(baseRequestSpec)
                .body(loginBody)
                .when()
                .post("/auth/token/")
                .then()
                .spec(successfulLoginResponseSpec)
                .extract()
                .path("access");
    }

    @Step("POST /auth/token/ | Авторизация и получение токена refresh")
    public String loginAndGetRefreshToken(LoginBodyModel loginBody) {
        return given(baseRequestSpec)
                .body(loginBody)
                .when()
                .post("/auth/token/")
                .then()
                .spec(successfulLoginResponseSpec)
                .extract()
                .path("refresh");
    }

    @Step("POST /auth/token/ | Авторизация с некорректными кредами")
    public WrongCredentialsLoginResponseModel loginWrongCredentials(LoginBodyModel loginBody) {
        return given(baseRequestSpec)
                .body(loginBody)
                .when()
                .post("/auth/token/")
                .then()
                .spec(wrongCredentialsLoginResponseSpec)
                .extract()
                .as(WrongCredentialsLoginResponseModel.class);
    }

    @Step("POST /auth/token/ | Авторизация с некорректным телом запроса")
    public WrongBodyLoginResponseModel loginWrongBody(LoginAnyBodyModel loginBody) {
        return given(baseRequestSpec)
                .body(loginBody)
                .when()
                .post("/auth/token/")
                .then()
                .spec(wrongBodyLoginResponseSpec)
                .extract()
                .as(WrongBodyLoginResponseModel.class);
    }

    @Step("POST /auth/token/ | Авторизация с xml-контентом")
    public WrongCredentialsLoginResponseModel loginXmlContentType(String xmlBody) {
        return given(baseRequestXmlSpec)
                .body(xmlBody)
                .when()
                .post("/auth/token/")
                .then()
                .spec(wrongContentTypeLoginResponseSpec)
                .extract()
                .as(WrongCredentialsLoginResponseModel.class);
    }

    @Step("POST /auth/logout/ | Отправка запроса logout")
    public void logout(LogoutBodyModel logoutBody) {
        given(baseRequestSpec)
                .body(logoutBody)
                .when()
                .post("/auth/logout/")
                .then()
                .spec(successfulLogoutResponseSpec);
    }

    @Step("POST /auth/logout/ | Отправка запроса с неавторизованным пользователем")
    public WrongNonLoginUserLogoutRsModel logoutWithNonLoginUser(LogoutBodyModel logoutBody) {
        return given(baseRequestSpec)
                .body(logoutBody)
                .when()
                .post("/auth/logout/")
                .then()
                .spec(errorNonLoginUserLogoutResponseSpec)
                .extract()
                .as(WrongNonLoginUserLogoutRsModel.class);
    }

    @Step("POST /auth/logout/ | Отправка запроса с пустым токеном")
    public WrongTokenLogoutRsModel logoutWithBlankToken(LogoutBodyModel logoutBody) {
        return given(baseRequestSpec)
                .body(logoutBody)
                .when()
                .post("/auth/logout/")
                .then()
                .spec(errorBlankTokenLogoutRsSpec)
                .extract()
                .as(WrongTokenLogoutRsModel.class);
    }

    @Step("POST /auth/logout/ | Отправка запроса с другими полями")
    public WrongTokenLogoutRsModel logoutBodyWithOtherFields(Map<String, String> logoutBody) {
        return given(baseRequestSpec)
                .body(logoutBody)
                .when()
                .post("/auth/logout/")
                .then()
                .spec(errorBodyWithOtherFieldsLogoutRsSpec)
                .extract()
                .as(WrongTokenLogoutRsModel.class);
    }
}

