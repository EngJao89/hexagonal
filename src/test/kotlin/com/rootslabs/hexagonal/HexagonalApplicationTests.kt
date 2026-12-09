package com.rootslabs.hexagonal

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.kafka.test.context.EmbeddedKafka
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = ["hexagonal.messages"])
class HexagonalApplicationTests {

	companion object {
		@JvmStatic
		@DynamicPropertySource
		fun kafkaProperties(registry: DynamicPropertyRegistry) {
			registry.add("spring.kafka.bootstrap-servers") { System.getProperty("spring.embedded.kafka.brokers") }
		}
	}

	@Test
	fun contextLoads() {
	}
}
