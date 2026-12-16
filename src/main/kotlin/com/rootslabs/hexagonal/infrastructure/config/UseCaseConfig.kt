package com.rootslabs.hexagonal.infrastructure.config

import com.rootslabs.hexagonal.application.port.`in`.FindAddressUseCase
import com.rootslabs.hexagonal.application.port.`in`.FindCustomerByDocumentUseCase
import com.rootslabs.hexagonal.application.port.`in`.FindCustomerByIdUseCase
import com.rootslabs.hexagonal.application.port.`in`.InsertCustomerUseCase
import com.rootslabs.hexagonal.application.port.`in`.PublishMessageUseCase
import com.rootslabs.hexagonal.application.port.out.CustomerRepository
import com.rootslabs.hexagonal.application.port.out.FindAddressByZipCode
import com.rootslabs.hexagonal.application.port.out.FindCustomerByDocument
import com.rootslabs.hexagonal.application.port.out.FindCustomerById
import com.rootslabs.hexagonal.application.port.out.MessagePublisher
import com.rootslabs.hexagonal.application.service.FindAddressService
import com.rootslabs.hexagonal.application.service.FindCustomerByDocumentService
import com.rootslabs.hexagonal.application.service.FindCustomerByIdService
import com.rootslabs.hexagonal.application.service.InsertCustomerService
import com.rootslabs.hexagonal.application.service.PublishMessageService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class UseCaseConfig {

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
	fun findAddressUseCase(findAddressByZipCode: FindAddressByZipCode): FindAddressUseCase =
		FindAddressService(findAddressByZipCode)

	@Bean
	fun publishMessageUseCase(messagePublisher: MessagePublisher): PublishMessageUseCase =
		PublishMessageService(messagePublisher)
}
