package com.rootslabs.hexagonal.application.service

import com.rootslabs.hexagonal.application.exception.CustomerAddressNotFoundException
import com.rootslabs.hexagonal.application.exception.CustomerNotFoundException
import com.rootslabs.hexagonal.application.port.out.UpdateCustomer
import com.rootslabs.hexagonal.domain.Address
import com.rootslabs.hexagonal.domain.Customer
import org.junit.jupiter.api.Test
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class DeleteCustomerAddressServiceTest {

	private val existing = Customer(
		id = "customer-1",
		name = "Maria Silva",
		email = "maria@example.com",
		document = "12345678900",
		address = Address("Praça da Sé", "100", "apto 1", "Sé", "São Paulo", "SP", "01001000"),
		createdAt = Instant.parse("2026-12-10T12:00:00Z"),
	)

	@Test
	fun `removes only the address keeping the customer`() {
		val updatedCustomers = mutableListOf<Customer>()
		val service = DeleteCustomerAddressService(
			findCustomerById = { id -> existing.takeIf { it.id == id } },
			updateCustomer = { customer -> customer.also(updatedCustomers::add) },
		)

		service.delete("customer-1")

		val updated = updatedCustomers.single()
		assertNull(updated.address)
		assertEquals(existing.copy(address = null), updated)
	}

	@Test
	fun `fails and does not update when customer does not exist`() {
		val updatedCustomers = mutableListOf<Customer>()
		val service = DeleteCustomerAddressService(
			findCustomerById = { null },
			updateCustomer = UpdateCustomer { customer -> customer.also(updatedCustomers::add) },
		)

		val error = assertFailsWith<CustomerNotFoundException> { service.delete("missing") }

		assertEquals("customer not found: missing", error.message)
		assertEquals(emptyList(), updatedCustomers)
	}

	@Test
	fun `fails and does not update when customer has no address`() {
		val updatedCustomers = mutableListOf<Customer>()
		val service = DeleteCustomerAddressService(
			findCustomerById = { existing.copy(address = null) },
			updateCustomer = UpdateCustomer { customer -> customer.also(updatedCustomers::add) },
		)

		val error = assertFailsWith<CustomerAddressNotFoundException> { service.delete("customer-1") }

		assertEquals("address not found for customer: customer-1", error.message)
		assertEquals(emptyList(), updatedCustomers)
	}

	@Test
	fun `fails and does not look up when id is blank`() {
		var looked = false
		val service = DeleteCustomerAddressService(
			findCustomerById = { looked = true; null },
			updateCustomer = { it },
		)

		assertFailsWith<IllegalArgumentException> { service.delete(" ") }

		assertEquals(false, looked)
	}
}
