package url.shortener.service;

import url.shortener.model.UrlMapping;
import url.shortener.repo.UrlMappingRepository;
import url.shortener.util.Base62;
import url.shortener.util.HashUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;

@Service
public class UrlShortenerService {
    private final UrlMappingRepository repo;

    @Value("${app.base-url}")
    private String baseUrl;

    public UrlShortenerService(UrlMappingRepository repo) {
        this.repo = repo;
    }

    public String shorten(String longUrl) {
        validateUrl(longUrl);

        // Idempotent: if longUrl exists, return same short code
        Optional<UrlMapping> existing = repo.findByLongUrl(longUrl);
        if (existing.isPresent()) {
            return buildShortUrl(existing.get().getShortCode());
        }

        // Try deterministic hashing + small loop to resolve collisions
        String shortCode = null;
        int attempt = 0;
        while (attempt < 5) {
            long hash = HashUtil.sha256ToLong(longUrl + (attempt == 0 ? "" : ":" + attempt));
            String candidate = Base62.encode(hash);
            if (candidate.length() > 8)
                candidate = candidate.substring(0, 8);

            if (repo.findByShortCode(candidate).isEmpty()) {
                shortCode = candidate;
                break;
            }
            attempt++;
        }

        if (shortCode == null) { // fallback, use random suffix
            shortCode = Base62.encode(HashUtil.sha256ToLong(longUrl + ":" + System.nanoTime()));
            if (shortCode.length() > 8)
                shortCode = shortCode.substring(0, 8);
        }

        UrlMapping mapping = new UrlMapping(shortCode, longUrl);
        repo.save(mapping);
        return buildShortUrl(shortCode);
    }

    @Transactional
    public URI resolveToUri(String shortCode) {
        UrlMapping mapping = repo.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Short code not found"));

        // increment clicks safely
        mapping.setClicks(mapping.getClicks() + 1);
        repo.save(mapping);

        try {
            return new URI(mapping.getLongUrl());
        } catch (URISyntaxException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Invalid stored URL");
        }
    }

    private String buildShortUrl(String shortCode) {
        return baseUrl.endsWith("/") ? baseUrl + shortCode : baseUrl + "/" + shortCode;
    }

    private void validateUrl(String url) {
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            if (scheme == null || !(scheme.equals("http") || scheme.equals("https"))) {
                throw new IllegalArgumentException("URL must start with http or https");
            }
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid URL");
        }
    }
}
