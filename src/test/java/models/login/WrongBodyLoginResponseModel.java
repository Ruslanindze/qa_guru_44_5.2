package models.login;

import java.util.List;

public record WrongBodyLoginResponseModel(
        List<String> username,
        List<String> password
) {
}
