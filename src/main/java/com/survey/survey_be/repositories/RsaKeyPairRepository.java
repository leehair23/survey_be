package com.survey.survey_be.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.survey.survey_be.entities.KeyId;
import com.survey.survey_be.entities.RsaKeyPair;

public interface RsaKeyPairRepository {
    RsaKeyPair save(RsaKeyPair rsaKeyPair);

    Optional<RsaKeyPair> findByKeyId(KeyId keyId);

    Optional<RsaKeyPair> findActiveByKeyId(KeyId keyId);

    Optional<RsaKeyPair> findValidKeyById(KeyId keyId, LocalDateTime now);

    List<RsaKeyPair> findByUserId(String userId);

    List<RsaKeyPair> findActiveByUserId(String userId);

    void deactivateByKeyId(KeyId keyId, String userId);

    void deactivateAllByUserId(String userId);

    boolean existsByKeyId(KeyId keyId);

    long countByUserId(String userId);

}
