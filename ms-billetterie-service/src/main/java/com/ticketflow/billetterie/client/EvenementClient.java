package com.ticketflow.billetterie.client;

import com.ticketflow.billetterie.dto.EvenementDto;
import com.ticketflow.billetterie.dto.PlacesRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "ms-evenement-service")
public interface EvenementClient {

    @GetMapping("/evenements/{id}")
    EvenementDto getEvenement(@PathVariable("id") Long id);

    @PatchMapping("/evenements/{id}/categories/{catId}/places")
    void modifierPlaces(@PathVariable("id") Long id, @PathVariable("catId") Long catId,
                        @RequestBody PlacesRequest request);
}
