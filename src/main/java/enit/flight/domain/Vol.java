package enit.flight.domain;

import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;   

@Entity
@Table(name = "vols")
public class Vol {

    @Id
    private UUID id;

    @Column(name = "numero_vol", nullable = false, unique = true, length = 20)
    private String numeroVol;

    @Column(name = "sieges_disponibles", nullable = false)
    private int siegesDisponibles;

    @Column(name = "date_depart", nullable = false)
    private LocalDateTime dateDepart;

    public Vol() {
    }

    public Vol(UUID id, String numeroVol, int siegesDisponibles, LocalDateTime dateDepart) {
        this.id = id;
        this.numeroVol = numeroVol;
        this.siegesDisponibles = siegesDisponibles;
        this.dateDepart = dateDepart;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getNumeroVol() { return numeroVol; }
    public void setNumeroVol(String numeroVol) { this.numeroVol = numeroVol; }
    public int getSiegesDisponibles() { return siegesDisponibles; }
    public void setSiegesDisponibles(int siegesDisponibles) { this.siegesDisponibles = siegesDisponibles; }
    public LocalDateTime getDateDepart() { return dateDepart; }
    public void setDateDepart(LocalDateTime dateDepart) { this.dateDepart = dateDepart; }
}
