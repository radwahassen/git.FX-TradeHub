package com.fxtradehub.utils;

import io.qameta.allure.testng.AllureTestNg;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;

import java.io.FileInputStream;
import java.util.Properties;
import java.util.Random;

@Listeners({AllureTestNg.class})

public class TestBase {

    protected static String baseUrl;
    protected Random random = new Random();

    @BeforeClass
    public void setup() {
        try {
            Properties prop = new Properties();
            prop.load(new FileInputStream("src/resources/config.properties"));
            baseUrl = prop.getProperty("base.url");
            RestAssured.baseURI = baseUrl;
        } catch (Exception e) {
            baseUrl = "http://localhost:3000/api";
            RestAssured.baseURI = baseUrl;
        }
    }

    // Helper Methods
    protected int generateRandomNumber(int min, int max) {
        return random.nextInt(max - min + 1) + min;
    }

    protected void printResponse(Response response) {
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Response Body: " + response.getBody().asString());
    }
}

