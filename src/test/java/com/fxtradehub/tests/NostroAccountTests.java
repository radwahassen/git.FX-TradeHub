package com.fxtradehub.tests;

import com.fxtradehub.utils.TestBase;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

public class NostroAccountTests extends TestBase {
    private String accountId;

    @Test(priority = 2)
    public void testGetAllNostroAccounts() {
        given()
                .when().get("/nostro-accounts")
                .then().statusCode(200)
                .body("size()", greaterThanOrEqualTo(0));

        System.out.println("nostro accounts retrieved successfully");
    }

    @Test(priority = 1)
    public void createNostroAccount() {
        accountId = "NA" + generateRandomNumber(10000, 99999);
        String body = String.format("{\n" +
                "    \"id\": \"" + accountId + "\",\n" +
                "    \"counterpartyId\": \"001\",\n" +
                "    \"currency\": \"EUR\",\n" +
                "    \"nostroAccountId\": \"016\",\n" +
                "    \"nostroDescription\": \"016 - EUR Nostro Account managed by Barclays Bank\",\n" +
                "    \"managedById\": \"016\"\n" +
                "  }");

        given().contentType(ContentType.JSON).body(body)
                .when().post("/nostro-accounts")
                .then().statusCode(201);

        System.out.println("nostro account is created ID: " + accountId);
    }

    @Test(priority = 3, dependsOnMethods = "createNostroAccount")
    public void testGetNostroAccountById() {

        given()
                .when()
                .get("/nostro-accounts/" + accountId)
                .then().statusCode(200)
                .extract().response();

        System.out.println("nostro account retrieved successfully ID: " + accountId);

    }

    @Test(priority = 4, dependsOnMethods = "createNostroAccount")
    public void testUpdateNostroAccount() {
        if (accountId != null) {
            String updateBody = "{\n" +
                    "  \"id\": \"" + accountId + "\",\n" +
                    "  \"counterpartyId\": \"001\",\n" +
                    "  \"currency\": \"EUR\",\n" +
                    "  \"nostroAccountId\": \"016\",\n" +
                    "  \"nostroDescription\": \"016 - EUR Nostro Account managed by Barclays Bank\",\n" +
                    "  \"managedById\": \"016\"\n" +
                    "}";

            given().header("Content-Type", "application/json").body(updateBody)
                    .when().put("/nostro-accounts/" + accountId)
                    .then().statusCode(200)
                    .extract().response();

            System.out.println("nostro account updated successfully ID: " + accountId);
        }
    }

    @Test(priority = 4, dependsOnMethods = "createNostroAccount")
    public void testPartialUpdateNostroAccount() {
        if (accountId != null) {
            String updateBody = "{\n" +
                    "  \"id\": \"" + accountId + "\",\n" +
                    "  \"counterpartyId\": \"001\",\n" +
                    "  \"currency\": \"EUR\",\n" +
                    "  \"nostroAccountId\": \"016\",\n" +
                    "  \"nostroDescription\": \"016 - EUR Nostro Account managed by Barclays Bank\",\n" +
                    "  \"managedById\": \"016\"\n" +
                    "}";

            given().header("Content-Type", "application/json").body(updateBody)
                    .when().put("/nostro-accounts/" + accountId)
                    .then().statusCode(200)
                    .extract().response();

            System.out.println("nostro account partially updated successfully ID: " + accountId);
        }
    }

    @Test(priority = 5, dependsOnMethods = "createNostroAccount")
    public void testDeleteNostroAccount() {
        if (accountId != null) {
            given()
                    .when()
                    .delete("/nostro-accounts/" + accountId)
                    .then().statusCode(204);

            System.out.println("nostro account deleted successfully ID: " + accountId);
        }
        given()
                .when()
                .get("/trades/" + accountId)
                .then().statusCode(404);
    }

}
