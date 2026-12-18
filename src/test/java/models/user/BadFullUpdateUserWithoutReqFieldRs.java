package models.user;

import lombok.*;

import java.util.List;

@Data
@Builder(setterPrefix = "with")
@NoArgsConstructor
@AllArgsConstructor
public class BadFullUpdateUserWithoutReqFieldRs {
    List<String> username;
    List<String> firstName;
    List<String> lastName;
    List<String> email;

    public List<String> getFieldByName(String fieldName) {
        switch (fieldName) {
            case "username" -> {
                return this.username;
            }
            case "firstName" -> {
                return this.firstName;
            }
            case "lastName" -> {
                return this.lastName;
            }
            case "email" -> {
                return this.email;
            }
        }
        return null;
    }
}
