package com.campusos.config.mongo;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EnableMongoRepositories(basePackages = {
        "com.campusos.modules.admissions.mongo.repository",
        "com.campusos.admin.mongo.repository"
})
public class MongoRepositoryConfig {
}
