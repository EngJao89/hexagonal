package com.rootslabs.hexagonal.adapter.out.persistence

import com.rootslabs.hexagonal.adapter.out.persistence.entity.CustomerEntity
import com.rootslabs.hexagonal.adapter.out.persistence.repository.CustomerMongoRepository
import com.rootslabs.hexagonal.domain.Address
import com.rootslabs.hexagonal.domain.Customer
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy
import kotlin.test.assertEquals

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
}
