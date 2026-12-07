package com.CrimeReporting.Map.Service;

import com.CrimeReporting.Map.Dto.CrimeRequest;
import com.CrimeReporting.Map.Entitiies.Crime;
import com.CrimeReporting.Map.Repository.CrimeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ValidationService {

    @Autowired
    private CrimeRepository crimeRepository;

    public int validation(CrimeRequest request){
        int trustScore = 50;

        trustScore += validateInput(request);

        if (isSpam(request)) {
            trustScore -= 20;
        }

        if (isDuplicate(request)) {
            trustScore -= 30;
        }

        return trustScore;
    }

    public int validateInput(CrimeRequest request){

        int score = 0;

        String description = request.getDescription();
        String type = request.getType();
        double latitude = request.getLatitude();
        double longitude = request.getLongitude();

        if(description != null && !description.isEmpty() &&
                type != null && !type.isEmpty()){
            score += 20;
        }

        if(description != null && description.length() >= 10){
            score += 10;
        }

        if(latitude >= -90 && latitude <= 90 &&
                longitude >= -180 && longitude <= 180){
            score += 10;
        }

        return score;
    }

    public boolean isSpam(CrimeRequest request){

        Timestamp cutoff = Timestamp.valueOf(LocalDateTime.now().minusMinutes(1));

        List<Crime> crimes =
                crimeRepository.findByUser_UserIdAndCreatedAtAfter(
                        request.getUserId(),
                        cutoff
                );

        return crimes.size() >= 3;
    }

    public boolean isDuplicate(CrimeRequest request){

        Timestamp cutoff = Timestamp.valueOf(LocalDateTime.now().minusMinutes(5));

        List<Crime> crimes = crimeRepository.findByCreatedAtAfter(cutoff);

        int duplicate = 0;

        for(Crime crime : crimes){

            double distance = calculateDistance(
                    crime.getLatitude(),
                    crime.getLongitude(),
                    request.getLatitude(),
                    request.getLongitude()
            );

            if(distance <= 2.0 &&
                    crime.getDescription().equalsIgnoreCase(request.getDescription())){
                duplicate++;
            }
        }

        return duplicate >= 2;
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