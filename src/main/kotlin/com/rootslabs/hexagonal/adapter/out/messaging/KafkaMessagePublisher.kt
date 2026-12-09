package com.rootslabs.hexagonal.adapter.out.messaging

import com.rootslabs.hexagonal.application.port.out.MessagePublisher
import com.rootslabs.hexagonal.domain.Message
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper

@Component
class KafkaMessagePublisher(
	private val kafkaTemplate: KafkaTemplate<String, String>,
	private val jsonMapper: JsonMapper,
	@Value("\${app.kafka.topics.messages}") private val messagesTopic: String,
) : MessagePublisher {

	private val log = LoggerFactory.getLogger(javaClass)

	override fun publish(message: Message) {
		val body = jsonMapper.writeValueAsString(message)
		kafkaTemplate.send(messagesTopic, message.id, body)
			.whenComplete { result, error ->
				if (error != null) {
					log.error("Failed to publish message id={}", message.id, error)
				} else {
					val meta = result.recordMetadata
					log.info(
						"Published message id={} topic={} partition={} offset={}",
						message.id,
						meta.topic(),
						meta.partition(),
						meta.offset(),
					)
				}
			}
	}
}
