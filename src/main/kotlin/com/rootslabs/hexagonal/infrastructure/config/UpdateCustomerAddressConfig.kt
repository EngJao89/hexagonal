package com.rootslabs.hexagonal.infrastructure.config

import com.rootslabs.hexagonal.application.port.`in`.UpdateCustomerAddressUseCase
import com.rootslabs.hexagonal.application.port.out.FindAddressByZipCode
import com.rootslabs.hexagonal.application.port.out.FindCustomerById
import com.rootslabs.hexagonal.application.port.out.UpdateCustomer
import com.rootslabs.hexagonal.application.service.UpdateCustomerAddressService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class UpdateCustomerAddressConfig {

	@Bean
	fun updateCustomerAddressUseCase(
		findCustomerById: FindCustomerById,
		findAddressByZipCode: FindAddressByZipCode,
		updateCustomer: UpdateCustomer,
	): UpdateCustomerAddressUseCase =
		UpdateCustomerAddressService(findCustomerById, findAddressByZipCode, updateCustomer)
}
