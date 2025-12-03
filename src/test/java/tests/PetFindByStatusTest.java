package tests;

import helpers.Config;
import helpers.PetApiHelper;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import models.Category;
import models.Pet;
import models.Tag;
import org.junit.jupiter.api.*;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.List;
import java.util.Random;

import static helpers.PetApiHelper.PET_ID;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PetFindByStatusTest {
    private static final String API_URL = Config.apiUrl();

    private static final String TEST_STATUS = "available";

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = API_URL;
    }

    @Test
    @Order(1)
    void post_should_createNewPet(){
        PET_ID = new Random().nextLong(100000) + 1;
        Pet pet1 = new Pet();
        pet1.setId(PET_ID);
        pet1.setName("Bob");
        pet1.setStatus(TEST_STATUS);
        pet1.setCategory(new Category(1L, "Dogs"));
        pet1.setPhotoUrls(List.of("Url1", "Url2", "Url3"));
        pet1.setTags(List.of(new Tag(1L, "Tag1"), new Tag(2L, "Tag2")));

        Response response = PetApiHelper.createPet(pet1);

        response.then()
                .statusCode(200)
                .body("id", equalTo(PET_ID.intValue()))
                .body("name", equalTo("Bob"));

        Pet createdPet = response.as(Pet.class);
        assertEquals("Dogs", createdPet.getCategory().getName(), "Имя категории должно совпадать с отправленным.");
    }

    @Test
    @Order(2)
    void get_should_findPetsByStatus(){
        List<String> statuses = List.of(TEST_STATUS);

        PetApiHelper.findByStatus(statuses)
                .then()
                .statusCode(200)
                .body("", is(not(empty())))
                .body("id", hasItem(PET_ID.intValue()))
                .body("status[0]", equalTo(TEST_STATUS));
    }

    @Test
    @Order(3)
    void delete_petById_should_deletePet(){
        PetApiHelper.deletePet(PET_ID)
                .then()
                .statusCode(200)
                .body("message", equalTo(String.valueOf(PET_ID.intValue())));
    }
}
