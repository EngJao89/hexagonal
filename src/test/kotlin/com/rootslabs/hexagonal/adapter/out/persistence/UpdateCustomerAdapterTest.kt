package com.rootslabs.hexagonal.adapter.out.persistence

import com.rootslabs.hexagonal.adapter.out.persistence.entity.CustomerEntity
import com.rootslabs.hexagonal.adapter.out.persistence.repository.CustomerMongoRepository
import com.rootslabs.hexagonal.domain.Address
import com.rootslabs.hexagonal.domain.Customer
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy
import kotlin.test.assertEquals

class UpdateCustomerAdapterTest {

	@Test
	fun `updates customer as entity and returns it as domain`() {
		val saved = mutableListOf<CustomerEntity>()
		val mongoRepository = Proxy.newProxyInstance(
			CustomerMongoRepository::class.java.classLoader,
			arrayOf(CustomerMongoRepository::class.java),
		) { _, method, args ->
			check(method.name == "save") { "unexpected call: ${method.name}" }
			(args[0] as CustomerEntity).also(saved::add)
		} as CustomerMongoRepository

		val customer = Customer(
			id = "customer-1",
			name = "Maria Souza",
			email = "maria.souza@example.com",
			document = "99988877766",
			address = Address(
				street = "Avenida Paulista",
				number = "1578",
				complement = "conjunto 12",
				neighborhood = "Bela Vista",
				city = "São Paulo",
				state = "SP",
				zipCode = "01310100",
			),
		)

		val result = UpdateCustomerAdapter(mongoRepository).update(customer)

		assertEquals(customer, result)
		assertEquals("customer-1", saved.single().id)
		assertEquals("Avenida Paulista", saved.single().address?.street)
		assertEquals("01310100", saved.single().address?.zipCode)
	}
}
