package com.rootslabs.hexagonal.adapter.out.persistence.repository

import com.rootslabs.hexagonal.adapter.out.persistence.entity.CustomerEntity
import org.springframework.data.mongodb.repository.MongoRepository

interface CustomerMongoRepository : MongoRepository<CustomerEntity, String> {
	fun findByDocument(document: String): CustomerEntity?
}
