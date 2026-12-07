package com.CrimeReporting.Map.Service;

import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.GeoOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class GeoService {
    private static final String GEO_KEY = "users:geo";
    private static final String ACTIVE_KEY = "users:active";

    private RedisTemplate<String , Object> redisTemplate;

    public void saveUserLocation(UUID userid , double lat , double lng){
        GeoOperations<String , Object> geoOp = redisTemplate.opsForGeo();

        geoOp.add(GEO_KEY , new Point(lat , lng) , userid.toString());

        redisTemplate.opsForValue().set(ACTIVE_KEY + ":" + userid ,"active" , Duration.ofSeconds(30));
    }

    public void refreshLocation(UUID userId){
        redisTemplate.expire(
                ACTIVE_KEY + ":" + userId ,
                Duration.ofSeconds(30)
        );
    }

    public boolean isActive(String userId){
        return redisTemplate.hasKey(ACTIVE_KEY + ":" + userId);
    }

    public List<String> getNearbyActiveUsers(double lat, double lng, double radiusKm) {

        GeoOperations<String, Object> geoOps = redisTemplate.opsForGeo();

        Circle area = new Circle(
                new Point(lng, lat),
                new Distance(radiusKm, Metrics.KILOMETERS)
        );

        GeoResults<RedisGeoCommands.GeoLocation<Object>> results =
                geoOps.radius(GEO_KEY, area);

        if (results == null) return List.of();

        return results.getContent()
                .stream()
                .map(r -> r.getContent().getName().toString())
                .filter(this::isActive) // 🔥 filter inactive users
                .collect(Collectors.toList());
    }
    public void removeUser(UUID userId) {
        redisTemplate.opsForGeo().remove(GEO_KEY, userId.toString());
        redisTemplate.delete(ACTIVE_KEY + ":" + userId);
    }

}
