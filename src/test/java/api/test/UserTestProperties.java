package api.test;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.github.javafaker.Faker;

import api.endpoints.UserEndPointsProperties;
import api.payload.User;
import io.restassured.response.Response;

// Log4j2 imports
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UserTestProperties {
    
    Faker faker;
    User userPayload;
    
    // Create logger instance
    private static final Logger logger = LogManager.getLogger(UserTest.class);

    @BeforeClass
    public void setupData() {
        faker = new Faker();
        userPayload = new User();

        userPayload.setId(faker.idNumber().hashCode());
        userPayload.setUsername(faker.name().username());
        userPayload.setFirstName(faker.name().firstName());
        userPayload.setLastName(faker.name().lastName());
        userPayload.setEmail(faker.internet().safeEmailAddress());
        userPayload.setPassword(faker.internet().password(5, 10));
        userPayload.setPhone(faker.phoneNumber().cellPhone());

        logger.info("Test data setup complete for user: {}", userPayload.getUsername());
    }

    @Test(priority=1)
    public void testPostUser() {
        logger.info("Starting POST user test for: {}", userPayload.getUsername());
        Response response = UserEndPointsProperties.createUser(userPayload);
        response.then().log().all();

        Assert.assertEquals(response.getStatusCode(), 200);
        logger.info("POST user test passed for: {}", userPayload.getUsername());
    }

    @Test(priority=2)
    public void testGetUserByName() {
        logger.info("Starting GET user test for: {}", userPayload.getUsername());
        Response response = UserEndPointsProperties.readUser(this.userPayload.getUsername());
        response.then().log().all();

        Assert.assertEquals(response.getStatusCode(), 200);
        logger.info("GET user test passed for: {}", userPayload.getUsername());
    }

    @Test(priority=3)
    public void testUpdateUserByName() {
        logger.info("Starting UPDATE user test for: {}", userPayload.getUsername());

        // Update user data with new Faker values
        userPayload.setFirstName(faker.name().firstName());
        userPayload.setLastName(faker.name().lastName());
        userPayload.setEmail(faker.internet().safeEmailAddress());

        Response response = UserEndPointsProperties.updateUser(this.userPayload.getUsername(), userPayload);
        response.then().log().body();

        Assert.assertEquals(response.getStatusCode(), 200);
        logger.info("UPDATE user test passed for: {}", userPayload.getUsername());

        // Verify user after update
        Response responseAfterUpdate = UserEndPointsProperties.readUser(this.userPayload.getUsername());
        Assert.assertEquals(responseAfterUpdate.getStatusCode(), 200);
        logger.info("Verified updated user details for: {}", userPayload.getUsername());
    }

    @Test(priority=4)
    public void testDeleteUserByName() {
        logger.info("Starting DELETE user test for: {}", userPayload.getUsername());
        Response response = UserEndPointsProperties.deleteUser(this.userPayload.getUsername());

        Assert.assertEquals(response.getStatusCode(), 200);
        logger.info("DELETE user test passed for: {}", userPayload.getUsername());
    }
}