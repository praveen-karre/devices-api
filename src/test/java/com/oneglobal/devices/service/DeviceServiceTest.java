package com.oneglobal.devices.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.oneglobal.devices.domain.Device;
import com.oneglobal.devices.domain.DeviceState;
import com.oneglobal.devices.exception.DeviceNotFoundException;
import com.oneglobal.devices.persistence.DeviceRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DeviceServiceTest {

    @Mock
    private DeviceRepository deviceRepository;

    private DeviceService deviceService;

    @BeforeEach
    void setUp() {
        deviceService = new DeviceService(deviceRepository);
    }

    @Test
    void createDefaultsNullStateToAvailable() {
        // Echo the entity back so we can check what the service actually built.
        when(deviceRepository.save(any(Device.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Device created = deviceService.create("Pixel 9", "Google", null);

        assertThat(created.getName()).isEqualTo("Pixel 9");
        assertThat(created.getBrand()).isEqualTo("Google");
        assertThat(created.getState()).isEqualTo(DeviceState.AVAILABLE);
        verify(deviceRepository).save(any(Device.class));
        verifyNoMoreInteractions(deviceRepository);
    }

    @Test
    void createPreservesExplicitState() {
        when(deviceRepository.save(any(Device.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Device created = deviceService.create("ThinkPad X1", "Lenovo", DeviceState.IN_USE);

        assertThat(created.getName()).isEqualTo("ThinkPad X1");
        assertThat(created.getBrand()).isEqualTo("Lenovo");
        assertThat(created.getState()).isEqualTo(DeviceState.IN_USE);
        verify(deviceRepository).save(any(Device.class));
        verifyNoMoreInteractions(deviceRepository);
    }

    @Test
    void getByIdReturnsDeviceWhenPresent() {
        UUID id = UUID.randomUUID();
        Device expected = new Device("iPhone 17", "Apple", DeviceState.AVAILABLE);
        when(deviceRepository.findById(id)).thenReturn(Optional.of(expected));

        Device actual = deviceService.getById(id);

        assertThat(actual).isSameAs(expected);
        verify(deviceRepository).findById(id);
        verifyNoMoreInteractions(deviceRepository);
    }

    @Test
    void getByIdThrowsWhenMissing() {
        UUID id = UUID.randomUUID();
        when(deviceRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deviceService.getById(id))
                .isInstanceOf(DeviceNotFoundException.class)
                // Keep the ID in the message so logs/errors are easy to trace.
                .hasMessageContaining(id.toString());
        verify(deviceRepository).findById(id);
        verifyNoMoreInteractions(deviceRepository);
    }

    @Test
    void listWithoutFiltersReturnsAll() {
        List<Device> devices = List.of(
                new Device("A", "BrandA", DeviceState.AVAILABLE),
                new Device("B", "BrandB", DeviceState.IN_USE)
        );
        when(deviceRepository.findAll()).thenReturn(devices);

        assertThat(deviceService.list(null, null)).containsExactlyElementsOf(devices);
        verify(deviceRepository).findAll();
        // Catch accidental extra queries on the unfiltered path.
        verifyNoMoreInteractions(deviceRepository);
    }

    @Test
    void listByBrandDelegatesToIgnoreCaseQuery() {
        List<Device> devices = List.of(new Device("A", "Acme", DeviceState.AVAILABLE));
        when(deviceRepository.findByBrandIgnoreCase("acme")).thenReturn(devices);

        assertThat(deviceService.list("acme", null)).containsExactlyElementsOf(devices);
        verify(deviceRepository).findByBrandIgnoreCase("acme");
        verifyNoMoreInteractions(deviceRepository);
    }

    @Test
    void listByStateDelegatesToStateQuery() {
        List<Device> devices = List.of(new Device("A", "Acme", DeviceState.IN_USE));
        when(deviceRepository.findByState(DeviceState.IN_USE)).thenReturn(devices);

        assertThat(deviceService.list(null, DeviceState.IN_USE)).containsExactlyElementsOf(devices);
        verify(deviceRepository).findByState(DeviceState.IN_USE);
        verifyNoMoreInteractions(deviceRepository);
    }

    @Test
    void listByBrandAndStateFiltersMatches() {
        Device match = new Device("Match", "Acme", DeviceState.IN_USE);
        Device nonMatch = new Device("Skip", "Acme", DeviceState.AVAILABLE);
        // Service queries by brand first and narrows by state in memory.
        when(deviceRepository.findByBrandIgnoreCase("Acme")).thenReturn(List.of(match, nonMatch));

        assertThat(deviceService.list("Acme", DeviceState.IN_USE)).containsExactly(match);
        verify(deviceRepository).findByBrandIgnoreCase("Acme");
        verifyNoMoreInteractions(deviceRepository);
    }
}