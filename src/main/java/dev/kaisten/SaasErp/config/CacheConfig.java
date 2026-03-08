package dev.kaisten.SaasErp.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.Map;

/**
 * Central cache configuration for the SaasERP system.
 *
 * <p>Registers a {@link org.springframework.data.redis.cache.RedisCacheManager} bean
 * with differentiated TTLs per cache, sized according to data volatility:
 * <ul>
 *   <li><strong>2 h</strong> — Master / rarely-changing data (categories, warehouses, positions).</li>
 *   <li><strong>1 h</strong> — Reference data with moderate churn (departments, products, customers).</li>
 *   <li><strong>15 min</strong> — Operational data (employees, stock).</li>
 *   <li><strong>10 min</strong> — High-churn transactional data (sale orders).</li>
 *   <li><strong>5 min</strong>  — Near-real-time stock levels.</li>
 * </ul>
 *
 * <p>Cache name constants are declared here so services can reference them without
 * hard-coded strings, keeping naming consistent across the whole application.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    // ── HR module cache names ────────────────────────────────
    /** Cache name for {@link dev.kaisten.SaasErp.domain.hr.Department} lists and entries. TTL: 1 h. */
    public static final String DEPARTMENTS_CACHE    = "departments";
    /** Cache name for {@link dev.kaisten.SaasErp.domain.hr.Position} lists and entries. TTL: 2 h. */
    public static final String POSITIONS_CACHE      = "positions";
    /** Cache name for {@link dev.kaisten.SaasErp.domain.hr.Employee} lists and entries. TTL: 15 min. */
    public static final String EMPLOYEES_CACHE      = "employees";

    // ── Inventory module cache names ────────────────────────
    /** Cache name for {@link dev.kaisten.SaasErp.domain.inventory.Category} lists and entries. TTL: 2 h. */
    public static final String CATEGORIES_CACHE     = "categories";
    /** Cache name for {@link dev.kaisten.SaasErp.domain.inventory.Product} lists and entries. TTL: 1 h. */
    public static final String PRODUCTS_CACHE       = "products";
    /** Cache name for {@link dev.kaisten.SaasErp.domain.inventory.Warehouse} lists and entries. TTL: 2 h. */
    public static final String WAREHOUSES_CACHE     = "warehouses";
    /** Cache name for {@link dev.kaisten.SaasErp.domain.inventory.InventoryStock} entries. TTL: 5 min. */
    public static final String STOCK_CACHE          = "inventory_stock";

    // ── Sales module cache names ────────────────────────────
    /** Cache name for {@link dev.kaisten.SaasErp.domain.sales.Customer} lists and entries. TTL: 1 h. */
    public static final String CUSTOMERS_CACHE      = "customers";
    /** Cache name for {@link dev.kaisten.SaasErp.domain.sales.SaleOrder} lists and entries. TTL: 10 min. */
    public static final String SALE_ORDERS_CACHE    = "sale_orders";

    /**
     * Builds and registers the primary {@link RedisCacheManager} bean.
     *
     * <p>All caches share a base configuration that:
     * <ul>
     *   <li>Disables caching of {@code null} values to avoid stale-null pollution.</li>
     *   <li>Serializes keys as plain strings (human-readable in Redis CLI).</li>
     * </ul>
     * Individual TTLs are overridden per cache name via {@code withInitialCacheConfigurations}.
     *
     * @param connectionFactory the Redis connection factory provided by Spring Boot auto-configuration.
     * @return a fully configured {@link RedisCacheManager}.
     */
    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        // Base default: 15 minutes (volatile / high-churn data)
        RedisCacheConfiguration base = RedisCacheConfiguration.defaultCacheConfig()
                .disableCachingNullValues()
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(
                                new StringRedisSerializer()));

        // ── TTLs diferenciados por volatilidad ──────────────
        // Datos maestros estables (categorías, warehouses, posiciones)  → 2 h
        // Datos de referencia moderadamente estables (depts, productos) → 1 h
        // Datos operacionales (empleados, clientes, stock, órdenes)     → 15 min
        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(base.entryTtl(Duration.ofMinutes(15)))
                .withInitialCacheConfigurations(Map.of(
                        // HR
                        DEPARTMENTS_CACHE,  base.entryTtl(Duration.ofHours(1)),
                        POSITIONS_CACHE,    base.entryTtl(Duration.ofHours(2)),
                        EMPLOYEES_CACHE,    base.entryTtl(Duration.ofMinutes(15)),
                        // Inventory
                        CATEGORIES_CACHE,   base.entryTtl(Duration.ofHours(2)),
                        PRODUCTS_CACHE,     base.entryTtl(Duration.ofHours(1)),
                        WAREHOUSES_CACHE,   base.entryTtl(Duration.ofHours(2)),
                        STOCK_CACHE,        base.entryTtl(Duration.ofMinutes(5)),
                        // Sales
                        CUSTOMERS_CACHE,    base.entryTtl(Duration.ofHours(1)),
                        SALE_ORDERS_CACHE,  base.entryTtl(Duration.ofMinutes(10))
                ))
                .build();
    }
}
