package models.logout;

public record WrongNonLoginUserLogoutRsModel(
        String detail, String code
) {
}
