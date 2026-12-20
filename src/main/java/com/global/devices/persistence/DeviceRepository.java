package com.global.devices.persistence;

import com.global.devices.domain.Device;
import com.global.devices.domain.DeviceState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeviceRepository extends JpaRepository<Device, Long> {
    List<Device> findByBrandIgnoreCase(String brand);
    List<Device> findByState(DeviceState state);
}
