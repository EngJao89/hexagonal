package com.rootslabs.hexagonal.infrastructure.config

import org.apache.kafka.clients.admin.NewTopic
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.annotation.EnableKafka
import org.springframework.kafka.config.TopicBuilder

@Configuration
@EnableKafka
class KafkaConfig(
	@Value("\${app.kafka.topics.messages}") private val messagesTopic: String,
) {

	@Bean
	fun messagesTopic(): NewTopic =
		TopicBuilder.name(messagesTopic)
			.partitions(1)
			.replicas(1)
			.build()
}
