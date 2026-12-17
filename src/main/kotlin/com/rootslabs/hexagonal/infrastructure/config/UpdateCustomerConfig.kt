package com.rootslabs.hexagonal.infrastructure.config

import com.rootslabs.hexagonal.adapter.out.persistence.UpdateCustomerAdapter
import com.rootslabs.hexagonal.adapter.out.persistence.repository.CustomerMongoRepository
import com.rootslabs.hexagonal.application.port.`in`.UpdateCustomerUseCase
import com.rootslabs.hexagonal.application.port.out.FindAddressByZipCode
import com.rootslabs.hexagonal.application.port.out.FindCustomerById
import com.rootslabs.hexagonal.application.port.out.UpdateCustomer
import com.rootslabs.hexagonal.application.service.UpdateCustomerService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class UpdateCustomerConfig {

	@Bean
	fun updateCustomer(customerMongoRepository: CustomerMongoRepository): UpdateCustomer =
		UpdateCustomerAdapter(customerMongoRepository)

	@Bean
	fun updateCustomerUseCase(
		findCustomerById: FindCustomerById,
		findAddressByZipCode: FindAddressByZipCode,
		updateCustomer: UpdateCustomer,
	): UpdateCustomerUseCase = UpdateCustomerService(findCustomerById, findAddressByZipCode, updateCustomer)
}
