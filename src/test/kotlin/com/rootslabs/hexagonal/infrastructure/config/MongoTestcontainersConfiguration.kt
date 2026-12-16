package com.rootslabs.hexagonal.infrastructure.config

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.testcontainers.mongodb.MongoDBContainer
import org.testcontainers.utility.DockerImageName

@TestConfiguration(proxyBeanMethods = false)
class MongoTestcontainersConfiguration {

	@Bean
	@ServiceConnection
	fun mongoDbContainer(): MongoDBContainer =
		MongoDBContainer(DockerImageName.parse("mongo:8.0"))
}
