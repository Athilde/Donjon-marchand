package fr.epsi.donjon_marchand;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import jakarta.servlet.http.Cookie;
import java.math.BigDecimal;
import java.util.Arrays;
import tools.jackson.databind.ObjectMapper;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;

import fr.epsi.donjon_marchand.entity.Item;
import fr.epsi.donjon_marchand.dto.CreatePurchaseRequest;
import fr.epsi.donjon_marchand.dto.PurchaseLineRequest;
import fr.epsi.donjon_marchand.exception.InsufficientQuantityPurchasedException;
import fr.epsi.donjon_marchand.exception.InsufficientStockException;
import fr.epsi.donjon_marchand.exception.ItemNotAvalaibleException;
import fr.epsi.donjon_marchand.exception.ItemNotFoundException;
import fr.epsi.donjon_marchand.repository.ItemRepository;
import fr.epsi.donjon_marchand.service.PurchaseService;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
		"spring.security.user.name=admin",
		"spring.security.user.password=test-admin-password",
		"spring.security.user.roles=ADMIN",
		"app.security.merchant.name=dragan",
		"app.security.merchant.password=test-dragan-password"
})
class DonjonMarchandApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private ItemRepository itemRepository;

	@Autowired
	private PurchaseService purchaseService;

	@Test
	void contextLoads() {
	}

	@Test
	void loginCreatesSessionUsingCsrfTokenFromFrontendOrigin() throws Exception {
		String frontendOrigin = "http://localhost:5500";
		mockMvc.perform(options("/login")
				.header("Origin", frontendOrigin)
				.header("Access-Control-Request-Method", "POST")
				.header("Access-Control-Request-Headers", "x-xsrf-token"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", frontendOrigin))
				.andExpect(header().string("Access-Control-Allow-Credentials", "true"));

		MvcResult csrfResult = mockMvc.perform(get("/csrf")
				.header("Origin", frontendOrigin))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", frontendOrigin))
				.andReturn();

		var csrf = objectMapper.readTree(csrfResult.getResponse().getContentAsString());
		Cookie csrfCookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");
		assertNotNull(csrfCookie);

		MvcResult loginResult = mockMvc.perform(post("/login")
				.header("Origin", frontendOrigin)
				.cookie(csrfCookie)
				.header(csrf.get("headerName").asText(), csrf.get("token").asText())
				.contentType(MediaType.APPLICATION_FORM_URLENCODED)
				.param("username", "admin")
				.param("password", "test-admin-password"))
				.andExpect(status().isOk())
				.andReturn();
		MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
		assertNotNull(session);
		mockMvc.perform(get("/api/objets").session(session))
				.andExpect(status().isOk());
	}

	@Test
	void itemMutationRequiresCsrfToken() throws Exception {
		String itemJson = toJson(new Item("CSRF protected", "Test item", BigDecimal.ONE, 1));

		mockMvc.perform(post("/api/objets")
				.with(httpBasic("admin", "test-admin-password"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(itemJson))
				.andExpect(status().isForbidden());

		mockMvc.perform(post("/api/objets")
				.with(httpBasic("admin", "test-admin-password"))
				.with(csrfToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content(itemJson))
				.andExpect(status().isCreated());
	}

	@Test
	void invalidLoginReturnsUnauthorizedWithoutBasicAuthChallenge() throws Exception {
		MvcResult csrfResult = mockMvc.perform(get("/csrf"))
				.andExpect(status().isOk())
				.andReturn();
		var csrf = objectMapper.readTree(csrfResult.getResponse().getContentAsString());
		Cookie csrfCookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");
		assertNotNull(csrfCookie);

		mockMvc.perform(post("/login")
				.cookie(csrfCookie)
				.header(csrf.get("headerName").asText(), csrf.get("token").asText())
				.contentType(MediaType.APPLICATION_FORM_URLENCODED)
				.param("username", "admin")
				.param("password", "wrong-password"))
				.andExpect(status().isUnauthorized())
				.andExpect(header().doesNotExist("WWW-Authenticate"));
	}

	@Test
	void anonymousRequestsToItemsAreUnauthorized() throws Exception {
		mockMvc.perform(get("/api/objets"))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/objets")
				.with(csrfToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content(toJson(new Item("Anonymous", "Test", BigDecimal.ONE, 1))))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(put("/api/objets/1")
				.with(csrfToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content(toJson(new Item("Anonymous", "Test", BigDecimal.ONE, 1))))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(delete("/api/objets/1").with(csrfToken()))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(patch("/api/objets/1/disponibilite")
				.with(csrfToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"available\":false}"))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(patch("/api/objets/1/disponibilite")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"available\":false}"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void adminAndMerchantCanManageItems() throws Exception {
		assertCanManageItems("admin", "test-admin-password", "Admin item");
		assertCanManageItems("dragan", "test-dragan-password", "Merchant item");
	}

	@Test
	void merchantCannotAccessAdminTestRoute() throws Exception {
		mockMvc.perform(get("/api/test").with(httpBasic("dragan", "test-dragan-password")))
				.andExpect(status().isForbidden());
		mockMvc.perform(get("/api/test").with(httpBasic("admin", "test-admin-password")))
				.andExpect(status().isOk());
	}

	@Test
	void updatingOrDeletingMissingObjectReturnsNotFound() throws Exception {
		Long missingId = Long.MAX_VALUE;
		String itemJson = toJson(new Item("Missing", "Test", BigDecimal.ONE, 1));

		mockMvc.perform(put("/api/objets/{id}", missingId)
				.with(httpBasic("admin", "test-admin-password"))
				.with(csrfToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content(itemJson))
				.andExpect(status().isNotFound());
		mockMvc.perform(delete("/api/objets/{id}", missingId)
				.with(httpBasic("admin", "test-admin-password"))
				.with(csrfToken()))
				.andExpect(status().isNotFound());
		mockMvc.perform(patch("/api/objets/{id}/disponibilite", missingId)
				.with(httpBasic("admin", "test-admin-password"))
				.with(csrfToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"available\":false}"))
				.andExpect(status().isNotFound());
		mockMvc.perform(patch("/api/objets/{id}/disponibilite", missingId)
				.with(httpBasic("admin", "test-admin-password"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"available\":false}"))
				.andExpect(status().isNotFound());
	}

	@Test
	void availabilityCanBeChangedIndependentlyFromDeletion() throws Exception {
		Item item = saveItem("Availability toggle", BigDecimal.ONE, 5);

		mockMvc.perform(patch("/api/objets/{id}/disponibilite", item.getId())
				.with(httpBasic("admin", "test-admin-password"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"available\":false}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.available").value(false));
		assertTrue(itemRepository.existsById(item.getId()));

		mockMvc.perform(patch("/api/objets/{id}/disponibilite", item.getId())
				.with(httpBasic("admin", "test-admin-password"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"available\":true}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.available").value(true));

		mockMvc.perform(delete("/api/objets/{id}", item.getId())
				.with(httpBasic("admin", "test-admin-password")))
				.andExpect(status().isNoContent());
		assertFalse(itemRepository.existsById(item.getId()));
	}

	@Test
	void cannotDeleteAnItemThatHasBeenPurchased() throws Exception {
		Item item = saveItem("Purchased item", BigDecimal.ONE, 5);
		purchaseService.createPurchase(purchaseRequest(item.getId(), 1));

		mockMvc.perform(delete("/api/objets/{id}", item.getId())
				.with(httpBasic("admin", "test-admin-password")))
				.andExpect(status().isConflict());
		assertTrue(itemRepository.existsById(item.getId()));
	}

	@Test
	void availabilityCanBeChangedIndependentlyFromDeletion() throws Exception {
		Item item = saveItem("Availability toggle", BigDecimal.ONE, 5);

		mockMvc.perform(patch("/api/objets/{id}/disponibilite", item.getId())
				.with(httpBasic("admin", "test-admin-password"))
				.with(csrfToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"available\":false}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.available").value(false));
		assertTrue(itemRepository.existsById(item.getId()));

		mockMvc.perform(patch("/api/objets/{id}/disponibilite", item.getId())
				.with(httpBasic("admin", "test-admin-password"))
				.with(csrfToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"available\":true}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.available").value(true));

		mockMvc.perform(delete("/api/objets/{id}", item.getId())
				.with(httpBasic("admin", "test-admin-password"))
				.with(csrfToken()))
				.andExpect(status().isNoContent());
		assertFalse(itemRepository.existsById(item.getId()));
	}

	@Test
	void cannotDeleteAnItemThatHasBeenPurchased() throws Exception {
		Item item = saveItem("Purchased item", BigDecimal.ONE, 5);
		purchaseService.createPurchase(purchaseRequest(item.getId(), 1));

		mockMvc.perform(delete("/api/objets/{id}", item.getId())
				.with(httpBasic("admin", "test-admin-password"))
				.with(csrfToken()))
				.andExpect(status().isConflict());
		assertTrue(itemRepository.existsById(item.getId()));
	}

	@Test
	void zeroStockMakesItemUnavailable() throws Exception {
		MvcResult createResult = mockMvc.perform(post("/api/objets")
				.with(httpBasic("admin", "test-admin-password"))
				.with(csrfToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content(toJson(new Item("Out of stock", "Test item", BigDecimal.ONE, 5))))
				.andExpect(status().isCreated())
				.andReturn();
		Item createdItem = objectMapper.readValue(createResult.getResponse().getContentAsString(), Item.class);

		Item emptyStockItem = new Item("Out of stock", "Test item", BigDecimal.ONE, 0);
		emptyStockItem.setAvailable(true);
		mockMvc.perform(put("/api/objets/{id}", createdItem.getId())
				.with(httpBasic("admin", "test-admin-password"))
				.with(csrfToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content(toJson(emptyStockItem)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.stock").value(0))
				.andExpect(jsonPath("$.available").value(false));
	}

	@Test
	void creatingPurchaseReturnsDetailsAndDecrementsStock() throws Exception {
		Item item = saveItem("Purchase potion", new BigDecimal("5.00"), 10);
		String request = objectMapper.writeValueAsString(
				new CreatePurchaseRequest(Arrays.asList(new PurchaseLineRequest(item.getId(), 2))));

		MvcResult createResult = mockMvc.perform(post("/api/commandes")
				.with(httpBasic("admin", "test-admin-password"))
				.with(csrfToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content(request))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.idPurchase").isNumber())
				.andExpect(jsonPath("$.status").value("PENDING"))
				.andExpect(jsonPath("$.purchaseLines[0].itemId").value(item.getId()))
				.andExpect(jsonPath("$.purchaseLines[0].quantity").value(2))
				.andExpect(jsonPath("$.purchaseLines[0].unitPrice").value(5.0))
				.andExpect(jsonPath("$.totalPrice").value(10.0))
				.andReturn();

		Long purchaseId = objectMapper.readTree(createResult.getResponse().getContentAsString())
				.get("idPurchase").asLong();
		assertEquals(8, itemRepository.findById(item.getId()).orElseThrow().getStock());

		mockMvc.perform(get("/api/commandes")
				.with(httpBasic("admin", "test-admin-password")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.idPurchase == " + purchaseId + ")]").exists());

		mockMvc.perform(get("/api/commandes/{id}", purchaseId)
				.with(httpBasic("dragan", "test-dragan-password")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.idPurchase").value(purchaseId))
				.andExpect(jsonPath("$.totalPrice").value(10.0));
	}

	@Test
	void anonymousCannotAccessPurchases() throws Exception {
		mockMvc.perform(get("/api/commandes"))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/commandes")
				.with(csrfToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"purchaseLines\":[]}"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void purchaseServiceRejectsInvalidQuantityUnavailableItemsAndMissingItems() {
		Item item = saveItem("Purchase validation", BigDecimal.ONE, 5);

		assertThrows(InsufficientQuantityPurchasedException.class,
				() -> purchaseService.createPurchase(purchaseRequest(item.getId(), 0)));
		assertThrows(InsufficientQuantityPurchasedException.class,
				() -> purchaseService.createPurchase(purchaseRequest(item.getId(), -1)));
		assertThrows(InsufficientStockException.class,
				() -> purchaseService.createPurchase(purchaseRequest(item.getId(), 6)));
		assertEquals(5, itemRepository.findById(item.getId()).orElseThrow().getStock());

		item.setAvailable(false);
		itemRepository.saveAndFlush(item);
		assertThrows(ItemNotAvalaibleException.class,
				() -> purchaseService.createPurchase(purchaseRequest(item.getId(), 1)));
		assertThrows(ItemNotFoundException.class,
				() -> purchaseService.createPurchase(purchaseRequest(Long.MAX_VALUE, 1)));
	}

	private void assertCanManageItems(String username, String password, String itemName) throws Exception {
		MvcResult createResult = mockMvc.perform(post("/api/objets")
				.with(httpBasic(username, password))
				.with(csrfToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content(toJson(new Item(itemName, "Test item", new BigDecimal("5"), 5))))
				.andExpect(status().isCreated())
				.andReturn();
		Item createdItem = objectMapper.readValue(createResult.getResponse().getContentAsString(), Item.class);
		assertNotNull(createdItem.getId());
		assertEquals(itemName, createdItem.getName());
		assertTrue(createdItem.isAvailable());

		Long itemId = createdItem.getId();
		mockMvc.perform(get("/api/objets").with(httpBasic(username, password)))
				.andExpect(status().isOk())
				.andExpect(content().string(Matchers.containsString(itemName)));

		mockMvc.perform(put("/api/objets/{id}", itemId)
				.with(httpBasic(username, password))
				.with(csrfToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content(toJson(new Item(itemName + " updated", "Updated test item",
						new BigDecimal("10"), 5))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value(itemName + " updated"));

		mockMvc.perform(patch("/api/objets/{id}/disponibilite", itemId)
				.with(httpBasic(username, password))
				.with(csrfToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"available\":false}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.available").value(false));

		mockMvc.perform(delete("/api/objets/{id}", itemId)
				.with(httpBasic(username, password))
				.with(csrfToken()))
				.andExpect(status().isNoContent());

		assertFalse(itemRepository.existsById(itemId));
	}

	private String toJson(Item item) throws Exception {
		return objectMapper.writeValueAsString(item);
	}

	private Item saveItem(String name, BigDecimal price, int stock) {
		return itemRepository.saveAndFlush(new Item(name, "Test purchase item", price, stock));
	}

	private CreatePurchaseRequest purchaseRequest(Long itemId, int quantity) {
		return new CreatePurchaseRequest(Arrays.asList(new PurchaseLineRequest(itemId, quantity)));
	}

	private RequestPostProcessor csrfToken() throws Exception {
		MvcResult result = mockMvc.perform(get("/csrf"))
				.andExpect(status().isOk())
				.andReturn();
		var csrf = objectMapper.readTree(result.getResponse().getContentAsString());
		Cookie cookie = result.getResponse().getCookie("XSRF-TOKEN");
		assertNotNull(cookie);

		return request -> {
			request.setCookies(cookie);
			request.addHeader(csrf.get("headerName").asText(), csrf.get("token").asText());
			return request;
		};
	}

}
