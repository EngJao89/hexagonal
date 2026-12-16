package com.rootslabs.hexagonal.adapter.out.persistence

import com.rootslabs.hexagonal.adapter.out.persistence.mapper.toEntity
import com.rootslabs.hexagonal.adapter.out.persistence.repository.CustomerMongoRepository
import com.rootslabs.hexagonal.domain.Address
import com.rootslabs.hexagonal.domain.Customer
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy
import java.util.Optional
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FindCustomerAdapterTest {

	private val customer = Customer(
		id = "customer-1",
		name = "Maria Silva",
		email = "maria@example.com",
		document = "12345678900",
		address = Address("Praça da Sé", "100", null, "Sé", "São Paulo", "SP", "01001000"),
	)

	@Test
	fun `finds customer by id and returns null when missing`() {
		val stored = mapOf(customer.id to customer.toEntity())
		val mongoRepository = Proxy.newProxyInstance(
			CustomerMongoRepository::class.java.classLoader,
			arrayOf(CustomerMongoRepository::class.java),
		) { _, method, args ->
			check(method.name == "findById") { "unexpected call: ${method.name}" }
			Optional.ofNullable(stored[args[0]])
		} as CustomerMongoRepository

		val adapter = FindCustomerAdapter(mongoRepository)

		assertEquals(customer, adapter.find("customer-1"))
		assertNull(adapter.find("missing"))
	}

	@Test
	fun `finds customer by document and returns null when missing`() {
		val mongoRepository = Proxy.newProxyInstance(
			CustomerMongoRepository::class.java.classLoader,
			arrayOf(CustomerMongoRepository::class.java),
		) { _, method, args ->
			check(method.name == "findByDocument") { "unexpected call: ${method.name}" }
			customer.toEntity().takeIf { args[0] == customer.document }
		} as CustomerMongoRepository

		val adapter = FindCustomerAdapter(mongoRepository)

		assertEquals(customer, adapter.findByDocument("12345678900"))
		assertNull(adapter.findByDocument("000"))
	}
}
