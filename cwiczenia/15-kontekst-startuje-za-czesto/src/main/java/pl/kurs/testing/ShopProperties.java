package pl.kurs.testing;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** shop.vat-percent (default 23) and shop.free-shipping-from (grosze). */
@ConfigurationProperties("shop")
public record ShopProperties(int vatPercent, long freeShippingFrom) {
}
