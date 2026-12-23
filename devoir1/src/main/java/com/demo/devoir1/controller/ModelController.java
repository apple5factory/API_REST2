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
import org.springframework.transaction.annotation.Transactional;
import org.hibernate.validator.constraints.URL;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ModelController {
    @Autowired ModelDao modelDao;
    @Autowired UserDao userDao;
    @Autowired EvaluationDao evaluationDao;

    record ModelCreate(@NotBlank @Size(min=3,max=50) String name,
                       @Size(min=6,max=1000) String description,
                       @NotNull @Pattern(regexp="pytorch|tensorflow|sklearn|xgboost|other") String framework,
                       @NotNull @Pattern(regexp="\\d+\\.\\d+\\.\\d+") String version, @URL @Size(min=6,max=200) String artifactUrl,
                       @Min(0) @Max(0) Integer downloads, List<@NotBlank String> tags,
                       @NotBlank String owner) {}

    record ModelUpdate(@Size(min=3,max=50) String name, @Size(min=6,max=1000) String description,
                       @Pattern(regexp="pytorch|tensorflow|sklearn|xgboost|other") String framework,
                       @Pattern(regexp="\\d+\\.\\d+\\.\\d+") String version, @URL @Size(min=6,max=200) String artifactUrl,
                       @PositiveOrZero Integer downloads, List<@NotBlank String> tags) {}

    record ModelFull(String id, String name, String description, String framework, String version,
                     String artifactUrl, int downloads, List<String> tags, Instant publishDate,
                     UserPreview owner) {
        ModelFull(Model m) {
            this(m.getId(), m.getName(), m.getDescription(), m.getFramework(), m.getVersion(),
                 m.getArtifactUrl(), m.getDownloads(), m.getTags(), m.getPublishDate(),
                 new UserPreview(m.getOwner()));
        }
    }

    record ModelPreview(String id, String name, String description, String framework, String version,
                        int downloads, List<String> tags, Instant publishDate, UserPreview owner) {
        ModelPreview(Model m) {
            this(m.getId(), m.getName(), preview(m.getDescription()), m.getFramework(), m.getVersion(),
                 m.getDownloads(), m.getTags(), m.getPublishDate(), new UserPreview(m.getOwner()));
        }

        private static String preview(String text) {
            if (text == null || text.length() <= 50) return text;
            return text.substring(0, 50);
        }
    }

    @GetMapping("/models")
    public ListResponse<ModelPreview> modelsList(@RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int limit) {
        return new ListResponse<>(modelDao.findAll(pagination(page, limit, "publishDate"))
                .map(ModelPreview::new));
    }

    @GetMapping("/users/{id}/models")
    public ListResponse<ModelPreview> byOwner(@PathVariable String id,
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int limit) {
        id = checkId(id);
        if (!userDao.existsById(id)) throw notFound();
        return new ListResponse<>(modelDao.findByOwner_Id(id, pagination(page, limit, "publishDate"))
                .map(ModelPreview::new));
    }

    @GetMapping("/tags/{tag}/models")
    public ListResponse<ModelPreview> byTag(@PathVariable String tag,
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int limit) {
        return new ListResponse<>(modelDao.findByTag(tag, pagination(page, limit, "publishDate"))
                .map(ModelPreview::new));
    }

    @GetMapping("/tags")
    public ListResponse<String> tags(@RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int limit) {
        return new ListResponse<>(modelDao.findTags(pagination(page, limit, null)));
    }

    private Model findModel(String id) {
        return modelDao.findById(checkId(id)).orElseThrow(ApiException::notFound);
    }

    @GetMapping("/models/{id}")
    public ModelFull getModel(@PathVariable String id) {
        return new ModelFull(findModel(id));
    }

    @PostMapping("/models")
    public ResponseEntity<ModelFull> createModel(@Valid @RequestBody ModelCreate input) {
        User owner = userDao.findById(input.owner()).orElseThrow(ApiException::badBody);
        Model m = new Model();
        m.setOwner(owner);
        m.setName(input.name());
        m.setDescription(input.description());
        m.setFramework(input.framework());
        m.setVersion(input.version());
        m.setArtifactUrl(input.artifactUrl());
        m.setDownloads(0);
        if (input.tags() != null) m.setTags(input.tags());
        modelDao.save(m);
        return ResponseEntity.created(URI.create("/api/models/" + m.getId())).body(new ModelFull(m));
    }

    @PatchMapping("/models/{id}")
    public ModelFull updateModel(@PathVariable String id, @Valid @RequestBody ModelUpdate input) {
        Model m = findModel(id);
        if (input.name() != null) m.setName(input.name());
        if (input.description() != null) m.setDescription(input.description());
        if (input.framework() != null) m.setFramework(input.framework());
        if (input.version() != null) m.setVersion(input.version());
        if (m.getName().isBlank()) throw badBody();
        if (input.artifactUrl() != null) m.setArtifactUrl(input.artifactUrl());
        if (input.downloads() != null) m.setDownloads(input.downloads());
        if (input.tags() != null) {
            m.getTags().clear();
            m.getTags().addAll(input.tags());
        }
        return new ModelFull(modelDao.save(m));
    }

    @DeleteMapping("/models/{id}")
    @Transactional
    public Map<String,String> deleteModel(@PathVariable String id) {
        Model m = findModel(id);
        evaluationDao.deleteByModel_Id(m.getId());
        modelDao.delete(m);
        return Map.of("id", m.getId());
    }
}
