package com.worldbook.standards;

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
    "aws.s3.standards.basePath=test-path",
    "aws.bedrock.modelId=anthropic.claude-3-5-haiku-20241022-v1:0",
    "aws.bedrock.maxTokens=1024",
    "aws.bedrock.temperature=0.0",
    "concept.extraction.defaultPromptVersion=v1",
    "concept.extraction.batchDelayMs=0"
})
class StandardsServiceApplicationTests {

    @Test
    void contextLoads() {
        // Test that the Spring context loads successfully
    }

}
