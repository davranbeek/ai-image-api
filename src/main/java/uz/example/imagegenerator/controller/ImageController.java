package uz.example.imagegenerator.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.example.imagegenerator.dto.ImageDto;
import uz.example.imagegenerator.service.ImageService;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/images")
@RequiredArgsConstructor
public class ImageController {

    private final ImageService imageService;

    @PostMapping("/generate")
    public ResponseEntity<ImageDto.Response> generate(
        @Valid @RequestBody ImageDto.Request request) {

        log.info("POST /generate | prompt='{}'", request.getPrompt());
        ImageDto.Response response = imageService.generateAndSave(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ImageDto.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(imageService.getById(id));
    }

    @GetMapping
    public ResponseEntity<Page<ImageDto.Response>> getAll(
        @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(imageService.getAll(pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<ImageDto.Response>> search(
        @RequestParam String keyword,
        @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(imageService.searchByPrompt(keyword, pageable));
    }

    @GetMapping("/recent")
    public ResponseEntity<List<ImageDto.Response>> getRecent() {
        return ResponseEntity.ok(imageService.getRecentSuccessful());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        imageService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/view")
    public ResponseEntity<byte[]> viewImage(@PathVariable Long id) {

        return ResponseEntity.ok()
            .contentType(MediaType.IMAGE_PNG)
            .body(imageService.getImageBytes(id));
    }
}
