package specs.user;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.filter.log.LogDetail.ALL;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.notNullValue;
import static specs.BaseSpec.baseRequestSpec;

public class UpdateSpec {

    public static RequestSpecification updateUserRqSpec(String bearerToken) {
        return new RequestSpecBuilder()
                .addHeader("Authorization", "Bearer " + bearerToken)
                .addRequestSpecification(baseRequestSpec)
                .build();
    }

    public static ResponseSpecification successfulUpdateRsSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(200)
            .expectBody(matchesJsonSchemaInClasspath(
                    "schemas/user/full_update_user_rs_schema.json"))
            .build();

    public static ResponseSpecification unauthorizedUpdateRsSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(401)
            .expectBody(matchesJsonSchemaInClasspath(
                    "schemas/user/update_rs_wihtout_token_shema.json"))
            .build();

    public static ResponseSpecification badRqFieldUpdateRsSpec(String bearerToken, String field) {
        return new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(400)
                .expectBody(field, notNullValue())
                .build();
    }

    public static ResponseSpecification successfulPartUpdateRsSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(200)
            .expectBody(matchesJsonSchemaInClasspath(
                    "schemas/user/part_update_user_rs_schema.json"))
            .build();

    public static ResponseSpecification badPartUpdateRsSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(401)
            .expectBody(matchesJsonSchemaInClasspath(
                    "schemas/user/bad_token_part_update_user_rs_schema.json"))
            .build();
}
