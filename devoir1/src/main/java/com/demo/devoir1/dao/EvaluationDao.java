package com.demo.devoir1.dao;

import com.demo.devoir1.model.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface EvaluationDao extends JpaRepository<Evaluation, String> {
    Page<Evaluation> findByModel_Id(String id, Pageable page);
    Page<Evaluation> findByAuthor_Id(String id, Pageable page);
    void deleteByAuthor_Id(String id);
    void deleteByModel_Id(String id);
}
