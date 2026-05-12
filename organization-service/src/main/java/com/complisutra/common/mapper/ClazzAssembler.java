package com.complisutra.common.mapper;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClazzAssembler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ClazzAssembler.class);

    private static final ModelMapper modelMapper = new ModelMapper();

    static {
        // 🔥 IMPORTANT FIX: prevent null overwrite during update
        modelMapper.getConfiguration().setSkipNullEnabled(true);
    }

    public static <S, T> T dtoToEntityMapping(S source, T target) {
        try {
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("dtoToEntityMapping: source={}, target={}", source, target);
            }

            modelMapper.map(source, target);

            return target;

        } catch (Exception ex) {
            LOGGER.error("Exception in dtoToEntityMapping {}", ex.getMessage());
            throw new RuntimeException("Exception in dtoToEntityMapping :: " + ex.getMessage());
        }
    }

    public static <S, T> T entityToDtoMapping(S source, T target) {
        try {
            modelMapper.map(source, target);
            return target;
        } catch (Exception ex) {
            throw new RuntimeException("Exception in entityToDtoMapping :: " + ex.getMessage());
        }
    }

    public static <S, T> T persistenceObjToDto(S source, T target) {
        try {
            modelMapper.map(source, target);
            return target;
        } catch (Exception ex) {
            throw new RuntimeException("Exception in persistenceObjToDto :: " + ex.getMessage());
        }
    }
}