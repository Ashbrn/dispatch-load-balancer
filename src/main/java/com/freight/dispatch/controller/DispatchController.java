package com.freight.dispatch.controller;

import com.freight.dispatch.dto.DispatchPlanResponse;
import com.freight.dispatch.dto.OrderRequest;
import com.freight.dispatch.dto.VehicleRequest;
import com.freight.dispatch.service.DispatchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dispatch")
public class DispatchController {

    private final DispatchService dispatchService;

    public DispatchController(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @PostMapping("/orders")
    public ResponseEntity<Map<String, String>> addOrders(
            @RequestBody @Valid List<OrderRequest> orders) {
        dispatchService.addOrders(orders);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Successfully added " + orders.size() + " order(s)"));
    }

    @PostMapping("/vehicles")
    public ResponseEntity<Map<String, String>> addVehicles(
            @RequestBody @Valid List<VehicleRequest> vehicles) {
        dispatchService.addVehicles(vehicles);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Successfully added " + vehicles.size() + " vehicle(s)"));
    }

    @GetMapping("/plan")
    public ResponseEntity<DispatchPlanResponse> getDispatchPlan() {
        DispatchPlanResponse plan = dispatchService.generateDispatchPlan();
        return ResponseEntity.ok(plan);
    }
}
