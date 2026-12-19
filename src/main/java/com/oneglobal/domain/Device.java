package com.oneglobal.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name="devices")
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length =120)
    private String brand;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private DeviceState deviceState;

    @Column(name="created_at", nullable = false, updatable = false, insertable = false)
    private OffsetDateTime createdAt;

    protected Device(){}

    public Device(String name, String brand, DeviceState deviceState){
        this.name = name;
        this.brand=brand;
        this.deviceState = deviceState;
    }

}
