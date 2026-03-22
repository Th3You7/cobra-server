package com.cobra.server.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DeviceCheckRequest {

    @NotBlank
    @JsonProperty("device_key")
    private String deviceKey;

    @JsonProperty("mac_address")
    private String macAddress;

    @JsonProperty("os_name")
    private String osName;

    @JsonProperty("os_version")
    private String osVersion;

    @JsonProperty("device_model")
    private String deviceModel;

    private String manufacturer;
    private String brand;

    @JsonProperty("app_version")
    private String appVersion;

    @JsonProperty("ip_address")
    private String ipAddress;

    @JsonProperty("is_physical_device")
    private Boolean physicalDevice;
}
