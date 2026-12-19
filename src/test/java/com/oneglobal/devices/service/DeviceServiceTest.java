package com.oneglobal.devices.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.oneglobal.devices.domain.Device;
import com.oneglobal.devices.domain.DeviceState;
import com.oneglobal.devices.exception.DeviceInUseException;
import com.oneglobal.devices.exception.DeviceNotFoundException;
import com.oneglobal.devices.persistence.DeviceRepository;

import java.util.List;
import java.util.Optional;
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
        Long id = 42L;
        Device expected = new Device("iPhone 17", "Apple", DeviceState.AVAILABLE);
        when(deviceRepository.findById(id)).thenReturn(Optional.of(expected));

        Device actual = deviceService.getById(id);

        assertThat(actual).isSameAs(expected);
        verify(deviceRepository).findById(id);
        verifyNoMoreInteractions(deviceRepository);
    }

    @Test
    void getByIdThrowsWhenMissing() {
        Long id = 999L;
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

    @Test
    void deleteByIdThrowsNotFoundWhenMissing() {
        when(deviceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(DeviceNotFoundException.class, () -> deviceService.deleteById(99L));
        verify(deviceRepository, never()).delete(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void deleteByIdThrowsConflictWhenInUse() {
        Device inUse = new Device("Pixel 9", "Google", DeviceState.IN_USE);
        when(deviceRepository.findById(2L)).thenReturn(Optional.of(inUse));
        assertThrows(DeviceInUseException.class, () -> deviceService.deleteById(2L));
        verify(deviceRepository, never()).delete(inUse);
    }

    @Test
    void deleteByIdDeletesWhenAvailable() {
        Device available = new Device("ThinkPad X1", "Lenovo", DeviceState.AVAILABLE);
        when(deviceRepository.findById(1L)).thenReturn(Optional.of(available));
        deviceService.deleteById(1L);
        verify(deviceRepository).deleteById(1L);
    }
}