package com.rootslabs.hexagonal.adapter.out.persistence

import com.rootslabs.hexagonal.adapter.out.persistence.entity.CustomerEntity
import com.rootslabs.hexagonal.adapter.out.persistence.mapper.toEntity
import com.rootslabs.hexagonal.adapter.out.persistence.repository.CustomerMongoRepository
import com.rootslabs.hexagonal.domain.Address
import com.rootslabs.hexagonal.domain.Customer
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy
import java.util.Optional
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CustomerPersistenceAdapterTest {

	@Test
	fun `saves customer as entity and returns it as domain`() {
		val saved = mutableListOf<CustomerEntity>()
		val mongoRepository = Proxy.newProxyInstance(
			CustomerMongoRepository::class.java.classLoader,
			arrayOf(CustomerMongoRepository::class.java),
		) { _, method, args ->
			check(method.name == "save") { "unexpected call: ${method.name}" }
			(args[0] as CustomerEntity).also(saved::add)
		} as CustomerMongoRepository

		val customer = Customer(
			name = "Maria Silva",
			email = "maria@example.com",
			document = "12345678900",
			address = Address(
				street = "Praça da Sé",
				number = "100",
				complement = "apto 1",
				neighborhood = "Sé",
				city = "São Paulo",
				state = "SP",
				zipCode = "01001000",
			),
		)

		val result = CustomerPersistenceAdapter(mongoRepository).save(customer)

		assertEquals(customer, result)
		assertEquals(customer.id, saved.single().id)
		assertEquals("01001000", saved.single().address.zipCode)
	}

	@Test
	fun `finds customer by id and returns null when missing`() {
		val customer = Customer(
			id = "customer-1",
			name = "Maria Silva",
			email = "maria@example.com",
			document = "12345678900",
			address = Address("Praça da Sé", "100", null, "Sé", "São Paulo", "SP", "01001000"),
		)
		val stored = mapOf(customer.id to customer.toEntity())
		val mongoRepository = Proxy.newProxyInstance(
			CustomerMongoRepository::class.java.classLoader,
			arrayOf(CustomerMongoRepository::class.java),
		) { _, method, args ->
			check(method.name == "findById") { "unexpected call: ${method.name}" }
			Optional.ofNullable(stored[args[0]])
		} as CustomerMongoRepository

		val adapter = CustomerPersistenceAdapter(mongoRepository)

		assertEquals(customer, adapter.find("customer-1"))
		assertNull(adapter.find("missing"))
	}

	@Test
	fun `finds customer by document and returns null when missing`() {
		val customer = Customer(
			id = "customer-1",
			name = "Maria Silva",
			email = "maria@example.com",
			document = "12345678900",
			address = Address("Praça da Sé", "100", null, "Sé", "São Paulo", "SP", "01001000"),
		)
		val mongoRepository = Proxy.newProxyInstance(
			CustomerMongoRepository::class.java.classLoader,
			arrayOf(CustomerMongoRepository::class.java),
		) { _, method, args ->
			check(method.name == "findByDocument") { "unexpected call: ${method.name}" }
			customer.toEntity().takeIf { args[0] == customer.document }
		} as CustomerMongoRepository

		val adapter = CustomerPersistenceAdapter(mongoRepository)

		assertEquals(customer, adapter.findByDocument("12345678900"))
		assertNull(adapter.findByDocument("000"))
	}
}
