package specs;

import io.restassured.specification.RequestSpecification;

import static allure.CustomAllureListener.withCustomTemplate;
import static io.restassured.RestAssured.with;
import static io.restassured.http.ContentType.JSON;
import static io.restassured.http.ContentType.XML;

public class BaseSpec {

    public static RequestSpecification baseRequestSpec = with()
            .filter(withCustomTemplate())
            .log().all()
            .contentType(JSON)
            .basePath("/api/v1");

    public static RequestSpecification baseRequestXmlSpec = with()
            .filter(withCustomTemplate())
            .log().all()
            .contentType(XML)
            .basePath("/api/v1");
}

