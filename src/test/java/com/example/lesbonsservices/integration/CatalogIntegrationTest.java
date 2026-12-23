package com.example.lesbonsservices.integration;

import com.example.lesbonsservices.model.Appointment;
import com.example.lesbonsservices.model.enums.StatusEnum;
import com.example.lesbonsservices.repository.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Parcours complet sur une vraie base ; chaque test est annulé à la fin. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CatalogIntegrationTest {

    private static final String PASSWORD = "Passw0rd-test";

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired CategoryRepository categories;
    @Autowired ServiceRepository services;
    @Autowired ProfessionalRepository professionals;
    @Autowired UserRepository users;
    @Autowired AppointmentRepository appointments;
    @Autowired EntityManager entityManager;

    private String user(String email) {
        return """
                {"email":"%s","password":"%s","firstName":"A","lastName":"B","phone":"0612345678"}
                """.formatted(email, PASSWORD);
    }

    private String token(String email) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, PASSWORD)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(body).get("token").asString();
    }

    private String pro(String email, String city) throws Exception {
        mvc.perform(post("/api/auth/pro/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"user":%s,"businessName":"Entreprise test","phone":"0212345678","city":"%s"}
                        """.formatted(user(email), city)))
                .andExpect(status().isCreated());
        entityManager.flush();
        entityManager.clear();
        return token(email);
    }

    private String service() {
        Long category = categories.findAll().getFirst().getId();
        return "{\"name\":\"Prestation\",\"categoryId\":%d,\"durationMinutes\":60,\"price\":30}".formatted(category);
    }

    private long createService(String token) throws Exception {
        String body = mvc.perform(post("/api/professionals/services").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(service()))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        entityManager.flush();
        entityManager.clear();
        return json.readTree(body).get("id").asLong();
    }

    @Test
    void visitorFindsProByCityAndCategoryWithoutPrivateData() throws Exception {
        createService(pro("a@it.test", "Testville"));
        Long category = categories.findAll().getFirst().getId();

        String body = mvc.perform(get("/api/public/professionals").param("city", "testville")
                        .param("categoryId", category.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.items[0].minPrice").value(30))
                .andReturn().getResponse().getContentAsString();
        assertThat(body).doesNotContain("0212345678", "a@it.test");

        mvc.perform(get("/api/public/professionals").param("city", "Ailleurs"))
                .andExpect(jsonPath("$.totalItems").value(0));
        mvc.perform(get("/api/public/professionals/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/public/professionals").param("categoryId", "abc")).andExpect(status().isBadRequest());
    }

    @Test
    void proCannotTouchAnotherProsService() throws Exception {
        long id = createService(pro("owner@it.test", "Testville"));
        String intruder = pro("intruder@it.test", "Testville");

        mvc.perform(put("/api/professionals/services/" + id).header("Authorization", intruder)
                        .contentType(MediaType.APPLICATION_JSON).content(service()))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/professionals/services/" + id).header("Authorization", intruder))
                .andExpect(status().isNotFound());
        assertThat(services.findById(id).orElseThrow().getIsActive()).isTrue();
    }

    @Test
    void deletedServiceDisappearsButIsKept() throws Exception {
        String token = pro("del@it.test", "Testville");
        long id = createService(token);

        mvc.perform(delete("/api/professionals/services/" + id).header("Authorization", token))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/professionals/services").header("Authorization", token))
                .andExpect(jsonPath("$.length()").value(0));
        assertThat(services.findById(id)).isPresent();
    }

    @Test
    void clientAndVisitorCannotManageServices() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(user("c@it.test")))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/professionals/services").header("Authorization", token("c@it.test"))
                        .contentType(MediaType.APPLICATION_JSON).content(service()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/professionals/services").contentType(MediaType.APPLICATION_JSON).content(service()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void appointmentCreationDateIsFilled() throws Exception {
        long serviceId = createService(pro("rdv@it.test", "Testville"));
        var service = services.findById(serviceId).orElseThrow();

        Appointment appointment = new Appointment();
        appointment.setStatus(StatusEnum.EN_ATTENTE);
        appointment.setStartDateTime(LocalDateTime.now().plusDays(1));
        appointment.setEndDateTime(LocalDateTime.now().plusDays(1).plusHours(1));
        appointment.setService(service);
        appointment.setProfessional(service.getProfessional());
        appointment.setCustomer(users.findByEmail("rdv@it.test"));

        assertThat(appointments.saveAndFlush(appointment).getCreated()).isNotNull();
    }

    @Test
    void frontendOriginIsAllowedAndOthersAreNot() throws Exception {
        mvc.perform(options("/api/auth/login").header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
        mvc.perform(options("/api/auth/login").header("Origin", "http://evil.test")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }
}
