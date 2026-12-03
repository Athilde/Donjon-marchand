package fr.epsi.donjon_marchand;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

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
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;

import fr.epsi.donjon_marchand.entity.Item;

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

	@Test
	void contextLoads() {
	}

	@Test
	void anonymousRequestsToItemsAreUnauthorized() throws Exception {
		mockMvc.perform(get("/api/objets"))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/objets")
				.contentType(MediaType.APPLICATION_JSON)
				.content(toJson(new Item("Anonymous", "Test", BigDecimal.ONE, 1))))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(put("/api/objets/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(toJson(new Item("Anonymous", "Test", BigDecimal.ONE, 1))))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(delete("/api/objets/1"))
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
				.contentType(MediaType.APPLICATION_JSON)
				.content(itemJson))
				.andExpect(status().isNotFound());
		mockMvc.perform(delete("/api/objets/{id}", missingId)
				.with(httpBasic("admin", "test-admin-password")))
				.andExpect(status().isNotFound());
	}

	@Test
	void zeroStockMakesItemUnavailable() throws Exception {
		MvcResult createResult = mockMvc.perform(post("/api/objets")
				.with(httpBasic("admin", "test-admin-password"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(toJson(new Item("Out of stock", "Test item", BigDecimal.ONE, 5))))
				.andExpect(status().isCreated())
				.andReturn();
		Item createdItem = objectMapper.readValue(createResult.getResponse().getContentAsString(), Item.class);

		Item emptyStockItem = new Item("Out of stock", "Test item", BigDecimal.ONE, 0);
		emptyStockItem.setAvailable(true);
		mockMvc.perform(put("/api/objets/{id}", createdItem.getId())
				.with(httpBasic("admin", "test-admin-password"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(toJson(emptyStockItem)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.stock").value(0))
				.andExpect(jsonPath("$.available").value(false));
	}

	private void assertCanManageItems(String username, String password, String itemName) throws Exception {
		MvcResult createResult = mockMvc.perform(post("/api/objets")
				.with(httpBasic(username, password))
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
				.contentType(MediaType.APPLICATION_JSON)
				.content(toJson(new Item(itemName + " updated", "Updated test item",
						new BigDecimal("10"), 5))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value(itemName + " updated"));

		mockMvc.perform(delete("/api/objets/{id}", itemId).with(httpBasic(username, password)))
				.andExpect(status().isNoContent());

		MvcResult listResult = mockMvc.perform(get("/api/objets").with(httpBasic(username, password)))
				.andExpect(status().isOk())
				.andReturn();
		Item[] items = objectMapper.readValue(listResult.getResponse().getContentAsString(), Item[].class);
		assertTrue(Arrays.stream(items).anyMatch(item -> itemId.equals(item.getId()) && !item.isAvailable()));
	}

	private String toJson(Item item) throws Exception {
		return objectMapper.writeValueAsString(item);
	}

}
