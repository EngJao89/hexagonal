package com.rootslabs.hexagonal.adapter.`in`.web

import com.rootslabs.hexagonal.adapter.`in`.web.request.InsertCustomerRequest
import com.rootslabs.hexagonal.adapter.`in`.web.request.UpdateCustomerAddressRequest
import com.rootslabs.hexagonal.adapter.`in`.web.request.UpdateCustomerRequest
import com.rootslabs.hexagonal.adapter.`in`.web.response.CustomerResponse
import com.rootslabs.hexagonal.application.port.`in`.DeleteCustomerAddressUseCase
import com.rootslabs.hexagonal.application.port.`in`.DeleteCustomerUseCase
import com.rootslabs.hexagonal.application.port.`in`.FindCustomerByDocumentUseCase
import com.rootslabs.hexagonal.application.port.`in`.FindCustomerByIdUseCase
import com.rootslabs.hexagonal.application.port.`in`.InsertCustomerUseCase
import com.rootslabs.hexagonal.application.port.`in`.UpdateCustomerAddressUseCase
import com.rootslabs.hexagonal.application.port.`in`.UpdateCustomerUseCase
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/customers")
class CustomerController(
	private val insertCustomer: InsertCustomerUseCase,
	private val findCustomerById: FindCustomerByIdUseCase,
	private val findCustomerByDocument: FindCustomerByDocumentUseCase,
	private val updateCustomer: UpdateCustomerUseCase,
	private val updateCustomerAddress: UpdateCustomerAddressUseCase,
	private val deleteCustomer: DeleteCustomerUseCase,
	private val deleteCustomerAddress: DeleteCustomerAddressUseCase,
) {

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	fun insert(@Valid @RequestBody request: InsertCustomerRequest): CustomerResponse =
		CustomerResponse.from(insertCustomer.insert(request.toCommand()))

	@GetMapping("/document/{document}")
	fun findByDocument(@PathVariable document: String): CustomerResponse =
		CustomerResponse.from(findCustomerByDocument.find(document))

	@GetMapping("/{id}")
	fun findById(@PathVariable id: String): CustomerResponse =
		CustomerResponse.from(findCustomerById.find(id))

	@PutMapping("/{id}")
	fun update(
		@PathVariable id: String,
		@Valid @RequestBody request: UpdateCustomerRequest,
	): CustomerResponse = CustomerResponse.from(updateCustomer.update(id, request.toCommand()))

	@PatchMapping("/{id}/address")
	fun updateAddress(
		@PathVariable id: String,
		@Valid @RequestBody request: UpdateCustomerAddressRequest,
	): CustomerResponse = CustomerResponse.from(updateCustomerAddress.update(id, request.toCommand()))

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	fun delete(@PathVariable id: String) {
		deleteCustomer.delete(id)
	}

	@DeleteMapping("/{id}/address")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	fun deleteAddress(@PathVariable id: String) {
		deleteCustomerAddress.delete(id)
	}
}
