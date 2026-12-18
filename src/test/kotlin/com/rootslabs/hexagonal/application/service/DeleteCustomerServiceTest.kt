package com.rootslabs.hexagonal.application.service

import com.rootslabs.hexagonal.application.exception.CustomerNotFoundException
import com.rootslabs.hexagonal.application.port.out.DeleteCustomer
import com.rootslabs.hexagonal.domain.Address
import com.rootslabs.hexagonal.domain.Customer
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DeleteCustomerServiceTest {

	private val existing = Customer(
		id = "customer-1",
		name = "Maria Silva",
		email = "maria@example.com",
		document = "12345678900",
		address = Address("Praça da Sé", "100", "apto 1", "Sé", "São Paulo", "SP", "01001000"),
	)

	@Test
	fun `deletes the customer and its address when it exists`() {
		val deletedIds = mutableListOf<String>()
		val service = DeleteCustomerService(
			findCustomerById = { id -> existing.takeIf { it.id == id } },
			deleteCustomer = { id -> deletedIds.add(id) },
		)

		service.delete("customer-1")

		assertEquals(listOf("customer-1"), deletedIds)
	}

	@Test
	fun `fails and does not delete when customer does not exist`() {
		val deletedIds = mutableListOf<String>()
		val service = DeleteCustomerService(
			findCustomerById = { null },
			deleteCustomer = DeleteCustomer { id -> deletedIds.add(id) },
		)

		val error = assertFailsWith<CustomerNotFoundException> { service.delete("missing") }

		assertEquals("customer not found: missing", error.message)
		assertEquals(emptyList(), deletedIds)
	}

	@Test
	fun `fails and does not look up or delete when id is blank`() {
		var looked = false
		val deletedIds = mutableListOf<String>()
		val service = DeleteCustomerService(
			findCustomerById = { looked = true; null },
			deleteCustomer = DeleteCustomer { id -> deletedIds.add(id) },
		)

		assertFailsWith<IllegalArgumentException> { service.delete(" ") }

		assertEquals(false, looked)
		assertEquals(emptyList(), deletedIds)
	}
}
