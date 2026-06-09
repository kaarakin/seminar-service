package constellation.Config;

import java.time.Duration;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

/**
 * Конфигурация кэша Redis:
 * - кастомные TTL для каждого кэш-региона
 * - JSON-сериализация значений
 * - Graceful degradation при недоступности Redis
 */
@Configuration
public class CacheConfig implements CachingConfigurer {

    /**
     * Базовая конфигурация: JSON-сериализация, без кэширования null-значений.
     */
    @Bean
    public RedisCacheConfiguration defaultCacheConfiguration() {
        return RedisCacheConfiguration.defaultCacheConfig()
            .disableCachingNullValues()
            .serializeValuesWith(
                RedisSerializationContext.SerializationPair.fromSerializer(
                    new GenericJackson2JsonRedisSerializer()
                )
            );
    }

    /**
     * Кастомные TTL на кэш-регион:
     *   satellite       — 10 минут  (getSatelliteById)
     *   satellites::all — 5 минут   (getAllSatellites)
     *   constellation   — 15 минут  (getConstellationByName)
     */
    @Bean
    public RedisCacheManagerBuilderCustomizer redisCacheManagerBuilderCustomizer() {
        return builder -> builder
            .withCacheConfiguration(
                "satellite",
                defaultCacheConfiguration().entryTtl(Duration.ofMinutes(10))
            )
            .withCacheConfiguration(
                "satellites::all",
                defaultCacheConfiguration().entryTtl(Duration.ofMinutes(5))
            )
            .withCacheConfiguration(
                "constellation",
                defaultCacheConfiguration().entryTtl(Duration.ofMinutes(15))
            );
    }

    /**
     * Graceful degradation: при ошибке Redis (недоступен, таймаут и т.д.)
     * логируем предупреждение и продолжаем работу без кэша — исключение не пробрасывается.
     */
    @Override
    public CacheErrorHandler errorHandler() {
        return new CacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException e, Cache cache, Object key) {
                System.err.printf("[Cache] GET error | cache='%s' key='%s' | %s%n",
                    cache.getName(), key, e.getMessage());
            }

            @Override
            public void handleCachePutError(RuntimeException e, Cache cache, Object key, Object value) {
                System.err.printf("[Cache] PUT error | cache='%s' key='%s' | %s%n",
                    cache.getName(), key, e.getMessage());
            }

            @Override
            public void handleCacheEvictError(RuntimeException e, Cache cache, Object key) {
                System.err.printf("[Cache] EVICT error | cache='%s' key='%s' | %s%n",
                    cache.getName(), key, e.getMessage());
            }

            @Override
            public void handleCacheClearError(RuntimeException e, Cache cache) {
                System.err.printf("[Cache] CLEAR error | cache='%s' | %s%n",
                    cache.getName(), e.getMessage());
            }
        };
    }
}
