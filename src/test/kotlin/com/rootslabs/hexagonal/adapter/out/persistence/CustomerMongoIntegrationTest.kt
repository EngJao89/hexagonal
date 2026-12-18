package com.rootslabs.hexagonal.adapter.out.persistence

import com.rootslabs.hexagonal.adapter.out.persistence.repository.CustomerMongoRepository
import com.rootslabs.hexagonal.application.port.out.CustomerRepository
import com.rootslabs.hexagonal.application.port.out.DeleteCustomer
import com.rootslabs.hexagonal.application.port.out.FindCustomerByDocument
import com.rootslabs.hexagonal.application.port.out.FindCustomerById
import com.rootslabs.hexagonal.application.port.out.UpdateCustomer
import com.rootslabs.hexagonal.domain.Address
import com.rootslabs.hexagonal.domain.Customer
import com.rootslabs.hexagonal.infrastructure.config.MongoConfig
import com.rootslabs.hexagonal.infrastructure.config.MongoTestcontainersConfiguration
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest
import org.springframework.context.annotation.Import
import org.springframework.dao.DuplicateKeyException
import org.springframework.data.mongodb.core.MongoTemplate
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@DataMongoTest
@Import(
	MongoTestcontainersConfiguration::class,
	MongoConfig::class,
	InsertCustomerAdapter::class,
	FindCustomerAdapter::class,
	UpdateCustomerAdapter::class,
	DeleteCustomerAdapter::class,
)
class CustomerMongoIntegrationTest {

	@Autowired
	lateinit var customerRepository: CustomerRepository

	@Autowired
	lateinit var findCustomerById: FindCustomerById

	@Autowired
	lateinit var findCustomerByDocument: FindCustomerByDocument

	@Autowired
	lateinit var updateCustomer: UpdateCustomer

	@Autowired
	lateinit var deleteCustomer: DeleteCustomer

	@Autowired
	lateinit var mongoRepository: CustomerMongoRepository

	@Autowired
	lateinit var mongoTemplate: MongoTemplate

	@BeforeEach
	fun clean() {
		mongoRepository.deleteAll()
	}

	@Test
	fun `saves and finds a customer in MongoDB`() {
		val customer = customer()

		val saved = customerRepository.save(customer)

		assertEquals(customer, saved)
		assertEquals(customer, findCustomerById.find(customer.id))
		assertEquals(customer, findCustomerByDocument.findByDocument(customer.document))
		assertEquals("hexagonal", mongoTemplate.db.name)
	}

	@Test
	fun `updates customer and address in MongoDB`() {
		val customer = customer()
		customerRepository.save(customer)

		val updated = customer.copy(
			name = "Maria Souza",
			email = "maria.souza@example.com",
			document = "99988877766",
			address = Address("Avenida Paulista", "1578", "conjunto 12", "Bela Vista", "São Paulo", "SP", "01310100"),
		)

		assertEquals(updated, updateCustomer.update(updated))
		assertEquals(updated, findCustomerById.find(customer.id))
		assertEquals(updated, findCustomerByDocument.findByDocument("99988877766"))
		assertNull(findCustomerByDocument.findByDocument(customer.document))
	}

	@Test
	fun `removes only the address keeping the customer in MongoDB`() {
		val customer = customer()
		customerRepository.save(customer)

		val withoutAddress = customer.copy(address = null)
		assertEquals(withoutAddress, updateCustomer.update(withoutAddress))

		val found = findCustomerById.find(customer.id)
		assertEquals(withoutAddress, found)
		assertNull(found?.address)
		assertEquals(withoutAddress, findCustomerByDocument.findByDocument(customer.document))
	}

	@Test
	fun `deletes customer and embedded address from MongoDB`() {
		val customer = customer()
		val other = customer(id = "customer-2", email = "other@example.com", document = "222")
		customerRepository.save(customer)
		customerRepository.save(other)

		deleteCustomer.delete(customer.id)

		assertNull(findCustomerById.find(customer.id))
		assertNull(findCustomerByDocument.findByDocument(customer.document))
		assertEquals(other, findCustomerById.find(other.id))
		assertEquals(1, mongoRepository.count())
	}

	@Test
	fun `returns null when document does not exist`() {
		assertNull(findCustomerByDocument.findByDocument("000"))
	}

	@Test
	fun `returns null when customer does not exist`() {
		assertNull(findCustomerById.find("missing"))
	}

	@Test
	fun `creates unique indexes for email and document`() {
		val indexNames = mongoTemplate.indexOps("customers").indexInfo.map { it.name }

		assertTrue(indexNames.contains("uk_customers_email"))
		assertTrue(indexNames.contains("uk_customers_document"))
	}

	@Test
	fun `rejects a second customer with the same email`() {
		customerRepository.save(customer(id = "customer-1", email = "same@example.com", document = "111"))

		assertFailsWith<DuplicateKeyException> {
			customerRepository.save(customer(id = "customer-2", email = "same@example.com", document = "222"))
		}
		assertNotNull(findCustomerById.find("customer-1"))
		assertNull(findCustomerById.find("customer-2"))
	}

	private fun customer(
		id: String = "customer-1",
		email: String = "maria@example.com",
		document: String = "12345678900",
	) = Customer(
		id = id,
		name = "Maria Silva",
		email = email,
		document = document,
		address = Address(
			street = "Praça da Sé",
			number = "100",
			complement = "apto 1",
			neighborhood = "Sé",
			city = "São Paulo",
			state = "SP",
			zipCode = "01001000",
		),
	)
}
