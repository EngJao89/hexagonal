package com.rootslabs.hexagonal.adapter.`in`.messaging

import com.rootslabs.hexagonal.domain.Message
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper

@Component
class KafkaMessageListener(
	private val jsonMapper: JsonMapper,
) {

	private val log = LoggerFactory.getLogger(javaClass)

	@KafkaListener(topics = ["\${app.kafka.topics.messages}"])
	fun onMessage(@Payload payload: String) {
		val message = jsonMapper.readValue(payload, Message::class.java)
		log.info("Consumed message id={} payload={}", message.id, message.payload)
	}
}
