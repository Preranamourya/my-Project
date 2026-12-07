package com.CrimeReporting.Map.Dto;

import lombok.Data;
import lombok.Getter;

@Data
@Getter
public class fetchCrimeRequest {
    private double latitude;
    private double longitude;
    private int distance;
    private String type;
}
