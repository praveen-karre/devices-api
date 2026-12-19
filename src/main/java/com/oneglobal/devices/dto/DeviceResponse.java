package com.oneglobal.devices.dto;

import com.oneglobal.devices.domain.Device;
import com.oneglobal.devices.domain.DeviceState;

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
