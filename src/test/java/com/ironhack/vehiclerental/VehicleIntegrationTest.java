package com.ironhack.vehiclerental;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class VehicleIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private String adminToken;
    private String userToken;

    @BeforeEach
    void logIn() throws Exception {
        adminToken = token("/api/auth/login",
                "{\"email\":\"admin@test.local\",\"password\":\"test-admin-password\"}");
        String email = "user-" + UUID.randomUUID() + "@example.com";
        userToken = token("/api/auth/register", """
                {"email":"%s","password":"password123","fullName":"Test User",
                 "driverLicense":"LIC-%s"}""".formatted(email, UUID.randomUUID()));
    }

    @Test
    void adminCanRunFullCrudOnACar() throws Exception {
        String plate = "CAR-" + UUID.randomUUID().toString().substring(0, 6);
        String created = mockMvc.perform(post("/api/vehicles").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(carJson(plate, 55.00)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("CAR"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"))
                .andExpect(jsonPath("$.seats").value(5))
                .andExpect(jsonPath("$.engineCc").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(created, "$.id");

        mockMvc.perform(get("/api/vehicles/" + id).header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plate").value(plate));

        mockMvc.perform(put("/api/vehicles/" + id).header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(carJson(plate, 70.00)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dailyRate").value(70.00));

        mockMvc.perform(delete("/api/vehicles/" + id).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/vehicles/" + id).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void regularUserCannotChangeTheFleet() throws Exception {
        mockMvc.perform(post("/api/vehicles").header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON).content(carJson("USR-001", 40.00)))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/vehicles/1").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void motorbikeAndVanAreStoredWithTheirOwnFields() throws Exception {
        mockMvc.perform(post("/api/vehicles").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"MOTORBIKE","brand":"Yamaha","model":"MT-07","year":2023,
                                 "plate":"MB-%s","dailyRate":30.00,"engineCc":689}"""
                                .formatted(UUID.randomUUID().toString().substring(0, 6))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("MOTORBIKE"))
                .andExpect(jsonPath("$.engineCc").value(689));

        mockMvc.perform(post("/api/vehicles").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"VAN","brand":"Ford","model":"Transit","year":2022,
                                 "plate":"VN-%s","dailyRate":65.00,"cargoCapacityKg":1200}"""
                                .formatted(UUID.randomUUID().toString().substring(0, 6))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cargoCapacityKg").value(1200));
    }

    @Test
    void missingTypeSpecificFieldIsRejected() throws Exception {
        mockMvc.perform(post("/api/vehicles").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"VAN\",\"brand\":\"Ford\",\"model\":\"Transit\",\"year\":2022,"
                                + "\"plate\":\"VN-MISSING\",\"dailyRate\":65.00}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Field 'cargoCapacityKg' is required for type VAN"));
    }

    @Test
    void invalidBodyAndDuplicatePlateAreRejected() throws Exception {
        mockMvc.perform(post("/api/vehicles").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"CAR\",\"brand\":\"\",\"year\":1900,\"dailyRate\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.brand").exists())
                .andExpect(jsonPath("$.errors.dailyRate").exists());

        String plate = "DUP-" + UUID.randomUUID().toString().substring(0, 6);
        mockMvc.perform(post("/api/vehicles").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(carJson(plate, 50.00)))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/vehicles").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(carJson(plate, 50.00)))
                .andExpect(status().isConflict());
    }

    private String carJson(String plate, double dailyRate) {
        return """
                {"type":"CAR","brand":"Toyota","model":"Corolla","year":2022,"plate":"%s",
                 "dailyRate":%s,"seats":5,"transmission":"AUTOMATIC"}""".formatted(plate, dailyRate);
    }

    private String token(String path, String body) throws Exception {
        String response = mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.accessToken");
    }
}
