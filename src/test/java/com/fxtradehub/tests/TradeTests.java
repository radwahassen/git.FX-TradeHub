package com.fxtradehub.tests;

import com.fxtradehub.utils.TestBase;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThan;


public class TradeTests extends TestBase {
    private String tradeId;


    @Test(priority = 2)
    public void testGetAllTrades() {
        given().header("Accept", "application/json")
                .when().get("/trades")
                .then().statusCode(200).body("size()", greaterThan(0));

        System.out.println("trades retrieved successfully");
    }

    @Test(priority = 1)
    public void testCreateTrade() {
        tradeId = "SPOT" + generateRandomNumber(10000, 99999);
        String requestBody = String.format(
                "{\n" +
                        "  \"tradeId\": \"" + tradeId + "\",\n" +
                        "  \"tradeDate\": \"2025-01-01\",\n" +
                        "  \"tradeType\": \"SPOT\",\n" +
                        "  \"weBuyWeSell\": \"we buy\",\n" +
                        "  \"counterpartyId\": \"002\",\n" +
                        "  \"counterpartyName\": \"HSBC Bank\",\n" +
                        "  \"settlementDate\": \"2025-01-02\",\n" +
                        "  \"buyCurrency\": \"GBP\",\n" +
                        "  \"sellCurrency\": \"USD\",\n" +
                        "  \"buyAmount\": 1000000,\n" +
                        "  \"sellAmount\": 1262000,\n" +
                        "  \"exchangeRate\": 1.262,\n" +
                        "  \"buyNostroAccountId\": \"001\",\n" +
                        "  \"sellNostroAccountId\": \"010\"\n" +
                        "}"
        );

        given().header("Content-Type", "application/json").body(requestBody)
                .when().post("/trades")
                .then().statusCode(201);

        System.out.println("trade is created ID: " + tradeId);
    }

    @Test(priority = 3, dependsOnMethods = "testCreateTrade")
    public void testGetTradeById() {

        given().header("Accept", "application/json")
                .when().get("/trades/" + tradeId)
                .then().statusCode(200)
                .extract().response();

        System.out.println("trade fetched successfully by ID: " + tradeId);
    }

    @Test(priority = 4, dependsOnMethods = "testCreateTrade")
    public void testPartialUpdateTrade() {

        String patchBody = """
                {
                  "exchangeRate": 1.265,
                  "buyAmount": 1200000,
                  "sellAmount": 1518000
                }""";

        given().header("Content-Type", "application/json").body(patchBody)
                .when().patch("/trades/" + tradeId)
                .then().statusCode(200);

        System.out.println("partial trade update successful");
    }

    @Test(priority = 4, dependsOnMethods = "testCreateTrade")
    public void testUpdateTrade() {

        String updateBody = String.format(
                "{\n" +
                        "    \"tradeId\": \"" + tradeId + "\",\n" +
                        "    \"tradeType\": \"SPOT\",\n" +
                        "    \"tradeDate\": \"2025-10-29\",\n" +
                        "    \"settlementDate\": \"2025-10-31\",\n" +
                        "    \"weBuyWeSell\": \"we sell\",\n" +
                        "    \"counterpartyId\": \"002\",\n" +
                        "    \"buyCurrency\": \"USD\",\n" +
                        "    \"sellCurrency\": \"GBP\",\n" +
                        "    \"buyAmount\": 5000000,\n" +
                        "    \"sellAmount\": 3968254,\n" +
                        "    \"exchangeRate\": 0.793651,\n" +
                        "    \"buyNostroAccountId\": \"010\",\n" +
                        "    \"sellNostroAccountId\": \"001\"\n" +
                        "}"
        );

        Response response =
                given().contentType("application/json").body(updateBody)
                        .when().put("/trades/" + tradeId)
                        .then().statusCode(200)
                        .extract().response();

        Assert.assertEquals(response.jsonPath().getString("tradeId"), tradeId);
        //printResponse(response);
        System.out.println("trade is updated " + tradeId);
    }

    @Test(priority = 5, dependsOnMethods = "testCreateTrade")
    public void testDeleteTrade() {
        if (tradeId != null) {
            given()
                    .when()
                    .delete("/trades/" + tradeId)
                    .then().statusCode(204);

            System.out.println("trade is deleted ID: " + tradeId);
        }
        given()
                .when()
                .get("/trades/" + tradeId)
                .then()
                .statusCode(404);
    }

}
