package com.rootslabs.hexagonal.adapter.`in`.web.request

import com.rootslabs.hexagonal.application.port.`in`.UpdateCustomerAddressCommand
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern

data class UpdateCustomerAddressRequest(
	@field:NotBlank
	@field:Pattern(regexp = "\\d{5}-?\\d{3}", message = "must be a valid zip code")
	val zipCode: String,
	@field:NotBlank
	val number: String,
	val complement: String? = null,
) {
	fun toCommand() = UpdateCustomerAddressCommand(
		zipCode = zipCode,
		number = number,
		complement = complement,
	)
}
