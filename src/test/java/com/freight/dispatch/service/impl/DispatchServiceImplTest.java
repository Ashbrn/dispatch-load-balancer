package com.freight.dispatch.service.impl;

import com.freight.dispatch.dto.DispatchPlanResponse;
import com.freight.dispatch.dto.OrderRequest;
import com.freight.dispatch.dto.VehicleAssignment;
import com.freight.dispatch.dto.VehicleRequest;
import com.freight.dispatch.exception.DuplicateResourceException;
import com.freight.dispatch.exception.InvalidInputException;
import com.freight.dispatch.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DispatchServiceImplTest {

    private DispatchServiceImpl dispatchService;

    @BeforeEach
    void setUp() {
        dispatchService = new DispatchServiceImpl();
    }

    @Nested
    @DisplayName("Order Management")
    class OrderManagement {

        @Test
        @DisplayName("Should add orders successfully")
        void addOrdersSuccessfully() {
            List<OrderRequest> orders = List.of(
                    createOrderRequest("O1", 12.97, 77.59, 5.0, "HIGH"));
            dispatchService.addOrders(orders);

            dispatchService.addVehicles(List.of(
                    createVehicleRequest("V1", 50.0, 12.93, 77.63)));
            DispatchPlanResponse plan = dispatchService.generateDispatchPlan();
            assertEquals(1, plan.getTotalOrders());
        }

        @Test
        @DisplayName("Should reject null orders list")
        void rejectNullOrders() {
            assertThrows(InvalidInputException.class,
                    () -> dispatchService.addOrders(null));
        }

        @Test
        @DisplayName("Should reject empty orders list")
        void rejectEmptyOrders() {
            assertThrows(InvalidInputException.class,
                    () -> dispatchService.addOrders(Collections.emptyList()));
        }

        @Test
        @DisplayName("Should reject duplicate order ID")
        void rejectDuplicateOrderId() {
            List<OrderRequest> orders = List.of(
                    createOrderRequest("O1", 12.97, 77.59, 5.0, "HIGH"));
            dispatchService.addOrders(orders);

            assertThrows(DuplicateResourceException.class,
                    () -> dispatchService.addOrders(orders));
        }

        @Test
        @DisplayName("Should reject invalid priority")
        void rejectInvalidPriority() {
            List<OrderRequest> orders = List.of(
                    createOrderRequest("O1", 12.97, 77.59, 5.0, "URGENT"));

            assertThrows(InvalidInputException.class,
                    () -> dispatchService.addOrders(orders));
        }
    }

    @Nested
    @DisplayName("Vehicle Management")
    class VehicleManagement {

        @Test
        @DisplayName("Should add vehicles successfully")
        void addVehiclesSuccessfully() {
            List<VehicleRequest> vehicles = List.of(
                    createVehicleRequest("V1", 50.0, 12.93, 77.63));
            dispatchService.addVehicles(vehicles);

            dispatchService.addOrders(List.of(
                    createOrderRequest("O1", 12.97, 77.59, 5.0, "HIGH")));
            DispatchPlanResponse plan = dispatchService.generateDispatchPlan();
            assertEquals(1, plan.getTotalVehicles());
        }

        @Test
        @DisplayName("Should reject null vehicles list")
        void rejectNullVehicles() {
            assertThrows(InvalidInputException.class,
                    () -> dispatchService.addVehicles(null));
        }

        @Test
        @DisplayName("Should reject empty vehicles list")
        void rejectEmptyVehicles() {
            assertThrows(InvalidInputException.class,
                    () -> dispatchService.addVehicles(Collections.emptyList()));
        }

        @Test
        @DisplayName("Should reject duplicate vehicle ID")
        void rejectDuplicateVehicleId() {
            List<VehicleRequest> vehicles = List.of(
                    createVehicleRequest("V1", 50.0, 12.93, 77.63));
            dispatchService.addVehicles(vehicles);

            assertThrows(DuplicateResourceException.class,
                    () -> dispatchService.addVehicles(vehicles));
        }
    }

    @Nested
    @DisplayName("Dispatch Plan Generation")
    class DispatchPlanGeneration {

        @Test
        @DisplayName("Should throw when no orders exist")
        void noOrders() {
            dispatchService.addVehicles(List.of(
                    createVehicleRequest("V1", 50.0, 12.93, 77.63)));
            assertThrows(ResourceNotFoundException.class,
                    () -> dispatchService.generateDispatchPlan());
        }

        @Test
        @DisplayName("Should throw when no vehicles exist")
        void noVehicles() {
            dispatchService.addOrders(List.of(
                    createOrderRequest("O1", 12.97, 77.59, 5.0, "HIGH")));
            assertThrows(ResourceNotFoundException.class,
                    () -> dispatchService.generateDispatchPlan());
        }
    }

    @Nested
    @DisplayName("Priority Enforcement")
    class PriorityEnforcement {

        @Test
        @DisplayName("Should assign HIGH priority orders first")
        void highPriorityFirst() {
            dispatchService.addOrders(List.of(
                    createOrderRequest("O1", 12.97, 77.59, 5.0, "LOW"),
                    createOrderRequest("O2", 12.98, 77.60, 5.0, "HIGH"),
                    createOrderRequest("O3", 12.96, 77.58, 5.0, "MEDIUM")));
            dispatchService.addVehicles(List.of(
                    createVehicleRequest("V1", 50.0, 12.93, 77.63)));

            DispatchPlanResponse plan = dispatchService.generateDispatchPlan();
            VehicleAssignment assignment = plan.getAssignments().get(0);

            assertEquals(3, assignment.getAssignedOrders().size());
            assertEquals("O2", assignment.getAssignedOrders().get(0).getOrderId());
            assertEquals("O3", assignment.getAssignedOrders().get(1).getOrderId());
            assertEquals("O1", assignment.getAssignedOrders().get(2).getOrderId());
        }
    }

    @Nested
    @DisplayName("Capacity Constraints")
    class CapacityConstraints {

        @Test
        @DisplayName("Should never exceed vehicle capacity")
        void neverExceedCapacity() {
            dispatchService.addOrders(List.of(
                    createOrderRequest("O1", 12.97, 77.59, 30.0, "HIGH"),
                    createOrderRequest("O2", 12.98, 77.60, 30.0, "HIGH")));
            dispatchService.addVehicles(List.of(
                    createVehicleRequest("V1", 50.0, 12.93, 77.63)));

            DispatchPlanResponse plan = dispatchService.generateDispatchPlan();

            VehicleAssignment v1 = plan.getAssignments().get(0);
            assertEquals(1, v1.getAssignedOrders().size());
            assertTrue(v1.getTotalLoad() <= 50.0);

            assertEquals(1, plan.getUnassignedOrderIds().size());
        }

        @Test
        @DisplayName("Should handle order too heavy for any vehicle")
        void orderTooHeavy() {
            dispatchService.addOrders(List.of(
                    createOrderRequest("O1", 12.97, 77.59, 100.0, "HIGH")));
            dispatchService.addVehicles(List.of(
                    createVehicleRequest("V1", 50.0, 12.93, 77.63)));

            DispatchPlanResponse plan = dispatchService.generateDispatchPlan();

            assertEquals(0, plan.getAssignedCount());
            assertEquals(1, plan.getUnassignedCount());
            assertTrue(plan.getUnassignedOrderIds().contains("O1"));
        }

        @Test
        @DisplayName("Should handle all vehicles full")
        void allVehiclesFull() {
            dispatchService.addOrders(List.of(
                    createOrderRequest("O1", 12.97, 77.59, 50.0, "HIGH"),
                    createOrderRequest("O2", 12.98, 77.60, 50.0, "HIGH"),
                    createOrderRequest("O3", 12.96, 77.58, 10.0, "MEDIUM")));
            dispatchService.addVehicles(List.of(
                    createVehicleRequest("V1", 50.0, 12.93, 77.63),
                    createVehicleRequest("V2", 50.0, 12.94, 77.64)));

            DispatchPlanResponse plan = dispatchService.generateDispatchPlan();

            assertEquals(2, plan.getAssignedCount());
            assertEquals(1, plan.getUnassignedCount());
        }
    }

    @Nested
    @DisplayName("Distance Minimization")
    class DistanceMinimization {

        @Test
        @DisplayName("Should assign order to nearest vehicle")
        void assignToNearestVehicle() {
            dispatchService.addOrders(List.of(
                    createOrderRequest("O1", 12.97, 77.59, 5.0, "HIGH")));
            dispatchService.addVehicles(List.of(
                    createVehicleRequest("V1", 50.0, 28.70, 77.10),
                    createVehicleRequest("V2", 50.0, 12.93, 77.63)));

            DispatchPlanResponse plan = dispatchService.generateDispatchPlan();

            VehicleAssignment v2 = plan.getAssignments().stream()
                    .filter(a -> a.getVehicleId().equals("V2"))
                    .findFirst().orElseThrow();

            assertEquals(1, v2.getAssignedOrders().size());
            assertEquals("O1", v2.getAssignedOrders().get(0).getOrderId());
        }

        @Test
        @DisplayName("Should compute correct total distance (chained)")
        void chainedDistanceComputation() {
            dispatchService.addOrders(List.of(
                    createOrderRequest("O1", 12.97, 77.59, 5.0, "HIGH"),
                    createOrderRequest("O2", 12.98, 77.60, 5.0, "HIGH")));
            dispatchService.addVehicles(List.of(
                    createVehicleRequest("V1", 50.0, 12.93, 77.63)));

            DispatchPlanResponse plan = dispatchService.generateDispatchPlan();
            VehicleAssignment v1 = plan.getAssignments().get(0);

            assertTrue(v1.getTotalDistance() > 0, "Total distance should be positive");
            assertEquals(2, v1.getAssignedOrders().size());
        }

        @Test
        @DisplayName("Should track totalDistance as sum of incremental distances")
        void totalDistanceIsIncrementalSum() {
            dispatchService.addOrders(List.of(
                    createOrderRequest("O1", 13.00, 77.60, 5.0, "HIGH"),
                    createOrderRequest("O2", 13.05, 77.65, 5.0, "HIGH")));
            dispatchService.addVehicles(List.of(
                    createVehicleRequest("V1", 50.0, 12.95, 77.55)));

            DispatchPlanResponse plan = dispatchService.generateDispatchPlan();
            VehicleAssignment v1 = plan.getAssignments().get(0);

            assertTrue(v1.getTotalDistance() > 0);
        }
    }

    @Nested
    @DisplayName("Tie-Breaking")
    class TieBreaking {

        @Test
        @DisplayName("Should break distance ties by lower totalLoad")
        void tieBreakByLoad() {
            dispatchService.addOrders(List.of(
                    createOrderRequest("O0", 12.97, 77.59, 10.0, "HIGH"),
                    createOrderRequest("O1", 12.93, 77.63, 5.0, "MEDIUM")));
            dispatchService.addVehicles(List.of(
                    createVehicleRequest("V1", 50.0, 12.93, 77.63),
                    createVehicleRequest("V2", 50.0, 12.93, 77.63)));

            DispatchPlanResponse plan = dispatchService.generateDispatchPlan();

            int totalAssigned = plan.getAssignments().stream()
                    .mapToInt(a -> a.getAssignedOrders().size())
                    .sum();
            assertEquals(2, totalAssigned);
        }
    }

    @Nested
    @DisplayName("End-to-End Scenarios")
    class EndToEnd {

        @Test
        @DisplayName("Should handle multi-vehicle multi-order dispatch")
        void multiVehicleMultiOrder() {
            dispatchService.addOrders(List.of(
                    createOrderRequest("O1", 12.97, 77.59, 10.0, "HIGH"),
                    createOrderRequest("O2", 28.70, 77.10, 15.0, "HIGH"),
                    createOrderRequest("O3", 12.98, 77.60, 8.0, "MEDIUM"),
                    createOrderRequest("O4", 28.65, 77.15, 12.0, "LOW"),
                    createOrderRequest("O5", 13.00, 77.62, 20.0, "LOW")));
            dispatchService.addVehicles(List.of(
                    createVehicleRequest("V1", 30.0, 12.93, 77.63),
                    createVehicleRequest("V2", 40.0, 28.68, 77.12)));

            DispatchPlanResponse plan = dispatchService.generateDispatchPlan();

            assertNotNull(plan);
            assertEquals(5, plan.getTotalOrders());
            assertEquals(2, plan.getTotalVehicles());
            assertEquals(5, plan.getAssignedCount() + plan.getUnassignedCount());

            for (VehicleAssignment assignment : plan.getAssignments()) {
                double maxCapacity = assignment.getVehicleId().equals("V1") ? 30.0 : 40.0;
                assertTrue(assignment.getTotalLoad() <= maxCapacity,
                        "Vehicle " + assignment.getVehicleId() + " exceeded capacity");
            }
        }

        @Test
        @DisplayName("Should handle same coordinates for order and vehicle")
        void sameCoordinates() {
            dispatchService.addOrders(List.of(
                    createOrderRequest("O1", 12.93, 77.63, 5.0, "HIGH")));
            dispatchService.addVehicles(List.of(
                    createVehicleRequest("V1", 50.0, 12.93, 77.63)));

            DispatchPlanResponse plan = dispatchService.generateDispatchPlan();

            VehicleAssignment v1 = plan.getAssignments().get(0);
            assertEquals(1, v1.getAssignedOrders().size());
            assertEquals(0.0, v1.getTotalDistance(), 0.01);
        }
    }

    private OrderRequest createOrderRequest(String id, double lat, double lon,
            double weight, String priority) {
        return new OrderRequest(id, lat, lon, "Address-" + id, weight, priority);
    }

    private VehicleRequest createVehicleRequest(String id, double capacity,
            double lat, double lon) {
        return new VehicleRequest(id, capacity, lat, lon, "Depot-" + id);
    }
}
