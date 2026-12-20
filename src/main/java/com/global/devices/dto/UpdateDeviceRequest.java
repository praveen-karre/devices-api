package com.global.devices.dto;

import com.global.devices.domain.DeviceState;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateDeviceRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 120) String brand,
        @NotNull DeviceState state
) {}
