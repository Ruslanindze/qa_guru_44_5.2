package tests;

import models.clubs.ClubModel;
import models.clubs.ClubsListResponseModel;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

public class ClubsTests extends TestBase {

    @Test
    public void getClubsReturns200AndValidStructure() {
        ClubsListResponseModel response = step("Получение списка клубов", api.clubs::getClubs);

        step("Проверка корректного списка клубов", () -> {
            step("Проверка, что response не null", () ->
                assertThat(response).isNotNull());
            step("Проверка поля count", () ->
                assertThat(response.count()).isGreaterThanOrEqualTo(0));
            step("Проверка поля results", () ->
                assertThat(response.results()).isNotNull());
            step("Проверка размера results", () ->
                assertThat(response.results()).hasSize(response.count()));
        });
    }

    @Test
    public void getClubsCountMatchesResultsSize() {
        ClubsListResponseModel response = step("Получение списка клубов", api.clubs::getClubs);

        step("Проверка размера списка клубов", () -> {
            step("Проверка совпадения count с размером results", () ->
                assertThat(response.results())
                    .as("count должно совпадать с размером results")
                    .hasSize(response.count()));
        });
    }

    @Test
    public void getClubsEachClubHasRequiredFields() {
        ClubsListResponseModel response = step("Получение списка клубов", api.clubs::getClubs);

        step("Проверка полей у каждого объекта из списка", () -> {
            for (ClubModel club : response.results()) {
                step("Проверка поля id", () ->
                    assertThat(club.id()).isNotNull().isPositive());
                step("Проверка поля bookTitle", () ->
                    assertThat(club.bookTitle()).isNotNull());
                step("Проверка поля bookAuthors", () ->
                    assertThat(club.bookAuthors()).isNotNull());
                step("Проверка поля publicationYear", () ->
                    assertThat(club.publicationYear()).isNotNull());
                step("Проверка поля description", () ->
                    assertThat(club.description()).isNotNull());
                step("Проверка поля telegramChatLink", () ->
                    assertThat(club.telegramChatLink()).isNotNull());
                step("Проверка поля owner", () ->
                    assertThat(club.owner()).isNotNull().isPositive());
                step("Проверка поля members", () ->
                    assertThat(club.members()).isNotNull());
                step("Проверка поля reviews", () ->
                    assertThat(club.reviews()).isNotNull());
                step("Проверка поля created", () ->
                    assertThat(club.created()).isNotNull());
            }
        });
    }

    @Test
    public void getClubsPaginationFieldsPresent() {
        ClubsListResponseModel response = step("Получение списка клубов", api.clubs::getClubs);

        step("Проверка того, что count и results не null", () -> {
            for (ClubModel club : response.results()) {
                step("Проверка поля count", () ->
                    assertThat(response.count()).isNotNull());
                // next и previous могут быть null при одной странице
                step("Проверка поля results", () ->
                    assertThat(response.results()).isNotNull());
            }
        });
    }
}
