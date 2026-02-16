package com.freight.dispatch.service.impl;

import com.freight.dispatch.dto.DispatchPlanResponse;
import com.freight.dispatch.dto.OrderRequest;
import com.freight.dispatch.dto.VehicleAssignment;
import com.freight.dispatch.dto.VehicleRequest;
import com.freight.dispatch.entity.Order;
import com.freight.dispatch.entity.Priority;
import com.freight.dispatch.entity.Vehicle;
import com.freight.dispatch.exception.DuplicateResourceException;
import com.freight.dispatch.exception.InvalidInputException;
import com.freight.dispatch.exception.ResourceNotFoundException;
import com.freight.dispatch.service.DispatchService;
import com.freight.dispatch.util.HaversineUtil;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DispatchServiceImpl implements DispatchService {

    private final Map<String, Order> orderStore = new ConcurrentHashMap<>();
    private final Map<String, Vehicle> vehicleStore = new ConcurrentHashMap<>();

    @Override
    public void addOrders(List<OrderRequest> orders) {
        if (orders == null || orders.isEmpty()) {
            throw new InvalidInputException("Orders list cannot be null or empty");
        }

        for (OrderRequest request : orders) {
            validatePriority(request.getPriority());

            if (orderStore.containsKey(request.getOrderId())) {
                throw new DuplicateResourceException(
                        "Duplicate order ID: " + request.getOrderId());
            }

            Order order = new Order(
                    request.getOrderId(),
                    request.getLatitude(),
                    request.getLongitude(),
                    request.getAddress(),
                    request.getPackageWeight(),
                    Priority.valueOf(request.getPriority().toUpperCase()));

            orderStore.put(order.getOrderId(), order);
        }
    }

    @Override
    public void addVehicles(List<VehicleRequest> vehicles) {
        if (vehicles == null || vehicles.isEmpty()) {
            throw new InvalidInputException("Vehicles list cannot be null or empty");
        }

        for (VehicleRequest request : vehicles) {
            if (vehicleStore.containsKey(request.getVehicleId())) {
                throw new DuplicateResourceException(
                        "Duplicate vehicle ID: " + request.getVehicleId());
            }

            Vehicle vehicle = new Vehicle(
                    request.getVehicleId(),
                    request.getCapacity(),
                    request.getCurrentLatitude(),
                    request.getCurrentLongitude(),
                    request.getCurrentAddress());

            vehicleStore.put(vehicle.getVehicleId(), vehicle);
        }
    }

    @Override
    public DispatchPlanResponse generateDispatchPlan() {
        if (orderStore.isEmpty()) {
            throw new ResourceNotFoundException("No orders available. Please add orders first.");
        }
        if (vehicleStore.isEmpty()) {
            throw new ResourceNotFoundException("No vehicles available. Please add vehicles first.");
        }

        List<Order> sortedOrders = orderStore.values().stream()
                .sorted(Comparator.comparingInt(o -> o.getPriority().getWeight()))
                .toList();

        List<VehicleState> vehicleStates = vehicleStore.values().stream()
                .map(VehicleState::new)
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));

        List<String> unassignedOrderIds = new ArrayList<>();
        int assignedCount = 0;

        for (Order order : sortedOrders) {
            VehicleState bestVehicle = findBestVehicle(order, vehicleStates);

            if (bestVehicle != null) {
                assignOrderToVehicle(order, bestVehicle);
                assignedCount++;
            } else {
                unassignedOrderIds.add(order.getOrderId());
            }
        }

        List<VehicleAssignment> assignments = vehicleStates.stream()
                .map(this::toVehicleAssignment)
                .toList();

        return new DispatchPlanResponse(
                assignments,
                unassignedOrderIds,
                sortedOrders.size(),
                vehicleStates.size(),
                assignedCount,
                unassignedOrderIds.size());
    }

    private VehicleState findBestVehicle(Order order, List<VehicleState> vehicleStates) {
        VehicleState bestVehicle = null;
        double bestDistance = Double.MAX_VALUE;

        for (VehicleState state : vehicleStates) {
            double remainingCapacity = state.vehicle.getCapacity() - state.totalLoad;

            if (remainingCapacity < order.getPackageWeight()) {
                continue;
            }

            double distance = HaversineUtil.calculateDistance(
                    state.lastLatitude, state.lastLongitude,
                    order.getLatitude(), order.getLongitude());

            if (isBetterAssignment(distance, state, bestDistance, bestVehicle)) {
                bestDistance = distance;
                bestVehicle = state;
            }
        }

        return bestVehicle;
    }

    private boolean isBetterAssignment(double distance, VehicleState candidate,
            double bestDistance, VehicleState currentBest) {
        if (currentBest == null) {
            return true;
        }

        int distanceComparison = Double.compare(distance, bestDistance);

        if (distanceComparison < 0) {
            return true;
        }

        if (distanceComparison == 0) {
            int loadComparison = Double.compare(candidate.totalLoad, currentBest.totalLoad);

            if (loadComparison < 0) {
                return true;
            }

            if (loadComparison == 0) {
                return candidate.vehicle.getVehicleId()
                        .compareTo(currentBest.vehicle.getVehicleId()) < 0;
            }
        }

        return false;
    }

    private void assignOrderToVehicle(Order order, VehicleState vehicleState) {
        double distance = HaversineUtil.calculateDistance(
                vehicleState.lastLatitude, vehicleState.lastLongitude,
                order.getLatitude(), order.getLongitude());

        vehicleState.totalDistance += distance;
        vehicleState.totalLoad += order.getPackageWeight();
        vehicleState.lastLatitude = order.getLatitude();
        vehicleState.lastLongitude = order.getLongitude();
        vehicleState.assignedOrders.add(order);
    }

    private VehicleAssignment toVehicleAssignment(VehicleState state) {
        List<VehicleAssignment.OrderDetail> orderDetails = state.assignedOrders.stream()
                .map(order -> new VehicleAssignment.OrderDetail(
                        order.getOrderId(),
                        order.getLatitude(),
                        order.getLongitude(),
                        order.getAddress(),
                        order.getPackageWeight(),
                        order.getPriority().name()))
                .toList();

        return new VehicleAssignment(
                state.vehicle.getVehicleId(),
                state.vehicle.getCapacity(),
                state.vehicle.getCurrentAddress(),
                orderDetails,
                Math.round(state.totalLoad * 100.0) / 100.0,
                Math.round(state.totalDistance * 100.0) / 100.0);
    }

    private void validatePriority(String priority) {
        try {
            Priority.valueOf(priority.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidInputException(
                    "Invalid priority value: " + priority + ". Must be HIGH, MEDIUM, or LOW");
        }
    }

    private static class VehicleState {
        final Vehicle vehicle;
        final List<Order> assignedOrders;
        double totalLoad;
        double totalDistance;
        double lastLatitude;
        double lastLongitude;

        VehicleState(Vehicle vehicle) {
            this.vehicle = vehicle;
            this.assignedOrders = new ArrayList<>();
            this.totalLoad = 0.0;
            this.totalDistance = 0.0;
            this.lastLatitude = vehicle.getCurrentLatitude();
            this.lastLongitude = vehicle.getCurrentLongitude();
        }
    }
}
