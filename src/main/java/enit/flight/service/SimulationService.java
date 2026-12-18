package enit.flight.service;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.core.HttpHeaders;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import enit.flight.exceptions.ServiceIndisponibleException;

/**
 * Le Flight Service simule un fournisseur externe : ses reponses peuvent etre lentes ou en panne.
 * En-tetes de test :
 *   X-Simulate-Delay: 3000      -> reponse retardee de 3000 ms (maximum 10 000)
 *   X-Simulate-Failure: 503     -> reponse 503 ; 500 -> erreur interne simulee
 * Desactivable avec flight.simulation.enabled=false (a faire en production).
 */
@ApplicationScoped
public class SimulationService {

    private static final Logger LOG = Logger.getLogger(SimulationService.class);
    private static final long DELAI_MAX_MS = 10_000;

    @ConfigProperty(name = "flight.simulation.enabled", defaultValue = "true")
    boolean actif;

    public void appliquer(HttpHeaders headers) throws ServiceIndisponibleException {
        if (!actif) {
            return;
        }
        String delai = headers.getHeaderString("X-Simulate-Delay");
        if (delai != null && !delai.isBlank()) {
            try {
                long ms = Math.min(Long.parseLong(delai.trim()), DELAI_MAX_MS);
                if (ms > 0) {
                    LOG.infof("Simulation : reponse retardee de %d ms", ms);
                    Thread.sleep(ms);
                }
            } catch (NumberFormatException e) {
                // valeur non numerique : ignoree
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        String panne = headers.getHeaderString("X-Simulate-Failure");
        if ("503".equals(panne)) {
            LOG.info("Simulation : service indisponible (503)");
            throw new ServiceIndisponibleException("Service temporairement indisponible (panne simulée)");
        }
        if ("500".equals(panne)) {
            LOG.info("Simulation : erreur interne (500)");
            throw new IllegalStateException("Panne simulée");
        }
    }
}