# Microsoft Entra ID Setup Guide (Multi-Tenant Organizational)

This guide will help you configure Microsoft Entra ID to allow users from any organization (work or school accounts) to sign into your application.

## Prerequisites

1. An Azure subscription with access to Microsoft Entra ID.
2. Administrative privileges to create and manage app registrations in your tenant.
3. Your Spring Boot application running locally on `http://localhost:8080`.

## Step 1: Register Your Application

1. Sign in to the [Microsoft Entra admin center](https://entra.microsoft.com/) using an account in your home tenant.
2. Navigate to **Identity** > **Applications** > **App registrations**.
3. Click **New registration**.
4. Configure the application:
   - **Name**: `Multi-Provider SSO Demo` (or your preferred name).
   - **Supported account types**: Select **Accounts in any organizational directory (Any Microsoft Entra ID tenant - Multitenant)**.
   - **Redirect URI**:
     - Platform: **Web**
     - URI: `http://localhost:8080/login/oauth2/code/microsoft`
5. Click **Register**.

## Step 2: Configure Application Settings

### 2.1 Get Application (Client) ID
After registration, navigate to the **Overview** page of your new app registration. Copy the **Application (client) ID** and save it. This will be your `client-id` in `application.yml`.

### 2.2 Create a Client Secret
1. In your app registration, navigate to the **Certificates & secrets** blade.
2. Click **New client secret**.
3. Add a description (e.g., "Spring Boot App Secret").
4. Choose an expiration period (e.g., 180 days).
5. Click **Add**.
6. **Important**: Immediately copy the secret **Value** (not the Secret ID). This is your `client-secret` and it will not be shown again.

### 2.3 Verify API Permissions
1. Navigate to the **API permissions** blade.
2. By default, your application should have the `User.Read` permission for Microsoft Graph. This is sufficient for basic sign-in.
3. To retrieve additional user details like email, you may need to add more permissions. The `openid`, `profile`, and `email` scopes are requested by the application and are generally consented to by the user upon sign-in without needing explicit admin consent for these specific permissions.

## Step 3: Update Application Configuration

Update your `application.yml` file with the client ID and client secret you obtained in the previous steps. The URIs should use the `/organizations` endpoint for multi-tenant support.

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          microsoft:
            client-id: YOUR_APPLICATION_CLIENT_ID  # From Step 2.1
            client-secret: YOUR_CLIENT_SECRET_VALUE    # From Step 2.2
            client-authentication-method: client_secret_post
            scope: openid,profile,email
            authorization-grant-type: authorization_code
            redirect-uri: "http://localhost:8080/login/oauth2/code/{registrationId}"
            client-name: Microsoft Entra ID
        provider:
          microsoft:
            authorization-uri: https://login.microsoftonline.com/organizations/oauth2/v2.0/authorize
            token-uri: https://login.microsoftonline.com/organizations/oauth2/v2.0/token
            jwk-set-uri: https://login.microsoftonline.com/organizations/discovery/v2.0/keys
            user-name-attribute: sub
```

## Step 4: Test the Integration

1. Start your Spring Boot application:
   ```bash
   ./mvnw spring-boot:run
   ```

2. Navigate to `http://localhost:8080` in your browser.

3. Click **Get Started**, then click **Login with Microsoft**.

4. You should be redirected to the Microsoft login page. Sign in using a work or school account from **any** Microsoft Entra ID tenant.

5. On the first login, you (or an admin, depending on tenant policies) may be asked to consent to the permissions requested by the application.

6. After successful login and consent, you should be redirected back to the application's home page.

## Troubleshooting

### Common Issues:

1. **Invalid Redirect URI**: Ensure the redirect URI in your app registration (`http://localhost:8080/login/oauth2/code/microsoft`) exactly matches the one your application uses.

2. **Invalid Client Secret**: Make sure you copied the secret **Value**, not the Secret ID. If you lose it, you must create a new one.

3. **Permission Errors / AADSTS65001**: This error often means that an admin of the external tenant needs to grant consent for the application. For multi-tenant apps, you can construct an [admin consent URL](https://docs.microsoft.com/en-us/azure/active-directory/develop/v2-admin-consent) to provide to tenant administrators.

4. **Personal Accounts Not Working**: The `/organizations` endpoint is specifically for work or school accounts. Personal Microsoft accounts (like @outlook.com, @hotmail.com) will not work. To support both, you would need to use the `/common` endpoint.

### Debug Tips:

1. Enable Spring Security debug logging in `application.yml`:
   ```yaml
   logging:
     level:
       org.springframework.security: DEBUG
       org.springframework.security.oauth2: DEBUG
   ```

2. Use your browser's developer tools (F12) to inspect the network requests during the OAuth2 redirect flow to see the exact error codes and messages from Microsoft.

## Security Considerations

1. **Client Secret**: Never commit your client secret to source control. Use environment variables, Azure Key Vault, or Spring Cloud Config for production.
2. **HTTPS**: Always use HTTPS in production environments. Update your redirect URIs accordingly.
3. **Publisher Verification**: For a better user consent experience and increased trust, complete the [Publisher Verification](https://docs.microsoft.com/en-us/azure/active-directory/develop/publisher-verification-overview) process for your application.
