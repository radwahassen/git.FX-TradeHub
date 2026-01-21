package com.fxtradehub.tests;

import com.fxtradehub.utils.TestBase;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class CounterpartyTests extends TestBase {
    private String counterpartyId;

    @Test(priority = 2)
    public void testGetAllCounterparties() {
        given()
                .when().get("/counterparties")
                .then().statusCode(200);

        System.out.println("all counterparties retrieved successfully");

    }

    @Test(priority = 1)
    public void testCreateCounterparty() {
        counterpartyId = "CPTY" + generateRandomNumber(1000, 9999);
        String requestBody = String.format(
                "{\n" +
                        "  \"id\": \"" + counterpartyId + "\",\n" +
                        "  \"name\": \"Global Trading Ltd\",\n" +
                        "  \"city\": \"London\",\n" +
                        "  \"country\": \"UK\",\n" +
                        "  \"currency\": \"GBP\",\n" +
                        "  \"accountNumber\": \"12345678\",\n" +
                        "  \"swiftCode\": \"GB123456\",\n" +
                        "  \"contactPerson\": \"John Doe\",\n" +
                        "  \"phone\": \"+441234567890\",\n" +
                        "  \"email\": \"contact@globaltrading.com\"\n" +
                        "}"
        );

        given().header("Content-Type", "application/json").body(requestBody)
                .when().post("/counterparties")
                .then().statusCode(201);

        System.out.println("counterparty is added ID:" + counterpartyId);
    }

    @Test(priority = 3, dependsOnMethods = "testCreateCounterparty")
    public void testGetCounterpartyById() {
        if (counterpartyId != null) {
            given().header("Accept", "application/json")
                    .when().get("/counterparties/" + counterpartyId)
                    .then().statusCode(200)
                    .extract().response();

            System.out.println("response retrieved successfully");
        }
    }

    @Test(priority = 4, dependsOnMethods = "testCreateCounterparty")
    public void testUpdateCounterparty() {
        if (counterpartyId != null) {
            String updateBody = String.format(
                    "{\n" +
                            "  \"id\": \"" + counterpartyId + "\",\n" +
                            "  \"name\": \"Global Trading Ltd\",\n" +
                            "  \"city\": \"London\",\n" +
                            "  \"country\": \"UK\",\n" +
                            "  \"currency\": \"GBP\",\n" +
                            "  \"accountNumber\": \"12345678\",\n" +
                            "  \"swiftCode\": \"GB123456\",\n" +
                            "  \"contactPerson\": \"John Doe\",\n" +
                            "  \"phone\": \"+441234567890\",\n" +
                            "  \"email\": \"contact@globaltrading.com\"\n" +
                            "}"
            );

            given().header("Content-Type", "application/json").body(updateBody)
                    .when().put("/counterparties/" + counterpartyId)
                    .then().statusCode(200)
                    .extract().response();

            System.out.println("counterparty is updated successfully");
        }
    }

    @Test(priority = 4, dependsOnMethods = "testCreateCounterparty")
    public void testPartialUpdateCounterparty() {

        String patchBody = """
                {
                  "country": "US",
                  "currency": "GBP",
                  "accountNumber": "12345678",
                  "swiftCode": "GB123456"
                }""";

        given().header("Content-Type", "application/json").body(patchBody)
                .when().patch("/counterparties/" + counterpartyId)
                .then().statusCode(200);


        System.out.println("counterparty is updated successfully");

    }

    @Test(priority = 5, dependsOnMethods = "testCreateCounterparty")
    public void testDeleteCounterparty() {
        if (counterpartyId != null) {
            given()
                    .when()
                    .delete("/counterparties/" + counterpartyId)
                    .then().statusCode(204);

            System.out.println("counterparty is deleted successfully" + counterpartyId);
        }
    }

}


