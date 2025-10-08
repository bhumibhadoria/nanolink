package url.shortener.init;
import com.google.common.hash.BloomFilter;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import url.shortener.model.UrlMapping;
import url.shortener.repo.UrlMappingRepository;

@Component
public class BloomLoader implements ApplicationRunner {
    private final BloomFilter<CharSequence> bloom;
    private final UrlMappingRepository repo;
    
    
}
