package com.CrimeReporting.Map.Dto;

import lombok.Data;
import lombok.Getter;

import java.util.UUID;

@Data
@Getter
public class LocationMessage {
    private String userId;
    private double latitude;
    private double longitude;
}
