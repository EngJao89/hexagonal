package com.rootslabs.hexagonal.adapter.`in`.web

import com.rootslabs.hexagonal.adapter.`in`.web.request.InsertCustomerRequest
import com.rootslabs.hexagonal.adapter.`in`.web.response.CustomerResponse
import com.rootslabs.hexagonal.application.port.`in`.InsertCustomerUseCase
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/customers")
class CustomerController(
	private val insertCustomer: InsertCustomerUseCase,
) {

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	fun insert(@Valid @RequestBody request: InsertCustomerRequest): CustomerResponse =
		CustomerResponse.from(insertCustomer.insert(request.toCommand()))
}
