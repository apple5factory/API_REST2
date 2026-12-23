package com.demo.devoir1.controller;

import com.demo.devoir1.dao.*;
import com.demo.devoir1.model.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.Map;
import static com.demo.devoir1.controller.ApiException.*;
import static com.demo.devoir1.controller.ListResponse.pagination;
import com.demo.devoir1.controller.UserController.UserPreview;
import java.time.Instant;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class EvaluationController {
    @Autowired EvaluationDao evaluationDao;
    @Autowired UserDao userDao;
    @Autowired ModelDao modelDao;

    record EvaluationCreate(@NotNull @Pattern(regexp="accuracy|f1|auc|rmse|mae") String metric,
                            @NotNull Double value, @Size(min=2,max=100) String datasetName,
                            @Size(min=2,max=500) String comment, @NotBlank String author,
                            @NotBlank String model) {}

    record EvaluationResponse(String id, String metric, Double value, String datasetName,
                              String comment, UserPreview author, String model, Instant publishDate) {
        EvaluationResponse(Evaluation e) {
            this(e.getId(), e.getMetric(), e.getValue(), e.getDatasetName(), e.getComment(),
                 new UserPreview(e.getAuthor()), e.getModel().getId(), e.getPublishDate());
        }
    }

    @GetMapping("/evaluations")
    public ListResponse<EvaluationResponse> evaluationsList(@RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int limit) {
        return new ListResponse<>(evaluationDao.findAll(pagination(page, limit, "publishDate"))
                .map(EvaluationResponse::new));
    }

    @GetMapping("/models/{id}/evaluations")
    public ListResponse<EvaluationResponse> byModel(@PathVariable String id,
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int limit) {
        id = checkId(id);
        if (!modelDao.existsById(id)) throw notFound();
        return new ListResponse<>(evaluationDao.findByModel_Id(id, pagination(page, limit, "publishDate"))
                .map(EvaluationResponse::new));
    }

    @GetMapping("/users/{id}/evaluations")
    public ListResponse<EvaluationResponse> byUser(@PathVariable String id,
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int limit) {
        id = checkId(id);
        if (!userDao.existsById(id)) throw notFound();
        return new ListResponse<>(evaluationDao.findByAuthor_Id(id, pagination(page, limit, "publishDate"))
                .map(EvaluationResponse::new));
    }

    @PostMapping("/evaluations")
    public ResponseEntity<EvaluationResponse> createEvaluation(@Valid @RequestBody EvaluationCreate input) {
        boolean limited = Set.of("accuracy", "f1", "auc").contains(input.metric());
        double value = input.value();
        if (!Double.isFinite(value) || value < 0 || (limited && value > 1)) throw badBody();

        Evaluation e = new Evaluation();
        e.setAuthor(userDao.findById(input.author()).orElseThrow(ApiException::badBody));
        e.setModel(modelDao.findById(input.model()).orElseThrow(ApiException::badBody));
        e.setMetric(input.metric());
        e.setValue(value);
        e.setDatasetName(input.datasetName());
        e.setComment(input.comment());
        evaluationDao.save(e);
        return ResponseEntity.created(URI.create("/api/evaluations/" + e.getId()))
                .body(new EvaluationResponse(e));
    }

    @DeleteMapping("/evaluations/{id}")
    public Map<String,String> deleteEvaluation(@PathVariable String id) {
        Evaluation e = evaluationDao.findById(checkId(id)).orElseThrow(ApiException::notFound);
        evaluationDao.delete(e);
        return Map.of("id", e.getId());
    }
}
