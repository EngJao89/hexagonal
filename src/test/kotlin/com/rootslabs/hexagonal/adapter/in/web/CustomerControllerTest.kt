package com.rootslabs.hexagonal.adapter.`in`.web

import com.rootslabs.hexagonal.application.exception.CustomerAddressNotFoundException
import com.rootslabs.hexagonal.application.exception.CustomerNotFoundException
import com.rootslabs.hexagonal.application.port.`in`.DeleteCustomerAddressUseCase
import com.rootslabs.hexagonal.application.port.`in`.DeleteCustomerUseCase
import com.rootslabs.hexagonal.application.port.`in`.FindCustomerByDocumentUseCase
import com.rootslabs.hexagonal.application.port.`in`.FindCustomerByIdUseCase
import com.rootslabs.hexagonal.application.port.`in`.InsertCustomerCommand
import com.rootslabs.hexagonal.application.port.`in`.InsertCustomerUseCase
import com.rootslabs.hexagonal.application.port.`in`.UpdateCustomerAddressCommand
import com.rootslabs.hexagonal.application.port.`in`.UpdateCustomerAddressUseCase
import com.rootslabs.hexagonal.application.port.`in`.UpdateCustomerCommand
import com.rootslabs.hexagonal.application.port.`in`.UpdateCustomerUseCase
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
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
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

		@Bean
		fun fakeUpdateCustomer() = FakeUpdateCustomer()

		@Bean
		fun fakeUpdateCustomerAddress() = FakeUpdateCustomerAddress()

		@Bean
		fun fakeDeleteCustomer() = FakeDeleteCustomer()

		@Bean
		fun fakeDeleteCustomerAddress() = FakeDeleteCustomerAddress()
	}

	class FakeDeleteCustomerAddress : DeleteCustomerAddressUseCase {
		var receivedId: String? = null
		var failWith: Exception? = null

		override fun delete(id: String) {
			receivedId = id
			failWith?.let { throw it }
		}
	}

	class FakeDeleteCustomer : DeleteCustomerUseCase {
		var receivedId: String? = null
		var failWith: Exception? = null

		override fun delete(id: String) {
			receivedId = id
			failWith?.let { throw it }
		}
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

	class FakeUpdateCustomer : UpdateCustomerUseCase {
		var receivedId: String? = null
		var received: UpdateCustomerCommand? = null
		var failWith: Exception? = null

		override fun update(id: String, command: UpdateCustomerCommand): Customer {
			receivedId = id
			received = command
			failWith?.let { throw it }
			return Customer(
				id = id,
				name = command.name,
				email = command.email,
				document = command.document,
				address = Address(
					street = "Avenida Paulista",
					number = command.number,
					complement = command.complement,
					neighborhood = "Bela Vista",
					city = "São Paulo",
					state = "SP",
					zipCode = "01310100",
				),
			)
		}
	}

	class FakeUpdateCustomerAddress : UpdateCustomerAddressUseCase {
		var receivedId: String? = null
		var received: UpdateCustomerAddressCommand? = null
		var failWith: Exception? = null

		override fun update(id: String, command: UpdateCustomerAddressCommand): Customer {
			receivedId = id
			received = command
			failWith?.let { throw it }
			return Customer(
				id = id,
				name = "Maria Silva",
				email = "maria@example.com",
				document = "12345678900",
				address = Address(
					street = "Avenida Paulista",
					number = command.number,
					complement = command.complement,
					neighborhood = "Bela Vista",
					city = "São Paulo",
					state = "SP",
					zipCode = "01310100",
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

	@Autowired
	lateinit var updateCustomer: FakeUpdateCustomer

	@Autowired
	lateinit var updateCustomerAddress: FakeUpdateCustomerAddress

	@Autowired
	lateinit var deleteCustomer: FakeDeleteCustomer

	@Autowired
	lateinit var deleteCustomerAddress: FakeDeleteCustomerAddress

	@BeforeEach
	fun reset() {
		insertCustomer.received = null
		insertCustomer.failWith = null
		findCustomerById.customers.clear()
		findCustomerByDocument.customers.clear()
		updateCustomer.receivedId = null
		updateCustomer.received = null
		updateCustomer.failWith = null
		updateCustomerAddress.receivedId = null
		updateCustomerAddress.received = null
		updateCustomerAddress.failWith = null
		deleteCustomer.receivedId = null
		deleteCustomer.failWith = null
		deleteCustomerAddress.receivedId = null
		deleteCustomerAddress.failWith = null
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

	private val updateBody = """
		{
		  "name": "Maria Souza",
		  "email": "maria.souza@example.com",
		  "document": "99988877766",
		  "zipCode": "01310-100",
		  "number": "1578",
		  "complement": "conjunto 12"
		}
	""".trimIndent()

	private val updateAddressBody = """
		{
		  "zipCode": "01310-100",
		  "number": "1578",
		  "complement": "conjunto 12"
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

	@Test
	fun `updates customer and returns 200 with address`() {
		mockMvc.put("/api/customers/customer-1") {
			contentType = MediaType.APPLICATION_JSON
			content = updateBody
		}.andExpect {
			status { isOk() }
			jsonPath("$.id") { value("customer-1") }
			jsonPath("$.name") { value("Maria Souza") }
			jsonPath("$.address.street") { value("Avenida Paulista") }
			jsonPath("$.address.number") { value("1578") }
			jsonPath("$.address.zipCode") { value("01310100") }
		}

		assertEquals("customer-1", updateCustomer.receivedId)
		assertEquals(
			UpdateCustomerCommand("Maria Souza", "maria.souza@example.com", "99988877766", "01310-100", "1578", "conjunto 12"),
			updateCustomer.received,
		)
	}

	@Test
	fun `returns 400 and does not call update when body is invalid`() {
		mockMvc.put("/api/customers/customer-1") {
			contentType = MediaType.APPLICATION_JSON
			content = """{"name":"","email":"not-an-email","document":"1","zipCode":"123","number":"1"}"""
		}.andExpect {
			status { isBadRequest() }
		}

		assertNull(updateCustomer.received)
	}

	@Test
	fun `returns 400 when update zip code is not found`() {
		updateCustomer.failWith = IllegalArgumentException("address not found for zip code 01310-100")

		mockMvc.put("/api/customers/customer-1") {
			contentType = MediaType.APPLICATION_JSON
			content = updateBody
		}.andExpect {
			status { isBadRequest() }
			jsonPath("$.detail") { value("address not found for zip code 01310-100") }
		}
	}

	@Test
	fun `returns 404 when updating a missing customer`() {
		updateCustomer.failWith = CustomerNotFoundException("missing")

		mockMvc.put("/api/customers/missing") {
			contentType = MediaType.APPLICATION_JSON
			content = updateBody
		}.andExpect {
			status { isNotFound() }
			jsonPath("$.detail") { value("customer not found: missing") }
		}
	}

	@Test
	fun `updates only the customer address and returns 200`() {
		mockMvc.patch("/api/customers/customer-1/address") {
			contentType = MediaType.APPLICATION_JSON
			content = updateAddressBody
		}.andExpect {
			status { isOk() }
			jsonPath("$.id") { value("customer-1") }
			jsonPath("$.name") { value("Maria Silva") }
			jsonPath("$.address.street") { value("Avenida Paulista") }
			jsonPath("$.address.number") { value("1578") }
			jsonPath("$.address.zipCode") { value("01310100") }
		}

		assertEquals("customer-1", updateCustomerAddress.receivedId)
		assertEquals(
			UpdateCustomerAddressCommand("01310-100", "1578", "conjunto 12"),
			updateCustomerAddress.received,
		)
		assertNull(updateCustomer.received)
	}

	@Test
	fun `returns 400 and does not call address update when body is invalid`() {
		mockMvc.patch("/api/customers/customer-1/address") {
			contentType = MediaType.APPLICATION_JSON
			content = """{"zipCode":"123","number":""}"""
		}.andExpect {
			status { isBadRequest() }
		}

		assertNull(updateCustomerAddress.received)
	}

	@Test
	fun `returns 400 when address update zip code is not found`() {
		updateCustomerAddress.failWith = IllegalArgumentException("address not found for zip code 01310-100")

		mockMvc.patch("/api/customers/customer-1/address") {
			contentType = MediaType.APPLICATION_JSON
			content = updateAddressBody
		}.andExpect {
			status { isBadRequest() }
			jsonPath("$.detail") { value("address not found for zip code 01310-100") }
		}
	}

	@Test
	fun `returns 404 when updating address of a missing customer`() {
		updateCustomerAddress.failWith = CustomerNotFoundException("missing")

		mockMvc.patch("/api/customers/missing/address") {
			contentType = MediaType.APPLICATION_JSON
			content = updateAddressBody
		}.andExpect {
			status { isNotFound() }
			jsonPath("$.detail") { value("customer not found: missing") }
		}
	}

	@Test
	fun `deletes customer and returns 204 without body`() {
		mockMvc.delete("/api/customers/customer-1").andExpect {
			status { isNoContent() }
			content { string("") }
		}

		assertEquals("customer-1", deleteCustomer.receivedId)
	}

	@Test
	fun `returns 404 when deleting a missing customer`() {
		deleteCustomer.failWith = CustomerNotFoundException("missing")

		mockMvc.delete("/api/customers/missing").andExpect {
			status { isNotFound() }
			jsonPath("$.detail") { value("customer not found: missing") }
		}

		assertEquals("missing", deleteCustomer.receivedId)
	}

	@Test
	fun `deletes only the customer address and returns 204 without body`() {
		mockMvc.delete("/api/customers/customer-1/address").andExpect {
			status { isNoContent() }
			content { string("") }
		}

		assertEquals("customer-1", deleteCustomerAddress.receivedId)
		assertNull(deleteCustomer.receivedId)
	}

	@Test
	fun `returns 404 when deleting address of a missing customer`() {
		deleteCustomerAddress.failWith = CustomerNotFoundException("missing")

		mockMvc.delete("/api/customers/missing/address").andExpect {
			status { isNotFound() }
			jsonPath("$.detail") { value("customer not found: missing") }
		}
	}

	@Test
	fun `returns 404 when customer has no address to delete`() {
		deleteCustomerAddress.failWith = CustomerAddressNotFoundException("customer-1")

		mockMvc.delete("/api/customers/customer-1/address").andExpect {
			status { isNotFound() }
			jsonPath("$.detail") { value("address not found for customer: customer-1") }
		}
	}

	@Test
	fun `returns customer without address in the response`() {
		findCustomerById.customers["customer-1"] = Customer(
			id = "customer-1",
			name = "Maria Silva",
			email = "maria@example.com",
			document = "12345678900",
			address = null,
		)

		mockMvc.get("/api/customers/customer-1").andExpect {
			status { isOk() }
			jsonPath("$.id") { value("customer-1") }
			jsonPath("$.address") { value(null) }
		}
	}

	@Test
	fun `returns 400 when delete id is invalid`() {
		deleteCustomer.failWith = IllegalArgumentException("id must not be blank")

		mockMvc.delete("/api/customers/%20").andExpect {
			status { isBadRequest() }
			jsonPath("$.detail") { value("id must not be blank") }
		}
	}
}
