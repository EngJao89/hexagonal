package com.rootslabs.hexagonal.application.service

import com.rootslabs.hexagonal.application.exception.CustomerNotFoundException
import com.rootslabs.hexagonal.domain.Address
import com.rootslabs.hexagonal.domain.Customer
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class FindCustomerByDocumentServiceTest {

	private val customer = Customer(
		id = "customer-1",
		name = "Maria Silva",
		email = "maria@example.com",
		document = "12345678900",
		address = Address("Praça da Sé", "100", null, "Sé", "São Paulo", "SP", "01001000"),
	)

	@Test
	fun `returns customer and address when document exists`() {
		val service = FindCustomerByDocumentService { document -> customer.takeIf { it.document == document } }

		assertSame(customer, service.find("12345678900"))
		assertEquals("Praça da Sé", service.find("12345678900").address?.street)
	}

	@Test
	fun `trims document before lookup`() {
		var received: String? = null
		val service = FindCustomerByDocumentService { document ->
			received = document
			customer
		}

		service.find("  12345678900  ")

		assertEquals("12345678900", received)
	}

	@Test
	fun `throws CustomerNotFoundException when document does not exist`() {
		val service = FindCustomerByDocumentService { null }

		val error = assertFailsWith<CustomerNotFoundException> { service.find("000") }
		assertEquals("customer not found: 000", error.message)
	}

	@Test
	fun `fails when document is blank`() {
		val service = FindCustomerByDocumentService { customer }

		assertFailsWith<IllegalArgumentException> { service.find("   ") }
	}
}
