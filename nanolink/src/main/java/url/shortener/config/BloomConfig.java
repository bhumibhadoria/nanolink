package url.shortener.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import com.google.common.hash.BloomFilter;
import com.google.common.hash.Funnels;
import java.nio.charset.StandardCharsets;

@Configuration
public class BloomConfig {

@Bean
public BloomFilter<String> bloomFilter() {
    int exp_insertions = 1000000; // Expected number of insertions
    double fpp = 0.01; // False positive probability 1%
    return BloomFilter.create(Funnels.stringFunnel(StandardCharsets.UTF_8), exp_insertions, fpp);
}
    
}
