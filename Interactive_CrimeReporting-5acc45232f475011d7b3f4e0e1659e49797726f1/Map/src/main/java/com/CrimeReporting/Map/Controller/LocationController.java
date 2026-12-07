package com.CrimeReporting.Map.Controller;

import com.CrimeReporting.Map.Dto.HeartbeatMessage;
import com.CrimeReporting.Map.Dto.LocationMessage;
import com.CrimeReporting.Map.Service.GeoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

import java.util.UUID;

@Controller
public class LocationController {

    @Autowired
    private GeoService geoService ;

    @MessageMapping("/location")
    public void updateLocation(LocationMessage message) {

        geoService.saveUserLocation(
                UUID.fromString(message.getUserId()),
                message.getLatitude(),
                message.getLongitude()
        );
    }

    // 💓 Heartbeat (keep user alive)
    @MessageMapping("/heartbeat")
    public void heartbeat(HeartbeatMessage message) {

        geoService.refreshLocation(
                UUID.fromString(message.getUserId())
        );
    }

}
