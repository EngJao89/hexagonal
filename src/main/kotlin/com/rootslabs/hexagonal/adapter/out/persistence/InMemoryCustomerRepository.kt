package com.rootslabs.hexagonal.adapter.out.persistence

import com.rootslabs.hexagonal.application.port.out.CustomerRepository
import com.rootslabs.hexagonal.domain.Customer
import org.springframework.stereotype.Repository
import java.util.concurrent.ConcurrentHashMap

@Repository
class InMemoryCustomerRepository : CustomerRepository {

	private val customers = ConcurrentHashMap<String, Customer>()

	override fun save(customer: Customer): Customer {
		customers[customer.id] = customer
		return customer
	}
}
