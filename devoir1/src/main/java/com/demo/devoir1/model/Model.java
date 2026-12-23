package com.demo.devoir1.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.Instant;
import java.util.UUID;
import java.util.List;
import java.util.ArrayList;

@Data
@Entity
@Table(name="models")
public class Model {
    @Id
    private String id;
    private String name;
    @Column(length=1000)
    private String description;
    private String framework;
    private String version;
    private String artifactUrl;
    private int downloads;
    @ElementCollection
    @CollectionTable(name="model_tags", joinColumns=@JoinColumn(name="model_id"))
    @OrderColumn(name="position_tag")
    @Column(name="tag")
    private List<String> tags = new ArrayList<>();
    private Instant publishDate;
    @ManyToOne(optional=false)
    @JoinColumn(name="owner_id", updatable=false)
    private User owner;

    @PrePersist
    public void initialiser() {
        id = UUID.randomUUID().toString();
        publishDate = Instant.now();
    }
}
