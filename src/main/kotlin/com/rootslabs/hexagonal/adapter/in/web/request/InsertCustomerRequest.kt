package com.rootslabs.hexagonal.adapter.`in`.web.request

import com.rootslabs.hexagonal.application.port.`in`.InsertCustomerCommand
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern

data class InsertCustomerRequest(
	@field:NotBlank
	val name: String,
	@field:NotBlank
	@field:Email
	val email: String,
	@field:NotBlank
	val document: String,
	@field:NotBlank
	@field:Pattern(regexp = "\\d{5}-?\\d{3}", message = "must be a valid zip code")
	val zipCode: String,
	@field:NotBlank
	val number: String,
	val complement: String? = null,
) {
	fun toCommand() = InsertCustomerCommand(
		name = name,
		email = email,
		document = document,
		zipCode = zipCode,
		number = number,
		complement = complement,
	)
}
