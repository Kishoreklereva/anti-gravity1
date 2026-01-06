package com.complisutra.common.mapper;

import com.complisutra.common.exception.ComplisutraException;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author payal bopche
 */


public class ClazzAssembler {
    private static Logger LOGGER = LoggerFactory.getLogger(ClazzAssembler.class);

    private static ModelMapper modelMapper = new ModelMapper();

    public static <S, T> T dtoToEntityMapping(S source, T target)  {
        try{
            if(LOGGER.isDebugEnabled() || LOGGER.isTraceEnabled()){
                LOGGER.debug("inside dtoToEntityMapping method, source object {} , target object {}", source, target);
            }

            modelMapper.map(source,target);
            if(LOGGER.isDebugEnabled() || LOGGER.isTraceEnabled()){
                LOGGER.debug("inside dtoToEntityMapping method, object is converted");
            }
        }catch (Exception ex){
            ex.printStackTrace();
            LOGGER.error("Exception in dtoToEntityMapping {}",ex.getMessage());
            throw new RuntimeException("Exception in dtoToEntityMapping :: " + ex.getMessage());
        }
        return target ;
    }

    public static <S, T> T entityToDtoMapping(S source, T target)  {
        try {
            if (LOGGER.isDebugEnabled() || LOGGER.isTraceEnabled()) {
                LOGGER.debug("inside entityToDtoMapping method, source object {} , target object {}", source, target);
            }

            modelMapper.map(source, target);
            if (LOGGER.isDebugEnabled() || LOGGER.isTraceEnabled()) {
                LOGGER.debug("inside entityToDtoMapping method, object is converted");
            }
        }catch (Exception ex){
            ex.printStackTrace();
            LOGGER.error("Exception in entityToDtoMapping {}",ex.getMessage());
            throw new RuntimeException("Exception in entityToDtoMapping :: " + ex.getMessage());
        }
        return target ;
    }


    public static <S, T> T persistenceObjToDto(S source, T target) {
        try {
        if(LOGGER.isDebugEnabled() || LOGGER.isTraceEnabled()){
            LOGGER.debug("inside persistenceObjToDto method, source object {} , target object {}", source, target);
        }
        modelMapper.map(source,target);
        if(LOGGER.isDebugEnabled() || LOGGER.isTraceEnabled()){
            LOGGER.debug("inside persistenceObjToDto method, object is converted");
        }
        }catch (Exception ex){
            ex.printStackTrace();
            LOGGER.error("Exception in persistenceObjToDto {}",ex.getMessage());
            throw new RuntimeException("Exception in persistenceObjToDto :: " + ex.getMessage());
        }
        return target ;
    }

}
