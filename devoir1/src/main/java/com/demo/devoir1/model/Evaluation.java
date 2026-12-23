package com.demo.devoir1.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.Instant;
import java.util.UUID;

@Data
@Entity
@Table(name="evaluations")
public class Evaluation {
    @Id
    private String id;
    private String metric;
    @Column(name="score")
    private Double value;
    private String datasetName;
    @Column(name="remarks", length=500)
    private String comment;
    @ManyToOne(optional=false)
    private User author;
    @ManyToOne(optional=false)
    private Model model;
    private Instant publishDate;

    @PrePersist
    public void initialiser() {
        id = UUID.randomUUID().toString();
        publishDate = Instant.now();
    }
}
