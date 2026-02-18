package com.worldbook.standards.graph;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "neptune.endpoint=localhost",
    "neptune.port=8182",
    "aws.accessKeyId=test",
    "aws.secretAccessKey=test",
    "aws.region=us-east-1",
    "aws.s3.bucket=test-bucket",
    "aws.s3.standards.basePath=test-path"
})
class StandardsGraphApplicationTests {

    @Test
    void contextLoads() {
        // Test that the Spring context loads successfully
    }

}