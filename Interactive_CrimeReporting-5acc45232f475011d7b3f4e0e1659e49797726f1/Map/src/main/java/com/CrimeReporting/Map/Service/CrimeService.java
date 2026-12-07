package com.CrimeReporting.Map.Service;

import com.CrimeReporting.Map.Dto.CrimeRequest;
import com.CrimeReporting.Map.Dto.fetchCrimeRequest;
import com.CrimeReporting.Map.Dto.fetchCrimeResponse;
import com.CrimeReporting.Map.Entitiies.Crime;
import com.CrimeReporting.Map.Enums.ReportStatus;
import com.CrimeReporting.Map.Repository.CrimeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CrimeService {

    @Autowired
    private CrimeRepository crimeRepository;

    @Autowired
    private ValidationService validationService;

    @Autowired
    private GeoService geoService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public void saveCrime(CrimeRequest request){

        int trustScore = validationService.validation(request);

        Crime crime = new Crime();
        crime.setDescription(request.getDescription());
        crime.setLongitude(request.getLongitude());
        crime.setLatitude(request.getLatitude());
        crime.setType(request.getType());
        crime.setTrustScore(trustScore);

        if(trustScore >= 70){
            crime.setReportStatus(ReportStatus.VERIFIED);
        }
        else if(trustScore >= 40){
            crime.setReportStatus(ReportStatus.PENDING);
        }
        else{
            crime.setReportStatus(ReportStatus.REJECTED);
        }
        List<String> users = geoService.getNearbyActiveUsers(
                crime.getLatitude(),
                crime.getLongitude(),
                5.0
        );

        for(String userId : users){

            messagingTemplate.convertAndSendToUser(
                    userId,
                    "/queue/crimes",
                    crime
            );
        }

        crimeRepository.save(crime);
    }

    public List<fetchCrimeResponse> fetchCrime(fetchCrimeRequest request){

        List<Crime> crimes = getFilteredCrimes(
                request.getLatitude(),
                request.getLongitude(),
                request.getDistance(),
                request.getType(),
                24
        );

        List<fetchCrimeResponse> result = new ArrayList<>();

        for(Crime crime : crimes){
            fetchCrimeResponse response = new fetchCrimeResponse();

            response.setStatus(crime.getReportStatus());
            response.setType(crime.getType());
            response.setLongitude(crime.getLongitude());
            response.setLatitude(crime.getLatitude());
            response.setDescription(crime.getDescription());
            response.setReported(crime.getCreatedAt());

            result.add(response);
        }

        return result;
    }

    public List<Crime> getFilteredCrimes(double lat,
                                         double lng,
                                         double radius,
                                         String type,
                                         int hours) {

        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(hours);

        List<Crime> crimes = crimeRepository.findAll();

        return crimes.stream()
                .filter(crime -> {

                    boolean isRecent =
                            crime.getCreatedAt().toLocalDateTime().isAfter(cutoffTime);

                    boolean typeMatch =
                            (type == null || type.isEmpty()) ||
                                    crime.getType().equalsIgnoreCase(type);

                    boolean withinRadius =
                            calculateDistance(lat, lng,
                                    crime.getLatitude(),
                                    crime.getLongitude()) <= radius;

                    return isRecent && typeMatch && withinRadius;
                })
                .toList();
    }

    private double calculateDistance(double lat1, double lon1,
                                     double lat2, double lon2) {

        final int R = 6371;

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }
}