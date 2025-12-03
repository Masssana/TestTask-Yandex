package tests;

import helpers.Config;
import helpers.PetApiHelper;
import io.restassured.RestAssured;
import io.restassured.parsing.Parser;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
public class PetNegativeTests {
    private static final String API_URL = Config.apiUrl();

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = API_URL;
        RestAssured.defaultParser = Parser.JSON;

    }

    @Test
    void get_nonExistingPet_shouldReturn404(){
        PetApiHelper.getPetById(-1L).then().assertThat()
                .statusCode(404)
                .body("message", equalTo("Pet not found"));

    }

    @Test
    void post_with_invalidJson_shouldReturnError(){
        given()
                .contentType("application/json")
                .body("{invalid_json")
                .when()
                .post("/pet")
                .then()
                .statusCode(anyOf(is(400), is(500)));
    }


    @Test
    void delete_with_wrongId_shouldReturn404(){
        var response = PetApiHelper.deletePet(99999999L);

        response.then()
                .statusCode(404);

        String body = response.getBody().asString();

        if (!body.isEmpty()) {
            response.then().body("message", equalTo("Pet not found"));
        }
    }
}
