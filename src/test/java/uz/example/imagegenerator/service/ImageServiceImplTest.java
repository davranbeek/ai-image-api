package uz.example.imagegenerator.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import uz.example.imagegenerator.client.HuggingFaceClient;
import uz.example.imagegenerator.dto.ImageDto;
import uz.example.imagegenerator.entity.ImageEntity;
import uz.example.imagegenerator.exception.ImageApiException;
import uz.example.imagegenerator.exception.ImageNotFoundException;
import uz.example.imagegenerator.mapper.ImageMapperImpl;
import uz.example.imagegenerator.repository.ImageRepository;
import uz.example.imagegenerator.service.impl.ImageServiceImpl;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class ImageServiceImplTest {

  private final ImageRepository repo = mock(ImageRepository.class);
  private final HuggingFaceClient client = mock(HuggingFaceClient.class);
  private final ImageServiceImpl service = new ImageServiceImpl(repo, new ImageMapperImpl(), client);

  @Test
  void failedGenerationIsSavedAsFailed() {
    when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
    when(client.generateImages(anyString(), anyInt(), anyString()))
        .thenThrow(new ImageApiException("boom", 503));

    ImageDto.Request request = ImageDto.Request.builder().prompt("a cat").build();
    assertThrows(ImageApiException.class, () -> service.generateAndSave(request));

    ArgumentCaptor<ImageEntity> saved = ArgumentCaptor.forClass(ImageEntity.class);
    verify(repo, times(2)).save(saved.capture());
    assertEquals(ImageEntity.ImageStatus.FAILED, saved.getValue().getStatus());
    assertEquals("boom", saved.getValue().getErrorMessage());
  }

  @Test
  void viewingImageWithoutDataReturnsNotFound() {
    ImageEntity failed = ImageEntity.builder().id(1L).status(ImageEntity.ImageStatus.FAILED).build();
    when(repo.findById(1L)).thenReturn(Optional.of(failed));

    assertThrows(ImageNotFoundException.class, () -> service.getImageBytes(1L));
  }
}
