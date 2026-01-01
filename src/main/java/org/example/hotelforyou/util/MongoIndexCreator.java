package org.example.hotelforyou.util;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class MongoIndexCreator {

    private final MongoTemplate mongoTemplate;

    @PostConstruct
    public void createIndexes() {
        log.info("Creating MongoDB indexes...");

        MongoCollection<Document> collection = mongoTemplate.getCollection("statistic_events");

        try {
            // Удаляем старые индексы если есть (опционально)
            // collection.dropIndexes();

            // 1. Индекс по типу события
            if (!indexExists(collection, "idx_event_type")) {
                collection.createIndex(
                        Indexes.ascending("event_type"),
                        new IndexOptions().name("idx_event_type")
                );
                log.info("Created index: idx_event_type");
            }

            // 2. Индекс по ID пользователя
            if (!indexExists(collection, "idx_user_id")) {
                collection.createIndex(
                        Indexes.ascending("user_id"),
                        new IndexOptions().name("idx_user_id")
                );
                log.info("Created index: idx_user_id");
            }

            // 3. TTL индекс для автоматического удаления старых записей (90 дней)
            if (!indexExists(collection, "idx_event_time_ttl")) {
                collection.createIndex(
                        Indexes.ascending("event_time"),
                        new IndexOptions()
                                .name("idx_event_time_ttl")
                                .expireAfter(90L, TimeUnit.DAYS)
                );
                log.info("Created TTL index: idx_event_time_ttl (90 days)");
            }

            // 4. Составной индекс для часто используемых запросов
            if (!indexExists(collection, "idx_composite_event_type_time")) {
                collection.createIndex(
                        Indexes.compoundIndex(
                                Indexes.ascending("event_type"),
                                Indexes.descending("event_time")
                        ),
                        new IndexOptions().name("idx_composite_event_type_time")
                );
                log.info("Created composite index: idx_composite_event_type_time");
            }

            // 5. Индекс для поиска по данным события (частичный)
            if (!indexExists(collection, "idx_event_data_booking_id")) {
                collection.createIndex(
                        Indexes.ascending("event_data.booking_id"),
                        new IndexOptions()
                                .name("idx_event_data_booking_id")
                                .partialFilterExpression(new Document("event_data.booking_id", new Document("$exists", true)))
                );
                log.info("Created partial index: idx_event_data_booking_id");
            }

            log.info("All MongoDB indexes created successfully");

        } catch (Exception e) {
            log.error("Failed to create MongoDB indexes: {}", e.getMessage(), e);
        }
    }

    private boolean indexExists(MongoCollection<Document> collection, String indexName) {
        try {
            for (Document index : collection.listIndexes()) {
                if (indexName.equals(index.getString("name"))) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            log.warn("Error checking index existence: {}", e.getMessage());
            return false;
        }
    }

    public void listIndexes() {
        MongoCollection<Document> collection = mongoTemplate.getCollection("statistic_events");

        log.info("Existing indexes for statistic_events:");
        int i = 1;
        for (Document index : collection.listIndexes()) {
            log.info("{}. {}: {}", i++, index.getString("name"), index.toJson());
        }
    }
}