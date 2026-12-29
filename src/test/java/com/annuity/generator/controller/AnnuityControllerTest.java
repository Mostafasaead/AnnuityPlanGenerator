package com.annuity.generator.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AnnuityControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void generatesAnnuityPlan() throws Exception {
		String requestJson = """
				{
					"loanAmount": "5000",
					"nominalRate": "5.0",
					"duration": 24,
					"startDate": "2018-01-01T00:00:01Z"
				}
				""";

		mockMvc.perform(post("/generate-plan")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestJson))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(24))
				.andExpect(jsonPath("$[0].borrowerPaymentAmount").value(219.36))
				.andExpect(jsonPath("$[0].date").value("2018-01-01T00:00:01Z"))
				.andExpect(jsonPath("$[0].initialOutstandingPrincipal").value(5000.00))
				.andExpect(jsonPath("$[0].interest").value(20.83))
				.andExpect(jsonPath("$[0].principal").value(198.53))
				.andExpect(jsonPath("$[0].remainingOutstandingPrincipal").value(4801.47))
				.andExpect(jsonPath("$[23].remainingOutstandingPrincipal").value(0.00));
	}

	@Test
	void returnsBadRequestForInvalidLoanDetails() throws Exception {
		String requestJson = """
				{
					"loanAmount": "-100",
					"nominalRate": "-1.0",
					"duration": 0
				}
				""";

		mockMvc.perform(post("/generate-plan")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestJson))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Validation failed"))
				.andExpect(jsonPath("$.details.loanAmount").exists())
				.andExpect(jsonPath("$.details.nominalRate").exists())
				.andExpect(jsonPath("$.details.duration").exists())
				.andExpect(jsonPath("$.details.startDate").exists());
	}

	@Test
	void returnsBadRequestForMalformedJson() throws Exception {
		mockMvc.perform(post("/generate-plan")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{not-valid-json"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Invalid request body"));
	}
}
