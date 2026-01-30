package tests;

import config.BaseTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class CategoryDetailsTest extends BaseTest {

    @Test
    public void validateCategoryDetails() {

        // Step 1: Call API
        Response response =
                given()
                        .queryParam("catalogue", "false")
                        .when()
                        .get("/v1/Categories/6327/Details.json")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();

        // Step 2: Validate Name
        String name = response.jsonPath().getString("Name");
        Assert.assertEquals(name, "Carbon credits", "Category name mismatch");

        // Step 3: Validate CanRelist
        boolean canRelist = response.jsonPath().getBoolean("CanRelist");
        Assert.assertTrue(canRelist, "CanRelist should be true");

        // Step 4: Validate Promotions -> Gallery description
        List<Map<String, Object>> promotions =
                response.jsonPath().getList("Promotions");

        boolean galleryFound = false;

        for (Map<String, Object> promo : promotions) {
            if ("Gallery".equals(promo.get("Name"))) {
                String description = promo.get("Description").toString();
                Assert.assertTrue(
                        description.contains("Good position in category"),
                        "Gallery description text mismatch"
                );
                galleryFound = true;
                break;
            }
        }

        Assert.assertTrue(galleryFound, "Gallery promotion not found");
    }
}

