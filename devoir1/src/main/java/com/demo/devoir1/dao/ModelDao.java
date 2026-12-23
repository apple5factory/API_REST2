package com.demo.devoir1.dao;

import com.demo.devoir1.model.Model;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

@Repository
public interface ModelDao extends JpaRepository<Model, String> {
    Page<Model> findByOwner_Id(String id, Pageable page);
    List<Model> findByOwner_Id(String id);

    @Query("select m from Model m where :tag member of m.tags")
    Page<Model> findByTag(@Param("tag") String tag, Pageable page);

    @Query("select distinct t from Model m join m.tags t order by t")
    Page<String> findTags(Pageable page);
}
