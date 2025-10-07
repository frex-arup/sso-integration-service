# Multi-Provider SSO Demo

A Spring Boot application demonstrating Single Sign-On (SSO) integration with multiple OAuth2 providers:
- **RealMe** (New Zealand government identity service)
- **Microsoft Entra ID** (for multi-tenant organizational accounts)
- **Google** (Google OAuth2/OpenID Connect)

## Features

- ✅ Multi-provider OAuth2 authentication
- ✅ Provider-specific token handling
- ✅ Dynamic user attribute extraction
- ✅ Modern, responsive UI with Bootstrap
- ✅ Comprehensive error handling
- ✅ Session management

## Technology Stack

- **Java 25**
- **Spring Boot 3.5.6**
- **Spring Security 6**
- **OAuth2 Client**
- **Thymeleaf** (templating)
- **Bootstrap 5** (UI framework)
- **Maven** (build tool)

## Project Structure

```
src/
├── main/
│   ├── java/com/elvi/auth/
│   │   ├── config/
│   │   │   ├── SecurityConfig.java              # Security configuration
│   │   │   ├── MultiProviderTokenResponseClient.java  # Multi-provider token client
│   │   │   └── RealMeTokenResponseClient.java   # Legacy RealMe-specific client
│   │   └── controller/
│   │       └── AuthController.java              # Main controller
│   └── resources/
│       ├── templates/                           # Thymeleaf templates
│       │   ├── home.html                       # Dashboard page
│       │   ├── login.html                      # Login page with provider selection
│       │   ├── user-info.html                  # User information page
│       │   └── index.html                      # Landing page
│       └── application.yml                     # Application configuration
├── MICROSOFT_ENTRA_SETUP.md                   # Microsoft setup guide
└── README.md                                   # This file
```

## Quick Start

### Prerequisites

1. Java 25 or higher
2. Maven 3.6+
3. Configured OAuth2 providers (see setup guides below)

### Running the Application

1. **Clone the repository** (if applicable)
2. **Configure OAuth2 providers** (see configuration section below)
3. **Run the application**:
   ```bash
   ./mvnw spring-boot:run
   ```
4. **Access the application**: Navigate to `http://localhost:8080`

## Configuration

### RealMe Configuration

The RealMe configuration is already set up in `application.yml`. Update the client credentials if needed:

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          realme:
            client-id: YOUR_REALME_CLIENT_ID
            client-secret: YOUR_REALME_CLIENT_SECRET
```

### Microsoft Entra ID Configuration

Follow the detailed setup guide in [MICROSOFT_ENTRA_SETUP.md](MICROSOFT_ENTRA_SETUP.md) to configure Microsoft Entra ID.

Update the following values in `application.yml`:

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          microsoft:
            client-id: YOUR_MICROSOFT_CLIENT_ID
            client-secret: YOUR_MICROSOFT_CLIENT_SECRET
        provider:
          microsoft:
            authorization-uri: https://login.microsoftonline.com/organizations/oauth2/v2.0/authorize
            token-uri: https://login.microsoftonline.com/organizations/oauth2/v2.0/token
            jwk-set-uri: https://login.microsoftonline.com/organizations/discovery/v2.0/keys
```

### Google OAuth2 Configuration

To set up Google OAuth2:

1. **Create Google OAuth2 Client**:
   - Go to [Google Cloud Console](https://console.cloud.google.com/)
   - Navigate to **APIs & Services** → **Credentials**
   - Click **Create Credentials** → **OAuth client ID**
   - Select **Web application** as application type
   - Add authorized redirect URI: `http://localhost:8080/login/oauth2/code/google`
   - Copy the generated Client ID and Client Secret

2. **Update configuration** in `application.yml`:

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: YOUR_GOOGLE_CLIENT_ID
            client-secret: YOUR_GOOGLE_CLIENT_SECRET
```

**Note**: The Google provider configuration uses standard endpoints and is pre-configured in the application.

## Architecture

### Multi-Provider Token Handling

The application uses a `MultiProviderTokenResponseClient` that handles different token response formats:

- **RealMe**: Uses `id_token` as the access token
- **Microsoft**: Uses standard `access_token`
- **Google**: Uses standard `access_token`

### Provider Detection

The `AuthController` automatically detects the authentication provider based on:
1. Token issuer (`iss` claim)
2. Provider-specific attributes (e.g., `acr` for RealMe, `tid` for Microsoft, `email_verified` for Google)

### User Attribute Mapping

Different providers return user information in different formats. The application normalizes these attributes:

| Attribute | RealMe | Microsoft | Google | Fallback |
|-----------|---------|-----------|---------|----------|
| Name | `name` | `name`, `preferred_username` | `name` | `given_name + family_name` |
| Email | `email` | `email`, `preferred_username` | `email` | - |
| Given Name | `given_name` | `given_name` | `given_name` | - |
| Family Name | `family_name` | `family_name` | `family_name` | - |

## Security Features

- **OAuth2 Authorization Code Flow**: Secure authentication flow
- **CSRF Protection**: Disabled for OAuth2 endpoints (as per OAuth2 spec)
- **Session Management**: Proper session invalidation on logout
- **Token Validation**: Automatic JWT validation using provider's JWK sets

## API Endpoints

| Endpoint | Description | Authentication |
|----------|-------------|----------------|
| `/` | Landing page | Public |
| `/login` | Login page with provider selection | Public |
| `/home` | User dashboard | Authenticated |
| `/user-info` | Detailed user information | Authenticated |
| `/logout` | Logout and session cleanup | Authenticated |
| `/oauth2/authorization/{provider}` | OAuth2 authorization initiation | Public |

## Development

### Adding New Providers

To add a new OAuth2 provider:

1. **Add configuration** in `application.yml`
2. **Update `MultiProviderTokenResponseClient`** if custom token handling is needed
3. **Update `AuthController`** provider detection and attribute extraction methods
4. **Update login template** to include the new provider button

### Debugging

Enable debug logging:

```yaml
logging:
  level:
    org.springframework.security: DEBUG
    org.springframework.security.oauth2: DEBUG
```

### Testing

Run tests:
```bash
./mvnw test
```

## Deployment

### Environment Variables

For production, use environment variables for sensitive configuration:

```bash
export REALME_CLIENT_ID=your_realme_client_id
export REALME_CLIENT_SECRET=your_realme_client_secret
export MICROSOFT_CLIENT_ID=your_microsoft_client_id
export MICROSOFT_CLIENT_SECRET=your_microsoft_client_secret
export GOOGLE_CLIENT_ID=your_google_client_id
export GOOGLE_CLIENT_SECRET=your_google_client_secret
```

### Production Considerations

1. **HTTPS**: Enable HTTPS in production
2. **Domain Configuration**: Update redirect URIs for your production domain
3. **Session Store**: Consider using Redis or database for session storage in clustered environments
4. **Monitoring**: Add application monitoring and health checks

## Troubleshooting

### Common Issues

1. **Invalid Redirect URI**: Ensure redirect URIs match exactly between your app registration and application.yml
2. **Token Validation Errors**: Check that JWK Set URIs are accessible and correct
3. **Attribute Mapping**: Different providers may return different attribute names

### Debug Steps

1. Check application logs for detailed error messages
2. Verify OAuth2 provider configuration in their respective admin consoles
3. Use browser developer tools to inspect OAuth2 flows
4. Enable Spring Security debug logging

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is for demonstration purposes. Please ensure compliance with your organization's policies and the terms of service of the OAuth2 providers you integrate with.

## Support

For issues related to:
- **RealMe**: Contact RealMe support or refer to their documentation
- **Microsoft Entra ID**: Refer to [Microsoft documentation](https://docs.microsoft.com/en-us/azure/active-directory-b2c/)
- **Google OAuth2**: Refer to [Google Identity documentation](https://developers.google.com/identity/protocols/oauth2)
- **Application Issues**: Check the troubleshooting section above

## Changelog

### v1.1.0
- Added Google OAuth2/OpenID Connect support
- Enhanced provider detection for Google
- Updated UI with Google sign-in button
- Extended user attribute mapping for Google

### v1.0.0
- Initial implementation with RealMe SSO
- Added Microsoft Entra ID support
- Multi-provider token handling
- Responsive UI with provider selection
- Comprehensive documentation
