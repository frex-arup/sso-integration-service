package com.elvi.auth.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.endpoint.OAuth2AccessTokenResponseClient;
import org.springframework.security.oauth2.client.endpoint.OAuth2AuthorizationCodeGrantRequest;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.endpoint.OAuth2AccessTokenResponse;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MultiProviderTokenResponseClient implements OAuth2AccessTokenResponseClient<OAuth2AuthorizationCodeGrantRequest> {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public OAuth2AccessTokenResponse getTokenResponse(OAuth2AuthorizationCodeGrantRequest authorizationGrantRequest) {
        ClientRegistration clientRegistration = authorizationGrantRequest.getClientRegistration();
        String registrationId = clientRegistration.getRegistrationId();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();
        requestBody.add("grant_type", "authorization_code");
        requestBody.add("code", authorizationGrantRequest.getAuthorizationExchange().getAuthorizationResponse().getCode());
        requestBody.add("redirect_uri", authorizationGrantRequest.getAuthorizationExchange().getAuthorizationRequest().getRedirectUri());
        requestBody.add("client_id", clientRegistration.getClientId());
        requestBody.add("client_secret", clientRegistration.getClientSecret());

        HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);

        try {
            String responseStr = this.restTemplate.postForObject(clientRegistration.getProviderDetails().getTokenUri(), requestEntity, String.class);
            Map<String, Object> responseMap = objectMapper.readValue(responseStr, new TypeReference<>() {});

            return buildTokenResponse(responseMap, registrationId);

        } catch (RestClientException | java.io.IOException ex) {
            OAuth2Error oauth2Error = new OAuth2Error("invalid_token_response",
                    "An error occurred while attempting to retrieve the OAuth 2.0 Access Token Response: " + ex.getMessage(), null);
            throw new OAuth2AuthenticationException(oauth2Error, oauth2Error.toString(), ex);
        }
    }

    private OAuth2AccessTokenResponse buildTokenResponse(Map<String, Object> responseMap, String registrationId) {
        String accessToken;
        long expiresIn;
        String scope = (String) responseMap.get("scope");
        Set<String> scopes = (scope != null) ? Stream.of(scope.split(" ")).collect(Collectors.toSet()) : Set.of();

        if ("realme".equals(registrationId)) {
            // RealMe specific handling - uses id_token as access token
            accessToken = (String) responseMap.get("id_token");
            expiresIn = responseMap.get("id_token_expires_in") != null ? 
                ((Number) responseMap.get("id_token_expires_in")).longValue() : 3600;
        } else {
            // Standard OAuth2 handling for Microsoft and other providers
            accessToken = (String) responseMap.get("access_token");
            expiresIn = responseMap.get("expires_in") != null ? 
                ((Number) responseMap.get("expires_in")).longValue() : 3600;
        }

        return OAuth2AccessTokenResponse.withToken(accessToken)
                .tokenType(OAuth2AccessToken.TokenType.BEARER)
                .expiresIn(expiresIn)
                .scopes(scopes)
                .additionalParameters(responseMap)
                .build();
    }
}
