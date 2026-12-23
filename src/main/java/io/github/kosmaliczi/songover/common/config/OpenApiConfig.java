package io.github.kosmaliczi.songover.common.config;

import io.github.kosmaliczi.songover.common.security.CurrentUser;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.OAuthFlow;
import io.swagger.v3.oas.models.security.OAuthFlows;
import io.swagger.v3.oas.models.security.Scopes;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class OpenApiConfig {

    private static final String SECURITY_SCHEME = "keycloak";

    static {
        SpringDocUtils.getConfig().addRequestWrapperToIgnore(CurrentUser.class);
    }

    @Bean
    OpenAPI openApi(@Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String issuerUri) {
        String openIdConnect = issuerUri + "/protocol/openid-connect";
        OAuthFlow authorizationCode = new OAuthFlow()
                .authorizationUrl(openIdConnect + "/auth")
                .tokenUrl(openIdConnect + "/token")
                .scopes(new Scopes().addString("openid", "OpenID Connect"));
        SecurityScheme keycloak = new SecurityScheme()
                .type(SecurityScheme.Type.OAUTH2)
                .flows(new OAuthFlows().authorizationCode(authorizationCode));
        return new OpenAPI()
                .info(new Info().title("Songover API").version("v1"))
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME, keycloak))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME));
    }
}
