package com.global.devices.dto;

import com.global.devices.domain.DeviceState;
import jakarta.validation.constraints.Size;

public record PatchDeviceRequest(
        @Size(max = 120) String name,
        @Size(max = 120) String brand,
        DeviceState state
) {}
