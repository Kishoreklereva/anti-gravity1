package com.complisutra.common.token.service;

import ch.qos.logback.core.testUtil.RandomUtil;
import com.complisutra.common.token.domain.entity.TokenGenerator;
import com.complisutra.common.token.domain.repository.TokenRepository;
import com.complisutra.common.token.service.model.Token;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
public class TokenService {

    @Autowired
    private TokenRepository tokenRepository;

    public Token generateToken(String tokenName,Integer organisationID) {
        List<TokenGenerator> tokenGenerators = tokenRepository.findTokenByTokenNameAndIsActiveAndOrganisationID(tokenName, Boolean.TRUE,organisationID);

        if(tokenGenerators != null && tokenGenerators.size() > 0) {
            TokenGenerator tokenGenerator = tokenGenerators.get(0);
            String token = tokenGenerator.getTokenPrefix() + tokenGenerator.getTokenSeparator() + (tokenGenerator.getTokenSequence() + 1);
            tokenGenerator.setTokenSequence(tokenGenerator.getTokenSequence() + 1);
            tokenGenerator.setOrganisationID(organisationID);
            tokenRepository.save(tokenGenerator);
            return Token.builder().token(token).build();
        }else {
            TokenGenerator defaultTokenGenerator = tokenRepository.findFirstByTokenNameAndIsActive(tokenName, Boolean.TRUE);

            if (defaultTokenGenerator != null) {
                String tokenPrefix = defaultTokenGenerator.getTokenPrefix();
                String tokenSeparator = defaultTokenGenerator.getTokenSeparator();

                String newToken = tokenPrefix + tokenSeparator + "1";

                // Create a new token generator record
                TokenGenerator newTokenGenerator = new TokenGenerator();
                newTokenGenerator.setTokenName(tokenName);
                newTokenGenerator.setOrganisationID(organisationID);
                newTokenGenerator.setTokenPrefix(tokenPrefix);
                newTokenGenerator.setTokenSeparator(tokenSeparator);
                newTokenGenerator.setTokenSequence(1);
                newTokenGenerator.setActive(Boolean.TRUE);
                tokenRepository.save(newTokenGenerator);
                return Token.builder().token(newToken).build();

            }
        }
        return Token.builder().token("Complisutra" + RandomUtils.nextInt()).build();
    }

    public String processSerialNo(String currentSerialNo) {
        String[] parts = currentSerialNo.split("\\.");
        if (parts.length == 2) {
            int lastNumber = Integer.parseInt(parts[1]);
            return parts[0] + "." + parts[1] + ".1";
        } else if (parts.length > 2) {
                int lastNumber = Integer.parseInt(parts[parts.length - 1]);
                parts[parts.length - 1] = String.valueOf(lastNumber + 1);
        }
        return String.join(".", parts);
    }
}
