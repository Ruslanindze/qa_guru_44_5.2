package api;

import io.qameta.allure.Step;
import models.registration.*;
import models.user.*;

import static io.restassured.RestAssured.given;
import static specs.BaseSpec.baseRequestSpec;
import static specs.registration.RegistrationSpec.*;
import static specs.user.UpdateSpec.*;

public class UsersApiClient {

    @Step("POST /users/register/ | Регистрация пользователя")
    public SuccessfulRegistrationResponseModel register(RegistrationBodyModel body) {
        return given(registrationRequestSpec)
                .body(body)
                .when()
                .post("/users/register/")
                .then()
                .spec(successfulRegistrationResponseSpec)
                .extract()
                .as(SuccessfulRegistrationResponseModel.class);
    }

    @Step("POST /users/register/ | Регистрация существующего пользователя")
    public ExistingUserResponseModel registerExistingUser(RegistrationBodyModel body) {
        return given(registrationRequestSpec)
                .body(body)
                .when()
                .post("/users/register/")
                .then()
                .spec(existingUserRegistrationResponseSpec)
                .extract()
                .as(ExistingUserResponseModel.class);
    }

    @Step("POST /users/register/ | Регистрация с ошибочным телом запроса")
    public WrongBodyRegistrationRsModel registerWithWrongBody(RegistrationAnyBodyModel body) {
        return given(registrationRequestSpec)
                .body(body)
                .when()
                .post("/users/register/")
                .then()
                .spec(wrongBodyRegistrationRsSpec)
                .extract()
                .as(WrongBodyRegistrationRsModel.class);
    }

    @Step("PUT /users/me/ | Полное обновление профиля пользователя")
    public FullUpdateUserRsBodyModel fullUpdateUser(String token, FullUpdateUserRqBodyModel rqBody) {
        return given(updateUserRqSpec(token))
                .body(rqBody)
                .when()
                .put("/users/me/")
                .then()
                .spec(successfulUpdateRsSpec)
                .extract()
                .as(FullUpdateUserRsBodyModel.class);
    }

    @Step("PUT /users/me/ | Полное обновление профиля пользователя без токена")
    public BadFullUpdateUserWithoutTokenRs fullUpdateUserWithoutBearerToken(FullUpdateUserRqBodyModel rqBody) {
        return given(baseRequestSpec)
                .body(rqBody)
                .when()
                .put("/users/me/")
                .then()
                .spec(unauthorizedUpdateRsSpec)
                .extract()
                .as(BadFullUpdateUserWithoutTokenRs.class);
    }

    @Step("PUT /users/me/ | Полное обновление профиля пользователя без email")
    public BadFullUpdateUserWithoutReqFieldRs fullUpdateUserWithoutRequiredField(
            String token, FullUpdateUserRqBodyModel rqBody, String field) {

        return given(updateUserRqSpec(token))
                .body(rqBody)
                .when()
                .put("/users/me/")
                .then()
                .spec(badRqFieldUpdateRsSpec(token, field))
                .extract()
                .as(BadFullUpdateUserWithoutReqFieldRs.class);
    }

    @Step("PATCH /users/me/ | Частичное обновление профиля пользователя")
    public PartUpdateUserRsBodyModel partUpdateUser(String token, PartUpdateUserRqBodyModel rqBody) {
        return given(updateUserRqSpec(token))
                .body(rqBody)
                .when()
                .patch("/users/me/")
                .then()
                .spec(successfulPartUpdateRsSpec)
                .extract()
                .as(PartUpdateUserRsBodyModel.class);
    }

    @Step("PATCH /users/me/ | Частичное обновление профиля пользователя с невалидным токеном")
    public BadPartUpdateUserWithInvalidTokenRs partUpdateUserWithInvalidToken(
            String token, PartUpdateUserRqBodyModel rqBody) {

        return given(updateUserRqSpec(token))
                .body(rqBody)
                .when()
                .patch("/users/me/")
                .then()
                .spec(badPartUpdateRsSpec)
                .extract()
                .as(BadPartUpdateUserWithInvalidTokenRs.class);
    }
}
