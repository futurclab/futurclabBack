package org.vedruna.futurjob.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.vedruna.futurjob.config.CacheConfig;

class LoginAttemptServiceImplTest {

  private LoginAttemptServiceImpl service;

  @BeforeEach
  void setUp() {
    service =
        new LoginAttemptServiceImpl(
            new ConcurrentMapCacheManager(CacheConfig.LOGIN_ATTEMPTS_CACHE));
  }

  @Test
  void testGetFailures_withoutFailures_returnsZero() {
    assertEquals(0, service.getFailures("nadie"));
  }

  @Test
  void testRegisterFailure_incrementsCounter() {
    assertEquals(1, service.registerFailure("ana"));
    assertEquals(2, service.registerFailure("ana"));
    assertEquals(3, service.registerFailure("ana"));
    assertEquals(3, service.getFailures("ana"));
  }

  @Test
  void testRegisterFailure_countsEachUserSeparately() {
    service.registerFailure("ana");
    service.registerFailure("ana");

    assertEquals(1, service.registerFailure("luis"));
    assertEquals(2, service.getFailures("ana"));
  }

  @Test
  void testReset_clearsCounter() {
    service.registerFailure("ana");
    service.reset("ana");

    assertEquals(0, service.getFailures("ana"));
  }
}
