package com.worldbook.standards.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.jakarta.rs.json.JacksonJsonProvider;
import com.worldbook.standards.repository.NeptuneRepository;
import com.worldbook.standards.repository.StandardsS3Repository;
import com.worldbook.standards.resource.StandardsResource;
import com.worldbook.standards.service.BedrockService;
import com.worldbook.standards.service.ConceptExtractionService;
import com.worldbook.standards.service.StandardsImportService;
import com.worldbook.standards.service.StandardsQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.cxf.Bus;
import org.apache.cxf.endpoint.Server;
import org.apache.cxf.jaxrs.JAXRSServerFactoryBean;
import org.apache.tinkerpop.gremlin.process.traversal.dsl.graph.GraphTraversalSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.s3.S3Client;

import java.util.Arrays;
import java.util.concurrent.Executor;

@Slf4j
@Configuration
@EnableAsync
@RequiredArgsConstructor
public class AppConfig {

    private final Bus bus;

    @Value("${aws.accessKeyId:}")
    private String awsAccessKeyId;

    @Value("${aws.secretAccessKey:}")
    private String awsSecretAccessKey;

    @Value("${aws.region}")
    private String awsRegion;

    @Value("${aws.s3.bucket}")
    private String s3Bucket;

    @Value("${aws.s3.standards.basePath}")
    private String s3BasePath;

    @Value("${aws.bedrock.modelId}")
    private String bedrockModelId;

    @Value("${aws.bedrock.maxTokens}")
    private int bedrockMaxTokens;

    @Value("${aws.bedrock.temperature}")
    private double bedrockTemperature;

    @Value("${concept.extraction.defaultPromptVersion}")
    private String defaultPromptVersion;

    @Value("${concept.extraction.batchDelayMs}")
    private long batchDelayMs;

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean
    public JacksonJsonProvider jsonProvider(ObjectMapper objectMapper) {
        return new JacksonJsonProvider(objectMapper);
    }

    @Bean
    public S3Client s3Client() {
        log.info("Creating S3 client for region: {}", awsRegion);
        var builder = S3Client.builder()
                .region(Region.of(awsRegion));

        if (awsAccessKeyId != null && !awsAccessKeyId.isEmpty()) {
            builder.credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(awsAccessKeyId, awsSecretAccessKey)));
        } else {
            builder.credentialsProvider(DefaultCredentialsProvider.create());
        }

        return builder.build();
    }

    @Bean
    public BedrockRuntimeClient bedrockRuntimeClient() {
        log.info("Creating Bedrock Runtime client for region: {}", awsRegion);
        var builder = BedrockRuntimeClient.builder()
                .region(Region.of(awsRegion));

        if (awsAccessKeyId != null && !awsAccessKeyId.isEmpty()) {
            builder.credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(awsAccessKeyId, awsSecretAccessKey)));
        } else {
            builder.credentialsProvider(DefaultCredentialsProvider.create());
        }

        return builder.build();
    }

    @Bean
    public NeptuneRepository neptuneRepository(GraphTraversalSource g) {
        return new NeptuneRepository(g);
    }

    @Bean
    public StandardsS3Repository standardsS3Repository(S3Client s3Client, ObjectMapper objectMapper) {
        return new StandardsS3Repository(s3Client, objectMapper, s3Bucket, s3BasePath);
    }

    @Bean
    public BedrockService bedrockService(BedrockRuntimeClient bedrockRuntimeClient, ObjectMapper objectMapper) {
        return new BedrockService(bedrockRuntimeClient, objectMapper, bedrockModelId, bedrockMaxTokens, bedrockTemperature);
    }

    @Bean
    public StandardsImportService standardsImportService(
            NeptuneRepository neptuneRepository,
            StandardsS3Repository standardsS3Repository) {
        return new StandardsImportService(neptuneRepository, standardsS3Repository);
    }

    @Bean
    public StandardsQueryService standardsQueryService(NeptuneRepository neptuneRepository) {
        return new StandardsQueryService(neptuneRepository);
    }

    @Bean
    public ConceptExtractionService conceptExtractionService(
            NeptuneRepository neptuneRepository,
            BedrockService bedrockService,
            StandardsS3Repository standardsS3Repository) {
        return new ConceptExtractionService(
            neptuneRepository, bedrockService, standardsS3Repository,
            defaultPromptVersion, batchDelayMs);
    }

    @Bean
    public StandardsResource standardsResource(
            StandardsImportService standardsImportService,
            StandardsQueryService standardsQueryService,
            ConceptExtractionService conceptExtractionService) {
        return new StandardsResource(standardsImportService, standardsQueryService, conceptExtractionService);
    }

    @Bean
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("standards-async-");
        executor.initialize();
        return executor;
    }

    @Bean
    public Server jaxRsServer(StandardsResource standardsResource, JacksonJsonProvider jsonProvider) {
        log.info("Configuring JAX-RS server with Jackson");

        JAXRSServerFactoryBean factory = new JAXRSServerFactoryBean();
        factory.setBus(bus);
        factory.setAddress("/");
        factory.setServiceBeans(Arrays.asList(standardsResource));
        factory.setProviders(Arrays.asList(jsonProvider));

        return factory.create();
    }
}
