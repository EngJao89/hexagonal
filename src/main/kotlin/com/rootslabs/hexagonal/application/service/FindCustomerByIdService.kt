package com.rootslabs.hexagonal.application.service

import com.rootslabs.hexagonal.application.exception.CustomerNotFoundException
import com.rootslabs.hexagonal.application.port.`in`.FindCustomerByIdUseCase
import com.rootslabs.hexagonal.application.port.out.FindCustomerById
import com.rootslabs.hexagonal.domain.Customer
import org.springframework.stereotype.Service

@Service
class FindCustomerByIdService(
	private val findCustomerById: FindCustomerById,
) : FindCustomerByIdUseCase {

	override fun find(id: String): Customer =
		findCustomerById.find(id) ?: throw CustomerNotFoundException(id)
}
