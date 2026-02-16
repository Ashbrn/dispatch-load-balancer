package com.freight.dispatch.service;

import com.freight.dispatch.dto.DispatchPlanResponse;
import com.freight.dispatch.dto.OrderRequest;
import com.freight.dispatch.dto.VehicleRequest;

import java.util.List;

public interface DispatchService {

    void addOrders(List<OrderRequest> orders);

    void addVehicles(List<VehicleRequest> vehicles);

    DispatchPlanResponse generateDispatchPlan();
}
