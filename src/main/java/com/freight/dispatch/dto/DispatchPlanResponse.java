package com.freight.dispatch.dto;

import java.util.ArrayList;
import java.util.List;

public class DispatchPlanResponse {

    private List<VehicleAssignment> assignments;
    private List<String> unassignedOrderIds;
    private int totalOrders;
    private int totalVehicles;
    private int assignedCount;
    private int unassignedCount;

    public DispatchPlanResponse() {
        this.assignments = new ArrayList<>();
        this.unassignedOrderIds = new ArrayList<>();
    }

    public DispatchPlanResponse(List<VehicleAssignment> assignments, List<String> unassignedOrderIds,
            int totalOrders, int totalVehicles, int assignedCount, int unassignedCount) {
        this.assignments = assignments != null ? assignments : new ArrayList<>();
        this.unassignedOrderIds = unassignedOrderIds != null ? unassignedOrderIds : new ArrayList<>();
        this.totalOrders = totalOrders;
        this.totalVehicles = totalVehicles;
        this.assignedCount = assignedCount;
        this.unassignedCount = unassignedCount;
    }

    public List<VehicleAssignment> getAssignments() {
        return assignments;
    }

    public void setAssignments(List<VehicleAssignment> assignments) {
        this.assignments = assignments;
    }

    public List<String> getUnassignedOrderIds() {
        return unassignedOrderIds;
    }

    public void setUnassignedOrderIds(List<String> unassignedOrderIds) {
        this.unassignedOrderIds = unassignedOrderIds;
    }

    public int getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(int totalOrders) {
        this.totalOrders = totalOrders;
    }

    public int getTotalVehicles() {
        return totalVehicles;
    }

    public void setTotalVehicles(int totalVehicles) {
        this.totalVehicles = totalVehicles;
    }

    public int getAssignedCount() {
        return assignedCount;
    }

    public void setAssignedCount(int assignedCount) {
        this.assignedCount = assignedCount;
    }

    public int getUnassignedCount() {
        return unassignedCount;
    }

    public void setUnassignedCount(int unassignedCount) {
        this.unassignedCount = unassignedCount;
    }
}
