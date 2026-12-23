package tests;

import models.login.LoginBodyModel;
import models.registration.RegistrationBodyModel;
import models.user.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static tests.TestData.*;

@Tag("qa.guru")
public class UpdateUserTests extends TestBase {
    String username;
    String password;
    String accessToken;

    // todo add update user tests
    @BeforeEach
    public void prepareTestData() {
        username = "user_" + System.currentTimeMillis();
        password = "pass_" + System.currentTimeMillis();

        api.users.register(new RegistrationBodyModel(username, password));
        accessToken = api.auth.loginAndGetAccessToken(new LoginBodyModel(username, password));
    }

    @Nested
    @DisplayName("Полное обновление профиля")
    class FullUpdate {
        @Test
        public void successFullUpdateUser() {
            FullUpdateUserRqBodyModel rqBody = FullUpdateUserRqBodyModel.builder()
                    .withUsername(username)
                    .withFirstName(FULL_UPD_FIRST_NAME)
                    .withLastName(FULL_UPD_LAST_NAME)
                    .withEmail(FULL_UPD_EMAIL)
                    .build();
            FullUpdateUserRsBodyModel response = step("Полное обновление профиля пользователя", () ->
                    api.users.fullUpdateUser(accessToken, rqBody));

            step("Проверка обновленных полей профиля", () -> {
                step("Проверка поля username", () ->
                    assertThat(response.getUsername()).isEqualTo(rqBody.getUsername()));
                step("Проверка поля firstName", () ->
                    assertThat(response.getFirstName()).isEqualTo(rqBody.getFirstName()));
                step("Проверка поля lastName", () ->
                    assertThat(response.getLastName()).isEqualTo(rqBody.getLastName()));
                step("Проверка поля email", () ->
                    assertThat(response.getEmail()).isEqualTo(rqBody.getEmail()));
            });
        }

        @Test
        public void errorFullUpdateUserWithoutBearerToken() {
            FullUpdateUserRqBodyModel rqBody = FullUpdateUserRqBodyModel.builder()
                    .withUsername(username)
                    .withFirstName(FULL_UPD_FIRST_NAME)
                    .withLastName(FULL_UPD_LAST_NAME)
                    .withEmail(FULL_UPD_EMAIL)
                    .build();
            BadFullUpdateUserWithoutTokenRs response = step("Полное обновление профиля без токена", () ->
                    api.users.fullUpdateUserWithoutBearerToken(rqBody));

            step("Проверка обработки ошибки", () -> {
                step("Проверка поля detail", () ->
                    assertThat(response.detail()).isEqualTo(FULL_UPD_AUTH_NOT_PROVIDED));
            });
        }


        @ParameterizedTest(name = "Без обязательного поля | {0}")
        @ValueSource(strings = {"username", "firstName", "lastName", "email"})
        public void errorFullUpdateUserWithoutRequiredField(String field) {
            FullUpdateUserRqBodyModel rqBody = FullUpdateUserRqBodyModel.builder()
                    .withUsername(username)
                    .withFirstName(FULL_UPD_FIRST_NAME)
                    .withLastName(FULL_UPD_LAST_NAME)
                    .withEmail(FULL_UPD_EMAIL)
                    .build();
            // Обнуляем поле
            rqBody.setFieldByName(field, null);

            BadFullUpdateUserWithoutReqFieldRs response = step(
                    "Полное обновление профиля без обязательного поля | " + field, () ->
                            api.users.fullUpdateUserWithoutRequiredField(accessToken, rqBody, field));

            step("Проверка обработки ошибки", () -> {
                step("Проверка поля " + field, () ->
                    assertThat(response.getFieldByName(field).getFirst()).isEqualTo(FULL_UPD_REQ_FIELD_NULL));
            });
        }
    }

    @Nested
    @DisplayName("Частичное обновление профиля")
    class PartialUpdate {
        @Test
        public void successPartUpdateUser() {
            // Предустановка
            FullUpdateUserRqBodyModel rqBodyFullUpdate = FullUpdateUserRqBodyModel.builder()
                    .withUsername(username)
                    .withFirstName(FULL_UPD_FIRST_NAME)
                    .withLastName(FULL_UPD_LAST_NAME)
                    .withEmail(FULL_UPD_EMAIL)
                    .build();
            step("Предустановка: полное обновление профиля", () ->
                    api.users.fullUpdateUser(accessToken, rqBodyFullUpdate));

            // Тестовое воздействие
            PartUpdateUserRqBodyModel rqBodyPartUpdate = PartUpdateUserRqBodyModel.builder()
                    .withFirstName(PART_UPD_FIRST_NAME)
                    .withEmail(PART_UPD_EMAIL)
                    .build();
            PartUpdateUserRsBodyModel response = step("Частичное обновление профиля пользователя", () ->
                    api.users.partUpdateUser(accessToken, rqBodyPartUpdate));

            step("Проверка полей профиля после частичного обновления", () -> {
                // Проверка полей, которые НЕ изменились
                step("Проверка поля username (не изменился)", () ->
                    assertThat(response.getUsername()).isEqualTo(rqBodyFullUpdate.getUsername()));
                step("Проверка поля lastName (не изменился)", () ->
                    assertThat(response.getLastName()).isEqualTo(rqBodyFullUpdate.getLastName()));
                // Проверка полей, которые изменились
                step("Проверка поля firstName (изменился)", () ->
                    assertThat(response.getFirstName()).isEqualTo(rqBodyPartUpdate.getFirstName()));
                step("Проверка поля email (изменился)", () ->
                    assertThat(response.getEmail()).isEqualTo(rqBodyPartUpdate.getEmail()));
            });
        }

        @Test
        public void successPartUpdateUserWithEmptyRqBody() {
            // Предустановка
            FullUpdateUserRqBodyModel rqBodyFullUpdate = FullUpdateUserRqBodyModel.builder()
                    .withUsername(username)
                    .withFirstName(FULL_UPD_FIRST_NAME)
                    .withLastName(FULL_UPD_LAST_NAME)
                    .withEmail(FULL_UPD_EMAIL)
                    .build();
            step("Предустановка: полное обновление профиля", () ->
                    api.users.fullUpdateUser(accessToken, rqBodyFullUpdate));

            // Тестовое воздействие
            PartUpdateUserRqBodyModel rqBodyPartUpdate = PartUpdateUserRqBodyModel.builder().build();
            PartUpdateUserRsBodyModel response = step("Частичное обновление профиля с пустым телом запроса", () ->
                    api.users.partUpdateUser(accessToken, rqBodyPartUpdate));

            step("Проверка того, что поля не изменились", () -> {
                step("Проверка поля username", () ->
                    assertThat(response.getUsername()).isEqualTo(rqBodyFullUpdate.getUsername()));
                step("Проверка поля firstName", () ->
                    assertThat(response.getFirstName()).isEqualTo(rqBodyFullUpdate.getFirstName()));
                step("Проверка поля lastName", () ->
                    assertThat(response.getLastName()).isEqualTo(rqBodyFullUpdate.getLastName()));
                step("Проверка поля email", () ->
                    assertThat(response.getEmail()).isEqualTo(rqBodyFullUpdate.getEmail()));
            });
        }

        @Test
        public void errorPartUpdateUserWithInvalidToken() {
            FullUpdateUserRqBodyModel rqBodyFullUpdate = FullUpdateUserRqBodyModel.builder()
                    .withUsername(username)
                    .withFirstName(FULL_UPD_FIRST_NAME)
                    .withLastName(FULL_UPD_LAST_NAME)
                    .withEmail(FULL_UPD_EMAIL)
                    .build();
            step("Предустановка: полное обновление профиля", () ->
                    api.users.fullUpdateUser(accessToken, rqBodyFullUpdate));

            // Тестовое воздействие
            PartUpdateUserRqBodyModel rqBodyPartUpdate = PartUpdateUserRqBodyModel.builder().build();
            BadPartUpdateUserWithInvalidTokenRs response = step("Частичное обновление профиля с невалидным токеном", () ->
                    api.users.partUpdateUserWithInvalidToken(NOT_VALID_ACCESS_TOKEN, rqBodyPartUpdate));

            step("Проверка обработки ошибки", () -> {
                step("Проверка поля detail", () ->
                    assertThat(response.getDetail()).isEqualTo(UPD_DETAIL_INVALID_TOKEN));
                step("Проверка поля code", () ->
                    assertThat(response.getCode()).isEqualTo(UPD_DETAIL_INVALID_CODE));

                BadPartUpdateUserWithInvalidTokenRs.Message message = response.getMessages().getFirst();
                step("Проверка поля tokenClass", () ->
                    assertThat(message.getTokenClass()).isEqualTo(MESSAGE_TOKEN_CLASS));
                step("Проверка поля tokenType", () ->
                    assertThat(message.getTokenType()).isEqualTo(MESSAGE_TOKEN_TYPE));
                step("Проверка поля message", () ->
                    assertThat(message.getMessage()).isEqualTo(M_MESSAGE_INVALID_TOKEN));
            });
        }
    }
}
