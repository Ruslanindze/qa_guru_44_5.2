package models.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Data
@Builder(setterPrefix = "with")
@NoArgsConstructor
@AllArgsConstructor
public class FullUpdateUserRsBodyModel {
    @NonNull
    Integer id;
    String username;
    String firstName;
    String lastName;
    String email;
    @NonNull
    String remoteAddr;
}
