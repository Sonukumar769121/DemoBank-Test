package tests;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utils.ConfigReader;

import java.util.List;

import static io.restassured.RestAssured.given;

/**
 * RestAssured API test suite targeting ParaBank REST services
 * (login, accounts, transfer, and transactions).
 */
public class ParaBankApiTest {

    private static final Logger LOG = LogManager.getLogger(ParaBankApiTest.class);

    private String username;
    private String password;

    @BeforeClass(alwaysRun = true)
    public void configureApiClient() {
        RestAssured.baseURI = ConfigReader.get("api.base.url");
        this.username = ConfigReader.get("default.username");
        this.password = ConfigReader.get("default.password");
    }

    private int fetchCustomerId() {
        Response response = given()
                .header("Accept", "application/json")
                .when()
                .get("/login/{username}/{password}", username, password)
                .then()
                .statusCode(200)
                .extract()
                .response();
        return response.jsonPath().getInt("id");
    }

    private List<Integer> fetchAccountIds(int customerId) {
        Response response = given()
                .header("Accept", "application/json")
                .when()
                .get("/customers/{customerId}/accounts", customerId)
                .then()
                .statusCode(200)
                .extract()
                .response();
        return response.jsonPath().getList("id");
    }

    private int createCheckingAccount(int customerId, int fundingAccountId) {
        Response response = given()
                .header("Accept", "application/json")
                .queryParam("customerId", customerId)
                .queryParam("newAccountType", 0)
                .queryParam("fromAccountId", fundingAccountId)
                .when()
                .post("/createAccount")
                .then()
                .statusCode(200)
                .extract()
                .response();
        return response.jsonPath().getInt("id");
    }

    /**
     * Verifies GET /login/{username}/{password} returns 200, JSON Content-Type header,
     * and customer JSON payload containing a positive customer ID.
     */
    @Test(groups = {"api", "regression"},
            description = "Verify REST login endpoint returns customer JSON with valid status and headers")
    public void testLoginApiValidCredentials() {
        Response response = given()
                .header("Accept", "application/json")
                .when()
                .get("/login/{username}/{password}", username, password);

        Assert.assertEquals(response.getStatusCode(), 200,
                "Expected HTTP 200 for valid API login, got: " + response.getStatusCode());
        Assert.assertTrue(response.getContentType().toLowerCase().contains("application/json"),
                "Expected application/json Content-Type header, got: " + response.getContentType());

        int customerId = response.jsonPath().getInt("id");
        String firstName = response.jsonPath().getString("firstName");
        Assert.assertTrue(customerId > 0, "Expected positive customer ID in JSON body.");
        Assert.assertNotNull(firstName, "Expected non-null firstName in login JSON response.");
        LOG.info("API Login verified for customerId={}", customerId);
    }

    /**
     * Verifies GET /login with invalid credentials rejects the request with a 4xx status code.
     */
    @Test(groups = {"api", "negative", "regression"},
            description = "Verify REST login endpoint rejects invalid credentials")
    public void testLoginApiInvalidCredentials() {
        Response response = given()
                .header("Accept", "application/json")
                .when()
                .get("/login/{username}/{password}",
                        ConfigReader.get("default.invalid.username"),
                        ConfigReader.get("default.invalid.password"));

        int status = response.getStatusCode();
        Assert.assertTrue(status >= 400 && status < 500,
                "Expected 4xx client error for invalid API credentials, got: " + status);
    }

    /**
     * Verifies GET /customers/{customerId}/accounts returns HTTP 200, JSON headers,
     * and at least one account object with id, type, and balance fields.
     */
    @Test(groups = {"api", "regression"},
            description = "Verify REST accounts endpoint returns customer accounts JSON")
    public void testGetCustomerAccountsApi() {
        int customerId = fetchCustomerId();

        Response response = given()
                .header("Accept", "application/json")
                .when()
                .get("/customers/{customerId}/accounts", customerId);

        Assert.assertEquals(response.getStatusCode(), 200,
                "Expected HTTP 200 from /customers/{id}/accounts.");
        Assert.assertTrue(response.getContentType().toLowerCase().contains("application/json"),
                "Expected JSON Content-Type header, got: " + response.getContentType());

        List<Integer> ids = response.jsonPath().getList("id");
        Assert.assertFalse(ids.isEmpty(), "Customer should have at least one account.");
        Assert.assertNotNull(response.jsonPath().getString("[0].type"),
                "Account JSON object should include 'type'.");
        Assert.assertNotNull(response.jsonPath().get("[0].balance"),
                "Account JSON object should include 'balance'.");
    }

    /**
     * Verifies POST /transfer moves funds between two accounts and GET /accounts/{id}/transactions
     * records the resulting transaction in JSON format.
     */
    @Test(groups = {"api", "regression"},
            description = "Verify REST transfer and transactions endpoints end-to-end")
    public void testTransferAndTransactionsApi() {
        int customerId = fetchCustomerId();
        List<Integer> accounts = fetchAccountIds(customerId);
        Assert.assertFalse(accounts.isEmpty(), "Customer must have at least one base account.");

        int fromAccountId = accounts.get(0);
        int toAccountId = accounts.size() >= 2
                ? accounts.get(1)
                : createCheckingAccount(customerId, fromAccountId);

        String transferAmount = "10.00";

        Response transferResponse = given()
                .header("Accept", "application/json")
                .queryParam("fromAccountId", fromAccountId)
                .queryParam("toAccountId", toAccountId)
                .queryParam("amount", transferAmount)
                .when()
                .post("/transfer");

        Assert.assertEquals(transferResponse.getStatusCode(), 200,
                "Expected HTTP 200 from POST /transfer, got: " + transferResponse.getStatusCode());
        Assert.assertTrue(transferResponse.asString().contains("Successfully transferred"),
                "Unexpected transfer API response body: " + transferResponse.asString());

        Response txResponse = given()
                .header("Accept", "application/json")
                .when()
                .get("/accounts/{accountId}/transactions", fromAccountId);

        Assert.assertEquals(txResponse.getStatusCode(), 200,
                "Expected HTTP 200 from /accounts/{id}/transactions.");
        Assert.assertTrue(txResponse.getContentType().toLowerCase().contains("application/json"),
                "Expected JSON Content-Type header, got: " + txResponse.getContentType());

        List<Float> amounts = txResponse.jsonPath().getList("amount", Float.class);
        Assert.assertFalse(amounts.isEmpty(),
                "Expected at least one transaction for account " + fromAccountId);
        Assert.assertTrue(amounts.stream().anyMatch(a -> Math.abs(a - 10.0f) < 0.01f),
                "Expected transaction history to contain 10.00 transfer amount, got: " + amounts);
    }
}
