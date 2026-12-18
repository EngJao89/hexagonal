package com.rootslabs.hexagonal.infrastructure.config

import com.rootslabs.hexagonal.adapter.out.persistence.DeleteCustomerAdapter
import com.rootslabs.hexagonal.adapter.out.persistence.repository.CustomerMongoRepository
import com.rootslabs.hexagonal.application.port.`in`.DeleteCustomerAddressUseCase
import com.rootslabs.hexagonal.application.port.`in`.DeleteCustomerUseCase
import com.rootslabs.hexagonal.application.port.out.DeleteCustomer
import com.rootslabs.hexagonal.application.port.out.FindCustomerById
import com.rootslabs.hexagonal.application.port.out.UpdateCustomer
import com.rootslabs.hexagonal.application.service.DeleteCustomerAddressService
import com.rootslabs.hexagonal.application.service.DeleteCustomerService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class DeleteCustomerConfig {

	@Bean
	fun deleteCustomer(customerMongoRepository: CustomerMongoRepository): DeleteCustomer =
		DeleteCustomerAdapter(customerMongoRepository)

	@Bean
	fun deleteCustomerUseCase(
		findCustomerById: FindCustomerById,
		deleteCustomer: DeleteCustomer,
	): DeleteCustomerUseCase = DeleteCustomerService(findCustomerById, deleteCustomer)

	@Bean
	fun deleteCustomerAddressUseCase(
		findCustomerById: FindCustomerById,
		updateCustomer: UpdateCustomer,
	): DeleteCustomerAddressUseCase = DeleteCustomerAddressService(findCustomerById, updateCustomer)
}
