package com.example.authentication_service.service;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;

@Service
public class CustomOidcUserService extends OidcUserService {

    private final JwtDecoder jwtDecoder;
    @Value("${spring.security.oauth2.client.registration.keycloak.client-id}")
    private String resourceId;

    @Value("${spring.security.oauth2.client.provider.keycloak.user-name-attribute}")
    private String principleAttribute;

    public CustomOidcUserService(JwtDecoder jwtDecoder) {
        this.jwtDecoder = jwtDecoder;
    }

    private Set<GrantedAuthority> extractKeycloakRoles(String accessToken) {
        Jwt jwt = jwtDecoder.decode(accessToken);

        Map<String, Object> resourceAccess = jwt.getClaims();
        Map<String, Object> resource;

        Collection<String> resourceRoles;

        if (jwt.getClaim("resource_access") != null) {
            resourceAccess = jwt.getClaim("resource_access");

            if (resourceAccess.get(resourceId) == null) {
                return Set.of();
            } else {
                resource = (Map<String, Object>) resourceAccess.get(resourceId);
                resourceRoles = (Collection<String>) resource.get("roles");
                return resourceRoles.stream().map((role) -> new SimpleGrantedAuthority("ROLE_" + role))
                        .collect(Collectors.toSet());
            }
        } else {
            return Set.of();
        }
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser =  super.loadUser(userRequest);

        String accessToken = userRequest.getAccessToken().getTokenValue();
        Set<GrantedAuthority> keycloakRoles = this.extractKeycloakRoles(accessToken);
        keycloakRoles.add(oidcUser.getAuthorities().iterator().next());

        return new DefaultOidcUser(
                keycloakRoles,
                oidcUser.getIdToken(),
                oidcUser.getUserInfo()
        );
    }
}
