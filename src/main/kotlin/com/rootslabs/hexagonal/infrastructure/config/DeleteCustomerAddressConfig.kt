package com.rootslabs.hexagonal.infrastructure.config

import com.rootslabs.hexagonal.application.port.`in`.DeleteCustomerAddressUseCase
import com.rootslabs.hexagonal.application.port.out.FindCustomerById
import com.rootslabs.hexagonal.application.port.out.UpdateCustomer
import com.rootslabs.hexagonal.application.service.DeleteCustomerAddressService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class DeleteCustomerAddressConfig {

	@Bean
	fun deleteCustomerAddressUseCase(
		findCustomerById: FindCustomerById,
		updateCustomer: UpdateCustomer,
	): DeleteCustomerAddressUseCase = DeleteCustomerAddressService(findCustomerById, updateCustomer)
}
