package com.freight.dispatch.dto;

import java.util.ArrayList;
import java.util.List;

public class VehicleAssignment {

    private String vehicleId;
    private double capacity;
    private String currentAddress;
    private List<OrderDetail> assignedOrders;
    private double totalLoad;
    private double totalDistance;

    public VehicleAssignment() {
        this.assignedOrders = new ArrayList<>();
    }

    public VehicleAssignment(String vehicleId, double capacity, String currentAddress,
            List<OrderDetail> assignedOrders, double totalLoad, double totalDistance) {
        this.vehicleId = vehicleId;
        this.capacity = capacity;
        this.currentAddress = currentAddress;
        this.assignedOrders = assignedOrders != null ? assignedOrders : new ArrayList<>();
        this.totalLoad = totalLoad;
        this.totalDistance = totalDistance;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(String vehicleId) {
        this.vehicleId = vehicleId;
    }

    public double getCapacity() {
        return capacity;
    }

    public void setCapacity(double capacity) {
        this.capacity = capacity;
    }

    public String getCurrentAddress() {
        return currentAddress;
    }

    public void setCurrentAddress(String currentAddress) {
        this.currentAddress = currentAddress;
    }

    public List<OrderDetail> getAssignedOrders() {
        return assignedOrders;
    }

    public void setAssignedOrders(List<OrderDetail> assignedOrders) {
        this.assignedOrders = assignedOrders;
    }

    public double getTotalLoad() {
        return totalLoad;
    }

    public void setTotalLoad(double totalLoad) {
        this.totalLoad = totalLoad;
    }

    public double getTotalDistance() {
        return totalDistance;
    }

    public void setTotalDistance(double totalDistance) {
        this.totalDistance = totalDistance;
    }

    public static class OrderDetail {

        private String orderId;
        private double latitude;
        private double longitude;
        private String address;
        private double packageWeight;
        private String priority;

        public OrderDetail() {
        }

        public OrderDetail(String orderId, double latitude, double longitude,
                String address, double packageWeight, String priority) {
            this.orderId = orderId;
            this.latitude = latitude;
            this.longitude = longitude;
            this.address = address;
            this.packageWeight = packageWeight;
            this.priority = priority;
        }

        public String getOrderId() {
            return orderId;
        }

        public void setOrderId(String orderId) {
            this.orderId = orderId;
        }

        public double getLatitude() {
            return latitude;
        }

        public void setLatitude(double latitude) {
            this.latitude = latitude;
        }

        public double getLongitude() {
            return longitude;
        }

        public void setLongitude(double longitude) {
            this.longitude = longitude;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public double getPackageWeight() {
            return packageWeight;
        }

        public void setPackageWeight(double packageWeight) {
            this.packageWeight = packageWeight;
        }

        public String getPriority() {
            return priority;
        }

        public void setPriority(String priority) {
            this.priority = priority;
        }
    }
}
