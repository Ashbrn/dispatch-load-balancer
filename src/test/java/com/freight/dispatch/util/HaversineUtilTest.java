package com.freight.dispatch.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HaversineUtilTest {

    private static final double TOLERANCE_KM = 10.0;

    @Test
    @DisplayName("Should return 0 km for same coordinates")
    void samePoint() {
        double distance = HaversineUtil.calculateDistance(12.9716, 77.5946, 12.9716, 77.5946);
        assertEquals(0.0, distance, 0.001);
    }

    @Test
    @DisplayName("Should calculate known distance: New York to Los Angeles (~3944 km)")
    void newYorkToLosAngeles() {
        double distance = HaversineUtil.calculateDistance(
                40.7128, -74.0060,
                34.0522, -118.2437);
        assertEquals(3944.0, distance, TOLERANCE_KM);
    }

    @Test
    @DisplayName("Should calculate known distance: London to Paris (~344 km)")
    void londonToParis() {
        double distance = HaversineUtil.calculateDistance(
                51.5074, -0.1278,
                48.8566, 2.3522);
        assertEquals(344.0, distance, TOLERANCE_KM);
    }

    @Test
    @DisplayName("Should calculate known distance: Mumbai to Delhi (~1153 km)")
    void mumbaiToDelhi() {
        double distance = HaversineUtil.calculateDistance(
                19.0760, 72.8777,
                28.7041, 77.1025);
        assertEquals(1153.0, distance, TOLERANCE_KM);
    }

    @Test
    @DisplayName("Should handle antipodal points (max distance ~20015 km)")
    void antipodalPoints() {
        double distance = HaversineUtil.calculateDistance(0.0, 0.0, 0.0, 180.0);
        assertEquals(20015.0, distance, TOLERANCE_KM);
    }

    @Test
    @DisplayName("Should handle North Pole to South Pole (~20015 km)")
    void poleToPole() {
        double distance = HaversineUtil.calculateDistance(90.0, 0.0, -90.0, 0.0);
        assertEquals(20015.0, distance, TOLERANCE_KM);
    }

    @Test
    @DisplayName("Should calculate short distances correctly")
    void shortDistance() {
        double distance = HaversineUtil.calculateDistance(
                12.9716, 77.5946,
                12.9815, 77.5950);
        assertTrue(distance > 0 && distance < 2.0,
                "Short distance should be between 0 and 2 km, was: " + distance);
    }

    @Test
    @DisplayName("Should handle negative coordinates")
    void negativeCoordinates() {
        double distance = HaversineUtil.calculateDistance(
                -33.8688, 151.2093,
                -37.8136, 144.9631);
        assertEquals(714.0, distance, TOLERANCE_KM);
    }
}
