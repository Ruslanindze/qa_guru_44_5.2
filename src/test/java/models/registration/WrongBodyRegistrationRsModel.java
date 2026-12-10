package models.registration;

import java.util.List;

public record WrongBodyRegistrationRsModel(
        List<String> username,
        List<String> password
) {
}
