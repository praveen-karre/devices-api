package com.oneglobal.devices.dto;

import com.oneglobal.devices.domain.DeviceState;
import jakarta.validation.constraints.Size;

public record PatchDeviceRequest(
        @Size(max = 120) String name,
        @Size(max = 120) String brand,
        DeviceState state
) {}
