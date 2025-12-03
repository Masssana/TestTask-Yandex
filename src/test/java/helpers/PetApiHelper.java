package helpers;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.Pet;

import java.util.List;

import static io.restassured.RestAssured.given;

public class PetApiHelper {
    private static final String API_KEY = "special-key";

    public static Long PET_ID;

    public static Response createPet(Pet pet) {
        return given()
                .contentType(ContentType.JSON)
                .body(pet)
                .when()
                .post("/pet");
    }

    public static Response getPetById(Long id) {
        return given()
                .pathParam("petId", id)
                .when()
                .get("/pet/{petId}");
    }

    public static Response updatePet(Pet pet) {
        return given()
                .contentType(ContentType.JSON)
                .body(pet)
                .when()
                .put("/pet");
    }

    public static Response deletePet(Long id) {
        return given().
                pathParam("petId", id)
                .header("api_key", API_KEY)
                .when()
                .delete("/pet/{petId}");
    }

    public static Response findByStatus(List<String> status){
        return given()
                .queryParam("status", status)
                .when()
                .get("/pet/findByStatus");
    }
}
