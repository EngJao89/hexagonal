package com.rootslabs.hexagonal.adapter.out.client

import com.rootslabs.hexagonal.application.port.out.FindAddressByZipCode
import com.rootslabs.hexagonal.infrastructure.config.MongoTestcontainersConfiguration
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.kafka.test.context.EmbeddedKafka
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.wiremock.spring.ConfigureWireMock
import org.wiremock.spring.EnableWireMock
import kotlin.test.assertEquals
import kotlin.test.assertNull

@SpringBootTest(
	properties = ["app.clients.address.url=\${wiremock.server.baseUrl}/ws"],
)
@Import(MongoTestcontainersConfiguration::class)
@EnableWireMock(
	ConfigureWireMock(filesUnderDirectory = ["wiremock"]),
)
@EmbeddedKafka(partitions = 1, topics = ["hexagonal.messages"])
class FindAddressByZipCodeAdapterTest {

	companion object {
		@JvmStatic
		@DynamicPropertySource
		fun kafkaProperties(registry: DynamicPropertyRegistry) {
			registry.add("spring.kafka.bootstrap-servers") { System.getProperty("spring.embedded.kafka.brokers") }
		}
	}

	@Autowired
	lateinit var findAddressByZipCode: FindAddressByZipCode

	@Test
	fun `returns address for a known zip code`() {
		val address = findAddressByZipCode.find("01001-000", "100", "apto 1")

		assertEquals("Praça da Sé", address?.street)
		assertEquals("100", address?.number)
		assertEquals("apto 1", address?.complement)
		assertEquals("Sé", address?.neighborhood)
		assertEquals("São Paulo", address?.city)
		assertEquals("SP", address?.state)
		assertEquals("01001000", address?.zipCode)
	}

	@Test
	fun `returns address for Avenida Paulista zip code`() {
		val address = findAddressByZipCode.find("01310-100", "1578", null)

		assertEquals("Avenida Paulista", address?.street)
		assertEquals("Bela Vista", address?.neighborhood)
		assertEquals("São Paulo", address?.city)
		assertEquals("01310100", address?.zipCode)
	}

	@Test
	fun `returns null when zip code is not found`() {
		assertNull(findAddressByZipCode.find("99999-999", "1", null))
	}

	@Test
	fun `returns null when zip code is invalid`() {
		assertNull(findAddressByZipCode.find("123", "1", null))
	}

	@Test
	fun `returns null when ViaCEP responds with an error flag`() {
		assertNull(findAddressByZipCode.find("00000000", "1", null))
	}

	@Test
	fun `returns null when ViaCEP rejects the zip code`() {
		assertNull(findAddressByZipCode.find("11111111", "1", null))
	}
}
