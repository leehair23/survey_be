package com.survey.survey_be.repositories;

import java.security.KeyPair;

public interface RsaKeyPairGeneratorRepository {
    KeyPair generateKeyPair(int size);
    String convertToPemFormat(KeyPair keyPair);
}
