package com.complisutra.theme.app.services;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.theme.app.services.model.ThemeDto;

import java.util.List;

public interface IThemeService {

    /**
     * @param themeDto - themeDto Object
     * @return success or failure according to status
     * @throws ComplisutraException
     */
    ThemeDto createNUpdateTheme(ThemeDto themeDto) throws ComplisutraException;

    /**
     * @param themeDto
     * @return
     * @throws ComplisutraException
     */
//    ThemeDto updateTheme(ThemeDto themeDto) throws ComplisutraException;


    /**
     * @param themeID
     * @return Theme details based on given themeID
     * @throws ComplisutraException
     */
    ThemeDto findThemeById(int themeID) throws ComplisutraException;


    /**
     * @param themeName - Input themeName for filter
     * @return Theme Details based on  given parameter
     * @throws ComplisutraException
     */
    List<ThemeDto> findAllTheme(String themeName) throws ComplisutraException;


    /**
     * @param themeID - Input themeID
     * @throws ComplisutraException
     */
    boolean inActiveTheme(int themeID) throws ComplisutraException;

}
