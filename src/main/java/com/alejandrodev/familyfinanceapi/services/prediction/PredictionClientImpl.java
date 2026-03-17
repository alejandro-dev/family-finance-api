package com.alejandrodev.familyfinanceapi.services.prediction;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.JsonNode;
import com.alejandrodev.familyfinanceapi.dto.prediction.PredictionRequestDTO;

@Service
public class PredictionClientImpl implements IPredictionClient {

   private final RestClient restClient;
   private final String predictionBaseUrl;

   /**
    * Constructor for PredictionClientImpl.
    *
    * @param restClientBuilder Builder for creating REST clients.
    * @param predictionBaseUrl Base URL for the prediction service.
    * @param connectTimeoutMs Connection timeout in milliseconds.
    * @param readTimeoutMs Read timeout in milliseconds.
    */
   public PredictionClientImpl(RestClient.Builder restClientBuilder, @Value("${app.prediction.base-url:http://localhost:8000}") String predictionBaseUrl, @Value("${app.prediction.connect-timeout-ms:3000}") int connectTimeoutMs, @Value("${app.prediction.read-timeout-ms:10000}") int readTimeoutMs) {
      // Creamos un cliente REST con un timeout de conexión y lectura de 3000 ms y 10000 ms respectivamente
      SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
      requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
      requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

      // Creamos el cliente REST con el factory de solicitudes y el URI del servidor de predicciones
      this.restClient = restClientBuilder
            .requestFactory(requestFactory)
            .build();
      this.predictionBaseUrl = predictionBaseUrl;
   }

   /**
    * Method to make a prediction using the prediction service.
    *
    * @param request the prediction request data.
    * @return the prediction result.
    */
   @Override
   public JsonNode predict(PredictionRequestDTO request) {
      // Construimos la URL de la solicitud
      String uri = UriComponentsBuilder.fromHttpUrl(this.predictionBaseUrl)
            .path("/predict")
            .queryParam("family_id", request.familyId())
            .queryParamIfPresent("family_member_id", java.util.Optional.ofNullable(request.familyMemberId()))
            .queryParamIfPresent("category_id", java.util.Optional.ofNullable(request.categoryId()))
            .toUriString();
      System.out.println(uri);
      try {
         // Realizamos la solicitud GET al servidor de predicciones
         return this.restClient.get()
               .uri(uri)
               .retrieve()
               .body(JsonNode.class);

      } catch (ResourceAccessException ex) {
         throw new RuntimeException("Prediction service is unavailable or timed out", ex);

      } catch (RuntimeException ex) {
         throw new RuntimeException("Prediction service request failed", ex);
      }
   }
}
