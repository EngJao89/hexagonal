package com.rootslabs.hexagonal.application.service

import com.rootslabs.hexagonal.application.exception.CustomerNotFoundException
import com.rootslabs.hexagonal.application.port.`in`.UpdateCustomerCommand
import com.rootslabs.hexagonal.application.port.out.FindAddressByZipCode
import com.rootslabs.hexagonal.application.port.out.UpdateCustomer
import com.rootslabs.hexagonal.domain.Address
import com.rootslabs.hexagonal.domain.Customer
import org.junit.jupiter.api.Test
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class UpdateCustomerServiceTest {

	private val existing = Customer(
		id = "customer-1",
		name = "Maria Silva",
		email = "maria@example.com",
		document = "12345678900",
		address = Address("Praça da Sé", "100", "apto 1", "Sé", "São Paulo", "SP", "01001000"),
		createdAt = Instant.parse("2026-12-10T12:00:00Z"),
	)

	private val command = UpdateCustomerCommand(
		name = " Maria Souza ",
		email = " Maria.Souza@Example.com ",
		document = " 99988877766 ",
		zipCode = "01310-100",
		number = " 1578 ",
		complement = " conjunto 12 ",
	)

	private val newAddress = Address(
		street = "Avenida Paulista",
		number = "1578",
		complement = "conjunto 12",
		neighborhood = "Bela Vista",
		city = "São Paulo",
		state = "SP",
		zipCode = "01310100",
	)

	@Test
	fun `updates customer and address keeping id and createdAt`() {
		val updatedCustomers = mutableListOf<Customer>()
		val service = UpdateCustomerService(
			findCustomerById = { id -> existing.takeIf { it.id == id } },
			findAddressByZipCode = { _, _, _ -> newAddress },
			updateCustomer = { customer -> customer.also(updatedCustomers::add) },
		)

		val result = service.update("customer-1", command)

		assertEquals("customer-1", result.id)
		assertEquals(existing.createdAt, result.createdAt)
		assertEquals("Maria Souza", result.name)
		assertEquals("maria.souza@example.com", result.email)
		assertEquals("99988877766", result.document)
		assertSame(newAddress, result.address)
		assertEquals(listOf(result), updatedCustomers)
	}

	@Test
	fun `passes zip code, number and complement to address lookup`() {
		var received: Triple<String, String, String?>? = null
		val lookup = FindAddressByZipCode { zipCode, number, complement ->
			received = Triple(zipCode, number, complement)
			null
		}
		val service = UpdateCustomerService(
			findCustomerById = { existing },
			findAddressByZipCode = lookup,
			updateCustomer = { it },
		)

		assertFailsWith<IllegalArgumentException> { service.update("customer-1", command) }
		assertEquals(Triple("01310-100", "1578", "conjunto 12"), received)
	}

	@Test
	fun `fails and does not update when customer does not exist`() {
		val updatedCustomers = mutableListOf<Customer>()
		val service = UpdateCustomerService(
			findCustomerById = { null },
			findAddressByZipCode = { _, _, _ -> newAddress },
			updateCustomer = UpdateCustomer { customer -> customer.also(updatedCustomers::add) },
		)

		val error = assertFailsWith<CustomerNotFoundException> { service.update("missing", command) }
		assertEquals("customer not found: missing", error.message)
		assertEquals(emptyList(), updatedCustomers)
	}

	@Test
	fun `fails and does not update when address is not found`() {
		val updatedCustomers = mutableListOf<Customer>()
		val service = UpdateCustomerService(
			findCustomerById = { existing },
			findAddressByZipCode = { _, _, _ -> null },
			updateCustomer = { customer -> customer.also(updatedCustomers::add) },
		)

		assertFailsWith<IllegalArgumentException> { service.update("customer-1", command) }
		assertEquals(emptyList(), updatedCustomers)
	}
}
