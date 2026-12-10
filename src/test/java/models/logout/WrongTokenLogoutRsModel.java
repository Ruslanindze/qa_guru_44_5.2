package models.logout;

import java.util.List;

public record WrongTokenLogoutRsModel(List<String> refresh) {
}
