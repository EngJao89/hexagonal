package com.rootslabs.hexagonal.domain

data class Address(
	val street: String,
	val number: String,
	val complement: String? = null,
	val neighborhood: String,
	val city: String,
	val state: String,
	val zipCode: String,
	val country: String = "BR",
)
