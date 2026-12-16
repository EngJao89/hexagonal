package com.rootslabs.hexagonal.adapter.`in`.web

import com.rootslabs.hexagonal.application.exception.AddressNotFoundException
import com.rootslabs.hexagonal.application.port.`in`.FindAddressUseCase
import com.rootslabs.hexagonal.domain.Address
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Bean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@WebMvcTest(AddressController::class, RestExceptionHandler::class)
class AddressControllerTest {

	@TestConfiguration
	class Config {
		@Bean
		fun fakeFindAddress() = FakeFindAddress()
	}

	class FakeFindAddress : FindAddressUseCase {
		val addresses = mutableMapOf<String, Address>()
		var failWith: Exception? = null

		override fun find(zipCode: String): Address {
			failWith?.let { throw it }
			return addresses[zipCode] ?: throw AddressNotFoundException(zipCode)
		}
	}

	@Autowired
	lateinit var mockMvc: MockMvc

	@Autowired
	lateinit var findAddress: FakeFindAddress

	@BeforeEach
	fun reset() {
		findAddress.addresses.clear()
		findAddress.failWith = null
	}

	@Test
	fun `returns address by zip code`() {
		findAddress.addresses["01001-000"] = Address(
			street = "Praça da Sé",
			number = "",
			complement = null,
			neighborhood = "Sé",
			city = "São Paulo",
			state = "SP",
			zipCode = "01001000",
		)

		mockMvc.get("/api/addresses/01001-000").andExpect {
			status { isOk() }
			jsonPath("$.street") { value("Praça da Sé") }
			jsonPath("$.neighborhood") { value("Sé") }
			jsonPath("$.city") { value("São Paulo") }
			jsonPath("$.state") { value("SP") }
			jsonPath("$.zipCode") { value("01001000") }
		}
	}

	@Test
	fun `returns 404 when zip code is not found`() {
		mockMvc.get("/api/addresses/99999-999").andExpect {
			status { isNotFound() }
			jsonPath("$.detail") { value("address not found for zip code 99999-999") }
		}
	}

	@Test
	fun `returns 400 when zip code is invalid`() {
		findAddress.failWith = IllegalArgumentException("must be a valid zip code")

		mockMvc.get("/api/addresses/123").andExpect {
			status { isBadRequest() }
			jsonPath("$.detail") { value("must be a valid zip code") }
		}
	}
}
