package com.rootslabs.hexagonal.adapter.`in`.web

import com.rootslabs.hexagonal.application.exception.AddressNotFoundException
import com.rootslabs.hexagonal.application.exception.CustomerAddressNotFoundException
import com.rootslabs.hexagonal.application.exception.CustomerNotFoundException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class RestExceptionHandler {

	@ExceptionHandler(IllegalArgumentException::class)
	fun handleIllegalArgument(ex: IllegalArgumentException): ProblemDetail =
		ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.message ?: "invalid request")

	@ExceptionHandler(CustomerNotFoundException::class)
	fun handleCustomerNotFound(ex: CustomerNotFoundException): ProblemDetail =
		ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.message ?: "customer not found")

	@ExceptionHandler(CustomerAddressNotFoundException::class)
	fun handleCustomerAddressNotFound(ex: CustomerAddressNotFoundException): ProblemDetail =
		ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.message ?: "customer address not found")

	@ExceptionHandler(AddressNotFoundException::class)
	fun handleAddressNotFound(ex: AddressNotFoundException): ProblemDetail =
		ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.message ?: "address not found")
}
