package edu.eci.arsw.blueprints.persistence.impl;

import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import edu.eci.arsw.blueprints.persistence.BlueprintNotFoundException;
import edu.eci.arsw.blueprints.persistence.BlueprintPersistence;
import edu.eci.arsw.blueprints.persistence.BlueprintPersistenceException;
import jakarta.persistence.*;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementación de BlueprintPersistence usando Spring Data JPA / PostgreSQL.
 * Se activa con el perfil "postgres".
 */
@Repository
@Profile("postgres")
public class PostgresBlueprintPersistence implements BlueprintPersistence {

    private final BlueprintJpaRepository repo;

    public PostgresBlueprintPersistence(BlueprintJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public void saveBlueprint(Blueprint bp) throws BlueprintPersistenceException {
        if (repo.findByAuthorAndName(bp.getAuthor(), bp.getName()).isPresent()) {
            throw new BlueprintPersistenceException(
                    "Blueprint already exists: " + bp.getAuthor() + "/" + bp.getName());
        }
        BlueprintEntity entity = toEntity(bp);
        repo.save(entity);
    }

    @Override
    public Blueprint getBlueprint(String author, String name) throws BlueprintNotFoundException {
        return repo.findByAuthorAndName(author, name)
                .map(this::toDomain)
                .orElseThrow(() -> new BlueprintNotFoundException(
                        "Blueprint not found: %s/%s".formatted(author, name)));
    }

    @Override
    public Set<Blueprint> getBlueprintsByAuthor(String author) throws BlueprintNotFoundException {
        List<BlueprintEntity> entities = repo.findByAuthor(author);
        if (entities.isEmpty()) {
            throw new BlueprintNotFoundException("No blueprints for author: " + author);
        }
        return entities.stream().map(this::toDomain).collect(Collectors.toSet());
    }

    @Override
    public Set<Blueprint> getAllBlueprints() {
        return repo.findAll().stream().map(this::toDomain).collect(Collectors.toSet());
    }

    @Override
    public void addPoint(String author, String name, int x, int y) throws BlueprintNotFoundException {
        BlueprintEntity entity = repo.findByAuthorAndName(author, name)
                .orElseThrow(() -> new BlueprintNotFoundException(
                        "Blueprint not found: %s/%s".formatted(author, name)));
        PointEntity pe = new PointEntity();
        pe.setX(x);
        pe.setY(y);
        pe.setBlueprint(entity);
        entity.getPoints().add(pe);
        repo.save(entity);
    }

    // ── Conversión dominio ↔ entidad ──────────────────────────────────────────

    private BlueprintEntity toEntity(Blueprint bp) {
        BlueprintEntity entity = new BlueprintEntity();
        entity.setAuthor(bp.getAuthor());
        entity.setName(bp.getName());
        List<PointEntity> pts = bp.getPoints().stream().map(p -> {
            PointEntity pe = new PointEntity();
            pe.setX(p.x());
            pe.setY(p.y());
            pe.setBlueprint(entity);
            return pe;
        }).collect(Collectors.toList());
        entity.setPoints(pts);
        return entity;
    }

    private Blueprint toDomain(BlueprintEntity entity) {
        List<Point> points = entity.getPoints().stream()
                .map(pe -> new Point(pe.getX(), pe.getY()))
                .collect(Collectors.toList());
        return new Blueprint(entity.getAuthor(), entity.getName(), points);
    }

    // ── Entidades JPA (clases internas para mantener todo en un archivo) ──────

    @Entity
    @Table(name = "blueprint",
           uniqueConstraints = @UniqueConstraint(columnNames = {"author", "name"}))
    public static class BlueprintEntity {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false)
        private String author;

        @Column(nullable = false)
        private String name;

        @OneToMany(mappedBy = "blueprint", cascade = CascadeType.ALL, orphanRemoval = true)
        private List<PointEntity> points = new ArrayList<>();

        public Long getId() { return id; }
        public String getAuthor() { return author; }
        public void setAuthor(String author) { this.author = author; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public List<PointEntity> getPoints() { return points; }
        public void setPoints(List<PointEntity> points) { this.points = points; }
    }

    @Entity
    @Table(name = "point")
    public static class PointEntity {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private int x;
        private int y;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "blueprint_id")
        private BlueprintEntity blueprint;

        public Long getId() { return id; }
        public int getX() { return x; }
        public void setX(int x) { this.x = x; }
        public int getY() { return y; }
        public void setY(int y) { this.y = y; }
        public BlueprintEntity getBlueprint() { return blueprint; }
        public void setBlueprint(BlueprintEntity blueprint) { this.blueprint = blueprint; }
    }
}
