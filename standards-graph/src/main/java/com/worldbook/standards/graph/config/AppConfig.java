package com.worldbook.standards.graph.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.jakarta.rs.json.JacksonJsonProvider;
import com.worldbook.standards.graph.repository.NeptuneRepository;
import com.worldbook.standards.graph.resource.StandardsResource;
import com.worldbook.standards.graph.service.StandardsImportService;
import com.worldbook.standards.graph.service.StandardsQueryService;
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
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import java.util.Arrays;
import java.util.concurrent.Executor;

@Slf4j
@Configuration
@EnableAsync
@RequiredArgsConstructor
public class AppConfig {

    private final Bus bus;

    @Value("${aws.accessKeyId}")
    private String awsAccessKeyId;

    @Value("${aws.secretAccessKey}")
    private String awsSecretAccessKey;

    @Value("${aws.region}")
    private String awsRegion;

    @Value("${aws.s3.bucket}")
    private String s3Bucket;

    @Value("${aws.s3.standards.basePath}")
    private String s3BasePath;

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
        return S3Client.builder()
                .region(Region.of(awsRegion))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(awsAccessKeyId, awsSecretAccessKey)))
                .build();
    }

    @Bean
    public NeptuneRepository neptuneRepository(GraphTraversalSource g) {
        return new NeptuneRepository(g);
    }

    @Bean
    public StandardsImportService standardsImportService(
            S3Client s3Client,
            NeptuneRepository neptuneRepository,
            ObjectMapper objectMapper) {
        return new StandardsImportService(s3Client, neptuneRepository, objectMapper, s3Bucket, s3BasePath);
    }

    @Bean
    public StandardsQueryService standardsQueryService(NeptuneRepository neptuneRepository) {
        return new StandardsQueryService(neptuneRepository);
    }

    @Bean
    public StandardsResource standardsResource(
            StandardsImportService standardsImportService,
            StandardsQueryService standardsQueryService) {
        return new StandardsResource(standardsImportService, standardsQueryService);
    }

    @Bean
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("standards-import-");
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