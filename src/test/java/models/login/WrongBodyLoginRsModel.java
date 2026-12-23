package models.login;

import java.util.List;

public record WrongBodyLoginRsModel(
        List<String> username,
        List<String> password
) {
}
