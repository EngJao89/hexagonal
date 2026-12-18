package com.rootslabs.hexagonal.adapter.`in`.web.response

import com.rootslabs.hexagonal.domain.Address
import com.rootslabs.hexagonal.domain.Customer
import java.time.Instant

data class CustomerResponse(
	val id: String,
	val name: String,
	val email: String,
	val document: String,
	val address: AddressResponse?,
	val createdAt: Instant,
) {
	companion object {
		fun from(customer: Customer) = CustomerResponse(
			id = customer.id,
			name = customer.name,
			email = customer.email,
			document = customer.document,
			address = customer.address?.let(AddressResponse::from),
			createdAt = customer.createdAt,
		)
	}
}

data class AddressResponse(
	val street: String,
	val number: String,
	val complement: String?,
	val neighborhood: String,
	val city: String,
	val state: String,
	val zipCode: String,
	val country: String,
) {
	companion object {
		fun from(address: Address) = AddressResponse(
			street = address.street,
			number = address.number,
			complement = address.complement,
			neighborhood = address.neighborhood,
			city = address.city,
			state = address.state,
			zipCode = address.zipCode,
			country = address.country,
		)
	}
}
