package com.rootslabs.hexagonal.application.service

import com.rootslabs.hexagonal.application.exception.CustomerNotFoundException
import com.rootslabs.hexagonal.domain.Address
import com.rootslabs.hexagonal.domain.Customer
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class FindCustomerByIdServiceTest {

	private val customer = Customer(
		id = "customer-1",
		name = "Maria Silva",
		email = "maria@example.com",
		document = "12345678900",
		address = Address("Praça da Sé", "100", null, "Sé", "São Paulo", "SP", "01001000"),
	)

	@Test
	fun `returns customer when it exists`() {
		val service = FindCustomerByIdService { id -> customer.takeIf { it.id == id } }

		assertSame(customer, service.find("customer-1"))
	}

	@Test
	fun `throws CustomerNotFoundException when customer does not exist`() {
		val service = FindCustomerByIdService { null }

		val error = assertFailsWith<CustomerNotFoundException> { service.find("missing") }
		assertEquals("customer not found: missing", error.message)
	}
}
