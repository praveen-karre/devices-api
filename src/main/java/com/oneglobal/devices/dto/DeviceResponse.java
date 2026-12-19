package com.oneglobal.devices.dto;

import com.oneglobal.devices.domain.Device;
import com.oneglobal.devices.domain.DeviceState;

public record DeviceResponse(
        Long id,
        String name,
        String brand,
        DeviceState state
) {
    public static DeviceResponse from(Device device) {
        return new DeviceResponse(
                device.getId(),
                device.getName(),
                device.getBrand(),
                device.getState()
        );
    }
}
