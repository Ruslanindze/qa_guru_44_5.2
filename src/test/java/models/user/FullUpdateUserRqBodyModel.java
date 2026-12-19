package models.user;

import lombok.*;

@Data
@Builder(setterPrefix = "with")
@NoArgsConstructor
@AllArgsConstructor
public class FullUpdateUserRqBodyModel {
    @NonNull
    String username;
    @NonNull
    String firstName;
    @NonNull
    String lastName;
    @NonNull
    String email;

    public void setFieldByName(String fieldName, String value) {
        switch (fieldName) {
            case "username" -> this.username = value;
            case "firstName" -> this.firstName = value;
            case "lastName" -> this.lastName = value;
            case "email" -> this.email = value;
        }
    }
}
