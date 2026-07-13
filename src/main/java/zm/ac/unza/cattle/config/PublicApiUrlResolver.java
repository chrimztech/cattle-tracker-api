package zm.ac.unza.cattle.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PublicApiUrlResolver {

    @Value("${app.public-base-url:}")
    private String configuredBaseUrl;

    public String resolve(HttpServletRequest request) {
        if (hasText(configuredBaseUrl)) {
            return normalize(configuredBaseUrl);
        }

        String forwardedHost = firstHeaderValue(request, "X-Forwarded-Host");
        String forwardedProto = firstHeaderValue(request, "X-Forwarded-Proto");
        String forwardedPort = firstHeaderValue(request, "X-Forwarded-Port");

        if (hasText(forwardedHost)) {
            String scheme = hasText(forwardedProto) ? forwardedProto : request.getScheme();
            if (forwardedHost.contains(":")) {
                return normalize(scheme + "://" + forwardedHost);
            }
            return buildBaseUrl(scheme, forwardedHost, forwardedPort);
        }

        return buildBaseUrl(
            request.getScheme(),
            request.getServerName(),
            String.valueOf(request.getServerPort())
        );
    }

    private String buildBaseUrl(String scheme, String host, String port) {
        StringBuilder builder = new StringBuilder();
        builder.append(scheme).append("://").append(host);
        if (hasText(port) && !isDefaultPort(scheme, port)) {
            builder.append(':').append(port);
        }
        return normalize(builder.toString());
    }

    private String firstHeaderValue(HttpServletRequest request, String name) {
        String raw = request.getHeader(name);
        if (!hasText(raw)) return null;
        return raw.split(",")[0].trim();
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private boolean isDefaultPort(String scheme, String port) {
        return ("http".equalsIgnoreCase(scheme) && "80".equals(port))
            || ("https".equalsIgnoreCase(scheme) && "443".equals(port));
    }

    private String normalize(String value) {
        String trimmed = value.trim();
        return trimmed.endsWith("/") ? trimmed.substring(0, trimmed.length() - 1) : trimmed;
    }
}
