package com.freight.dispatch.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.freight.dispatch.dto.OrderRequest;
import com.freight.dispatch.dto.VehicleRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DispatchControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Test
        @DisplayName("POST /api/dispatch/orders - should return 201 for valid orders")
        void addOrdersSuccess() throws Exception {
                List<OrderRequest> orders = List.of(
                                new OrderRequest("CT-O1", 12.97, 77.59, "Bangalore", 5.0, "HIGH"));

                mockMvc.perform(post("/api/dispatch/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(orders)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.message").exists());
        }

        @Test
        @DisplayName("POST /api/dispatch/orders - should return 400 for invalid order")
        void addOrdersValidationFailure() throws Exception {
                String invalidJson = "[{\"orderId\":\"\",\"latitude\":200,\"packageWeight\":-5}]";

                mockMvc.perform(post("/api/dispatch/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidJson))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/dispatch/orders - should return 400 for malformed JSON")
        void addOrdersMalformedJson() throws Exception {
                mockMvc.perform(post("/api/dispatch/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{invalid json"))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/dispatch/vehicles - should return 201 for valid vehicles")
        void addVehiclesSuccess() throws Exception {
                List<VehicleRequest> vehicles = List.of(
                                new VehicleRequest("CT-V1", 50.0, 12.93, 77.63, "Depot"));

                mockMvc.perform(post("/api/dispatch/vehicles")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(vehicles)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.message").exists());
        }

        @Test
        @DisplayName("POST /api/dispatch/vehicles - should return 400 for invalid vehicle")
        void addVehiclesValidationFailure() throws Exception {
                String invalidJson = "[{\"vehicleId\":\"\",\"capacity\":-1}]";

                mockMvc.perform(post("/api/dispatch/vehicles")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidJson))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("GET /api/dispatch/plan - should return 200 with full dispatch plan")
        void getDispatchPlan() throws Exception {
                List<OrderRequest> orders = List.of(
                                new OrderRequest("CT-O2", 12.97, 77.59, "Bangalore", 5.0, "HIGH"));

                List<VehicleRequest> vehicles = List.of(
                                new VehicleRequest("CT-V2", 50.0, 12.93, 77.63, "Depot"));

                mockMvc.perform(post("/api/dispatch/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(orders)))
                                .andExpect(status().isCreated());

                mockMvc.perform(post("/api/dispatch/vehicles")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(vehicles)))
                                .andExpect(status().isCreated());

                mockMvc.perform(get("/api/dispatch/plan"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.assignments").isArray())
                                .andExpect(jsonPath("$.totalOrders").isNumber())
                                .andExpect(jsonPath("$.totalVehicles").isNumber())
                                .andExpect(jsonPath("$.assignedCount").isNumber())
                                .andExpect(jsonPath("$.unassignedCount").isNumber())
                                .andExpect(jsonPath("$.unassignedOrderIds").isArray());
        }

        @Test
        @DisplayName("GET /api/dispatch/plan - should return dispatch details per vehicle")
        void getDispatchPlanVehicleDetails() throws Exception {
                List<OrderRequest> orders = List.of(
                                new OrderRequest("CT-O3", 12.97, 77.59, "MG Road, Bangalore", 8.0, "MEDIUM"));

                List<VehicleRequest> vehicles = List.of(
                                new VehicleRequest("CT-V3", 50.0, 12.93, 77.63, "Warehouse"));

                mockMvc.perform(post("/api/dispatch/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(orders)))
                                .andExpect(status().isCreated());

                mockMvc.perform(post("/api/dispatch/vehicles")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(vehicles)))
                                .andExpect(status().isCreated());

                mockMvc.perform(get("/api/dispatch/plan"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.assignments[0].vehicleId").exists())
                                .andExpect(jsonPath("$.assignments[0].capacity").isNumber())
                                .andExpect(jsonPath("$.assignments[0].totalLoad").isNumber())
                                .andExpect(jsonPath("$.assignments[0].totalDistance").isNumber())
                                .andExpect(jsonPath("$.assignments[0].assignedOrders").isArray());
        }
}
