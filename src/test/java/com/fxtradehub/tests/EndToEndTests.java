package com.fxtradehub.tests;

import com.fxtradehub.utils.TestBase;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;

public class EndToEndTests extends TestBase {

    private String counterpartyId;
    private String nostroId;
    private String nostroAccountId;
    private String tradeId;

    @Test(priority = 1)
    public void createCounterparty() {

        counterpartyId = "CPTY-E2E-" + generateRandomNumber(1000, 9999);

        String requestBody = """
                {
                    "id": "%s",
                    "name": "E2E Test Counterparty",
                    "city": "Cairo",
                    "country": "Egypt",
                    "currency": "USD",
                    "accountNumber": "12345678",
                    "swiftCode": "CAIRO123",
                    "contactPerson": "Test User",
                    "phone": "+20100000000",
                    "email": "test@bank.com"
                }
                """.formatted(counterpartyId);

        given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/counterparties")
                .then()
                .statusCode(201);

        System.out.println("Counterparty Created: " + counterpartyId);
    }

    @Test(priority = 2, dependsOnMethods = "createCounterparty")
    public void createNostroAccount() {

        nostroId = counterpartyId + "-USD";
        nostroAccountId = generateRandomNumber(10000, 99999) + "";

        String requestBody = """
                {
                    "id": "%s",
                    "counterpartyId": "%s",
                    "currency": "USD",
                    "nostroAccountId": "%s",
                    "nostroDescription": "%s + USD Nostro for E2E",
                    "managedById": "%s"
                }
                """.formatted(nostroId, counterpartyId, nostroAccountId, nostroAccountId, nostroAccountId);

        given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/nostro-accounts")
                .then()
                .statusCode(201);

        System.out.println("Nostro Account Created: " + nostroId);
    }

    @Test(priority = 3, dependsOnMethods = "createNostroAccount")
    public void createTrade() {

        tradeId = "TRADE-E2E-" + generateRandomNumber(1000, 9999);

        String requestBody = """
                {
                    "tradeId": "%s",
                    "tradeType": "SPOT",
                    "tradeDate": "2025-01-01",
                    "settlementDate": "2025-01-02",
                    "weBuyWeSell": "we buy",
                    "counterpartyId": "%s",
                    "buyCurrency": "USD",
                    "sellCurrency": "GBP",
                    "buyAmount": 1000000,
                    "sellAmount": 820000,
                    "exchangeRate": 0.82,
                    "buyNostroAccountId": "%s",
                    "sellNostroAccountId": "001"
                }
                """.formatted(tradeId, counterpartyId, nostroAccountId);

        given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/trades")
                .then()
                .statusCode(201);

        System.out.println("Trade Created: " + tradeId);
    }

    @Test(priority = 4, dependsOnMethods = "createTrade")
    public void getTrade() {

        Response res =
                given()
                        .when()
                        .get("/trades/" + tradeId)
                        .then()
                        .statusCode(200)
                        .extract().response();

        Assert.assertEquals(res.jsonPath().getString("tradeId"), tradeId);

        System.out.println("Trade Retrieved Successfully");
    }

    @Test(priority = 5, dependsOnMethods = "getTrade")
    public void updateTrade() {

        String requestBody = """
                {
                    "tradeId": "%s",
                    "tradeType": "SPOT",
                    "tradeDate": "2025-01-01",
                    "settlementDate": "2025-01-03",
                    "weBuyWeSell": "we sell",
                    "counterpartyId": "%s",
                    "buyCurrency": "GBP",
                    "sellCurrency": "USD",
                    "buyAmount": 900000,
                    "sellAmount": 1100000,
                    "exchangeRate": 1.222,
                    "buyNostroAccountId": "001",
                    "sellNostroAccountId": "%s"
                }
                """.formatted(tradeId, counterpartyId, nostroId);

        given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .put("/trades/" + tradeId)
                .then()
                .statusCode(200);

        System.out.println("Trade Updated Successfully");
    }

    @Test(priority = 6, dependsOnMethods = "updateTrade")
    public void patchTrade() {

        String patchBody = """
                {
                    "exchangeRate": 1.25,
                    "buyAmount": 950000
                }
                """;

        given()
                .contentType("application/json")
                .body(patchBody)
                .when()
                .patch("/trades/" + tradeId)
                .then()
                .statusCode(200);

        System.out.println("Trade Patched Successfully");
    }

    @Test(priority = 7, dependsOnMethods = "patchTrade")
    public void deleteTrade() {
        given()
                .when()
                .delete("/trades/" + tradeId)
                .then()
                .statusCode(anyOf(is(200), is(204)));

        System.out.println("Trade Deleted Successfully");
    }

    @Test(priority = 8, dependsOnMethods = "deleteTrade")
    public void deleteNostroAccount() {
        given()
                .when()
                .delete("/nostro-accounts/" + nostroId)
                .then()
                .statusCode(anyOf(is(200), is(204)));

        System.out.println("Nostro Account Deleted Successfully");
    }

    @Test(priority = 9, dependsOnMethods = "deleteNostroAccount")
    public void deleteCounterparty() {
        given()
                .when()
                .delete("/counterparties/" + counterpartyId)
                .then()
                .statusCode(anyOf(is(200), is(204)));

        System.out.println("Counterparty Deleted Successfully");
    }
}
