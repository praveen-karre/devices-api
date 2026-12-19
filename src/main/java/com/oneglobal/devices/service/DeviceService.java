package com.oneglobal.devices.service;

import com.oneglobal.devices.domain.Device;
import com.oneglobal.devices.domain.DeviceState;
import com.oneglobal.devices.dto.PatchDeviceRequest;
import com.oneglobal.devices.dto.UpdateDeviceRequest;
import com.oneglobal.devices.exception.DeviceInUseException;
import com.oneglobal.devices.exception.DeviceNotFoundException;
import com.oneglobal.devices.persistence.DeviceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DeviceService {

    private final DeviceRepository deviceRepository;

    public DeviceService(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    @Transactional
    public Device create(String name, String brand, DeviceState state){
        // If no state is sent, start the device off as AVAILABLE.
        DeviceState effectiveState = state != null ? state : DeviceState.AVAILABLE;
        Device device = new Device(name, brand, effectiveState);
        return deviceRepository.save(device);
    }

    public Device getById(Long id) {
        return deviceRepository.findById(id)
                .orElseThrow(() -> new DeviceNotFoundException(id));
    }

    public List<Device> list(String brand, DeviceState state) {
        // Pull by brand, and filter state in memory to keep repo methods simple (-for now).
        if(brand != null && state != null) {
            return deviceRepository.findByBrandIgnoreCase(brand).stream()
                    .filter(device -> device.getState() == state)
                    .toList();
        }
        if(brand != null){
            return deviceRepository.findByBrandIgnoreCase(brand);
        }
        if(state != null) {
            return deviceRepository.findByState(state);
        }
        return deviceRepository.findAll();
    }

    @Transactional
    public void deleteById(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(()-> new DeviceNotFoundException(id));

        if(device.getState() == DeviceState.IN_USE) {
            throw new DeviceInUseException("Can not delete device with id " + id + " while it is in use");
        }

        deviceRepository.deleteById(id);
    }

    // Full replacement (PUT): validates identity delta against IN_USE before mutating;
    // createdAt is intentionally excluded from UpdateDeviceRequest and never touched.
    @Transactional
    public Device replace(Long id, UpdateDeviceRequest request) {
        Device device = findDeviceOrThrow(id);
        String name = request.name().trim();
        String brand = request.brand().trim();

        guardIdentityImmutableWhenInUse(device, name, brand);

        device.setName(name);
        device.setBrand(brand);
        device.setState(request.state());
        return deviceRepository.save(device);
    }

    // Partial update (PATCH): treats null as "omitted", rejects blank non-null strings (400),
    // and enforces the IN_USE guard only when name or brand actually changes.
    @Transactional
    public Device patch(Long id, PatchDeviceRequest request) {
        Device device = findDeviceOrThrow(id);

        String name = normalizeOptionalNonBlank(request.name(), "name");
        String brand = normalizeOptionalNonBlank(request.brand(), "brand");

        guardIdentityImmutableWhenInUse(device, name, brand);

        if (name != null) {
            device.setName(name);
        }
        if (brand != null) {
            device.setBrand(brand);
        }
        if (request.state() != null) {
            device.setState(request.state());
        }
        return deviceRepository.save(device);
    }

    private Device findDeviceOrThrow(Long id) {
        return deviceRepository.findById(id)
                .orElseThrow(() -> new DeviceNotFoundException(id));
    }

    private String normalizeOptionalNonBlank(String value, String field) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Device " + field + " must not be blank");
        }
        return trimmed;
    }

    private void guardIdentityImmutableWhenInUse(Device device, String nextName, String nextBrand) {
        if (device.getState() != DeviceState.IN_USE) {
            return;
        }
        boolean nameChanged = nextName != null && !nextName.equals(device.getName());
        boolean brandChanged = nextBrand != null && !nextBrand.equals(device.getBrand());
        if (nameChanged || brandChanged) {
            throw new DeviceInUseException(
                    "Cannot modify name or brand of device " + device.getId() + " while it is IN_USE");
        }
    }
}
