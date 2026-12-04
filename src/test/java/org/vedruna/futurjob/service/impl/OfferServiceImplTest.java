package org.vedruna.futurjob.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.futurjob.persistance.model.OfferEntity;
import org.vedruna.futurjob.persistance.repository.OfferRepository;

@ExtendWith(MockitoExtension.class)
class OfferServiceImplTest {

  @Mock private OfferRepository repository;

  @InjectMocks private OfferServiceImpl service;

  @Test
  void getAll_returnsAllEntities() {
    List<OfferEntity> expected = List.of(new OfferEntity(), new OfferEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllOffers());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    OfferEntity entity = new OfferEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    Optional<OfferEntity> result = service.getOfferById(1);

    assertTrue(result.isPresent());
    assertSame(entity, result.get());
  }

  @Test
  void getById_returnsEmptyWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertTrue(service.getOfferById(99).isEmpty());
  }

  @Test
  void create_savesAndReturnsEntity() {
    OfferEntity entity = new OfferEntity();
    when(repository.save(entity)).thenReturn(entity);

    assertSame(entity, service.createOffer(entity));
    verify(repository).save(entity);
  }

  @Test
  void update_copiesFieldsIntoExistingEntityAndSavesIt() {
    OfferEntity existing = new OfferEntity();
    existing.setTitle("Old");
    OfferEntity incoming = new OfferEntity();
    incoming.setTitle("New");
    when(repository.findById(1)).thenReturn(Optional.of(existing));
    when(repository.save(existing)).thenReturn(existing);

    OfferEntity result = service.updateOffer(1, incoming);

    assertSame(existing, result);
    assertEquals("New", existing.getTitle());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    OfferEntity incoming = new OfferEntity();
    when(repository.findById(99)).thenReturn(Optional.empty());

    NoSuchElementException ex =
        assertThrows(NoSuchElementException.class, () -> service.updateOffer(99, incoming));

    assertEquals("Offer not found", ex.getMessage());
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesById() {
    service.deleteOffer(1);

    verify(repository).deleteById(1);
  }
}
