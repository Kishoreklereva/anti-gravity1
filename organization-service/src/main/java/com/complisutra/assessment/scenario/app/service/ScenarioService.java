package com.complisutra.assessment.scenario.app.service;

import com.complisutra.assessment.compliancerisk.app.domain.entity.ComplianceRiskControlMatrixRisk;
import com.complisutra.assessment.scenario.app.domain.entity.ScenarioHistoricData;
import com.complisutra.assessment.scenario.app.domain.entity.Scenario;
import com.complisutra.assessment.scenario.app.domain.repository.ScenarioDataRepository;
import com.complisutra.assessment.scenario.app.domain.repository.ScenarioRepository;
import com.complisutra.assessment.scenario.app.service.model.requestDto.ScenarioHistoricDataDto;
import com.complisutra.assessment.scenario.app.service.model.requestDto.ScenarioDto;
import com.complisutra.assessment.scenario.app.service.model.responseDto.BusinessLinesRiskWt;
import com.complisutra.assessment.scenario.app.service.model.responseDto.ScenarioResponseDto;
import com.complisutra.assessment.scenario.app.service.model.responseDto.ScenarioResultResponse;
import com.complisutra.assessment.scenario.app.service.model.responseDto.ScenarioStatusResponse;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.model.PaginationResponse;
import com.complisutra.common.token.service.TokenService;

import com.complisutra.process.app.services.model.StatusType;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static com.complisutra.common.constants.TokenConstant.SCENARIO;


@Service
public class ScenarioService implements IScenarioService {


    @Autowired
    ScenarioRepository scenarioRepository;

    @Autowired
    ScenarioDataRepository scenarioDataRepository;

    @Autowired
    private TokenService tokenService;

    @Override
    @Transactional
    public ScenarioDto createScenario(ScenarioDto scenarioDto) throws ComplisutraException {

        Scenario scenario = new Scenario();
        ClazzAssembler.dtoToEntityMapping(scenarioDto, scenario);
        String serialNo = tokenService.generateToken(SCENARIO,scenarioDto.getOrganisationID()).getToken();
        scenario.setScenarioSerialNo(serialNo);
        scenario.setActive(Boolean.TRUE);

        // save scenario
        scenarioRepository.save(scenario);

        // get scenario id
        int id = scenario.getScenarioID();
//        save scenario
        if(!scenarioDto.getScenarioHistoricDataDtos().isEmpty() && scenarioDto.getScenarioHistoricDataDtos().size() > 0) {
            saveScenarioHistoricData(scenarioDto, id);
        }

        ClazzAssembler.persistenceObjToDto(scenario,scenarioDto);
        return scenarioDto;
    }

    private void saveScenarioHistoricData(ScenarioDto scenarioDto, int scenarioId) throws ComplisutraException {
        for (ScenarioHistoricDataDto scenarioHistoricDataDto : scenarioDto.getScenarioHistoricDataDtos()) {
            ScenarioHistoricData scenarioHistoricData = new ScenarioHistoricData();
            scenarioHistoricData.setScenarioID(scenarioId);
            scenarioHistoricData.setIndependentVariableX(scenarioHistoricDataDto.getIndependentVariableX());
            scenarioHistoricData.setDependentVariableY(scenarioHistoricDataDto.getDependentVariableY());
            scenarioHistoricData.setUnit(scenarioHistoricDataDto.getUnit());
            scenarioHistoricData.setType(scenarioHistoricDataDto.getType());
            scenarioHistoricData.setActive(Boolean.TRUE);
            scenarioDataRepository.save(scenarioHistoricData);
        }
    }

    @Override
    @Transactional
    public ScenarioDto updateScenario(ScenarioDto scenarioDto) throws ComplisutraException {
        Scenario scenario = null;
        if (scenarioDto.getScenarioID() > 0) {
            scenario = scenarioRepository.findById(scenarioDto.getScenarioID()).orElseThrow(
                    () -> new ResourceNotFoundException("Scenario", "scenario ID", scenarioDto.getScenarioID() + "")
            );
        }
        if(!scenarioDto.getScenarioHistoricDataDtos().isEmpty() && scenarioDto.getScenarioHistoricDataDtos().size() > 0) {
            inactiveScenarioHistoricData(scenarioDto, scenario);
        }
        ClazzAssembler.dtoToEntityMapping(scenarioDto, scenario);

        Scenario updatedScenario =scenarioRepository.save(scenario);
        if(!scenarioDto.getScenarioHistoricDataDtos().isEmpty() && scenarioDto.getScenarioHistoricDataDtos().size() > 0) {
            saveScenarioHistoricData(scenarioDto, updatedScenario.getScenarioID());
        }
        ClazzAssembler.persistenceObjToDto(updatedScenario,scenarioDto);
        return scenarioDto;
    }

    @Override
    public ScenarioResponseDto getByScenarioID(Integer scenarioID) throws ComplisutraException {
        Scenario scenario = scenarioRepository.findById(scenarioID).orElseThrow(
                () -> new ResourceNotFoundException("Scenario", "scenarioID", scenarioID+"")
        );
        // fetch sub process of process
        List<ScenarioHistoricData> scenarioHistoricDataList = scenarioDataRepository.findByScenarioIDAndIsActive(scenarioID,true);

        List<ScenarioHistoricDataDto> subprocessDTOList = scenarioHistoricDataList.stream().map(scenarioHistoricData -> {
            ScenarioHistoricDataDto scenarioHistoricDataDto = new ScenarioHistoricDataDto();
            ClazzAssembler.entityToDtoMapping(scenarioHistoricData, scenarioHistoricDataDto);
            return scenarioHistoricDataDto;
        }).collect(Collectors.toList());
        ScenarioResponseDto scenarioResponseDto= new ScenarioResponseDto();
        scenarioResponseDto.setScenarioHistoricDataDtos(subprocessDTOList);

        return ClazzAssembler.entityToDtoMapping(scenario, scenarioResponseDto);
    }


    @Override
    public ScenarioStatusResponse findAllScenario(Integer pageNo, Integer pageSize, String[] status, String scenarioSerialNo, Integer organisationID) throws ComplisutraException {
        Pageable pageable = null;
        if(pageSize!= null && pageSize.intValue() > 0){
            pageable = PageRequest.of(pageNo, pageSize);
        }

        // create response object
        ScenarioStatusResponse scenarioStatusResponse = new ScenarioStatusResponse();
        // fetch data status wise
        for(String s : status){
            Page<Scenario> scenarioList = scenarioRepository.findByIsActiveAndScenarioSerialNo(new String[]{s},scenarioSerialNo,organisationID,pageable);
            List<ScenarioResponseDto> scenarioResponseDtos = scenarioList.stream().map(scenario -> ClazzAssembler.entityToDtoMapping(scenario,new ScenarioResponseDto())).collect(Collectors.toList());
            if(StringUtils.equals(s, StatusType.DRAFT.toString())){
                scenarioStatusResponse.setDraftScenario(getPaginationObject(scenarioList,scenarioResponseDtos));
            }else if(StringUtils.equals(s, StatusType.SUBMITTED.toString())){
                scenarioStatusResponse.setSubmittedScenario(getPaginationObject(scenarioList,scenarioResponseDtos));
            }else if(StringUtils.equals(s, StatusType.ASSESSED.toString())){
                scenarioStatusResponse.setAssessedScenario(getPaginationObject(scenarioList,scenarioResponseDtos));
            }else if(StringUtils.equals(s, StatusType.APPROVED.toString())){
                scenarioStatusResponse.setApprovedScenario(getPaginationObject(scenarioList,scenarioResponseDtos));
            }
        }
        return scenarioStatusResponse;
    }

    private PaginationResponse getPaginationObject(Page<Scenario> scenarios, List<ScenarioResponseDto> scenarioResponseDtos) {
        PaginationResponse<List<ScenarioResponseDto>> paginationResponse = new PaginationResponse<>();
        paginationResponse.setPageNo(scenarios.getNumber());
        paginationResponse.setPageSize(scenarios.getSize());
        paginationResponse.setTotalPages(scenarios.getTotalPages());
        paginationResponse.setTotalRecords(scenarios.getTotalElements());
        paginationResponse.setData(scenarioResponseDtos);
        return paginationResponse;
    }

    private void inactiveScenarioHistoricData(ScenarioDto scenarioDto, Scenario scenario) {
        List<ScenarioHistoricData> scenarioHistoricDataList = scenarioDataRepository.findByScenarioID(scenario.getScenarioID());
        for(ScenarioHistoricData scenarioHistoricData : scenarioHistoricDataList )
        scenarioDataRepository.delete(scenarioHistoricData);
    }

    public boolean inActiveScenario(int scenarioID) throws ComplisutraException {
        Scenario scenario1 = scenarioRepository.findById(scenarioID).orElseThrow(
                () -> new ResourceNotFoundException("scenario ", "scenarioID", scenarioID + "")
        );

        List<ScenarioHistoricData> scenarioHistoricDataList = scenarioDataRepository.findByScenarioID(scenarioID);
        if (scenarioHistoricDataList != null && !scenarioHistoricDataList.isEmpty()) {
            for (ScenarioHistoricData scenarioHistoricData : scenarioHistoricDataList) {
                scenarioHistoricData.setActive(Boolean.FALSE);
                scenarioDataRepository.save(scenarioHistoricData);
            }
        }
        scenario1.setActive(Boolean.FALSE);
        scenarioRepository.save(scenario1);
        return true;
    }

    @Override
    public ScenarioResultResponse regressionModelResult(Integer scenarioID) throws ComplisutraException {
        Scenario scenario1 = scenarioRepository.findById(scenarioID).orElseThrow(
                () -> new ResourceNotFoundException("scenario ", "scenarioID", scenarioID + "")
        );
        ScenarioResultResponse scenarioResultResponse = new ScenarioResultResponse();

        List<ScenarioHistoricData> scenarioHistoricDataList = scenarioDataRepository.findByScenarioID(scenarioID);
        BigDecimal sumX = BigDecimal.ZERO;
        BigDecimal sumY = BigDecimal.ZERO;
        int n = scenarioHistoricDataList.size();

        for (ScenarioHistoricData dataPoint : scenarioHistoricDataList) {
            BigDecimal x = dataPoint.getIndependentVariableX();
            BigDecimal y = dataPoint.getDependentVariableY();
            sumX = sumX.add(x);
            sumY = sumY.add(y);
        }

        BigDecimal meanX = calculateMean(sumX, n);
        BigDecimal meanY = calculateMean(sumY, n);

        BigDecimal slope = calculateSlope(scenarioHistoricDataList,meanX,meanY);
        BigDecimal intercept = calculateIntercept(meanX, meanY, slope);

        int predictedBreaches = n + 1;
        BigDecimal predictedImpact = intercept.add(slope.multiply(BigDecimal.valueOf(predictedBreaches))).setScale(2,RoundingMode.HALF_UP);;
        scenarioResultResponse.setPredictedFutureLoss(predictedImpact);

        BigDecimal sumLoss = BigDecimal.ZERO;
        for (ScenarioHistoricData scenarioHistoricData : scenarioHistoricDataList) {
            BigDecimal x = scenarioHistoricData.getIndependentVariableX();
            BigDecimal y = scenarioHistoricData.getDependentVariableY();
            BigDecimal residual = y.subtract(slope.multiply(x).add(intercept));
            BigDecimal squareResidual = residual.pow(2);
            sumLoss = sumLoss.add(squareResidual);
        }

        BigDecimal variance = sumLoss.divide(BigDecimal.valueOf(n).subtract(BigDecimal.ONE), 10, RoundingMode.HALF_UP);
        BigDecimal sqrtVariance = variance.sqrt(new MathContext(5));
        scenarioResultResponse.setStandardDeviation(sqrtVariance);
        BigDecimal zScore = BigDecimal.valueOf(3.29);
        BigDecimal vaR = meanY.add(zScore.multiply(sqrtVariance)).setScale(2,RoundingMode.HALF_UP);;
        scenarioResultResponse.setVar(vaR);
        BigDecimal benefit = vaR.multiply(scenario1.getDiversificationOverAllRisk().divide(BigDecimal.valueOf(100),RoundingMode.HALF_UP)).setScale(2,RoundingMode.HALF_UP);;
        scenarioResultResponse.setDiversificationBenefit(benefit);

        BigDecimal charge = vaR.subtract(benefit).setScale(2,RoundingMode.HALF_UP);
        scenarioResultResponse.setAdjustedCapitalCharge(charge);

        //capital allocation
        List<BusinessLinesRiskWt> businessLinesRiskWts = getBusinessLinesRiskWts(scenario1, charge);

        scenarioResultResponse.setBusinessLinesRiskWts(businessLinesRiskWts);

        return scenarioResultResponse;
    }

    private static List<BusinessLinesRiskWt> getBusinessLinesRiskWts(Scenario scenario1, BigDecimal charge) throws ComplisutraException {
        BigDecimal corporateFinance = scenario1.getCorporateFinance();
        BigDecimal tradingAndSales = scenario1.getTradingAndSales();
        BigDecimal retailBanking= scenario1.getRetailBanking();
        BigDecimal commercialBanking = scenario1.getCommercialBanking();
        BigDecimal paymentAndSettlement= scenario1.getPaymentAndSettlement();
        BigDecimal agencyServices= scenario1.getAgencyServices();
        BigDecimal assetManagement= scenario1.getAssetManagement();
        BigDecimal retailBrokerage= scenario1.getRetailBrokerage();

        BigDecimal sumOfCapitalAllocation =  corporateFinance.add(tradingAndSales).add(retailBanking).add(commercialBanking).add(paymentAndSettlement)
                .add(agencyServices).add(assetManagement).add(retailBrokerage);

        if (sumOfCapitalAllocation.compareTo(BigDecimal.ZERO) == 0) {
            throw new ComplisutraException("All values are zero, percentages cannot be calculated");
        }
        BigDecimal hundred = new BigDecimal(100);

        BigDecimal corporateFinancePercent = corporateFinance.divide(sumOfCapitalAllocation,2,RoundingMode.HALF_UP).multiply(hundred);
        BigDecimal tradingAndSalesPercent = tradingAndSales.divide(sumOfCapitalAllocation,2,RoundingMode.HALF_UP).multiply(hundred);
        BigDecimal retailBankingPercent = retailBanking.divide(sumOfCapitalAllocation,2,RoundingMode.HALF_UP).multiply(hundred);
        BigDecimal commercialBankingPercent = commercialBanking.divide(sumOfCapitalAllocation,2,RoundingMode.HALF_UP).multiply(hundred);
        BigDecimal paymentAndSettlementPercent= paymentAndSettlement.divide(sumOfCapitalAllocation,2,RoundingMode.HALF_UP).multiply(hundred);
        BigDecimal agencyServicesPercent= agencyServices.divide(sumOfCapitalAllocation,2,RoundingMode.HALF_UP).multiply(hundred);
        BigDecimal assetManagementPercent= assetManagement.divide(sumOfCapitalAllocation,2,RoundingMode.HALF_UP).multiply(hundred);
        BigDecimal retailBrokeragePercent= retailBrokerage.divide(sumOfCapitalAllocation,2,RoundingMode.HALF_UP).multiply(hundred);

        BigDecimal corporateFinanceAdjustedCapital = corporateFinancePercent.divide(hundred).multiply(charge).setScale(2,RoundingMode.HALF_UP);
        BigDecimal tradingAndSalesAdjustedCapital = tradingAndSalesPercent.divide(hundred).multiply(charge).setScale(2,RoundingMode.HALF_UP);
        BigDecimal retailBankingAdjustedCapital = retailBankingPercent.divide(hundred).multiply(charge).setScale(2,RoundingMode.HALF_UP);
        BigDecimal commercialBankingAdjustedCapital = commercialBankingPercent.divide(hundred).multiply(charge).setScale(2,RoundingMode.HALF_UP);
        BigDecimal paymentAndSettlementAdjustedCapital = paymentAndSettlementPercent.divide(hundred).multiply(charge).setScale(2,RoundingMode.HALF_UP);
        BigDecimal agencyServicesAdjustedCapital = agencyServicesPercent.divide(hundred).multiply(charge).setScale(2,RoundingMode.HALF_UP);
        BigDecimal assetManagementAdjustedCapital = assetManagementPercent.divide(hundred).multiply(charge).setScale(2,RoundingMode.HALF_UP);
        BigDecimal retailBrokerageAdjustedCapital = retailBrokeragePercent.divide(hundred).multiply(charge).setScale(2,RoundingMode.HALF_UP);

        List<BusinessLinesRiskWt> businessLinesRiskWts =new ArrayList<>();
        businessLinesRiskWts.add(new BusinessLinesRiskWt("Corporate Finance",corporateFinance,corporateFinancePercent,corporateFinanceAdjustedCapital));
        businessLinesRiskWts.add(new BusinessLinesRiskWt("Trading And Sales",tradingAndSales,tradingAndSalesPercent,tradingAndSalesAdjustedCapital));
        businessLinesRiskWts.add(new BusinessLinesRiskWt("Retail Banking",retailBanking,retailBankingPercent,retailBankingAdjustedCapital));
        businessLinesRiskWts.add(new BusinessLinesRiskWt("Commercial Banking",commercialBanking,commercialBankingPercent,commercialBankingAdjustedCapital));
        businessLinesRiskWts.add(new BusinessLinesRiskWt("Payment And Settlement",paymentAndSettlement,paymentAndSettlementPercent,paymentAndSettlementAdjustedCapital));
        businessLinesRiskWts.add(new BusinessLinesRiskWt("Agency Services",agencyServices,agencyServicesPercent,agencyServicesAdjustedCapital));
        businessLinesRiskWts.add(new BusinessLinesRiskWt("Asset Management",assetManagement,assetManagementPercent,assetManagementAdjustedCapital));
        businessLinesRiskWts.add(new BusinessLinesRiskWt("Retail Brokerage",retailBrokerage,retailBrokeragePercent,retailBrokerageAdjustedCapital));
        return businessLinesRiskWts;
    }

    @Override
    public ScenarioResultResponse nonStatisticalAnalysisResult(Integer scenarioID) throws ComplisutraException {
        ScenarioResultResponse scenarioResultResponse = new ScenarioResultResponse();
        Scenario scenario1 = scenarioRepository.findById(scenarioID).orElseThrow(
                () -> new ResourceNotFoundException("scenario ", "scenarioID", scenarioID + "")
        );
        List<BigDecimal> highestImpactValue = new ArrayList<>();
        List<BigDecimal> highestProbability = new ArrayList<>();

        highestProbability.add(BigDecimal.valueOf(scenario1.getChanceOfOccurance()));
        highestProbability.add(BigDecimal.valueOf(scenario1.getTimeDuration()));
        highestProbability.add(BigDecimal.valueOf(scenario1.getQualitatively()));
        Collections.sort(highestProbability, Collections.reverseOrder());
        BigDecimal probability = highestProbability.get(0);

        highestImpactValue.add(BigDecimal.valueOf(scenario1.getFinancialBusinessLoss()));
        highestImpactValue.add(BigDecimal.valueOf(scenario1.getOperationalDistruption()));
        highestImpactValue.add(BigDecimal.valueOf(scenario1.getRegulatoryPenalty()));
        highestImpactValue.add(BigDecimal.valueOf(scenario1.getReputationalBrandImpact()));
        Collections.sort(highestImpactValue, Collections.reverseOrder());
        BigDecimal impact = highestImpactValue.get(0);

        BigDecimal criteria= probability.multiply(impact);
        BigDecimal predictedFutureLoss = scenario1.getNonStatisticalAnalysisPredictedLoss();
        scenarioResultResponse.setPredictedFutureLoss(predictedFutureLoss);
        BigDecimal benefit = predictedFutureLoss.multiply(scenario1.getDiversificationOverAllRisk().divide(BigDecimal.valueOf(100),RoundingMode.HALF_UP)).setScale(2,RoundingMode.HALF_UP);
        scenarioResultResponse.setDiversificationBenefit(benefit);
        BigDecimal charge = predictedFutureLoss.subtract(benefit).setScale(2,RoundingMode.HALF_UP);
        scenarioResultResponse.setAdjustedCapitalCharge(charge);
        List<BusinessLinesRiskWt> businessLinesRiskWts = getBusinessLinesRiskWts(scenario1, charge);

        scenarioResultResponse.setBusinessLinesRiskWts(businessLinesRiskWts);
        return scenarioResultResponse;
    }

    private BigDecimal calculateMean(BigDecimal sum, int n) {
        return sum.divide(BigDecimal.valueOf(n), 10, RoundingMode.HALF_UP);
    }


    private BigDecimal calculateSlope(List<ScenarioHistoricData> scenarioHistoricDataList, BigDecimal X_mean, BigDecimal Y_mean) {
        BigDecimal numerator = BigDecimal.ZERO;
        BigDecimal denominator = BigDecimal.ZERO;
        for (ScenarioHistoricData scenarioHistoricData : scenarioHistoricDataList) {
            BigDecimal x = scenarioHistoricData.getIndependentVariableX();;
            BigDecimal y = scenarioHistoricData.getDependentVariableY();

            BigDecimal xDeviation = x.subtract(X_mean);
            BigDecimal yDeviation = y.subtract(Y_mean);

            numerator = numerator.add(xDeviation.multiply(yDeviation));
            denominator = denominator.add(xDeviation.pow(2));
        }
        return numerator.divide(denominator, 2, BigDecimal.ROUND_HALF_UP);
    }

    private BigDecimal calculateIntercept(BigDecimal meanX, BigDecimal meanY, BigDecimal slope) {
        return meanY.subtract(slope.multiply(meanX));
    }
}