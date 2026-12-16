package com.rootslabs.hexagonal.adapter.`in`.web

import com.rootslabs.hexagonal.application.exception.CustomerNotFoundException
import com.rootslabs.hexagonal.application.port.`in`.FindCustomerByDocumentUseCase
import com.rootslabs.hexagonal.application.port.`in`.FindCustomerByIdUseCase
import com.rootslabs.hexagonal.application.port.`in`.InsertCustomerCommand
import com.rootslabs.hexagonal.application.port.`in`.InsertCustomerUseCase
import com.rootslabs.hexagonal.domain.Address
import com.rootslabs.hexagonal.domain.Customer
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Bean
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import kotlin.test.assertEquals
import kotlin.test.assertNull

@WebMvcTest(CustomerController::class, RestExceptionHandler::class)
class CustomerControllerTest {

	@TestConfiguration
	class Config {
		@Bean
		fun fakeInsertCustomer() = FakeInsertCustomer()

		@Bean
		fun fakeFindCustomerById() = FakeFindCustomerById()

		@Bean
		fun fakeFindCustomerByDocument() = FakeFindCustomerByDocument()
	}

	class FakeFindCustomerByDocument : FindCustomerByDocumentUseCase {
		val customers = mutableMapOf<String, Customer>()

		override fun find(document: String): Customer =
			customers[document] ?: throw CustomerNotFoundException(document)
	}

	class FakeFindCustomerById : FindCustomerByIdUseCase {
		val customers = mutableMapOf<String, Customer>()

		override fun find(id: String): Customer = customers[id] ?: throw CustomerNotFoundException(id)
	}

	class FakeInsertCustomer : InsertCustomerUseCase {
		var received: InsertCustomerCommand? = null
		var failWith: Exception? = null

		override fun insert(command: InsertCustomerCommand): Customer {
			received = command
			failWith?.let { throw it }
			return Customer(
				id = "customer-1",
				name = command.name,
				email = command.email,
				document = command.document,
				address = Address(
					street = "Praça da Sé",
					number = command.number,
					complement = command.complement,
					neighborhood = "Sé",
					city = "São Paulo",
					state = "SP",
					zipCode = "01001000",
				),
			)
		}
	}

	@Autowired
	lateinit var mockMvc: MockMvc

	@Autowired
	lateinit var insertCustomer: FakeInsertCustomer

	@Autowired
	lateinit var findCustomerById: FakeFindCustomerById

	@Autowired
	lateinit var findCustomerByDocument: FakeFindCustomerByDocument

	@BeforeEach
	fun reset() {
		insertCustomer.received = null
		insertCustomer.failWith = null
		findCustomerById.customers.clear()
		findCustomerByDocument.customers.clear()
	}

	private val validBody = """
		{
		  "name": "Maria Silva",
		  "email": "maria@example.com",
		  "document": "12345678900",
		  "zipCode": "01001-000",
		  "number": "100",
		  "complement": "apto 1"
		}
	""".trimIndent()

	@Test
	fun `creates customer and returns 201 with address`() {
		mockMvc.post("/api/customers") {
			contentType = MediaType.APPLICATION_JSON
			content = validBody
		}.andExpect {
			status { isCreated() }
			jsonPath("$.id") { value("customer-1") }
			jsonPath("$.address.street") { value("Praça da Sé") }
			jsonPath("$.address.number") { value("100") }
		}

		assertEquals(
			InsertCustomerCommand("Maria Silva", "maria@example.com", "12345678900", "01001-000", "100", "apto 1"),
			insertCustomer.received,
		)
	}

	@Test
	fun `returns 400 and does not call use case when body is invalid`() {
		mockMvc.post("/api/customers") {
			contentType = MediaType.APPLICATION_JSON
			content = """{"name":"","email":"not-an-email","document":"1","zipCode":"123","number":"1"}"""
		}.andExpect {
			status { isBadRequest() }
		}

		assertNull(insertCustomer.received)
	}

	@Test
	fun `returns 400 when zip code is not found`() {
		insertCustomer.failWith = IllegalArgumentException("address not found for zip code 01001-000")

		mockMvc.post("/api/customers") {
			contentType = MediaType.APPLICATION_JSON
			content = validBody
		}.andExpect {
			status { isBadRequest() }
			jsonPath("$.detail") { value("address not found for zip code 01001-000") }
		}
	}

	@Test
	fun `returns customer by id`() {
		findCustomerById.customers["customer-1"] = Customer(
			id = "customer-1",
			name = "Maria Silva",
			email = "maria@example.com",
			document = "12345678900",
			address = Address("Praça da Sé", "100", null, "Sé", "São Paulo", "SP", "01001000"),
		)

		mockMvc.get("/api/customers/customer-1").andExpect {
			status { isOk() }
			jsonPath("$.id") { value("customer-1") }
			jsonPath("$.name") { value("Maria Silva") }
			jsonPath("$.address.city") { value("São Paulo") }
		}
	}

	@Test
	fun `returns 404 when customer does not exist`() {
		mockMvc.get("/api/customers/missing").andExpect {
			status { isNotFound() }
			jsonPath("$.detail") { value("customer not found: missing") }
		}
	}

	@Test
	fun `returns customer and address by document`() {
		findCustomerByDocument.customers["12345678900"] = Customer(
			id = "customer-1",
			name = "Maria Silva",
			email = "maria@example.com",
			document = "12345678900",
			address = Address("Praça da Sé", "100", "apto 1", "Sé", "São Paulo", "SP", "01001000"),
		)

		mockMvc.get("/api/customers/document/12345678900").andExpect {
			status { isOk() }
			jsonPath("$.id") { value("customer-1") }
			jsonPath("$.document") { value("12345678900") }
			jsonPath("$.address.street") { value("Praça da Sé") }
			jsonPath("$.address.zipCode") { value("01001000") }
		}
	}

	@Test
	fun `returns 404 when document does not exist`() {
		mockMvc.get("/api/customers/document/000").andExpect {
			status { isNotFound() }
			jsonPath("$.detail") { value("customer not found: 000") }
		}
	}
}
