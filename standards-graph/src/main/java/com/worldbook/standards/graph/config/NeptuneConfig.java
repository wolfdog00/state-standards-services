package com.worldbook.standards.graph.config;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.neptune.auth.NeptuneSigV4SignerException;
import com.amazonaws.neptune.auth.NeptuneNettyHttpSigV4Signer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tinkerpop.gremlin.driver.Client;
import org.apache.tinkerpop.gremlin.driver.Cluster;
import org.apache.tinkerpop.gremlin.driver.remote.DriverRemoteConnection;
import org.apache.tinkerpop.gremlin.process.traversal.dsl.graph.GraphTraversalSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.apache.tinkerpop.gremlin.process.traversal.AnonymousTraversalSource.traversal;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class NeptuneConfig {

    @Value("${neptune.endpoint}")
    private String neptuneEndpoint;

    @Value("${neptune.port}")
    private int neptunePort;

    @Value("${aws.region}")
    private String awsRegion;

    @Value("${aws.accessKeyId}")
    private String awsAccessKeyId;

    @Value("${aws.secretAccessKey}")
    private String awsSecretAccessKey;

    @Bean
    public Cluster neptuneCluster() throws NeptuneSigV4SignerException {
        log.info("Creating Neptune cluster connection to {}:{}", neptuneEndpoint, neptunePort);

        // Use credentials from application.properties
        BasicAWSCredentials awsCredentials = new BasicAWSCredentials(awsAccessKeyId, awsSecretAccessKey);
        NeptuneNettyHttpSigV4Signer sigV4Signer = new NeptuneNettyHttpSigV4Signer(
            awsRegion,
            new AWSStaticCredentialsProvider(awsCredentials)
        );

        return Cluster.build()
                .addContactPoint(neptuneEndpoint)
                .port(neptunePort)
                .enableSsl(true)
                .handshakeInterceptor(r -> {
                    try {
                        sigV4Signer.signRequest(r);
                        return r;
                    } catch (NeptuneSigV4SignerException e) {
                        throw new RuntimeException("Failed to sign Neptune request", e);
                    }
                })
                .create();
    }

    @Bean
    public Client neptuneClient(Cluster neptuneCluster) {
        log.info("Creating Neptune client");
        return neptuneCluster.connect();
    }

    @Bean
    public GraphTraversalSource graphTraversalSource(Cluster neptuneCluster) {
        log.info("Creating GraphTraversalSource");
        DriverRemoteConnection connection = DriverRemoteConnection.using(neptuneCluster);
        return traversal().withRemote(connection);
    }
}