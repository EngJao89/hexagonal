package com.rootslabs.hexagonal.adapter.out.persistence.entity

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "customers")
data class CustomerEntity(
	@Id
	val id: String,
	val name: String,
	@Indexed(unique = true, name = "uk_customers_email")
	val email: String,
	@Indexed(unique = true, name = "uk_customers_document")
	val document: String,
	val address: AddressEntity?,
	val createdAt: Instant,
)

data class AddressEntity(
	val street: String,
	val number: String,
	val complement: String?,
	val neighborhood: String,
	val city: String,
	val state: String,
	val zipCode: String,
	val country: String,
)
