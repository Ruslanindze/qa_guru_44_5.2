package tests;

import models.login.LoginBodyModel;
import models.registration.RegistrationBodyModel;
import models.user.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static tests.TestData.NOT_VALID_ACCESS_TOKEN;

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
        accessToken = api.auth.loginAndGetRefreshToken(new LoginBodyModel(username, password));
    }

    @Nested
    @DisplayName("Полное обновление профиля")
    class FullUpdate {
        @Test
        public void successFullUpdateUser() {
            FullUpdateUserRqBodyModel rqBody = FullUpdateUserRqBodyModel.builder()
                    .withUsername(username)
                    .withFirstName("Sergei")
                    .withLastName("Nechaev")
                    .withEmail("s.nechaev@atomic.com")
                    .build();
            FullUpdateUserRsBodyModel response = api.users.fullUpdateUser(accessToken, rqBody);

            assertThat(response.getUsername()).isEqualTo(rqBody.getUsername());
            assertThat(response.getFirstName()).isEqualTo(rqBody.getFirstName());
            assertThat(response.getLastName()).isEqualTo(rqBody.getLastName());
            assertThat(response.getEmail()).isEqualTo(rqBody.getEmail());
        }

        @Test
        public void errorFullUpdateUserWithoutBearerToken() {
            FullUpdateUserRqBodyModel rqBody = FullUpdateUserRqBodyModel.builder()
                    .withUsername(username)
                    .withFirstName("Sergei")
                    .withLastName("Nechaev")
                    .withEmail("s.nechaev@atomic.com")
                    .build();
            BadFullUpdateUserWithoutTokenRs response = api.users.fullUpdateUserWithoutBearerToken(rqBody);

            assertThat(response.detail()).isEqualTo("Authentication credentials were not provided.");
        }


        @ParameterizedTest(name = "Без обязательного поля | {0}")
        @ValueSource(strings = {"username", "firstName", "lastName", "email"})
        public void errorFullUpdateUserWithoutRequiredField(String field) {
            FullUpdateUserRqBodyModel rqBody = FullUpdateUserRqBodyModel.builder()
                    .withUsername(username)
                    .withFirstName("Sergei")
                    .withLastName("Nechaev")
                    .withEmail("s.nechaev@atomic.com")
                    .build();
            // Обнуляем поле
            rqBody.setFieldByName(field, null);

            BadFullUpdateUserWithoutReqFieldRs response = api.users.fullUpdateUserWithoutRequiredField(accessToken, rqBody, field);

            assertThat(response.getFieldByName(field).getFirst()).isEqualTo("This field may not be null.");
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
                    .withFirstName("Sergei")
                    .withLastName("Nechaev")
                    .withEmail("s.nechaev@atomic.com")
                    .build();
            api.users.fullUpdateUser(accessToken, rqBodyFullUpdate);

            // Тестовое воздействие
            PartUpdateUserRqBodyModel rqBodyPartUpdate = PartUpdateUserRqBodyModel.builder()
                    .withFirstName("Leonid")
                    .withEmail("l.nechaev@atomic.com")
                    .build();
            PartUpdateUserRsBodyModel response = api.users.partUpdateUser(accessToken, rqBodyPartUpdate);

            // Проверка полей, которые НЕ изменились
            assertThat(response.getUsername()).isEqualTo(rqBodyFullUpdate.getUsername());
            assertThat(response.getLastName()).isEqualTo(rqBodyFullUpdate.getLastName());
            // Проверка полей, которые изменились
            assertThat(response.getFirstName()).isEqualTo(rqBodyPartUpdate.getFirstName());
            assertThat(response.getEmail()).isEqualTo(rqBodyPartUpdate.getEmail());
        }

        @Test
        public void successPartUpdateUserWithEmptyRqBody() {
            // Предустановка
            FullUpdateUserRqBodyModel rqBodyFullUpdate = FullUpdateUserRqBodyModel.builder()
                    .withUsername(username)
                    .withFirstName("Sergei")
                    .withLastName("Nechaev")
                    .withEmail("s.nechaev@atomic.com")
                    .build();
            api.users.fullUpdateUser(accessToken, rqBodyFullUpdate);

            // Тестовое воздействие
            PartUpdateUserRqBodyModel rqBodyPartUpdate = PartUpdateUserRqBodyModel.builder().build();
            PartUpdateUserRsBodyModel response = api.users.partUpdateUser(accessToken, rqBodyPartUpdate);

            // Проверка того, что поля не изменились
            assertThat(response.getUsername()).isEqualTo(rqBodyFullUpdate.getUsername());
            assertThat(response.getFirstName()).isEqualTo(rqBodyFullUpdate.getFirstName());
            assertThat(response.getLastName()).isEqualTo(rqBodyFullUpdate.getLastName());
            assertThat(response.getEmail()).isEqualTo(rqBodyFullUpdate.getEmail());
        }

        @Test
        public void errorPartUpdateUserWithInvalidToken() {
            FullUpdateUserRqBodyModel rqBodyFullUpdate = FullUpdateUserRqBodyModel.builder()
                    .withUsername(username)
                    .withFirstName("Sergei")
                    .withLastName("Nechaev")
                    .withEmail("s.nechaev@atomic.com")
                    .build();
            api.users.fullUpdateUser(accessToken, rqBodyFullUpdate);

            // Тестовое воздействие
            PartUpdateUserRqBodyModel rqBodyPartUpdate = PartUpdateUserRqBodyModel.builder().build();
            BadPartUpdateUserWithInvalidTokenRs response = api.users
                    .partUpdateUserWithInvalidToken(NOT_VALID_ACCESS_TOKEN, rqBodyPartUpdate);

            // Проверка тела ответа с ошибкой
            assertThat(response.getDetail()).isEqualTo("Given token not valid for any token type");
            assertThat(response.getCode()).isEqualTo("token_not_valid");

            BadPartUpdateUserWithInvalidTokenRs.Message message = response.getMessages().getFirst();
            assertThat(message.getTokenClass()).isEqualTo("AccessToken");
            assertThat(message.getTokenType()).isEqualTo("access");
            assertThat(message.getMessage()).isEqualTo("Token is invalid");
        }
    }
}
