package com.oneglobal.devices.persistence;

import com.oneglobal.devices.domain.Device;
import com.oneglobal.devices.domain.DeviceState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DeviceRepository extends JpaRepository<Device, UUID> {
    List<Device> findByBrandIgnoreCase(String brand);
    List<Device> findByState(DeviceState state);
}
