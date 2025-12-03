package tests;

import helpers.Config;
import helpers.PetApiHelper;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import models.Category;
import models.Pet;

import java.util.List;
import java.util.Random;

import static helpers.PetApiHelper.PET_ID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PetCrudTest {

    private static final String API_URL = Config.apiUrl();

    @BeforeAll
    public static void setUp() {
        RestAssured.baseURI = API_URL;
    }

    @Test
    @Order(1)
    void post_should_createNewPet(){
        PET_ID = new Random().nextLong(100000) + 1;
        Pet newPet = new Pet();
        newPet.setId(PET_ID);
        newPet.setName("Doggie");
        newPet.setStatus("available");
        newPet.setCategory(new Category(1L, "Dogs"));
        newPet.setPhotoUrls(List.of("Url1"));

        Response response = PetApiHelper.createPet(newPet);

        response.then()
                .statusCode(200)
                .body("id", equalTo(PET_ID.intValue()))
                .body("name", equalTo("Doggie"));

        Pet createdPet = response.as(Pet.class);
        assertEquals("Dogs", createdPet.getCategory().getName(), "Имя категории должно совпадать с отправленным.");
    }

    @Test
    @Order(2)
    void get_petById_should_returnRightData(){
        PetApiHelper.getPetById(PET_ID).then()
                .statusCode(200)
                .body("id", equalTo(PET_ID.intValue()))
                .body("status", equalTo("available"));
    }

    @Test
    @Order(3)
    void update_petById_should_updatePet(){
        Pet updatedPet = new Pet();

        updatedPet.setId(PET_ID);
        updatedPet.setName("Doggie");
        updatedPet.setStatus("sold");

        PetApiHelper.updatePet(updatedPet)
                .then()
                .statusCode(200)
                .body("status", equalTo("sold"));

        PetApiHelper.getPetById(PET_ID).then()
                .statusCode(200)
                .body("status", equalTo("sold"));
    }

    @Test
    @Order(4)
    void delete_petById_should_deletePet(){
        PetApiHelper.deletePet(PET_ID)
                .then()
                .statusCode(200)
                .body("message", equalTo(String.valueOf(PET_ID)));

        PetApiHelper.getPetById(PET_ID).then()
                .statusCode(404)
                .body("message", equalTo("Pet not found"));
    }
}
