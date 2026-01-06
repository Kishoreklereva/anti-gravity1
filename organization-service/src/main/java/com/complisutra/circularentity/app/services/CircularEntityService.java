package com.complisutra.circularentity.app.services;

import java.io.InputStream;
import java.io.OutputStream;
import java.lang.System.Logger;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URL;
import java.net.URLDecoder;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Date;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeoutException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.json.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import javax.imageio.ImageIO;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

//import org.apache.http.HttpStatus;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.sl.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.hibernate.type.descriptor.java.ObjectJavaType;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.metadata.ChatGenerationMetadata;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RequestCallback;
import org.springframework.web.client.ResponseExtractor;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.complisutra.OrganizationEntity.app.domain.entity.OrgEntityCirculars;
import com.complisutra.OrganizationEntity.app.services.model.OrgEntityCircularDto;
import com.complisutra.circularentity.app.domain.entity.CircularType;
import com.complisutra.circularentity.app.domain.entity.EntityCircular;
import com.complisutra.circularentity.app.domain.entity.EntityOption;
import com.complisutra.circularentity.app.domain.entity.Obligation;
import com.complisutra.circularentity.app.domain.entity.Year;
import com.complisutra.circularentity.app.domain.repository.CircularTypeRepository;
import com.complisutra.circularentity.app.domain.repository.EntityCircularRepository;
import com.complisutra.circularentity.app.domain.repository.EntityOptionRepository;
import com.complisutra.circularentity.app.domain.repository.ObligationRepository;
import com.complisutra.circularentity.app.domain.repository.YearRepository;
import com.complisutra.circularentity.app.services.model.CircularData;
import com.complisutra.circularentity.app.services.model.CircularDetailsResponseDto;
import com.complisutra.circularentity.app.services.model.CircularTypeDto;
import com.complisutra.circularentity.app.services.model.EntityCircularDto;
import com.complisutra.circularentity.app.services.model.EntityOptionDto;
import com.complisutra.circularentity.app.services.model.ObligationDto;
import com.complisutra.circularentity.app.services.model.ScrapCircularData;
import com.complisutra.circularentity.app.services.model.YearDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.fileUpload.service.FileUploadService;
import com.complisutra.common.filestorage.FileStorageAdapter;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.services.AbstractApplicationService;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.notification.app.domain.repository.NotificationRepo;
import com.complisutra.notification.entity.Notification;
import com.complisutra.organisation.app.domain.entity.Organisation;
import com.complisutra.organisation.app.domain.repository.OrganisationRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import io.jsonwebtoken.io.IOException;
import net.sourceforge.tess4j.TesseractException;
import reactor.core.publisher.Mono;
import net.sourceforge.tess4j.ITesseract;  // Import ITesseract
import net.sourceforge.tess4j.Tesseract;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.v131.network.Network;
import org.openqa.selenium.devtools.v131.network.model.Headers;

@Service
public class CircularEntityService extends AbstractApplicationService implements ICircularEntityService {
	 @Autowired
	    private RestTemplate restTemplate;
	 @Autowired
	 private WebClient.Builder webClientBuilder;
	 
	 @Autowired
	 private FileUploadService fileUploadService;
	 
    @Autowired
    private CircularTypeRepository circularTypeRepository;

    @Autowired
    private EntityOptionRepository entityOptionRepository;

    @Autowired
    private YearRepository yearRepository;

    @Autowired
    private EntityCircularRepository entityCircularRepository;

    @Autowired
    private ObligationRepository obligationRepository;
    
    @Autowired
    private FileStorageAdapter fileStorageAdapter;

    @Autowired
    private ChatModel chatModel;

    @Autowired
    private NotificationRepo notificationRepo;
    
    @Autowired
    private OrganisationRepository organisationRepository;
    
    @Override
    public CircularDetailsResponseDto createCircularEntity(CircularDetailsResponseDto entityCircularDto)
            throws ComplisutraException {
    	
    	String urlPath = "https://www.npci.org.in/PDF/npci/{entityOption}/{year}/{fileName}.pdf";
    	urlPath = urlPath.replace("{year}", String.valueOf(entityCircularDto.getYearOfCirculer().getYear()));
    	urlPath = urlPath.replace("{fileName}", entityCircularDto.getCircularTypes().getFileName());
    	urlPath = urlPath.replace("{entityOption}", entityCircularDto.getEntityOptions().getOptionName());

    	String imageOutputDir = "target/pdf_files";
    	String saveDir = System.getProperty("user.dir") + File.separator + "target/pdf_files";

        String docxOutputPath = "target/docx_files/extracted_text.docx"; 
    	
    	 // Create the necessary directories if they don't exist
        createDirectoryIfNeeded(imageOutputDir);
        createDirectoryIfNeeded("target/docx_files");

        // Step 3: Download and process PDF
        try {
            String pdfFilePath = null;
            String imageFolder = null;
			String fileUrl="https://www.npci.org.in/PDF/npci/rupay/2024/RuPay-OC015-FY-24-25-RuPay-exclusive-lounge-access-policy.pdf";
//			String saveDir="target/pdfpdfFilePath";
			pdfFilePath = downloadPdfWithHeaders(fileUrl, saveDir);
			imageFolder = convertPdfToImage(pdfFilePath, imageOutputDir);  // Convert the PDF to images

            // Step 4: Extract text from images using OCR
			  // Extract text from all images in the folder
	        StringBuilder extractedText = new StringBuilder();
	        File folder = new File(imageFolder);
	        File[] files = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".png")); // Filter for PNG files

	        if (files != null) {
	            for (File imageFile : files) {
	                String text = extractTextFromImage(imageFile.getAbsolutePath());
	                extractedText.append(text).append("\n\n");
	            }
	        }

	        // Save extracted text to DOCX file
	        saveTextToDocx(extractedText.toString(), docxOutputPath);

        } catch (IOException | TesseractException e) {
//            throw new ComplisutraException("Error processing PDF to DOCX: " + e.getMessage(), e);
        	throw new RuntimeException("Error processing PDF to DOCX: " + e.getMessage(), e);
        }

    	
    	
        // Step 1: Save Circular Type
        CircularType circularType = new CircularType();
        circularType.setEntityName(entityCircularDto.getEntityCircular().getEntityName());
        circularType = circularTypeRepository.save(circularType);

        // Step 2: Save Entity Option
        EntityOption entityOption = new EntityOption();
        entityOption.setCircularTypeId(circularType); // Foreign key to circularType
        entityOption.setOptionName(entityCircularDto.getEntityOptions().getOptionName());  // Assuming one option
        entityOption = entityOptionRepository.save(entityOption);

        // Step 3: Save Year
        Year year = new Year();
        year.setEntityOption(entityOption); // Foreign key to entityOption
        year.setYear(entityCircularDto.getYearOfCirculer().getYear());
        year = yearRepository.save(year);

        // Step 4: Save Entity Circular
        EntityCircular entityCircular = new EntityCircular();
        entityCircular.setYear(year);  // Foreign key to year
        entityCircular.setCircularName(entityCircularDto.getCircularTypes().getCircularName());
        entityCircular.setStatus(entityCircularDto.getCircularTypes().isStatus());
        entityCircular.setCircularDate(entityCircularDto.getCircularTypes().getCircularDate());
        entityCircular.setDescription(entityCircularDto.getCircularTypes().getDescription());
        entityCircular.setMandateDate(entityCircularDto.getCircularTypes().getMandateDate());
        entityCircular.setUrl(entityCircularDto.getCircularTypes().getUrl());
        entityCircular = entityCircularRepository.save(entityCircular);

        // Step 5: Save Obligations
        for (ObligationDto obligationDto : entityCircularDto.getObligations()) {
            Obligation obligation = new Obligation();
            obligation.setEntityCircular(entityCircular);  // Foreign key to entityCircular
            obligation.setObligation(obligationDto.getObligation());
            obligation.setRiskDescription(obligationDto.getRiskDescription());
            obligationRepository.save(obligation);
        }

        // Step 6: Populate and return response DTO
        CircularDetailsResponseDto responseDto = new CircularDetailsResponseDto();
        responseDto.setEntityCircular(entityCircularDto.getEntityCircular());
        responseDto.setYearOfCirculer(entityCircularDto.getYearOfCirculer());
        responseDto.setObligations(entityCircularDto.getObligations());
        responseDto.setCircularTypes(entityCircularDto.getCircularTypes());
        responseDto.setEntityOptions(entityCircularDto.getEntityOptions());

        return responseDto;
    }
    
    
    
    
 
    
    
    
   
    public void createcir(String url, String entityType, String entityOpt)
            throws ComplisutraException {
    	
    	String urlPath = url;
    	System.out.println("urlPath " + urlPath);
    	
//    	 boolean urlExists = entityCircularRepository.existsByUrl(urlPath);
    	Integer result = entityCircularRepository.existsByUrl(urlPath);
    	boolean urlExists = result != null && result == 1;
    	System.out.println("result "+ result);

    	if (urlExists) {
    		System.out.println("The URL already exists in the database: " + urlPath);
    	    throw new ComplisutraException("The URL already exists in the database: " + urlPath);
    	}

    	 

    	
//    	urlPath = urlPath.replace("{year}", String.valueOf(entityCircularDto.getYearOfCirculer().getYear()));
//    	urlPath = urlPath.replace("{fileName}", entityCircularDto.getCircularTypes().getFileName());
//    	urlPath = urlPath.replace("{entityOption}", entityCircularDto.getEntityOptions().getOptionName());

    	String imageOutputDir = "target/pdf_files";
    	String saveDir = System.getProperty("user.dir") + File.separator + "target/pdf_files";

        String docxOutputPath = "target/docx_files/extracted_text.docx"; 
    	
    	 // Create the necessary directories if they don't exist
        createDirectoryIfNeeded(imageOutputDir);
        createDirectoryIfNeeded("target/docx_files");

        // Step 3: Download and process PDF
        try {
            String pdfFilePath = null;
            String imageFolder = null;
			String fileUrl=urlPath;
			
//			String saveDir="target/pdfpdfFilePath";
			System.out.println("fileUrl : " + fileUrl);
			pdfFilePath = downloadPdfWithHeaders(fileUrl, saveDir);
			imageFolder = convertPdfToImage(pdfFilePath, imageOutputDir);  // Convert the PDF to images

            // Step 4: Extract text from images using OCR
			  // Extract text from all images in the folder
	        StringBuilder extractedText = new StringBuilder();
	        File folder = new File(imageFolder);
	        File[] files = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".png")); // Filter for PNG files

	        if (files != null) {
	            for (File imageFile : files) {
	                String text = extractTextFromImage(imageFile.getAbsolutePath());
	                extractedText.append(text).append("\n\n");
	            }
	        }

	        // Save extracted text to DOCX file
	         saveTextToDocx(extractedText.toString(), docxOutputPath);
	         
	         Map<String, Object> response = extractCircularDetails(extractedText.toString()); // Get the full response

	            System.out.println("jsonData  afterrrrrrrrrr"+response);

	            // Map jsonData to CircularData objects
	            
	            
	            CircularData circularData = null; 
	             circularData = mapJsonToCircularData(response);
	            System.out.println("circularData123 : "+circularData);
	            
	            
	            
	            // Step 1: Save Circular Type
//	            CircularType circularType = new CircularType();
//	            circularType.setEntityName(entityType);
//	            circularType = circularTypeRepository.save(circularType);
	            
	            CircularType circularType = circularTypeRepository.findByEntityName(entityType)
	            	    .orElseGet(() -> {
	            	        CircularType newCircularType = new CircularType();
	            	        newCircularType.setEntityName(entityType);
	            	        return circularTypeRepository.save(newCircularType); // Save and return the new CircularType
	            	    });


	            
	            // Step 2: Save Entity Option
//	            EntityOption entityOption = new EntityOption();
//	            entityOption.setCircularTypeId(circularType);
//	            entityOption.setOptionName(entityCircularDto.getEntityOptions().getOptionName());
//	            entityOption = entityOptionRepository.save(entityOption);

				EntityOption entityOption = entityOptionRepository.findByOptionName(entityOpt)
				.orElseGet(() -> {
				    EntityOption newOption = new EntityOption();
				    newOption.setCircularTypeId(circularType); // Set the foreign key
				    newOption.setOptionName(entityOpt);
				    return entityOptionRepository.save(newOption); // Save and return the new option
				});

	            // Step 3: Save Year
//	            Year year = new Year();
//	            year.setEntityOption(entityOption); // Foreign key to entityOption
//	            year.setYear(entityCircularDto.getYearOfCirculer().getYear());
//	            year = yearRepository.save(year);
				int years = Integer.parseInt(circularData.getYear());
				Year year = yearRepository.findByYearAndOptionId(Integer.parseInt(circularData.getYear()),entityOption.getOptionId())
					    .orElseGet(() -> {
					        Year newYear = new Year();
					        newYear.setEntityOption(entityOption);
					        newYear.setYear(years);
					        return yearRepository.save(newYear);
					    });


	            // Step 4: Save Entity Circular
	            EntityCircular entityCircular = new EntityCircular();
	            entityCircular.setYear(year);  // Foreign key to year
	            entityCircular.setCircularName(circularData.getCircularTitle());
	            entityCircular.setStatus(false);
	            entityCircular.setCircularDate(LocalDate.parse(circularData.getCircularDate()));
	            entityCircular.setDescription(circularData.getCircularSummary());
	            entityCircular.setMandateDate(LocalDate.parse(circularData.getCircularMandateDate()));
	            entityCircular.setUrl(url);
	            entityCircular.setCircularNumber(circularData.getCircularNumber());
	            entityCircular = entityCircularRepository.save(entityCircular);
	            
	            
	            // Step 5: Save Obligations
	            for (Obligation obligation : circularData.getObligation()) {
	                obligation.setEntityCircular(entityCircular); 
	                obligation.setObligation(obligation.getObligation());
	                obligation.setRiskDescription(obligation.getRiskDescription());
	                obligation.setRegulatoryRisk(obligation.getRegulatoryRisk());
	                obligation.setSuggestiveControls(obligation.getSuggestiveControls());
	                obligation.setCircularsComplianceDate(obligation.getCircularsComplianceDate());
	                obligation.setCrossLinkageCircularNumber(obligation.getCrossLinkageCircularNumber());
	                obligation.setCrossLinkageReference(obligation.getCrossLinkageReference());
	                obligationRepository.save(obligation);
	            }

	            sendNotificationToAllOrganizations(entityCircular.getCircularName(),entityCircular.getDescription(),entityOption.getOptionId(),circularType.getEntityId());


        } catch (IOException | TesseractException | UnknownHostException e) {
        	throw new RuntimeException("Error processing PDF to DOCX: " + e.getMessage(), e);
        }
              
    }
    
    
    
    private void sendNotificationToAllOrganizations(String title, String content, Integer entityOpt,Integer entityId) {
    	System.out.println("entityIdentityId : "+ entityId);
        List<Organisation> organizations = organisationRepository.findWithOrgType(entityId);
        
        for (Organisation org : organizations) {
            Notification notification = new Notification();
            notification.setNoteTitle(title);
            notification.setNoteContent(content);
            notification.setNoteDate(new Date(0));
            notification.setOrgId(org.getOrganisationID());
            notification.setEntity("hhh");
            notification.setEntityOpt(entityOpt);
            notificationRepo.save(notification);
        }
    }

    
    
    
    
    
    
    
    
    public void createDirectoryIfNeeded(String directoryPath) {
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }
    
  
    
    
//    public String downloadPdfWithHeaders(String fileUrl, String saveDir) throws IOException {
//        System.out.println("Downloading PDF from: " + fileUrl);
//
//        createDirectoryIfNeeded(saveDir);
//
//        String fileName = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
//        Path outputPath = Path.of(saveDir, fileName);
//
//        RestTemplate restTemplate = new RestTemplate();
//        HttpHeaders headers = new HttpHeaders();
//        headers.set("Referer", "https://www.npci.org.in/"); // Referrer
//        headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.117 Safari/537.36");
//        headers.setAccept(List.of(MediaType.APPLICATION_PDF));
//
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        ResponseEntity<byte[]> response = restTemplate.exchange(fileUrl, HttpMethod.GET, entity, byte[].class);
//
//        if (response.getStatusCode() == HttpStatus.OK && MediaType.APPLICATION_PDF.equals(response.getHeaders().getContentType())) {
//            try {
//				Files.write(outputPath, response.getBody());
//			} catch (java.io.IOException e) {
//				e.printStackTrace();
//			}
//            System.out.println("PDF downloaded successfully to: " + outputPath);
//        } else {
//            System.err.println("Failed to download PDF. HTTP Status: " + response.getStatusCode() +
//                               ", Content-Type: " + response.getHeaders().getContentType());
//            throw new IOException("Invalid content type: " + response.getHeaders().getContentType());
//        }
//
//        return outputPath.toString();
//    }

    
    public String downloadPdfWithHeaders(String fileUrl, String saveDir) throws IOException {
        System.out.println("Downloading PDF from: " + fileUrl);

        // Fix URL Encoding
        fileUrl = URLDecoder.decode(fileUrl, StandardCharsets.UTF_8);

        createDirectoryIfNeeded(saveDir);
        String fileName = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
        Path outputPath = Path.of(saveDir, fileName);

        // Configure RestTemplate with Timeout
        HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory();
        requestFactory.setConnectTimeout(5000);
        requestFactory.setConnectTimeout(10000);
        RestTemplate restTemplate = new RestTemplate(requestFactory);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Referer", "https://www.npci.org.in/upi/circulars");
        headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.117 Safari/537.36");
        headers.setAccept(List.of(MediaType.APPLICATION_PDF));

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<byte[]> response = restTemplate.exchange(fileUrl, HttpMethod.GET, entity, byte[].class);
            if (response.getStatusCode() == HttpStatus.OK && MediaType.APPLICATION_PDF.equals(response.getHeaders().getContentType())) {
                Files.write(outputPath, response.getBody());
                System.out.println("PDF downloaded successfully to: " + outputPath);
            } else {
                System.err.println("Failed to download PDF. HTTP Status: " + response.getStatusCode() +
                                   ", Content-Type: " + response.getHeaders().getContentType());
                throw new IOException("Invalid content type: " + response.getHeaders().getContentType());
            }
        }catch (Exception e) {
			System.out.println("bbbb"+ e);
		}
        return outputPath.toString();
    }

    
    public String convertPdfToImage(String pdfFilePath, String outputBaseDir) throws IOException {
        try (PDDocument document = PDDocument.load(new File(pdfFilePath))) {
            PDFRenderer pdfRenderer = new PDFRenderer(document);

            for (int page = 0; page < document.getNumberOfPages(); page++) {
                // Render page to BufferedImage
                BufferedImage bufferedImage = pdfRenderer.renderImageWithDPI(page, 600, ImageType.RGB);

                // Create a white background for transparency issues
                BufferedImage whiteBackground = new BufferedImage(bufferedImage.getWidth(), bufferedImage.getHeight(), BufferedImage.TYPE_INT_RGB);
                Graphics2D graphics = whiteBackground.createGraphics();
                graphics.setBackground(Color.WHITE);
                graphics.clearRect(0, 0, whiteBackground.getWidth(), whiteBackground.getHeight());
                graphics.drawImage(bufferedImage, 0, 0, null);
                graphics.dispose();

                // Save the image
                String outputFilePath = outputBaseDir + "/page_" + (page + 1) + ".png";
                ImageIO.write(whiteBackground, "PNG", new File(outputFilePath));
//                System.out.println("Converted page " + (page + 1) + " to " + outputFilePath);
            }
        } catch (IOException | java.io.IOException e) {
            e.printStackTrace();
        }
        return outputBaseDir;
    


  
    }

   

    public String extractTextFromImage(String imagePath) throws TesseractException {
        // Create an ITesseract instance
        ITesseract tesseract = new Tesseract();
        String tessDataPath = "C:\\Users\\Sumeru_digital\\Desktop\\Git Projects\\Csutra-backend\\organization-service\\target\\tessdata";

        // Set Tesseract's data path and language
        tesseract.setDatapath(tessDataPath);
        tesseract.setLanguage("eng"); // Use English language

        // Input image file
        File imageFile = new File(imagePath);
        if (!imageFile.exists()) {
            throw new IllegalArgumentException("Image file not found: " + imageFile.getAbsolutePath());
        }

        try {
            // Perform OCR on the image
            String extractedText = tesseract.doOCR(imageFile);
//            System.out.println("Extracted Text: \n" + extractedText);
            return extractedText;
        } catch (TesseractException e) {
            System.err.println("Error during OCR: " + e.getMessage());
            throw e; // Rethrow exception for further handling, if needed
        }
    }
    

    
    
    // Method to save text to a DOCX file
    public void saveTextToDocx(String extractedText, String docxFilePath) throws IOException {
        XWPFDocument document = new XWPFDocument();
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText(extractedText);

        try (FileOutputStream out = new FileOutputStream(docxFilePath)) {
            document.write(out);
        } catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (java.io.IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }
    
    
    
    private static boolean isRowEmpty(Row row) {
        for (int cellIndex = 0; cellIndex < row.getLastCellNum(); cellIndex++) {
            Cell cell = row.getCell(cellIndex);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public List<CircularData> bulkEntityUpload(MultipartFile inputStream) throws ComplisutraException {
        List<CircularData> circularDataList = new ArrayList<>();
		try {
			XSSFWorkbook workbook = new XSSFWorkbook(inputStream.getInputStream());
			
//			  System.out.println("Hhhhhhhhhh"+ workbook);
			  XSSFSheet sheet = workbook.getSheetAt(0);
//			  System.out.println("Hhhhhhhhhh"+ sheet.get());
//			  for (Row row : sheet) {
//	                for (Cell cell : row) {
//	                    // Print each cell's value
//	                    System.out.print(getCellValue(cell) + "\t");
//	                }
//	                System.out.println(); // New line after each row
//	            }
			  
		        if (sheet == null) {
		            throw new ComplisutraException("Uploaded file is empty or does not contain any sheets.");
		        }

		        Row headerRow = sheet.getRow(0);
//		        System.out.println("headerRow"+headerRow);
		        if (headerRow == null) {
		            throw new ComplisutraException("The file does not contain any header row.");
		        }
		        
	
		        List<String> expectedHeaders = List.of(
		        	    "entityType", 
		        	    "entityOption", 
		        	    "year", 
		        	    "circularName", 
		        	    "circularNumber", 
		        	    "status", 
		        	    "circularDate", 
		        	    "mandateDate", 
		        	    "description", 
		        	    "url", 
		        	    "obligationName", 
		        	    "riskDescription", 
		        	    "regulatoryRisk", 
		        	    "crossLinkageCircularNumber", 
		        	    "crossLinkageReference", 
		        	    "suggestiveControls", 
		        	    "circularsComplianceDate"
		        	);

//		        List<String> actualHeaders = new ArrayList<>();
//		        for (Cell cell : headerRow) {
//		            actualHeaders.add(cell.getStringCellValue().trim().toLowerCase());
//		        }
		       
		        
		        
		        List<String> actualHeaders = new ArrayList<>();
//		        for (Cell cell : headerRow) {
//		            System.out.println("cell"+ cell);
//		        }
		        for (Cell cell : headerRow) {
		        	if (cell == null || cell.getCellType() == CellType.BLANK) {
		                // Skip empty or null cells
		                continue;
		            }
		        	 if (cell.getCellType() != CellType.STRING) {
		        	        throw new ComplisutraException(
		        	            "Header is not in proper format. Invalid header value: " + cell.toString() + 
		        	            ". Ensure all headers are text.");
		        	    }
		            actualHeaders.add(cell.getStringCellValue().trim().toLowerCase());
		        }
//		        System.out.println("Actual Headers: " + actualHeaders);
//		        System.out.println("Expected Headers: " + expectedHeaders);

		        // Normalize expected headers to lower case for case-insensitive comparison
		        List<String> normalizedExpectedHeaders = expectedHeaders.stream()
		                .map(String::toLowerCase)
		                .toList();

		        if (!actualHeaders.equals(normalizedExpectedHeaders)) {
		            throw new ComplisutraException("Invalid file format. Expected headers: " + expectedHeaders);
		        }

		        // Process each data row
		        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
		            Row row = sheet.getRow(i);
//			        System.out.println("Expected Headers: " + row);

		            if (row == null || isRowEmpty(row)) {
		                continue; // Skip empty rows
		            }
		            
		            
		            try {
//	                     System.out.println("years it"+ row);

		            String urlPath = ComplisutraUtil.optString.apply(row.getCell(9));
		        	

		        	String imageOutputDir = "target/pdf_files";
		        	String saveDir = System.getProperty("user.dir") + File.separator + "target/pdf_files";
		        	System.out.println("saveDir"+ saveDir);

		            CircularData circularData = new CircularData();
		            

		            // Step 1: Save Circular Type		            
		            String circularTypeName = ComplisutraUtil.optString.apply(row.getCell(0));
		            CircularType circularType = circularTypeRepository
		                    .findByEntityName(circularTypeName)
		                    .orElseGet(() -> {
		                        CircularType newCircularType = new CircularType();
		                        newCircularType.setEntityName(circularTypeName);
		                        return circularTypeRepository.save(newCircularType);
		                    });

		            int circularTypeId = circularType.getEntityId();
		            

		            String entityOptionName = ComplisutraUtil.optString.apply(row.getCell(1));
		            EntityOption entityOption = entityOptionRepository
		                    .findByEntityNameAndEntity(entityOptionName,circularTypeId)
		                    .orElseGet(() -> {
		                        EntityOption newEntityOption = new EntityOption();
		                        newEntityOption.setCircularTypeId(circularType);
		                        newEntityOption.setOptionName(entityOptionName);
		                        return entityOptionRepository.save(newEntityOption);
		                    });

		          
		            // Step 3: Save Year
		            
		            Integer year = null;
		            
//	                 System.out.println("years"+ row.getCell(2));

		         // Validate and extract the year value
		         if (row.getCell(2) != null) {
//                     System.out.println("years it"+row.getCell(2));

		             if (row.getCell(2).getCellType() == CellType.NUMERIC) {
		                 // Handle numeric cells
//	                      System.out.println("years int"+row.getCell(2));

		                 year = (int) row.getCell(2).getNumericCellValue();
//	                      System.out.println("years int"+year);

		             } else if (row.getCell(2).getCellType() == CellType.STRING) {
//		            	 System.out.println("years string"+row.getCell(2));
		                 // Handle string cells
		                 String cellValue = row.getCell(2).getStringCellValue().trim();
		                 if (cellValue.contains(".")) {
		                     cellValue = cellValue.substring(0, cellValue.indexOf('.')); // Remove decimal part
		                 }
		                 year = Integer.parseInt(cellValue); // Parse the year
//	                      System.out.println("years string"+year);

		             } else {
		                 throw new ComplisutraException("Invalid data type in year column for row: " + row.getRowNum());
		             }
		         } else {
		             throw new ComplisutraException("Year value is missing for row: " + row.getRowNum());
		         }
		            
                 System.out.println("years"+year);

		            Integer yearr = ComplisutraUtil.optInt.apply(year);
		            int optionId = entityOption.getOptionId();
		            Year years = yearRepository
		                    .findByYearAndOptionId(yearr,optionId)
		                    .orElseGet(() -> {
		                        Year neYear = new Year();
		                        neYear.setEntityOption(entityOption);
		                        neYear.setYear(yearr);
		                        return yearRepository.save(neYear);
		                    });

//                      System.out.println("years"+years);
		            // Step 4: Save Entity Circular
		            
		            String circularNumber = ComplisutraUtil.optString.apply(row.getCell(4));
		            EntityCircular entityCirculars = entityCircularRepository
		                    .findByCircularNumber(circularNumber)
		                    .orElseGet(() -> {
		                    	EntityCircular entityCircular = new EntityCircular();
		                        entityCircular.setYear(years); 
		    		            entityCircular.setCircularName(ComplisutraUtil.optString.apply(row.getCell(3)));
		    		            entityCircular.setCircularNumber(ComplisutraUtil.optString.apply(row.getCell(4)));
		    		            entityCircular.setStatus(ComplisutraUtil.optBoolean.apply(row.getCell(5)));
		    		            LocalDate circularDate = parseDate(row.getCell(6));
		    		            entityCircular.setCircularDate(circularDate);

		    		            
		    		            LocalDate mandateDate = parseDate(row.getCell(7));
		    		            entityCircular.setMandateDate(mandateDate);
		    		            
		    		            
		    		            entityCircular.setDescription(ComplisutraUtil.optString.apply(row.getCell(8)));
		    		            entityCircular.setUrl(ComplisutraUtil.optString.apply(row.getCell(9)));
		    		            String attachmentFilePath = null;
		    		            if (urlPath != null && !urlPath.isEmpty()) {
		    		                try {
		    		                    String localFilePath = downloadPdfWithHeaders(urlPath, saveDir);
		    		                    System.out.println("localFilePath"+ localFilePath);
		    		                    MultipartFile multipartFile = ComplisutraUtil.convertToMultipartFile(localFilePath);
		    		                    attachmentFilePath = fileStorageAdapter.upload(multipartFile, row.getCell(4).toString());
		    		                } catch (Exception e) {
		    		                    System.err.println("Error occurred while processing CircularNumber: " + circularNumber);
		    		                    e.printStackTrace();
		    		                }
		    		            }

//		    		            System.out.println("attachmentFilePath"+ attachmentFilePath);
				                entityCircular.setFileName(attachmentFilePath);
				                entityCircular.setStoredfilename(attachmentFilePath);
		    		            entityCircular.setStoredfilename(attachmentFilePath);
		                        return entityCircularRepository.save(entityCircular);
		                    });
		            
//		            System.out.println("ggggg" + entityCirculars);
//		            System.out.println("hhhhh"+ row.getCell(13));
		            String obligationName = ComplisutraUtil.optString.apply(row.getCell(11));
		            String crossLinkage = ComplisutraUtil.optString.apply(row.getCell(13));

//		            if (crossLinkage == null || crossLinkage.isEmpty()) {
//		                throw new ComplisutraException("Cross Linkage cannot be null for row: " + row.getRowNum());
//		            }
//		            System.out.println("entityCirculars"+entityCirculars.getCircularId());

		            Obligation obligations = obligationRepository
		            	    .findByrisk(obligationName)
		            	    .orElseGet(() -> {
		            	        System.out.println("Creating a new Obligation with risk: " + obligationName);
		            	        Obligation obligation = new Obligation();
		            	        obligation.setEntityCircular(entityCirculars);
		            	        obligation.setObligation(ComplisutraUtil.optString.apply(row.getCell(10)));
		            	        obligation.setRiskDescription(ComplisutraUtil.optString.apply(row.getCell(11)));
		            	        obligation.setRegulatoryRisk(ComplisutraUtil.optString.apply(row.getCell(12)));
		            	        obligation.setCrossLinkageCircularNumber(ComplisutraUtil.optString.apply(row.getCell(13)));
		            	        obligation.setCrossLinkageReference(ComplisutraUtil.optString.apply(row.getCell(14)));
		            	        obligation.setSuggestiveControls(ComplisutraUtil.optString.apply(row.getCell(15)));
		            	        
		            	        LocalDate complDate = parseDate(row.getCell(16));
		            	        obligation.setCircularsComplianceDate(complDate);
//		            	        obligation.setCircularsComplianceDate(ComplisutraUtil.optLocalDate.apply(row.getCell(16)));
		            	        obligationRepository.save(obligation);
		            	        return obligation;
		            	    });

//		            	if (obligationRepository.findByrisk(obligationName).isPresent()) {
//		            	    System.out.println("Obligation already exists for risk: " + obligationName);
//		            	} else {
//		            	    System.out.println("Obligation was created for risk: " + obligationName);
//		            	}

//		                System.out.println("Processed row " + i + ": " + circularData);

		            } catch (Exception e) {
//			            throw new ComplisutraException("Error processing row " + i + ": " + e.getMessage());

		                System.err.println("Error processing row " + i + ": " + e.getMessage());
		                e.printStackTrace();
		            }

		        }
//		        System.out.println("Total rows processed and saved: " + circularDataList.size());

		} catch (java.io.IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
//        return null;
	    return circularDataList;

    }
    
    
    private LocalDate parseDate(Cell cell) {
        if (cell == null) return null;
        try {
            if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                // Handle Excel's numeric date
                return cell.getDateCellValue().toInstant()
                           .atZone(ZoneId.systemDefault())
                           .toLocalDate();
            } else if (cell.getCellType() == CellType.STRING) {
                // Handle String dates in various formats
                String dateStr = cell.getStringCellValue().trim();
                try {
                    // Attempt ISO_LOCAL_DATE (yyyy-MM-dd)
                    return LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
                } catch (DateTimeParseException e) {
                    // Attempt dd/MM/yyyy
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    return LocalDate.parse(dateStr, formatter);
                }
            }
        } catch (Exception e) {
            System.err.println("Invalid date in cell: " + cell + " - " + e.getMessage());
        }
        return null; // Return null for invalid or missing dates
    }
    
    
    private static String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

//    private String getCellValue(Cell cell) {
//        if (cell == null) {
//            return null;
//        }
//        switch (cell.getCellType()) {
//            case STRING:
//                return cell.getStringCellValue();
//            case NUMERIC:
//                return String.valueOf(cell.getNumericCellValue());
//            case BOOLEAN:
//                return String.valueOf(cell.getBooleanCellValue());
//            default:
//                return null;
//        }
//    }
//    
    
    
    @Override
    public CircularTypeDto createCircularType(CircularTypeDto circularTypeDto)throws ComplisutraException{
    	CircularType circularTypeEntity = new CircularType();
        circularTypeEntity.setEntityName(circularTypeDto.getEntityName()); 
        circularTypeEntity.setDescription(circularTypeDto.getDescription());
        circularTypeEntity = circularTypeRepository.save(circularTypeEntity);
        CircularTypeDto savedCircularTypeDto = new CircularTypeDto();
        savedCircularTypeDto.setEntityId(circularTypeEntity.getEntityId());
        savedCircularTypeDto.setEntityName(circularTypeEntity.getEntityName());
        savedCircularTypeDto.setDescription(circularTypeEntity.getDescription());
        return savedCircularTypeDto;
    }
    
    @Override
    public List<CircularTypeDto> fetchCircularType(String entityName) throws ComplisutraException {
        List<CircularType> circularTypes;
        
        if(entityName != null && !entityName.isEmpty()) {
        	circularTypes = circularTypeRepository.findByName(entityName);
        }else {
        	circularTypes = circularTypeRepository.findAll();
        }

        List<CircularTypeDto> circularTypeDtos = circularTypes.stream()
                .map(circularType -> {
                    CircularTypeDto dto = new CircularTypeDto();
                    dto.setEntityId(circularType.getEntityId());
                    dto.setEntityName(circularType.getEntityName());
                    dto.setDescription(circularType.getDescription());
                    return dto;
                })
                .collect(Collectors.toList());
        return circularTypeDtos;
    }
    
    
    
    @Override
    public EntityOptionDto createCircularTypeMenu(EntityOptionDto entityOption)throws ComplisutraException{
    	   Optional<CircularType> circularTypeExists = circularTypeRepository.findById(entityOption.getCircularTypeId());
    	    if (!circularTypeExists.isPresent()) {
    	        throw new CompletionException(new Exception("Circular Type ID not found."));
    	    }

    	    EntityOption entity = new EntityOption();
    	    CircularType circularType = circularTypeExists.get();
    	    entity.setOptionName(entityOption.getOptionName());
    	    entity.setCircularTypeId(circularType);
//
    	    entity = entityOptionRepository.save(entity);
//
    	    EntityOptionDto result = new EntityOptionDto();
    	    result.setOptionId(entity.getOptionId());
    	    result.setOptionName(entity.getOptionName());
    	    result.setCircularTypeId(circularType.getEntityId());

    	    return result;
    }
    
    @Override
    public List<EntityOptionDto> fetchMenu(Integer circularTypeId, String optionName) throws ComplisutraException {
    	
    	  List<EntityOption> entityOptions;
//    	  if (optionName != null && !optionName.isEmpty()) {
//    		  entityOptions = entityOptionRepository.findByCircularTypeAndOptionName(circularTypeId,optionName);
//    	  }else {
//    		  entityOptions = entityOptionRepository.findByCircularType(circularTypeId); 
    		  entityOptions = entityOptionRepository.findFilteredAndSorted(circularTypeId);

//    	  }
        

        List<EntityOptionDto> entityOptionDtos = entityOptions.stream()
                .map(entityOption -> {
                    EntityOptionDto dto = new EntityOptionDto();
                    dto.setOptionId(entityOption.getOptionId());
                    dto.setCircularTypeId(entityOption.getCircularTypeId().getEntityId());
                    dto.setOptionName(entityOption.getOptionName());
                    return dto;
                })
                .collect(Collectors.toList());

        return entityOptionDtos;
    }
    
    @Override
    public YearDto createYear(YearDto yearDto)throws ComplisutraException{
    	Optional<EntityOption> entityTypeExists = entityOptionRepository.findById(yearDto.getOptionId());
	    if (!entityTypeExists.isPresent()) {
	        throw new CompletionException(new Exception("Entity Option ID not found."));
	    }
	    
	    if (!isValidYear(yearDto.getYear())) {
            throw new ComplisutraException("Invalid year format. Year must be a four-digit integer between 1000 and 9999.");
        }
	    
	    boolean yearExists = yearRepository.existsByEntityOption_OptionIdAndYear(yearDto.getOptionId(), yearDto.getYear());
	    if (yearExists) {
//	        throw new ComplisutraException("This year already exists for the given option ID.");
	    	Year existingYear = yearRepository.findByEntityOption_OptionIdAndYear(yearDto.getOptionId(), yearDto.getYear());
	        yearDto.setYearId(existingYear.getYearId());
	    	return yearDto;
	    }

	    Year years = new Year();
	    EntityOption entityOption = entityTypeExists.get();
	    years.setYear(yearDto.getYear());
	    years.setEntityOption(entityOption);
	    years = yearRepository.save(years);
	    YearDto result = new YearDto();
	    result.setYearId(years.getYearId());
	    result.setYear(years.getYear());
	    result.setOptionId(entityOption.getOptionId());
	    return result;
    }

	private boolean isValidYear(int year) {
		return year >= 1000 && year <= 9999;
	}

//	@Override
//	public List<YearDto> fetchYear(Integer optionId,Integer year) throws ComplisutraException {
//		List<Year> years;
//		
//		if(year != null) {
//			 years = yearRepository.findByOptionIdAndYear(optionId,year);
//		}else {
//			 years = yearRepository.findByOptionId(optionId);
//		}
//		
//		 Year existYear = years.get();
//		    YearDto result = new YearDto();
//		    ClazzAssembler.persistenceObjToDto(existYear, result);
//		    
//		return result;
//	}
//	
	
	@Override
	public List<YearDto> fetchYear(Integer optionId) throws ComplisutraException {

	    List<Year> years = yearRepository.findByOptionId(optionId);
	    if (years.isEmpty()) {
	        throw new ComplisutraException("No years found for the given optionId and year.");
	    }

	    List<YearDto> result = new ArrayList<>();
	    for (Year yearEntity : years) {
	        YearDto dto = new YearDto();
	        ClazzAssembler.persistenceObjToDto(yearEntity, dto);
	        result.add(dto);
	    }

	    return result;
	}

	
	@Override
	public EntityCircularDto createCircular(EntityCircularDto entityCircularDto)throws ComplisutraException{
		 try {
		Optional<Year> yearExist = yearRepository.findById(entityCircularDto.getYearId());
		
		if(!yearExist.isPresent()) {
	        throw new ComplisutraException("Year ID not found.");
		}
		
	    Optional<EntityCircular> existingCircular = entityCircularRepository.findByCircularNumber(entityCircularDto.getCircularNumber());
//        if (existingCircular.isPresent()) {
//        	 entityCircularDto.setCircularId(existingCircular.get().getCircularId());
//        	 return entityCircularDto;
//        }
      if (existingCircular.isPresent()) {
	        throw new ComplisutraException("Circular Already Exist!!");

   }
		EntityCircular create = new EntityCircular();
		ClazzAssembler.dtoToEntityMapping(entityCircularDto, create);

		 create = entityCircularRepository.save(create);
		 ClazzAssembler.persistenceObjToDto(create, entityCircularDto);
		 String title=entityCircularDto.getCircularName();
		 String content = entityCircularDto.getDescription();
		 String entityType = "jjjj";
		 Integer entityOption = yearExist.get().getEntityOption().getOptionId();
		 CircularType circularType = yearExist.get().getEntityOption().getCircularTypeId();
		 sendNotificationToAllOrganizations(title,content,entityOption,circularType.getEntityId());
		 
		 return entityCircularDto;
		 
		 }catch (Exception e) {
			 System.out.println("gggggggggggggggggggggggg2");
             fileUploadService.deleteAttachment(entityCircularDto.getStoredfilename());		        
		     throw new ComplisutraException("Error occurred while creating circular: " + e.getMessage());
		}
	}

	
	@Override
	public List<EntityCircularDto> fetchCirculars(Integer year, String circularName)throws ComplisutraException{
		List<EntityCircular> circularList;
		if(circularName != null && !circularName.isEmpty()) {
			circularList= entityCircularRepository.fetchByyearIdAndCircularName(year,circularName);
		}else {
			circularList= entityCircularRepository.fetchByyearId(year);
		}
		
		
		
		 List<EntityCircularDto> entityCircularDtos = circularList.stream()
		            .map(entityCircular -> {
		                EntityCircularDto dto = new EntityCircularDto();
		                dto.setCircularId(entityCircular.getCircularId());
		                dto.setYearId(entityCircular.getYear().getYearId());
		                dto.setCircularName(entityCircular.getCircularName());
		                dto.setStatus(entityCircular.isStatus());
		                dto.setCircularDate(entityCircular.getCircularDate());
		                dto.setDescription(entityCircular.getDescription());
		                dto.setMandateDate(entityCircular.getMandateDate());
		                dto.setUrl(entityCircular.getUrl());
		                dto.setCircularNumber(entityCircular.getCircularNumber());
//		                dto.setCrossLinkage(entityCircular.getCrossLinkage());
		                return dto;
		            })
		            .collect(Collectors.toList());

		    return entityCircularDtos;
	}
	
	@Override
	public List<ObligationDto> createObligations(Integer circularId, List<ObligationDto> obligationDtos) throws ComplisutraException {
	    Optional<EntityCircular> circularExist = entityCircularRepository.findById(circularId);
	    if (!circularExist.isPresent()) {
	        throw new ComplisutraException("Circular ID " + circularId + " not found.");
	    }

	    EntityCircular entityCircular = circularExist.get();

	    List<Obligation> obligations = obligationDtos.stream()
	            .map(dto -> {
	                Obligation obligation = new Obligation();
	                ClazzAssembler.dtoToEntityMapping(dto, obligation);
	                obligation.setEntityCircular(entityCircular);
	                return obligation;
	            })
	            .collect(Collectors.toList());

	    List<Obligation> savedObligations = obligationRepository.saveAll(obligations);

	    return savedObligations.stream()
	            .map(obligation -> {
	                ObligationDto result = new ObligationDto();
	                ClazzAssembler.persistenceObjToDto(obligation, result);
	                return result;
	            })
	            .collect(Collectors.toList());
	}

	
//--------------------chata gpt----------------------//

    @Override
    public List<CircularData> extractCircularData(MultipartFile file) throws CompletionException {
        List<CircularData> circularDataList = new ArrayList<>();
        CircularData circularData = null; // Declare outside the try block

        try {
            // Read document content
             System.out.println("file.getInputStream()"+file.getInputStream());
            XWPFDocument document = new XWPFDocument(file.getInputStream());
//            PDDocument document = PDDocument.load(file.getInputStream());

            // Extract text from the PDF
//            PDFTextStripper pdfStripper = new PDFTextStripper();
//            String content = pdfStripper.getText(document);
//            System.out.println("Hhhhhhhhhh"+document);
            String content = extractTextFromDocument(document);
            System.out.println("Hhhhhhhhhh"+content);
            // Extract information using AI or NLP service
//            Map<String, Object> jsonData = extractCircularDetails(content); chat gpt4
            Map<String, Object> response = extractCircularDetails(content); // Get the full response

            System.out.println("jsonData  afterrrrrrrrrr"+response);

            // Map jsonData to CircularData objects
            
            
            
             circularData = mapJsonToCircularData(response);
            System.out.println("circularData123 : "+circularData);
//            circularDataList.add(circularData);

        } catch (Exception e) {
            throw new CompletionException("Error processing document", e);
        }
        if (circularData != null) {
            circularDataList.add(circularData);
        }

        return circularDataList;  
        }

    public String extractTextFromPdf(MultipartFile file) throws java.io.IOException {
        try {
            // Load the PDF from MultipartFile
            PDDocument document = PDDocument.load(file.getInputStream());

            // Extract text using PDFBox
            PDFTextStripper pdfStripper = new PDFTextStripper();
            String pdfText = pdfStripper.getText(document);

            // Close the document
            document.close();

            return pdfText;
        } catch (IOException e) {
            throw new RuntimeException("Error processing PDF file: " + e.getMessage(), e);
        }
    }
	//-------------ollama-------------------
//	@Override
//	public List<CircularData> extractCircularData(MultipartFile file) throws CompletionException {
//	    List<CircularData> circularDataList = new ArrayList<>();
//	    long fileSize = file.getSize();
//	    System.out.println("fileSize2 "+ fileSize);
//	    CircularData circularData = null; // Declare outside the try block
//
//	    try (InputStream inputStream = file.getInputStream()) {
//	        // Read document content
//	        XWPFDocument document = new XWPFDocument(inputStream);
//	        String content = extractTextFromDocument(document);
//	        
//	        // Log extracted content (optional)
////	        logger.debug("Extracted content: {}", content);
//	        System.out.println("Extracted content: {}"+ content);
//
//	        // Extract information using AI or NLP service
//	        Object response = extractCircularDetails(content); // Get the full response
////	        logger.info("AI/NLP Response: {}", response);
//
//	        // Map jsonData to CircularData objects (if response is a JSON-like structure)
//	        circularData = mapJsonToCircularData(response);
////	        logger.debug("Mapped CircularData: {}", circularData);
//
//	        // Add to the list if data was successfully mapped
//	        if (circularData != null) {
//	            circularDataList.add(circularData);
//	        }
//
//	    } catch (IOException e) {
////	        logger.error("Error reading file", e);
//	    	 System.out.println("Error reading file"+ e);
//	        throw new CompletionException("Error reading file", e);
//	    } catch (Exception e) {
////	        logger.error("Unexpected error processing document", e);
//	    	 System.out.println("Error reading filfffe"+ e);
//
//	        throw new CompletionException("Error processing document", e);
//	    }
//
//	    return circularDataList;
//	}

    private String extractTextFromDocument(XWPFDocument document) {
        StringBuilder text = new StringBuilder();
        document.getParagraphs().forEach(paragraph -> text.append(paragraph.getText()).append("\n"));
//        System.out.println("hh3333"+text);
        String cleanedText = cleanDocumentContent(text.toString());

        return cleanedText;
    }

    
    
//    public String cleanDocumentContent(String rawContent) {
//        // Replace multiple spaces with a single space
//        String cleanedContent = rawContent.replaceAll("\\s+", " ");
//
//        // Remove unnecessary line breaks or carriage returns
//        cleanedContent = cleanedContent.replaceAll("[\\r\\n]+", " ");
//
//        // Optionally, remove unwanted characters or patterns (e.g., phone numbers, addresses, etc.)
//        cleanedContent = cleanedContent.replaceAll("(?i)(NPCI|POOJA|contact|CIN|\\d{10,})", "");
//
//        // Remove headers, footers, or repeating phrases (e.g., specific circular references)
//        cleanedContent = cleanedContent.replaceAll("(?i)\\b(NPCI/[^\\s]+|To,|Date:|Annexure\\s+[A-Z])\\b", "");
//
//        // Trim extra leading or trailing spaces
//        cleanedContent = cleanedContent.trim();
//
//        return cleanedContent;
//    }
    
    
    private String cleanDocumentContent(String rawContent) {
        // Replace multiple spaces with a single space
        String cleanedContent = rawContent.replaceAll("\\s+", " ");

        // Remove unnecessary line breaks or carriage returns (i.e., multiple newlines)
        cleanedContent = cleanedContent.replaceAll("[\\r\\n]+", " ");

        // Remove specific unwanted patterns, but **keep NPCI** and other important terms
        cleanedContent = cleanedContent.replaceAll("(?i)(POOJA|contact|CIN|\\d{10,})", "");  // Only remove unwanted terms

        // Optionally, remove headers/footers or repeating phrases (adjust regex as needed)
        cleanedContent = cleanedContent.replaceAll("(?i)\\b(To,|Date:|Annexure\\s+[A-Z]|[A-Za-z]{3}/[0-9]+/[A-Z]+/[A-Z]+/[0-9]+)\\b", "");

        // Trim extra leading or trailing spaces
        cleanedContent = cleanedContent.trim();

        return cleanedContent;
    }


    //  this is for ollama //
//    public Object extractCircularDetails(String content) {
//    	 try {
//    	        // Generate the prompt for the AI model
//    	        String prompt = generatePrompt(content); // Your logic to create the prompt
//
//    	        // Call the Ollama model using the ChatModel interface
//    	        ChatResponse chatResponse = chatModel.call(
//    	            new Prompt(prompt, OllamaOptions.builder()
//    	                .withModel("llama3.2:latest")
//    	                .build()
//    	            )
//    	        );
//
//    	        Generation generationResult = chatResponse.getResult();
//
//    	        AssistantMessage assistantMessage = generationResult.getOutput();
//
//    	        String modelResponse = assistantMessage.getContent(); 
//    	        
//    	        String cleanedResponse =cleanResponse(modelResponse);
//    	              
//    	        System.out.println("Cleaned response: " + cleanedResponse);
//
//if (cleanedResponse.isEmpty()) {
//throw new RuntimeException("Model response is empty or malformed after cleaning.");
//}
//
//if (!isValidJson(cleanedResponse)) {
//throw new RuntimeException("Model response is not valid JSON: " + cleanedResponse);
//}
//
//    	        ObjectMapper objectMapper = new ObjectMapper();
//                Map<String, Object> normalObject = objectMapper.readValue(cleanedResponse, Map.class);
//
//                return normalObject;
//
//    	    } catch (Exception e) {
//    	        e.printStackTrace();
//    	        throw new RuntimeException("Error while extracting circular details", e);
//    	    }
//    }

//    private String cleanResponse(String response) {
//        return response.replaceAll("(?i)^Here is the extracted data in JSON format:\\s*", "") // Case-insensitive match
//            .replaceAll("//.*", "") // Remove single-line comments
//            .replaceAll("/\\*.*?\\*/", "") // Remove multi-line comments
//            .trim();
//    }
    
    private String cleanResponse(String response) {
        // Remove introductory text like "I'll provide the extracted data in the required JSON format."
        // Match the JSON block that starts with '{' and ends with '}'
        String jsonRegex = "\\{.*\\}";  // Regex to match everything between '{' and '}'
        Pattern pattern = Pattern.compile(jsonRegex, Pattern.DOTALL);  // Pattern.DOTALL allows multi-line matching
        Matcher matcher = pattern.matcher(response);

        // If a match is found, return the matched JSON block, else return empty string
        if (matcher.find()) {
            return matcher.group(0).trim();
        } else {
            return "";  // Return empty string if no valid JSON is found
        }
    }
    
    private boolean isValidJson(String json) {
        try {
            new ObjectMapper().readTree(json); // Try to parse the string as JSON
            return true;
        } catch (Exception e) {
            return false; // If parsing fails, it's not valid JSON
        }
    }

// --------------gpt-4---------------//
    
    
    private Map<String, Object> extractCircularDetails(String content) throws UnknownHostException {
    	
    	 try {
             String openaiApiKey = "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";

    		 String systemPrompt = "You are an AI assistant specialized in extracting details from documents.";
//             String userPrompt = generatePrompt(content);
//    	        WebClient webClient = WebClient.create();
//
//    	        Map<String, Object> requestBody = Map.of(
//    	                "model", "gpt-4",
//    	                "messages", List.of(
//    	                        Map.of("role", "system", "content", systemPrompt),
//    	                        Map.of("role", "user", "content", userPrompt)
//    	                )
//    	        );
//
//    	        // Call OpenAI API and return the response
//    	        return webClient.post()
//    	                .uri("https://api.openai.com/v1/chat/completions")
//    	                .header("Authorization", "Bearer " + openaiApiKey)
//    	                .header("Content-Type", "application/json")
//    	                .bodyValue(requestBody)
//    	                .retrieve()
//    	                .bodyToMono(Map.class)
//    	                .block();
//    	    } catch (WebClientResponseException e) {
//    	        System.err.println("API Error: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
//    	        throw new RuntimeException("Failed to call OpenAI API", e);
//    	    } catch (Exception e) {
//    	        System.err.println("Unexpected error: " + e.getMessage());
//    	        throw new RuntimeException("An unexpected error occurred", e);
//    	    }
//    }
    		 String userPrompt = generatePrompt(content);

    	        WebClient webClient = WebClient.builder()
    	            .baseUrl("https://api.openai.com/v1/chat/completions")
    	            .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + openaiApiKey)
    	            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
    	            .build();

    	        Map<String, Object> requestBody = Map.of(
    	            "model", "gpt-4",
    	            "messages", List.of(
    	                Map.of("role", "system", "content", systemPrompt),
    	                Map.of("role", "user", "content", userPrompt)
    	            )
    	        );

    	        return webClient.post()
    	            .bodyValue(requestBody)
    	            .retrieve()
    	            .bodyToMono(Map.class)
    	            .block();
    	    } catch (WebClientResponseException e) {
    	        System.err.println("API Error: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
    	        throw new RuntimeException("Failed to call OpenAI API", e);
    	    } catch (Exception e) {
    	        System.err.println("Unexpected error: " + e.getMessage());
    	        throw new RuntimeException("An unexpected error occurred", e);
    	    }
    	}

    private String generatePrompt(String content) {
        return "Analyze the following document content thoroughly, line by line:\n" + content + "\n" +
               "Identify and extract all regulatory obligations, associated risks, and any details such as amounts, limits, dates, or special conditions mentioned in the document.\n" +
               "Ensure that each obligation is accurately captured, with attention to any specific conditions, amounts, or dates mentioned.\n" +
               "Additionally, provide a summary of the circular that captures its overall purpose, key highlights, and important points.\n" +
               "Include the mandate date of the entire circular, specifying when it comes into effect or is required to be enforced.\n" +
               "Extract the year (e.g., 2022, 2023, 2024) from the circular content, indicating which year it corresponds to.\n" +
               "All date fields, including MandateDate, CircularDate, and CircularComplianceDate, must be formatted in the ISO 8601 format (yyyy-MM-dd).\n" +
               "Ensure that the CircularNumber field accurately reflects the **NPCI Circular Number** (e.g., 'NPCI/2022-23/OC/PD/002' or similar format), which will typically be located at the **beginning of the document**.\n" + 
               "You must include **at least two obligations and a maximum of ten obligations** in the extracted data, ensuring that all relevant obligations are captured, with no omissions.\n" +
               "Present the findings strictly in JSON format with the following structure, and **DO NOT include any commentary, explanations, or data outside the JSON structure**:\n" +
               "{\n" +
               "  \"Circular\": {\n" +
               "    \"CircularNumber\": \"<Circular Number>\",\n" +
               "    \"CircularName\": \"<tittle of the circular>\",\n" +
               "    \"CircularDate\": \"<Date of the Circular in yyyy-MM-dd format>\",\n" +
               "    \"MandateDate\": \"<Date the circular comes into effect in yyyy-MM-dd format>\",\n" +
               "    \"Year\": \"<Year the circular corresponds to>\",\n" +
               "    \"CircularSummary\": \"<Summary of the circular including its purpose, key highlights, and important points>\",\n" +
               "    \"Obligations\": [\n" +
               "      {\n" +
               "        \"RiskDescription\": \"<Brief description of the regulatory obligation>\",\n" +
               "        \"Obligation\": \"<Detailed description of the regulatory obligation, including any specified amounts, limits, or special conditions>\",\n" +
               "        \"RegulatoryRisk\": \"<Description of potential risks associated with non-compliance, including any penalties or consequences>\",\n" +
               "        \"DateOfCircular\": \"<Specific date of the circular, if relevant to the obligation, in yyyy-MM-dd format>\",\n" +
               "        \"CrossLinkageReference\": \"<References to related laws, guidelines, or other documents, or 'NA' if not applicable>\",\n" +
               "        \"CrossLinkageCircularNumber\": \"<Circular number(s) related to the cross-linkage, or 'NA' if not applicable>\",\n" +
               "        \"SuggestiveControls\": \"<Recommended actions to mitigate identified risks, such as internal controls or process adjustments>\",\n" +
               "        \"CircularComplianceDate\": \"<Deadline for compliance, if specified, in yyyy-MM-dd format, or 'NA' if not applicable>\",\n" +
               "        \"AmountLimit\": \"<Any specific amount or financial limit mentioned, or 'NA' if not applicable>\"\n" +
               "      }\n" +
               "    ]\n" +
               "  }\n" +
               "}\n" +
               "Ensure that all dates are converted to the yyyy-MM-dd format, and every obligation is included without omission. Maintain clarity and accuracy in the presentation of dates, mandate date, circular summary, each obligation, and its associated risks. **DO NOT include any other text outside the JSON structure**.";
    }


//    private String generatePrompt(String content) {
//        return "Analyze the following document content thoroughly, line by line:\n" + content + "\n" +
//               "Identify and extract all regulatory obligations, associated risks, and any details such as amounts, limits, dates, or special conditions mentioned in the document.\n" +
//               "Ensure that each obligation is accurately captured, with attention to any specific conditions, amounts, or dates mentioned.\n" +
//               "Additionally, provide a summary of the circular that captures its overall purpose, key highlights, and important points.\n" +
//               "Include the mandate date of the entire circular, specifying when it comes into effect or is required to be enforced.\n" +
//               "Extract the year (e.g., 2022, 2023, 2024) from the circular content, indicating which year it corresponds to.\n" +
//               "All date fields, including MandateDate, CircularDate, and CircularComplianceDate, must be formatted in the ISO 8601 format (yyyy-MM-dd).\n" +
//               "Present the findings strictly in JSON format with the following structure, and do not include any data or commentary outside the JSON structure:\n" +
//               "{\n" +
//               "  \"Circular\": {\n" +
//               "    \"CircularNumber\": \"<Circular Number>\",\n" +
//               "    \"CircularDate\": \"<Date of the Circular in yyyy-MM-dd format>\",\n" +
//               "    \"MandateDate\": \"<Date the circular comes into effect in yyyy-MM-dd format>\",\n" +
//               "    \"Year\": \"<Year the circular corresponds to>\",\n" +
//               "    \"CircularSummary\": \"<Summary of the circular including its purpose, key highlights, and important points>\",\n" +
//               "    \"Obligations\": [\n" +
//               "      {\n" +
//               "        \"RiskDescription\": \"<Brief description of the regulatory obligation>\",\n" +
//               "        \"Obligation\": \"<Detailed description of the regulatory obligation, including any specified amounts, limits, or special conditions>\",\n" +
//               "        \"RegulatoryRisk\": \"<Description of potential risks associated with non-compliance, including any penalties or consequences>\",\n" +
//               "        \"DateOfCircular\": \"<Specific date of the circular, if relevant to the obligation, in yyyy-MM-dd format>\",\n" +
//               "        \"CrossLinkageReference\": \"<References to related laws, guidelines, or other documents, or 'NA' if not applicable>\",\n" +
//               "        \"CrossLinkageCircularNumber\": \"<Circular number(s) related to the cross-linkage, or 'NA' if not applicable>\",\n" +
//               "        \"SuggestiveControls\": \"<Recommended actions to mitigate identified risks, such as internal controls or process adjustments>\",\n" +
//               "        \"CircularComplianceDate\": \"<Deadline for compliance, if specified, in yyyy-MM-dd format, or 'NA' if not applicable>\",\n" +
//               "        \"AmountLimit\": \"<Any specific amount or financial limit mentioned, or 'NA' if not applicable>\"\n" +
//               "      }\n" +
//               "    ]\n" +
//               "  }\n" +
//               "}\n" +
//               "Ensure that all dates are converted to the yyyy-MM-dd format, and every obligation is included without omission. Maintain clarity and accuracy in the presentation of dates, mandate date, circular summary, each obligation, and its associated risks.";
//    }

    
    //--------------ollama list add-------------//
//    public CircularData mapJsonToCircularData(Object jsonData) {
//        if (jsonData == null) {
//            throw new IllegalArgumentException("jsonData cannot be null");
//        }
//
//        // Cast jsonData to a Map<String, Object> (assuming it's a Map containing the circular data)
//        Map<String, Object> outerMap = (Map<String, Object>) jsonData;
//
//        // Extract the circular map from the outer map (the data is inside "Circular" key)
//        Map<String, Object> circularMap = (Map<String, Object>) outerMap.get("Circular");
//        System.out.println("Circular Map : "+circularMap);
//
//        if (circularMap == null) {
//            throw new RuntimeException("Circular data is missing in the JSON response.");
//        }
//
//        CircularData circularData = new CircularData();
//
//        // Map Circular fields
//        circularData.setCircularNumber((String) circularMap.get("CircularNumber"));
//        circularData.setCircularDate((String) circularMap.get("CircularDate"));
//        circularData.setCircularSummary((String) circularMap.get("CircularSummary"));
//        circularData.setCircularMandateDate((String) circularMap.get("MandateDate"));
//        circularData.setCircularTitle((String) circularMap.get("CircularName"));
//        circularData.setYear((String) circularMap.get("Year").toString());
//
//        // Extract and map Obligations
//        List<Map<String, Object>> obligationsList = (List<Map<String, Object>>) circularMap.get("Obligations");
//        if (obligationsList != null) {
//            List<Obligation> obligations = new ArrayList<>();
//            for (Map<String, Object> obligationMap : obligationsList) {
//                Obligation obligation = new Obligation();
//
//                // Map obligation fields
//                obligation.setRiskDescription((String) obligationMap.get("RiskDescription"));
//                obligation.setObligation((String) obligationMap.get("Obligation"));
//                obligation.setRegulatoryRisk((String) obligationMap.get("RegulatoryRisk"));
//                obligation.setCrossLinkageReference((String) obligationMap.getOrDefault("CrossLinkageReference", "NA"));
//                obligation.setCrossLinkageCircularNumber((String) obligationMap.getOrDefault("CrossLinkageCircularNumber", "NA"));
//                obligation.setSuggestiveControls((String) obligationMap.get("SuggestiveControls"));
//
//                // Map Circular Compliance Date (check if it's 'NA')
//                String complianceDateStr = (String) obligationMap.get("CircularComplianceDate");
//                if (complianceDateStr != null && !complianceDateStr.equals("NA")) {
//                    obligation.setCircularsComplianceDate(ComplisutraUtil.optLocalDate.apply(complianceDateStr));
//                } else {
//                    obligation.setCircularsComplianceDate(ComplisutraUtil.optLocalDate.apply("2024-12-12"));  // Default fallback date
//                }
//
//
//                // Add the obligation to the list
//                obligations.add(obligation);
//            }
//
//            // Set the obligations list in the circular data
//            circularData.setObligation(obligations);
//        }
//
//        // Return the populated CircularData object
//        return circularData;
//    }






    
    public CircularData mapJsonToCircularData(Map<String, Object> jsonData) {
        if (jsonData == null) {
            throw new IllegalArgumentException("jsonData cannot be null");
        }
        
        System.out.println("jsonData122345"+jsonData);

        CircularData circularData = new CircularData();
        List<Map<String, Object>> choices = (List<Map<String, Object>>) jsonData.get("choices");
        System.out.println("choices: " + choices);

        if (choices != null && !choices.isEmpty()) {
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");

            if (message != null) {
                System.out.println("message: " + message);
                Object content = message.get("content");
                System.out.println("Content: " + content);

                if (content instanceof String) {
                    try {
                        // Parse the content string into a Map
                        ObjectMapper objectMapper = new ObjectMapper();
                        Map<String, Object> contentMap = objectMapper.readValue((String) content, Map.class);
                        System.out.println("Parsed Content Map: " + contentMap);

                        Map<String, Object> circularMap = (Map<String, Object>) contentMap.get("Circular");
                        if (circularMap != null) {
                            System.out.println("Circular Map: " + circularMap);

                            // Map Circular data with proper date formatting
                            circularData.setCircularNumber((String) circularMap.get("CircularNumber"));
                            circularData.setCircularDate((String) circularMap.get("CircularDate"));
                            circularData.setCircularTitle((String) circularMap.get("CircularName"));
                            circularData.setCircularSummary((String) circularMap.get("CircularSummary"));
                            circularData.setCircularMandateDate((String) circularMap.get("MandateDate"));

                            // Extract and set Year
                            String yearStr = (String) circularMap.get("Year");
                            circularData.setYear(yearStr);

                            // Extract Obligations
                            List<Map<String, Object>> obligationsList = (List<Map<String, Object>>) circularMap.get("Obligations");
                            List<Obligation> obligations = new ArrayList<>();
                            if (obligationsList != null) {
                                for (Map<String, Object> obligationMap : obligationsList) {
                                    Obligation obligation = new Obligation();
                                    obligation.setRiskDescription((String) obligationMap.get("RiskDescription"));
                                    obligation.setObligation((String) obligationMap.get("Obligation"));
                                    obligation.setRegulatoryRisk((String) obligationMap.get("RegulatoryRisk"));
                                    obligation.setCrossLinkageReference((String) obligationMap.get("CrossLinkageReference"));
                                    obligation.setCrossLinkageCircularNumber((String) obligationMap.get("CrossLinkageCircularNumber"));
                                    obligation.setSuggestiveControls((String) obligationMap.get("SuggestiveControls"));

                                    // Handle "CircularComplianceDate"
                                    String complianceDateStr = (String) obligationMap.get("CircularComplianceDate");
                                    System.out.println("No obligations complianceDateStr."+complianceDateStr);

                                    obligation.setCircularsComplianceDate(ComplisutraUtil.optLocalDate.apply("2024-12-12"));

                                    System.out.println("No obligations foundttttttttt."+obligation);

                                    obligations.add(obligation);
                                }
                                System.out.println("No obligations foundttttttttt."+obligations);

                                circularData.setObligation(obligations);
                            } else {
                                System.out.println("No obligations found in the Circular.");
                            }
                        } else {
                            System.out.println("No 'Circular' key found in contentMap.");
                        }
                    } catch (Exception e) {
                        System.err.println("Error parsing content string: " + e.getMessage());
                        e.printStackTrace(); // For more detailed debugging
                    }
                } else if (content instanceof Map) {
                    // Handle the case where content is already a Map
                    Map<String, Object> contentMap = (Map<String, Object>) content;
                    System.out.println("Content Map: " + contentMap);

                    Map<String, Object> circularMap = (Map<String, Object>) contentMap.get("Circular");
                    if (circularMap != null) {
                        System.out.println("Circular Map: " + circularMap);

                        // Map Circular data with proper date formatting
                        circularData.setCircularNumber((String) circularMap.get("CircularNumber"));
                        circularData.setCircularDate((String) circularMap.get("CircularDate"));
                        circularData.setCircularTitle((String) circularMap.get("CircularTitle"));
                        circularData.setCircularSummary((String) circularMap.get("CircularSummary"));
                        circularData.setCircularMandateDate((String) circularMap.get("MandateDate"));

                        // Extract and set Year
                        String yearStr = (String) circularMap.get("Year");
                        circularData.setYear(yearStr);

                        // Extract Obligations
                        List<Map<String, Object>> obligationsList = (List<Map<String, Object>>) circularMap.get("Obligations");
                        List<Obligation> obligations = new ArrayList<>();
                        if (obligationsList != null) {
                            for (Map<String, Object> obligationMap : obligationsList) {
                                Obligation obligation = new Obligation();
                                obligation.setRiskDescription((String) obligationMap.get("RiskDescription"));
                                obligation.setObligation((String) obligationMap.get("Obligation"));
                                obligation.setRegulatoryRisk((String) obligationMap.get("RegulatoryRisk"));
                                obligation.setCrossLinkageReference((String) obligationMap.get("CrossLinkageReference"));
                                obligation.setCrossLinkageCircularNumber((String) obligationMap.get("CrossLinkageCircularNumber"));
                                obligation.setSuggestiveControls((String) obligationMap.get("SuggestiveControls"));

                                String complianceDateStr = (String) obligationMap.get("CircularComplianceDate");
                                obligation.setCircularsComplianceDate(complianceDateStr != "N/A" ? ComplisutraUtil.optLocalDate.apply(complianceDateStr) :ComplisutraUtil.optLocalDate.apply("2024-12-12"));

                                System.out.println("No obligations foundttttttttt."+obligation);

                                obligations.add(obligation);
                            }
                            System.out.println("No obligations foundttttttttt."+obligations);

                            circularData.setObligation(obligations);
                        } else {
                            System.out.println("No obligations found in the Circular.");
                        }
                    } else {
                        System.out.println("No 'Circular' key found in contentMap.");
                    }
                } else {
                    System.out.println("Content is not a String or Map. Actual type: " + content.getClass());
                }
            }
        }

        System.out.println("circularData: " + circularData);

        return circularData;
    }

    
    
    public void createWebScrapCir() {
        try {
            // Call processCirculars and store the returned data
            List<ScrapCircularData> circularDataList = processCirculars();
              
            // Process the returned data
            if (circularDataList != null && !circularDataList.isEmpty()) {
                System.out.println("Web scraping for circulars completed successfully. Found circulars:");
                for (ScrapCircularData circularData : circularDataList) {
                    System.out.println("Circular Name: " + circularData.getName());
                    System.out.println("Circular URL: " + circularData.getUrl());
                }
            } else {
                System.out.println("No circulars found during web scraping.");
            }
        } catch (Exception e) {
            // Handle unexpected exceptions
            System.err.println("Error occurred during web scraping: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Any necessary cleanup
            System.out.println("Finished web scraping operation.");
        }
    }


//    public void processCirculars() {
//        ChromeOptions options = new ChromeOptions();
//        HashMap<String, Object> prefs = new HashMap<>();
//        prefs.put("plugins.always_open_pdf_externally", true); // Auto-download PDFs
//        options.setExperimentalOption("prefs", prefs);
//        options.addArguments("--start-maximized");
//
//        WebDriver driver = new ChromeDriver(options);
//
//        try {
//            List<String> urls = Arrays.asList(
//                "https://www.npci.org.in/what-we-do/upi/circular",
//                "https://www.npci.org.in/what-we-do/rupay/circulars",
//                "https://www.npci.org.in/what-we-do/nach/circulars",
//                "https://www.npci.org.in/what-we-do/imps/circular",
//                "https://www.npci.org.in/what-we-do/netc-fastag/circulars",
//                "https://www.npci.org.in/what-we-do/99/circular",
//                "https://www.npci.org.in/what-we-do/cts/circulars",
//                "https://www.npci.org.in/what-we-do/nfs/circulars",
//                "https://www.npci.org.in/what-we-do/aeps/circulars",
//                "https://www.npci.org.in/what-we-do/e-kyc-services/circulars",
//                "https://www.npci.org.in/what-we-do/bhim-aadhaar/circular",
//                "https://www.npci.org.in/what-we-do/e-rupi/circular"
//            );
//
//            for (String url : urls) {
//                System.out.println("Processing URL: " + url);
//
//                // Open the URL
//                driver.get(url);
//
//                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
//
//                // Locate PDF links and corresponding circular names
//                List<WebElement> pdfElements = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.xpath("//div[@class='download']/a[contains(text(),'READ')]")));
//                List<WebElement> circularNames = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.xpath("//div[@class='pdf']/following-sibling::p")));
//
//                if (pdfElements.isEmpty() || circularNames.isEmpty()) {
//                    System.out.println("No new circulars updated for: " + url);
//                } else {
//                    WebElement firstPdfElement = pdfElements.get(0);
//                    WebElement firstCircularName = circularNames.get(0);
//
//                    String firstPdfUrl = firstPdfElement.getAttribute("href");
//                    String circularNameText = firstCircularName.getText().trim();
//
//                    System.out.println("New Circular Name: " + circularNameText);
//                    System.out.println("New Circular URL: " + firstPdfUrl);
//                }
//
//                // Additional processing for <p> tags
//                List<WebElement> allPTags = driver.findElements(By.xpath("//p[contains(.,'Please get in touch with your bank')]"));
//
//                if (allPTags.isEmpty()) {
//                    System.out.println("No PDFs available. Check with the bank for details.");
//                } else {
//                    WebElement firstPTag = allPTags.get(0);
//
//                    if (!firstPTag.isDisplayed()) {
//                        String hiddenText = (String) ((JavascriptExecutor) driver).executeScript("return arguments[0].textContent;", firstPTag);
//                        System.out.println("Bank details required: " + hiddenText.trim());
//                    } else {
//                        System.out.println("Bank details required: " + firstPTag.getText().trim());
//                    }
//                }
//
//                System.out.println("====================================");
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        } finally {
//            driver.quit();
//        }
//    }


//    public List<ScrapCircularData> processCirculars() {
//        ChromeOptions options = new ChromeOptions();
//        HashMap<String, Object> prefs = new HashMap<>();
//        prefs.put("plugins.always_open_pdf_externally", true); // Auto-download PDFs
//        options.setExperimentalOption("prefs", prefs);
//        options.addArguments("--start-maximized");
//
//        WebDriver driver = new ChromeDriver(options);
//        List<ScrapCircularData> circularDataList = new ArrayList<>(); // List to store circular data
//
//        try {
//            List<String> urls = Arrays.asList(
//                "https://www.npci.org.in/what-we-do/upi/circular",
//                "https://www.npci.org.in/what-we-do/rupay/circulars",
//                "https://www.npci.org.in/what-we-do/nach/circulars",
//                "https://www.npci.org.in/what-we-do/imps/circular",
//                "https://www.npci.org.in/what-we-do/netc-fastag/circulars",
//                "https://www.npci.org.in/what-we-do/99/circular",
//                "https://www.npci.org.in/what-we-do/cts/circulars",
//                "https://www.npci.org.in/what-we-do/nfs/circulars",
//                "https://www.npci.org.in/what-we-do/aeps/circulars",
//                "https://www.npci.org.in/what-we-do/e-kyc-services/circulars",
//                "https://www.npci.org.in/what-we-do/bhim-aadhaar/circular",
//                "https://www.npci.org.in/what-we-do/e-rupi/circular"
//            );
//
//            for (String url : urls) {
//                System.out.println("Processing URL: " + url);
//
//                driver.get(url);
//
//                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
//
//                List<WebElement> pdfElements = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.xpath("//div[@class='download']/a[contains(text(),'READ')]")));
//                List<WebElement> circularNames = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.xpath("//div[@class='pdf']/following-sibling::p")));
//
//                if (!pdfElements.isEmpty() && !circularNames.isEmpty()) {
//                    for (int i = 0; i < pdfElements.size(); i++) {
//                        String pdfUrl = pdfElements.get(i).getAttribute("href");
//                        String circularName = circularNames.get(i).getText().trim();
//                        ScrapCircularData scrapCirculr = new ScrapCircularData();
//                        scrapCirculr.setName(circularName);
//                        createcir(pdfUrl);
//                        scrapCirculr.setUrl(pdfUrl);
//                        circularDataList.add(scrapCirculr);
//                    }
//                } else {
////                    createcir(url,pdfUrl,"NPCI","UPI");
//                    System.out.println("No new circulars updated for: " + url);
//                }
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        } finally {
//            driver.quit();
//        }
//
//        return circularDataList; // Return the collected data
//    }

   
    
    public List<ScrapCircularData> processCirculars() {
    	ChromeOptions options = new ChromeOptions();
    	HashMap<String, Object> prefs = new HashMap<>();
    	prefs.put("plugins.always_open_pdf_externally", true); // Auto-download PDFs
    	options.setExperimentalOption("prefs", prefs);

    	// Add headless and other necessary arguments
    	options.addArguments("--headless");
    	options.addArguments("--disable-gpu");
    	options.addArguments("--window-size=1920,1080");
    	options.addArguments("--disable-blink-features=AutomationControlled");
    	options.addArguments("user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Safari/537.36");

        WebDriver driver = new ChromeDriver(options);
        
        List<ScrapCircularData> circularDataList = new ArrayList<>();

        try {
            List<String> urls = Arrays.asList(
                "https://www.npci.org.in/what-we-do/upi/circular",
                "https://www.npci.org.in/what-we-do/rupay/circulars",
                "https://www.npci.org.in/what-we-do/nach/circulars",
                "https://www.npci.org.in/what-we-do/imps/circular",
                "https://www.npci.org.in/what-we-do/netc-fastag/circulars",
                "https://www.npci.org.in/what-we-do/99/circular",
                "https://www.npci.org.in/what-we-do/cts/circulars",
                "https://www.npci.org.in/what-we-do/nfs/circulars",
                "https://www.npci.org.in/what-we-do/aeps/circulars",
                "https://www.npci.org.in/what-we-do/e-kyc-services/circulars",
                "https://www.npci.org.in/what-we-do/bhim-aadhaar/circular",
                "https://www.npci.org.in/what-we-do/e-rupi/circular"
            );

            for (String url : urls) {
                System.out.println("Processing URL: " + url);

                driver.get(url);

                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

                List<WebElement> pdfElements = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.xpath("//div[@class='download']/a[contains(text(),'READ')]")));
                List<WebElement> circularNames = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.xpath("//div[@class='pdf']/following-sibling::p")));

                if (!pdfElements.isEmpty() && !circularNames.isEmpty()) {
                    for (int i = 0; i < pdfElements.size(); i++) {
                        String pdfUrl = pdfElements.get(i).getAttribute("href");
                        String circularName = circularNames.get(i).getText().trim();
                        ScrapCircularData scrapCirculr = new ScrapCircularData();
                        scrapCirculr.setName(circularName);
                        createcir(pdfUrl,"TPAP","UPI");
                        scrapCirculr.setUrl(pdfUrl);
                        circularDataList.add(scrapCirculr);
                    }
                } else {
//                    createcir(url,pdfUrl,"NPCI","UPI");
                    System.out.println("No new circulars updated for: " + url);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            driver.quit();
        }

        return circularDataList; 
    }



    
    
}
