package com.ticketflow.billetterie.client;

import com.ticketflow.billetterie.dto.PaiementDto;
import com.ticketflow.billetterie.dto.PaiementRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ms-paiement-service")
public interface PaiementClient {

    @PostMapping("/paiements")
    PaiementDto payer(@RequestBody PaiementRequest request);

    @PostMapping("/paiements/{id}/remboursement")
    PaiementDto rembourser(@PathVariable("id") Long paiementId);
}
