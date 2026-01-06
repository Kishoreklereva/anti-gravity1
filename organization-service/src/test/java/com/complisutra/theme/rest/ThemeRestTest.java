package com.complisutra.theme.rest;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.theme.app.domain.entity.Theme;
import com.complisutra.theme.app.domain.repository.IThemeRepository;
import com.complisutra.theme.app.services.IThemeService;
import com.complisutra.theme.app.services.model.ThemeDto;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(SpringRunner.class)
@SpringBootTest
class ThemeRestTest {

    @Autowired
    private IThemeService themeService;

    @MockBean
    private IThemeRepository themeRepository;


    @Test
    void createNUpdateTheme() throws ComplisutraException {
        when(themeRepository.save(getTheme())).thenReturn(getTheme());
        assertEquals(themeService.createNUpdateTheme(getThemeDto()),getThemeDto());

    }


    @Test
    void fetchThemeDetails() throws ComplisutraException {
        when(themeRepository.findById(0)).thenReturn(Optional.of(getTheme()));
        assertEquals(themeService.findThemeById(0),getThemeDto());
    }

    @Test
    void fetchThemes() throws ComplisutraException {
        when( themeRepository.findByIsActiveAndThemeName(Boolean.TRUE,"ABC Theme")).thenReturn(Optional.of(List.of(getTheme())));
        assertEquals(themeService.findAllTheme("ABC Theme"),List.of(getThemeDto()));
    }

    @Test
    void inActiveTheme() throws ComplisutraException {
        when(themeRepository.findById(0)).thenReturn(Optional.of(getTheme()));
        when(themeRepository.save(getTheme())).thenReturn(getTheme());
        assertEquals(themeService.inActiveTheme(0),true);
    }




    ThemeDto getThemeDto(){
       ThemeDto themeDto=new ThemeDto();
        themeDto.setThemeID(0);
        themeDto.setThemeName("ABC Theme");
       themeDto.setThemeDescription("ABC Description");
       return themeDto;
    }

    Theme getTheme(){
        Theme theme=new Theme();
        ClazzAssembler.dtoToEntityMapping(getThemeDto(), theme);
        return theme;
    }

}