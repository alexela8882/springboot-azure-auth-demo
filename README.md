# Frontend to Spring Boot API Flow with Azure AD

This document describes the authentication and API access flow between a Next.js frontend and a Spring Boot backend protected by Azure AD.

## Flow Steps

1. **User Authentication in Frontend**
   - The user logs in via Next.js using NextAuth.
   - NextAuth redirects the user to Azure AD for authentication.
   - Azure AD validates the user credentials.
   - On success, Azure AD returns an access token (for the Spring Boot API) and an ID token.
   - NextAuth stores the access token in the session.

2. **Frontend Accesses Spring Boot API**
   - Frontend makes API requests to Spring Boot endpoints.
   - Each request includes the access token in the `Authorization` header: 
     ```http
     Authorization: Bearer <access_token>
     ```

3. **Spring Boot Validates Azure Token**
   - Spring Boot is configured as an OAuth2 Resource Server.
   - It validates the JWT token by checking:
     - Signature
     - Issuer (`iss`) matches Azure AD tenant
     - Audience (`aud`) matches the Spring Boot API
   - If valid, the API responds with the requested data.
   - If invalid or missing, the API responds with `401 Unauthorized`.

4. **Frontend Receives API Response**
   - Valid token: frontend displays API data.
   - Invalid/missing token: frontend handles the error or prompts re-login.

## ASCII Flow Diagram

```
[User] 
   │
   │  Login
   ▼
[Next.js + NextAuth]  --(redirect)-->  [Azure AD]
   │                                  │
   │  Access Token + ID Token         │
   ◀---------------------------------┘
   │
   │  Call API with Bearer Token
   ▼
[Spring Boot API] --(validate JWT)--> [Azure AD keys]
   │
   │  200 OK / 401 Unauthorized
   ▼
[Next.js frontend displays data]
```

## Critical Spring Boot Configuration

### 1. Maven Dependencies
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

### 2. `application.yml`
```yaml
server:
  port: 8081

spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          # Tenant-based issuer (v2.0 endpoint)
          issuer-uri: https://sts.windows.net/ee2fc0c6-4a49-4dfe-bcd0-a9b735f30129/
          audiences: api://393bd73e-ac09-4f31-a723-f4e981a027ce
```

### 3. Security Configuration
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/public/**").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> {})
            );
        
        return http.build();
    }
}
```

### Notes
- Replace `<YOUR_TENANT_ID>` with your Azure AD tenant ID.
- The issuer URI must match the `iss` claim in the access token.
- Public endpoints (like `/public/**`) should be permitted explicitly; all other endpoints require a valid JWT token.

