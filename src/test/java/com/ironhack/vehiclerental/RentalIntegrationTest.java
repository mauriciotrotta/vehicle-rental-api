package com.ironhack.vehiclerental;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RentalIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private String adminToken;
    private String anaToken;
    private String bobToken;
    private int vehicleId;

    @BeforeEach
    void setUp() throws Exception {
        adminToken = token("/api/auth/login",
                "{\"email\":\"admin@test.local\",\"password\":\"test-admin-password\"}");
        anaToken = register("ana");
        bobToken = register("bob");

        String vehicle = mockMvc.perform(post("/api/vehicles").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"CAR","brand":"Seat","model":"Ibiza","year":2023,"plate":"R-%s",
                                 "dailyRate":40.00,"seats":5,"transmission":"MANUAL"}"""
                                .formatted(UUID.randomUUID().toString().substring(0, 8))))
                .andReturn().getResponse().getContentAsString();
        vehicleId = JsonPath.read(vehicle, "$.id");
    }

    @Test
    void rentalPriceIsDailyRateTimesDaysIncludingBothDates() throws Exception {
        LocalDate start = LocalDate.now().plusDays(10);
        mockMvc.perform(post("/api/rentals").header("Authorization", "Bearer " + anaToken)
                        .contentType(MediaType.APPLICATION_JSON).content(rentalJson(start, start.plusDays(2))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalPrice").value(120.00))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void overlappingRentalIsRejectedButAdjacentPeriodIsAllowed() throws Exception {
        LocalDate start = LocalDate.now().plusDays(20);
        rent(anaToken, start, start.plusDays(4));

        mockMvc.perform(post("/api/rentals").header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rentalJson(start.plusDays(3), start.plusDays(6))))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/rentals").header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rentalJson(start.plusDays(5), start.plusDays(7))))
                .andExpect(status().isCreated());
    }

    @Test
    void invalidDatesAreRejected() throws Exception {
        mockMvc.perform(post("/api/rentals").header("Authorization", "Bearer " + anaToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rentalJson(LocalDate.now().minusDays(1), LocalDate.now().plusDays(2))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/rentals").header("Authorization", "Bearer " + anaToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rentalJson(LocalDate.now().plusDays(5), LocalDate.now().plusDays(3))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void customersOnlySeeAndTouchTheirOwnRentals() throws Exception {
        LocalDate start = LocalDate.now().plusDays(40);
        int anaRental = rent(anaToken, start, start.plusDays(1));

        mockMvc.perform(get("/api/rentals/" + anaRental).header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/rentals/" + anaRental + "/cancel").header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/rentals").header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/rentals/" + anaRental).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void ownerCanCancelButOnlyAdminCanComplete() throws Exception {
        LocalDate start = LocalDate.now().plusDays(60);
        int toCancel = rent(anaToken, start, start.plusDays(1));
        mockMvc.perform(patch("/api/rentals/" + toCancel + "/cancel").header("Authorization", "Bearer " + anaToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        mockMvc.perform(patch("/api/rentals/" + toCancel + "/cancel").header("Authorization", "Bearer " + anaToken))
                .andExpect(status().isConflict());

        int toComplete = rent(anaToken, start.plusDays(10), start.plusDays(11));
        mockMvc.perform(patch("/api/rentals/" + toComplete + "/complete").header("Authorization", "Bearer " + anaToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/rentals/" + toComplete + "/complete").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void customerManagesOwnProfileOnly() throws Exception {
        String me = mockMvc.perform(get("/api/customers/me").header("Authorization", "Bearer " + anaToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        int anaId = JsonPath.read(me, "$.id");

        mockMvc.perform(put("/api/customers/" + anaId).header("Authorization", "Bearer " + anaToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Ana Updated\",\"phone\":\"600 111 222\","
                                + "\"driverLicense\":\"NEW-" + UUID.randomUUID() + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Ana Updated"));

        mockMvc.perform(get("/api/customers/" + anaId).header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/customers").header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/customers").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    private int rent(String token, LocalDate start, LocalDate end) throws Exception {
        String body = mockMvc.perform(post("/api/rentals").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(rentalJson(start, end)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private String rentalJson(LocalDate start, LocalDate end) {
        return "{\"vehicleId\":" + vehicleId + ",\"startDate\":\"" + start + "\",\"endDate\":\"" + end + "\"}";
    }

    private String register(String name) throws Exception {
        return token("/api/auth/register", """
                {"email":"%s-%s@example.com","password":"password123","fullName":"%s",
                 "driverLicense":"LIC-%s"}""".formatted(name, UUID.randomUUID(), name, UUID.randomUUID()));
    }

    private String token(String path, String body) throws Exception {
        String response = mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.accessToken");
    }
}
