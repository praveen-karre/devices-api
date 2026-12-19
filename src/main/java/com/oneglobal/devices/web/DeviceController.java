package com.oneglobal.devices.web;

import com.oneglobal.devices.domain.Device;
import com.oneglobal.devices.domain.DeviceState;
import com.oneglobal.devices.dto.DeviceRequest;
import com.oneglobal.devices.dto.DeviceResponse;
import com.oneglobal.devices.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/devices")
@Tag(name="Devices", description = "Device inventory endpoints")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService){
        this.deviceService = deviceService;
    }

    @PostMapping
    @Operation(summary = "Create a device")
    @ApiResponse(responseCode="201", description = "Device Created")
    public ResponseEntity<DeviceResponse> create(@Valid @RequestBody DeviceRequest deviceRequest){
        Device created = deviceService.create(deviceRequest.name(),
                deviceRequest.brand(),
                deviceRequest.state());
        //Build the location of the current request so reverse proxies/ports stay accurate
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(DeviceResponse.from(created));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single device by id")
    public DeviceResponse getById(@PathVariable Long id) {
        return DeviceResponse.from(deviceService.getById(id));
    }

    @GetMapping
    @Operation(summary = "List devices with optional brand and state filters")
    public List<DeviceResponse> list(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) DeviceState state
    ){
        return deviceService.list(brand, state).stream()
                .map(DeviceResponse::from)
                .toList();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a single device")
    public ResponseEntity<Void> deleteDevice(@PathVariable Long id){
        deviceService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
