package org.alixar.daw2.veterinaria.oauth2;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Lista los proveedores activos para pintar los botones (login, registro y cuentas vinculadas). */
@Component
public class OAuth2ProviderCatalog {

    public record ProviderView(String id, String name, String icon, String cssClass) {}
    private static final Logger logger = LoggerFactory.getLogger(OAuth2ProviderCatalog.class);
    /** icono (Bootstrap Icons) y clase CSS de cada proveedor conocido. */
    private static final Map<String, String[]> STYLES = Map.of(
            "facebook", new String[]{"bi-facebook", "btn-facebook"}
    );
    private static final String[] DEFAULT_STYLE = {"bi-box-arrow-in-right", "btn-outline-secondary"};
    private final List<ProviderView> providers = new ArrayList<>();

    public OAuth2ProviderCatalog(ObjectProvider<ClientRegistrationRepository> repository) {
        ClientRegistrationRepository repo = repository.getIfAvailable();
        if (repo instanceof Iterable<?> registrations) {
            for (Object item : registrations) {
                ClientRegistration registration = (ClientRegistration) item;
                String[] style = STYLES.getOrDefault(registration.getRegistrationId(), DEFAULT_STYLE);
                providers.add(new ProviderView(registration.getRegistrationId(),
                        registration.getClientName(), style[0], style[1]));
            }
        }
        logger.info("Proveedores OAuth2 configurados: {}",
                providers.stream().map(ProviderView::id).toList());
    }
    public List<ProviderView> getProviders() {
        return providers;
    }
    public boolean isActive(String providerId) {
        return providers.stream().anyMatch(p -> p.id().equals(providerId));
    }
}
