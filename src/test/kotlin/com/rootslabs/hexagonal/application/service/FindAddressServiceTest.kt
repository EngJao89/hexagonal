package com.rootslabs.hexagonal.application.service

import com.rootslabs.hexagonal.application.exception.AddressNotFoundException
import com.rootslabs.hexagonal.domain.Address
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class FindAddressServiceTest {

	private val address = Address(
		street = "Praça da Sé",
		number = "",
		complement = null,
		neighborhood = "Sé",
		city = "São Paulo",
		state = "SP",
		zipCode = "01001000",
	)

	@Test
	fun `returns address for a valid zip code`() {
		val service = FindAddressService { zipCode, number, complement ->
			address.takeIf { zipCode == "01001-000" && number.isEmpty() && complement == null }
		}

		assertSame(address, service.find(" 01001-000 "))
	}

	@Test
	fun `throws AddressNotFoundException when zip code is not found`() {
		val service = FindAddressService { _, _, _ -> null }

		val error = assertFailsWith<AddressNotFoundException> { service.find("99999-999") }
		assertEquals("address not found for zip code 99999-999", error.message)
	}

	@Test
	fun `fails when zip code is invalid`() {
		val service = FindAddressService { _, _, _ -> address }

		assertFailsWith<IllegalArgumentException> { service.find("123") }
	}
}
