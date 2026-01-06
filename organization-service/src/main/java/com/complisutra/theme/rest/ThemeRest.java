package com.complisutra.theme.rest;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.theme.app.services.IThemeService;
import com.complisutra.theme.app.services.model.ThemeDto;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@SecurityRequirement(name = "complisutraapi")
public class ThemeRest implements IThemeRest {


    @Autowired
    private IThemeService themeService;

    /**
     * @param themeDto
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> createNUpdateTheme(ThemeDto themeDto) throws ComplisutraException {

        themeService.createNUpdateTheme(themeDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Theme is Created")
                        .data(themeDto)
                        .build());
    }

    /**
     * @param themeDto
     * @return
     * @throws ComplisutraException
     */
//    @Override
//    public ResponseEntity<ComplisutraApiResponse> updateTheme(ThemeDto themeDto) throws ComplisutraException {
//        themeService.updateTheme(themeDto);
//        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(themeDto.getThemeID()))
//                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
//                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(themeDto.getThemeID()))
//                        .message("Theme is " + (themeDto.getThemeID() == 0 ? "Created" : "Updated"))
//                        .data(themeDto)
//                        .build());
//    }
    /**
     * @param themeID
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchThemeDetails(int themeID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .data(themeService.findThemeById(themeID))
                        .build());

    }

    /**
     * @param themeName
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchThemes(String themeName) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .data(themeService.findAllTheme(themeName))
                        .build());

    }

    /**
     * @param themeID
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> inActiveTheme(int themeID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .message("Theme is In-Active")
                        .data(themeService.inActiveTheme(themeID))
                        .build());
    }
}
