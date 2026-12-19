    package models.user;

import lombok.*;

@Data
@Builder(setterPrefix = "with")
@NoArgsConstructor
@AllArgsConstructor
public class PartUpdateUserRsBodyModel {
    @NonNull
    Integer id;
    @NonNull
    String username;
    String firstName;
    String lastName;
    String email;
    @NonNull
    String remoteAddr;
}
