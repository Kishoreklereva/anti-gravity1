package com.complisutra.theme.app.services;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.theme.app.domain.entity.Theme;
import com.complisutra.theme.app.domain.repository.IThemeRepository;
import com.complisutra.theme.app.services.model.ThemeDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ThemeService implements IThemeService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ThemeService.class);

    @Autowired
    private IThemeRepository themeRepository;

    /**
     * @param themeDto - themeDto Object
     * @return
     * @throws ComplisutraException
     */
    @CacheEvict(value = {"Theme", "findAllTheme"}, allEntries = true)
    @Override
    public ThemeDto createNUpdateTheme(ThemeDto themeDto) throws ComplisutraException {

        Theme theme = null;
        if (themeDto.getThemeID() > 0) {
            theme = themeRepository.findById(themeDto.getThemeID()).orElseThrow(() -> new ResourceNotFoundException("Theme", "ThemeID", themeDto.getThemeID() + ""));
        } else {
            Optional<Theme> optionalTheme = themeRepository.findByThemeNameAndIsActive(themeDto.getThemeName(),true);
            if (optionalTheme.isPresent()) {
                throw new ComplisutraException("Theme already registered with given name" + themeDto.getThemeName());
            }
            theme = new Theme();
        }
        ClazzAssembler.dtoToEntityMapping(themeDto, theme);
        theme.setActive(Boolean.TRUE);
        themeRepository.save(theme);
        return themeDto;
    }

    /**
     * @param themeDto
     * @return
     * @throws ComplisutraException
     */
//    @Caching(
//            put= { @CachePut(value= "theme", key= "#themeDto.themeID") },
//            evict= { @CacheEvict(value= {"theme"}, allEntries= true) }
//    )
//    @Override
//    public ThemeDto updateTheme(ThemeDto themeDto) throws ComplisutraException {
//
//        Theme theme = themeRepository.findById(themeDto.getThemeID()).orElseThrow(() ->
//                new ResourceNotFoundException("Theme", "ThemeID", themeDto.getThemeID() + ""));
//
//        ClazzAssembler.dtoToEntityMapping(themeDto, theme);
//        theme.setActive(Boolean.TRUE);
//        themeRepository.save(theme);
//        ClazzAssembler.persistenceObjToDto(theme,themeDto);
//        return themeDto;
//    }



    /**
     * @param themeID
     * @return Theme details based on given themeID
     * @throws ComplisutraException
     */
    @Cacheable(value="Theme", key = "#themeID")
    @Override
    public ThemeDto findThemeById(int themeID) throws ComplisutraException {
        Theme theme = themeRepository.findById(themeID).orElseThrow(
                () -> new ResourceNotFoundException("Theme", "ThemeID", themeID + "")
        );
        return ClazzAssembler.entityToDtoMapping(theme, new ThemeDto());
    }

    /**
     * @param themeName - Input themeName for filter
     * @return Theme Details based on  given parameter
     * @throws ComplisutraException
     */
    @Cacheable(value = "findAllTheme",key= " #themeName!= null ? #themeName : 'findAllTheme'")
    @Override
    public List<ThemeDto> findAllTheme(String themeName) throws ComplisutraException {
        List<Theme> theme = themeRepository.findByIsActiveAndThemeName(Boolean.TRUE, themeName).orElseThrow(
                () -> new ComplisutraException("Theme not found!!")
        );
        return theme.stream().map(themeMaster -> ClazzAssembler.entityToDtoMapping(themeMaster, new ThemeDto())).collect(Collectors.toList());
    }

    /**
     * @param themeID - Input themeID
     * @throws ComplisutraException
     */
    @CacheEvict(value = {"Theme", "findAllTheme"}, allEntries = true)
    @Override
    public boolean inActiveTheme(int themeID) throws ComplisutraException {
        Theme theme = themeRepository.findById(themeID).orElseThrow(
                () -> new ResourceNotFoundException("Theme", "ThemeID", themeID + "")
        );
        theme.setActive(Boolean.FALSE);
        themeRepository.save(theme);
        return true;
    }
}
