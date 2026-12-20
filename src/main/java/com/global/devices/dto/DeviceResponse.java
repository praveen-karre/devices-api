package com.global.devices.dto;

import com.global.devices.domain.Device;
import com.global.devices.domain.DeviceState;

import java.time.OffsetDateTime;

public record DeviceResponse(
        Long id,
        String name,
        String brand,
        DeviceState state,
        OffsetDateTime createdAt
) {
    public static DeviceResponse from(Device device) {
        return new DeviceResponse(
                device.getId(),
                device.getName(),
                device.getBrand(),
                device.getState(),
                device.getCreatedAt()
        );
    }
}
