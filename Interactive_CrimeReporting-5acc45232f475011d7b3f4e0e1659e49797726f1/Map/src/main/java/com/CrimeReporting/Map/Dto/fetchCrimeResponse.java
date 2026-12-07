package com.CrimeReporting.Map.Dto;

import com.CrimeReporting.Map.Enums.ReportStatus;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;

@Data
@Setter
@Getter
public class fetchCrimeResponse {
    private String type;
    private String description;
    private double latitude;
    private double longitude;
    private Timestamp reported;
    private ReportStatus status;
}
