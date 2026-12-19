package com.oneglobal.devices.dto;

import com.oneglobal.devices.domain.DeviceState;
import jakarta.validation.constraints.NotBlank;

public record DeviceRequest(
        @NotBlank String name,
        @NotBlank String brand,
        //Optional on create, service defaults null to AVAILABLE
        DeviceState state) {
}
