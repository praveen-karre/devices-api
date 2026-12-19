package com.oneglobal.devices.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import com.oneglobal.devices.domain.Device;
import com.oneglobal.devices.domain.DeviceState;
import com.oneglobal.devices.dto.PatchDeviceRequest;
import com.oneglobal.devices.dto.UpdateDeviceRequest;
import com.oneglobal.devices.exception.DeviceNotFoundException;
import com.oneglobal.devices.exception.DeviceInUseException;
import com.oneglobal.devices.service.DeviceService;

import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

@WebMvcTest(DeviceController.class)
class DeviceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Slice test only; real service/repo wiring stays out of the way.
    @MockitoBean
    private DeviceService deviceService;

    @Test
    void createReturns201AndLocation() throws Exception {
        Device saved = new Device("Pixel 9", "Google", DeviceState.AVAILABLE);
        when(deviceService.create("Pixel 9", "Google", null)).thenReturn(saved);

        mockMvc.perform(post("/api/v1/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Pixel 9","brand":"Google"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Pixel 9"))
                .andExpect(jsonPath("$.state").value("AVAILABLE"));
    }

    @Test
    void createRejectsBlankNameWith400() throws Exception {
        mockMvc.perform(post("/api/v1/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"  ","brand":"Google"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getByIdReturns404WhenMissing() throws Exception {
        Long id = 999L;
        when(deviceService.getById(id)).thenThrow(new DeviceNotFoundException(id));

        mockMvc.perform(get("/api/v1/devices/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void listPassesBrandAndStateFilters() throws Exception {
        Device device = new Device("ThinkPad X1", "Lenovo", DeviceState.IN_USE);
        when(deviceService.list("Lenovo", DeviceState.IN_USE)).thenReturn(List.of(device));

        mockMvc.perform(get("/api/v1/devices")
                        .param("brand", "Lenovo")
                        .param("state", "IN_USE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].brand").value("Lenovo"))
                .andExpect(jsonPath("$[0].state").value("IN_USE"));

        verify(deviceService).list("Lenovo", DeviceState.IN_USE);
    }

    @Test
    void deleteReturns204WhenAvailable() throws Exception {
        Long id = 1L;
        doNothing().when(deviceService).deleteById(id);

        mockMvc.perform(delete("/api/v1/devices/{id}", id))
                .andExpect(status().isNoContent());
        verify(deviceService).deleteById(id);
    }

    @Test
    void deleteReturns404WhenMissing() throws Exception {
        Long id = 999L;
        doThrow(new DeviceNotFoundException(id)).when(deviceService).deleteById(id);

        mockMvc.perform(delete("/api/v1/devices/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.type").value("https://api.oneglobal.com/problems/device-not-found"));
    }

    @Test
    void deleteReturns409WhenInUse() throws Exception {
        Long id = 2L;
        doThrow(new DeviceInUseException("Device is IN_USE")).when(deviceService).deleteById(id);

        mockMvc.perform(delete("/api/v1/devices/{id}", id))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.type").value("https://api.oneglobal.com/problems/device-in-use"));
    }

    // --- PUT /api/v1/devices/{id} ---

    @Test
    void replaceDeviceReturns200AndProblemDetailContractFields() throws Exception {
        OffsetDateTime createdAt = OffsetDateTime.parse("2026-01-10T10:00:00Z");
        Device updated = deviceWith(1L, "ThinkPad X1", "Lenovo", DeviceState.IN_USE, createdAt);
        when(deviceService.replace(eq(1L), any(UpdateDeviceRequest.class))).thenReturn(updated);

        mockMvc.perform(put("/api/v1/devices/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"ThinkPad X1","brand":"Lenovo","state":"IN_USE"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("ThinkPad X1"))
                .andExpect(jsonPath("$.brand").value("Lenovo"))
                .andExpect(jsonPath("$.state").value("IN_USE"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void replaceDeviceReturns400ProblemDetailOnMissingRequiredField() throws Exception {
        mockMvc.perform(put("/api/v1/devices/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","brand":"Lenovo","state":"AVAILABLE"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(deviceService);
    }

    @Test
    void replaceDeviceReturns404ProblemDetailWhenMissing() throws Exception {
        when(deviceService.replace(eq(99L), any(UpdateDeviceRequest.class)))
                .thenThrow(new DeviceNotFoundException(99L));

        mockMvc.perform(put("/api/v1/devices/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"ThinkPad X1","brand":"Lenovo","state":"AVAILABLE"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void replaceDeviceReturns409ProblemDetailWhenInUseIdentityChanged() throws Exception {
        when(deviceService.replace(eq(1L), any(UpdateDeviceRequest.class)))
                .thenThrow(new DeviceInUseException("Cannot modify name or brand while IN_USE"));

        mockMvc.perform(put("/api/v1/devices/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Other","brand":"Lenovo","state":"IN_USE"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    // --- PATCH /api/v1/devices/{id} ---

    @Test
    void patchDeviceReturns200OnPartialUpdate() throws Exception {
        OffsetDateTime createdAt = OffsetDateTime.parse("2026-01-10T10:00:00Z");
        Device updated = deviceWith(1L, "ThinkPad X1", "Lenovo", DeviceState.AVAILABLE, createdAt);
        when(deviceService.patch(eq(1L), any(PatchDeviceRequest.class))).thenReturn(updated);

        mockMvc.perform(patch("/api/v1/devices/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"state":"AVAILABLE"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.state").value("AVAILABLE"));
    }

    @Test
    void patchDeviceReturns400ProblemDetailOnBlankField() throws Exception {
        when(deviceService.patch(eq(1L), any(PatchDeviceRequest.class)))
                .thenThrow(new IllegalArgumentException("Device name must not be blank"));

        mockMvc.perform(patch("/api/v1/devices/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"   "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void patchDeviceReturns404ProblemDetailWhenMissing() throws Exception {
        when(deviceService.patch(eq(99L), any(PatchDeviceRequest.class)))
                .thenThrow(new DeviceNotFoundException(99L));

        mockMvc.perform(patch("/api/v1/devices/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"state":"AVAILABLE"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void patchDeviceReturns409ProblemDetailWhenInUseIdentityChanged() throws Exception {
        when(deviceService.patch(eq(1L), any(PatchDeviceRequest.class)))
                .thenThrow(new DeviceInUseException("Cannot modify name or brand while IN_USE"));

        mockMvc.perform(patch("/api/v1/devices/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"brand":"Dell"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    // Test fixture builder: populates DB-managed fields (id, createdAt) for slice assertions.
    private static Device deviceWith(
            Long id, String name, String brand, DeviceState state, OffsetDateTime createdAt) {
        Device device = new Device(name, brand, state);
        ReflectionTestUtils.setField(device, "id", id);
        ReflectionTestUtils.setField(device, "createdAt", createdAt);
        return device;
    }
}