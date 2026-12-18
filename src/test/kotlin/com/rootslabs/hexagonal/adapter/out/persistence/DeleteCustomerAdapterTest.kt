package com.rootslabs.hexagonal.adapter.out.persistence

import com.rootslabs.hexagonal.adapter.out.persistence.repository.CustomerMongoRepository
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy
import kotlin.test.assertEquals

class DeleteCustomerAdapterTest {

	@Test
	fun `deletes customer by id in the repository`() {
		val deletedIds = mutableListOf<Any?>()
		val mongoRepository = Proxy.newProxyInstance(
			CustomerMongoRepository::class.java.classLoader,
			arrayOf(CustomerMongoRepository::class.java),
		) { _, method, args ->
			check(method.name == "deleteById") { "unexpected call: ${method.name}" }
			deletedIds.add(args[0])
			null
		} as CustomerMongoRepository

		DeleteCustomerAdapter(mongoRepository).delete("customer-1")

		assertEquals(listOf<Any?>("customer-1"), deletedIds)
	}
}
