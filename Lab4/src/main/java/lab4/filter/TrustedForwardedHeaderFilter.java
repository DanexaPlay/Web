package lab4.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.filter.ForwardedHeaderFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class TrustedForwardedHeaderFilter implements Filter {

    private enum Mode {
        BASELINE,
        DEMO,
        SECURE
    }

    private final Mode mode;
    private final Set<String> trustedProxies;

    private final ForwardedHeaderFilter forwardedFilter =
            new ForwardedHeaderFilter();

    private final ForwardedHeaderFilter removeFilter =
            new ForwardedHeaderFilter();

    public TrustedForwardedHeaderFilter() {
        mode = Mode.valueOf(
                System.getenv()
                        .getOrDefault("LAB4_FORWARD_MODE", "SECURE")
                        .trim()
                        .toUpperCase(Locale.ROOT)
        );

        trustedProxies = Arrays.stream(
                    System.getenv()
                            .getOrDefault("LAB4_TRUSTED_PROXIES", "")
                            .split(",")
                )
                .map(String::trim)
                .filter(ip -> !ip.isEmpty())
                .collect(Collectors.toUnmodifiableSet());

        removeFilter.setRemoveOnly(true);
    }

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        if (!(request instanceof HttpServletRequest http)) {
            chain.doFilter(request, response);
            return;
        }

        String peer = http.getRemoteAddr();

        boolean trusted = trustedProxies.contains(peer);

        String path = http.getRequestURI();

        boolean diagnosticEndpoint =
                path.equals(http.getContextPath() + "/diagnostics") ||
                path.equals(http.getContextPath() + "/rate-limit");

        http.setAttribute("lab4.mode", mode.name());
        http.setAttribute("lab4.peer", peer);
        http.setAttribute("lab4.trusted", trusted);

        http.setAttribute("lab4.rawForwarded",
                readHeader(http, "Forwarded"));

        http.setAttribute("lab4.rawXff",
                readHeader(http, "X-Forwarded-For"));

        http.setAttribute("lab4.rawHost",
                readHeader(http, "X-Forwarded-Host"));

        http.setAttribute("lab4.rawProto",
                readHeader(http, "X-Forwarded-Proto"));

        if (mode == Mode.BASELINE) {
            http.setAttribute("lab4.accepted", false);
            chain.doFilter(request, response);
            return;
        }

        boolean accepted =
                (mode == Mode.DEMO && diagnosticEndpoint) ||
                (trusted && hasCanonicalForwarding(http));

        http.setAttribute("lab4.accepted", accepted);

        if (accepted) {
            forwardedFilter.doFilter(request, response, chain);
        } else {
            removeFilter.doFilter(request, response, chain);
        }
    }

    private String readHeader(
            HttpServletRequest request,
            String name
    ) {
        return String.join(
                ", ",
                Collections.list(request.getHeaders(name))
        );
    }

    private boolean hasCanonicalForwarding(
            HttpServletRequest request
    ) {
        var headers = Collections.list(
                request.getHeaders("X-Forwarded-For")
        );

        return request.getHeader("Forwarded") == null
                && headers.size() == 1
                && !headers.get(0).isBlank()
                && !headers.get(0).contains(",");
    }
}