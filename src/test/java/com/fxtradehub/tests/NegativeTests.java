package com.fxtradehub.tests;

import com.fxtradehub.utils.TestBase;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class NegativeTests extends TestBase {

    @Test
    public void testGetNonExistentCounterparty() {
        given()
                .when()
                .get("/counterparties/NONEXISTENT999")
                .then().statusCode(404);

        System.out.println("counterparty non existent");
    }

    @Test
    public void testCreateCounterpartyWithMissingData() {
        String requestBody = """
                {
                  "id": "CPTY001",
                  "name": "Global Trading Ltd",
                  "phone": "+441234567890",
                  "email": "contact@globaltrading.com"
                }""";

        given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when()
                .post("/counterparties")
                .then().statusCode(400);

        System.out.println("counterparty with missing required fields was correctly rejected");
    }

    @Test
    public void testGetNonExistentAccount() {
        given()
                .when()
                .get("/nostro-accounts/NONEXISTENT999")
                .then().statusCode(404);

        System.out.println("account non existent");
    }

    @Test
    public void testCreateTradeWithInvalidCurrency() {
        String invalidBody = """
                {
                    "tradeId": "INVALID-001",
                    "tradeType": "SPOT",
                    "tradeDate": "2025-10-29",
                    "settlementDate": "2025-10-31",
                    "weBuyWeSell": "we buy",
                    "counterpartyId": "002",
                    "buyCurrency": "INVALID",
                    "sellCurrency": "USD",
                    "buyAmount": 1000000,
                    "sellAmount": 1262000,
                    "exchangeRate": 1.262,
                    "buyNostroAccountId": "001",
                    "sellNostroAccountId": "010"
                }""";

        given()
                .contentType(ContentType.JSON)
                .body(invalidBody)
                .when()
                .post("/trades")
                .then().statusCode(400); // depending on backend validation

        System.out.println("Trade with invalid currency code was correctly rejected");
    }

    @Test
    public void testDeleteNonExistentTrade() {
        given()
                .when()
                .delete("/trades/NON_EXIST_999")
                .then().statusCode(404);

        System.out.println("Non-existing Trade deletion was correctly handled with 404");
    }

    @Test
    public void testGetNonExistentTrade() {
        given()
                .when()
                .get("/trades/NONEXISTENT999")
                .then().statusCode(404);

        System.out.println("non-existing trade was correctly handled with 404");
    }

    @Test
    public void testCreateTradeWithMissingData() {
        String requestBody = "{\"tradeId\":\"TR123\"}";

        given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when()
                .post("/trades")
                .then().statusCode(400);

        System.out.println("trade with missing required fields was correctly rejected");
    }

}
