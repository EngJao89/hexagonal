package com.rootslabs.hexagonal.infrastructure.config

import com.mongodb.MongoClientSettings
import com.rootslabs.hexagonal.adapter.out.persistence.entity.CustomerEntity
import com.rootslabs.hexagonal.adapter.out.persistence.repository.CustomerMongoRepository
import org.springframework.boot.mongodb.autoconfigure.MongoClientSettingsBuilderCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.domain.Sort
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.index.Index
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories
import java.util.concurrent.TimeUnit

@Configuration
@EnableMongoRepositories(basePackageClasses = [CustomerMongoRepository::class])
class MongoConfig {

	@Bean
	fun mongoClientSettingsCustomizer(): MongoClientSettingsBuilderCustomizer =
		MongoClientSettingsBuilderCustomizer { builder: MongoClientSettings.Builder ->
			builder.applicationName("hexagonal")
				.applyToClusterSettings { cluster ->
					cluster.serverSelectionTimeout(5, TimeUnit.SECONDS)
				}
				.applyToSocketSettings { socket ->
					socket.connectTimeout(5, TimeUnit.SECONDS)
					socket.readTimeout(10, TimeUnit.SECONDS)
				}
		}

	@Bean
	fun customerIndexes(mongoTemplate: MongoTemplate): CustomerIndexInitializer =
		CustomerIndexInitializer(mongoTemplate)
}

class CustomerIndexInitializer(
	private val mongoTemplate: MongoTemplate,
) {
	init {
		val indexOps = mongoTemplate.indexOps(CustomerEntity::class.java)
		indexOps.ensureIndex(Index().on("email", Sort.Direction.ASC).unique().named("uk_customers_email"))
		indexOps.ensureIndex(Index().on("document", Sort.Direction.ASC).unique().named("uk_customers_document"))
	}
}
