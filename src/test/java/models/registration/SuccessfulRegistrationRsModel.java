package models.registration;


public record SuccessfulRegistrationRsModel(Integer id, String username, String firstName,
                                            String lastName, String email, String remoteAddr) {}
