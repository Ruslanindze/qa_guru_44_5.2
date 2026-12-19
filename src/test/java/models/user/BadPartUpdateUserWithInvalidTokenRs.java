package models.user;

import lombok.Data;

import java.util.List;

@Data
public class BadPartUpdateUserWithInvalidTokenRs {
    String detail;
    String code;
    List<Message> messages;

    @Data
    public static class Message {
        String tokenClass;
        String tokenType;
        String message;
    }
}
