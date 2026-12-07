package com.CrimeReporting.Map.Dto;

import lombok.Data;
import lombok.Getter;

import java.util.UUID;

@Data
@Getter
public class CrimeRequest {
    private UUID userId;
    private String type;
    private String description ;
    private double latitude;
    private double longitude;
}
