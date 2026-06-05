package com.cordatrade.platform.config;

import java.net.InetSocketAddress;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(prefix = "app.mongodb", name = "embedded", havingValue = "true", matchIfMissing = true)
public class EmbeddedMongoConfig {

    private MongoServer mongoServer;

    @Bean
    public MongoClient mongoClient() {
        mongoServer = new MongoServer(new MemoryBackend());
        InetSocketAddress serverAddress = mongoServer.bind();
        return MongoClients.create("mongodb://" + serverAddress.getHostString() + ":" + serverAddress.getPort());
    }

    @PreDestroy
    public void stopEmbeddedMongo() {
        if (mongoServer != null) {
            mongoServer.shutdownNow();
        }
    }
}