package com.leadmanager.api.common;

import io.restassured.RestAssured;
import org.testng.annotations.BeforeClass;

public abstract class AbstractApiTest {

    @BeforeClass(alwaysRun = true)
    public void resetRestAssuredStatics() {
        RestAssured.reset();
    }
}
