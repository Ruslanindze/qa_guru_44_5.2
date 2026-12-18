package tests;

public class TestData {

    public static final String FIELD_IS_BLANK_ERROR = "This field may not be blank.";
    public static final String FIELD_IS_NOT_EXIST_ERROR = "This field is required.";
    public static final String WRONG_FIELD_TYPE_NOT_VALID = "Not a valid string.";
    public static final String PATTERN_WRONG_CONTENT_TYPE = "Unsupported media type .* in request.";
    public static final String PATTERN_VERY_BIG_FIELD = "Ensure this field has no more than .* characters.";

    public static final String LOGIN_USERNAME = "antiqa7";
    public static final String LOGIN_PASSWORD = "antiqa777";
    public static final String LOGIN_WRONG_PASSWORD = "antiqa7777";
    public static final String LOGIN_NOT_EXIST_USER = "antiqa8";
    public static final String NOT_LOGIN_REFRESH_TOKEN = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlI";

    public static final String LOGIN_TOKEN_PREFIX = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9";
    public static final String LOGIN_WRONG_CREDENTIALS_ERROR = "Invalid username or password.";

    public static final String REGISTRATION_EXISTING_USER_ERROR = "A user with that username already exists.";
    public static final String REGISTRATION_IP_REGEXP =
            "^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}"
                    + "(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$";
    public static final String REGISTRATION_VERY_BIG_NAME = "SimpleVeryBigNameSimpleVeryBigNameSimpleVeryBigNameSimple" +
            "VeryBigNameSimpleVeryBigNameSimpleVeryBigNameSimpleVeryBigNameSimpleVeryBigNameSimpleVeryBigNa"; // size 151
    public static final String REGISTRATION_VERY_BIG_PASSWORD = "SimpleVeryBigPasswordSimpleVeryBigPasswordSimpleVery" +
            "BigPasswordSimpleVeryBigPasswordSimpleVeryBigPasswordSimpleVeryBigPasswordSim"; // size 129

    public static final String LOGOUT_DETAIL_INVALID_TOKEN = "Token is invalid";
    public static final String LOGOUT_DETAIL_INVALID_CODE = "token_not_valid";

    public static final String NOT_VALID_ACCESS_TOKEN = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlI12";
}
