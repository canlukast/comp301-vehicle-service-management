package edu.yeditepe.comp301.vehicle.client;

import edu.yeditepe.comp301.vehicle.exception.RemoteServiceUnavailableException;
import edu.yeditepe.comp301.vehicle.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Component
public class PartsInventoryClient {
    private final RestClient client;

    public PartsInventoryClient(RestClient.Builder b, @Value("${parts.inventory.base-url}") String url) {
        client = b.baseUrl(url).build();
    }

    public PartResponse getPart(Long id) {
        try {
            return client.get()
                    .uri("/api/parts/{id}", id)
                    .retrieve()
                    .body(PartResponse.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Part not found in inventory: " + id);
        } catch (ResourceAccessException ex) {
            throw new RemoteServiceUnavailableException("Parts inventory service is unavailable");
        }
    }

    public AvailabilityResponse checkAvailability(Long id, int quantity) {
        try {
            return client.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/parts/{id}/availability")
                            .queryParam("quantity", quantity)
                            .build(id))
                    .retrieve()
                    .body(AvailabilityResponse.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Part not found in inventory: " + id);
        } catch (ResourceAccessException ex) {
            throw new RemoteServiceUnavailableException("Parts inventory service is unavailable");
        }
    }

    public record PartResponse(Long id, String partName, BigDecimal unitPrice, int availableQuantity) {
    }

    public record AvailabilityResponse(Long partId, int requestedQuantity, int availableQuantity, boolean available) {
    }
}