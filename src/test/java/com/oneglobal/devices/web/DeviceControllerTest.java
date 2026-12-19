package com.oneglobal.devices.web;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import com.oneglobal.devices.domain.Device;
import com.oneglobal.devices.domain.DeviceState;
import com.oneglobal.devices.exception.DeviceNotFoundException;
import com.oneglobal.devices.exception.DeviceInUseException;
import com.oneglobal.devices.service.DeviceService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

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
}