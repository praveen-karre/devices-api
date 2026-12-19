package com.oneglobal.devices.service;

import com.oneglobal.devices.domain.Device;
import com.oneglobal.devices.domain.DeviceState;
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
}
