package com.rootslabs.hexagonal.application.service

import com.rootslabs.hexagonal.application.exception.CustomerNotFoundException
import com.rootslabs.hexagonal.application.port.`in`.FindCustomerByDocumentUseCase
import com.rootslabs.hexagonal.application.port.out.FindCustomerByDocument
import com.rootslabs.hexagonal.domain.Customer

class FindCustomerByDocumentService(
	private val findCustomerByDocument: FindCustomerByDocument,
) : FindCustomerByDocumentUseCase {

	override fun find(document: String): Customer {
		val normalized = document.trim()
		require(normalized.isNotBlank()) { "document must not be blank" }
		return findCustomerByDocument.findByDocument(normalized) ?: throw CustomerNotFoundException(normalized)
	}
}
