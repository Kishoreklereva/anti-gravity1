package com.complisutra.common.util;

import static com.complisutra.common.constants.ComplisutraConstants.*;

import com.complisutra.authentication.model.ComplisutraUserDetails;
import com.complisutra.common.constants.ComplisutraConstants;
import jakarta.servlet.http.HttpServletRequest;
import lombok.experimental.UtilityClass;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;
import java.util.function.Supplier;

@UtilityClass
public class ComplisutraUtil {

    public Function<Integer,HttpStatus> createNUpdateHttpStatus = param -> param > 0 ? HttpStatus.OK : HttpStatus.CREATED;

    public Function<Object, Integer> optInt = param -> param == null ? 0 : Integer.parseInt(param.toString());
    public Function<Object, BigDecimal> optBigDec = param -> param == null ? BigDecimal.ZERO : new BigDecimal(param.toString());
    public Function<Object, String> optString = param -> param == null ? "" : param.toString();
    public Function<Object, Boolean> optBoolean = param -> param == null ? false : Boolean.parseBoolean(param.toString());

    public Function<Object, LocalDateTime> optLocalDateTime = param -> {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(HQL_DATE_FORMAT);
        return param == null ? null  : LocalDateTime.parse(param.toString(), formatter);
    };

    public Function<Object, LocalDateTime> optLocalDateTimeSec = param -> {
        return param == null ? null : LocalDateTime.parse(param.toString(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S"));
    };

 
    public Function<Object, LocalDate> optLocalDate = param -> {
        return param == null ? null : LocalDate.parse(param.toString(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    };


    public Function<Object, LocalDateTime> convertDate = param -> {
        return param == null ? null  : ((Timestamp)param).toLocalDateTime();
    };


    public Function<HttpServletRequest, String> getTokenFromRequest = request -> {
        String bearerToken = request.getHeader(TOKEN_KEY);

        if(StringUtils.hasText(bearerToken) && bearerToken.startsWith(TOKEN_PREFIX)){
            return bearerToken.substring(7, bearerToken.length());
        }

        return null;
    };

    public Supplier<ComplisutraUserDetails> currentLoginUser = () -> {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        return auth != null && auth.getPrincipal() instanceof ComplisutraUserDetails ? ((ComplisutraUserDetails)auth.getPrincipal()) : null;
    };

    public Supplier<String> dateTimeSupplier = () -> {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH-mm-ss-SSS");
        return now.format(formatter);
    };

    public String convertArrayToCommaSeparatedQuotes(String... arr) {
        StringBuilder builder = new StringBuilder();
        for (String a : arr) {
            builder.append("'").append(a).append("',");
        }
        if (arr.length > 0) {
            builder.deleteCharAt(builder.length() - 1);
        }
        return builder.toString();
    }

    public String buildExpression(double param1, double param2, String condition){
        String operator = "";
        switch (condition){
            case "GTE":
                operator = ">=";
                break;
            case "GT":
                operator = ">";
                break;
            case "LTE":
                operator = "<=";
                break;
            case "LT":
                operator = "<";
                break;
            case "EQ":
                operator = "==";
                break;
            default:
                operator = ""; // todo to through exception
        }

        return param1 + " " + operator + " " + param2;
    }

  public Function<String, Boolean> evaluateExpression =
      expression -> {
        ExpressionParser parser = new SpelExpressionParser();
        return parser.parseExpression(expression).getValue(Boolean.class);
      };
      
     public MultipartFile convertToMultipartFile(String localFilePath) throws IOException {
          File file = new File(localFilePath);

          return new MultipartFile() {
              @Override
              public String getName() {
                  return "file";
              }

              @Override
              public String getOriginalFilename() {
                  return file.getName();
              }

              @Override
              public String getContentType() {
                  return "application/pdf";
              }

              @Override
              public boolean isEmpty() {
                  return file.length() == 0;
              }

              @Override
              public long getSize() {
                  return file.length();
              }

              @Override
              public byte[] getBytes() throws IOException {
                  return Files.readAllBytes(file.toPath());
              }

              @Override
              public java.io.InputStream getInputStream() throws IOException {
                  return new FileInputStream(file);
              }

              @Override
              public void transferTo(File dest) throws IOException {
                  Files.copy(file.toPath(), dest.toPath());
              }
          };
      }
}
