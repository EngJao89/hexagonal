package com.rootslabs.hexagonal.infrastructure.config

import com.rootslabs.hexagonal.adapter.out.persistence.FindCustomerAdapter
import com.rootslabs.hexagonal.adapter.out.persistence.InsertCustomerAdapter
import com.rootslabs.hexagonal.adapter.out.persistence.UpdateCustomerAdapter
import com.rootslabs.hexagonal.adapter.out.persistence.repository.CustomerMongoRepository
import com.rootslabs.hexagonal.application.port.`in`.FindCustomerByDocumentUseCase
import com.rootslabs.hexagonal.application.port.`in`.FindCustomerByIdUseCase
import com.rootslabs.hexagonal.application.port.`in`.InsertCustomerUseCase
import com.rootslabs.hexagonal.application.port.`in`.UpdateCustomerAddressUseCase
import com.rootslabs.hexagonal.application.port.`in`.UpdateCustomerUseCase
import com.rootslabs.hexagonal.application.port.out.CustomerRepository
import com.rootslabs.hexagonal.application.port.out.FindAddressByZipCode
import com.rootslabs.hexagonal.application.port.out.FindCustomerByDocument
import com.rootslabs.hexagonal.application.port.out.FindCustomerById
import com.rootslabs.hexagonal.application.port.out.UpdateCustomer
import com.rootslabs.hexagonal.application.service.FindCustomerByDocumentService
import com.rootslabs.hexagonal.application.service.FindCustomerByIdService
import com.rootslabs.hexagonal.application.service.InsertCustomerService
import com.rootslabs.hexagonal.application.service.UpdateCustomerAddressService
import com.rootslabs.hexagonal.application.service.UpdateCustomerService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class CustomerConfig {

	@Bean
	fun customerRepository(customerMongoRepository: CustomerMongoRepository): CustomerRepository =
		InsertCustomerAdapter(customerMongoRepository)

	@Bean
	fun findCustomerById(customerMongoRepository: CustomerMongoRepository): FindCustomerById =
		FindCustomerAdapter(customerMongoRepository)

	@Bean
	fun findCustomerByDocument(customerMongoRepository: CustomerMongoRepository): FindCustomerByDocument =
		FindCustomerAdapter(customerMongoRepository)

	@Bean
	fun updateCustomer(customerMongoRepository: CustomerMongoRepository): UpdateCustomer =
		UpdateCustomerAdapter(customerMongoRepository)

	@Bean
	fun insertCustomerUseCase(
		customerRepository: CustomerRepository,
		findAddressByZipCode: FindAddressByZipCode,
	): InsertCustomerUseCase = InsertCustomerService(customerRepository, findAddressByZipCode)

	@Bean
	fun findCustomerByIdUseCase(findCustomerById: FindCustomerById): FindCustomerByIdUseCase =
		FindCustomerByIdService(findCustomerById)

	@Bean
	fun findCustomerByDocumentUseCase(findCustomerByDocument: FindCustomerByDocument): FindCustomerByDocumentUseCase =
		FindCustomerByDocumentService(findCustomerByDocument)

	@Bean
	fun updateCustomerUseCase(
		findCustomerById: FindCustomerById,
		findAddressByZipCode: FindAddressByZipCode,
		updateCustomer: UpdateCustomer,
	): UpdateCustomerUseCase = UpdateCustomerService(findCustomerById, findAddressByZipCode, updateCustomer)

	@Bean
	fun updateCustomerAddressUseCase(
		findCustomerById: FindCustomerById,
		findAddressByZipCode: FindAddressByZipCode,
		updateCustomer: UpdateCustomer,
	): UpdateCustomerAddressUseCase =
		UpdateCustomerAddressService(findCustomerById, findAddressByZipCode, updateCustomer)
}
