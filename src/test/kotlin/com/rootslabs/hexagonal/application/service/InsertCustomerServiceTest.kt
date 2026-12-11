package com.rootslabs.hexagonal.application.service

import com.rootslabs.hexagonal.application.port.`in`.InsertCustomerCommand
import com.rootslabs.hexagonal.application.port.out.CustomerRepository
import com.rootslabs.hexagonal.application.port.out.FindAddressByZipCode
import com.rootslabs.hexagonal.domain.Address
import com.rootslabs.hexagonal.domain.Customer
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class InsertCustomerServiceTest {

	private val savedCustomers = mutableListOf<Customer>()
	private val repository = CustomerRepository { customer -> customer.also(savedCustomers::add) }

	private val command = InsertCustomerCommand(
		name = " Maria Silva ",
		email = " Maria@Example.com ",
		document = "12345678900",
		zipCode = "01001-000",
		number = "100",
		complement = "apto 1",
	)

	@Test
	fun `inserts customer with address found by zip code`() {
		val address = Address(
			street = "Praça da Sé",
			number = "100",
			complement = "apto 1",
			neighborhood = "Sé",
			city = "São Paulo",
			state = "SP",
			zipCode = "01001000",
		)
		val service = InsertCustomerService(repository) { _, _, _ -> address }

		val customer = service.insert(command)

		assertEquals("Maria Silva", customer.name)
		assertEquals("maria@example.com", customer.email)
		assertSame(address, customer.address)
		assertEquals(listOf(customer), savedCustomers)
	}

	@Test
	fun `passes zip code, number and complement to address lookup`() {
		var received: Triple<String, String, String?>? = null
		val lookup = FindAddressByZipCode { zipCode, number, complement ->
			received = Triple(zipCode, number, complement)
			null
		}

		assertFailsWith<IllegalArgumentException> { InsertCustomerService(repository, lookup).insert(command) }
		assertEquals(Triple("01001-000", "100", "apto 1"), received)
	}

	@Test
	fun `fails and does not save when address is not found`() {
		val service = InsertCustomerService(repository) { _, _, _ -> null }

		assertFailsWith<IllegalArgumentException> { service.insert(command) }
		assertEquals(emptyList(), savedCustomers)
	}
}
