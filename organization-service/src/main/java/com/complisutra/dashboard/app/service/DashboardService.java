package com.complisutra.dashboard.app.service;

import com.complisutra.assessment.compliancerisk.app.domain.repository.CRAResultRepository;
import com.complisutra.assessment.operationalrisk.app.domain.repository.RCSAResultRepository;
import com.complisutra.assessment.selfcertification.app.domain.repository.SelfCertificationMatrixRepository;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.dashboard.app.Model.DashboardResponse;
import com.complisutra.dashboard.app.Model.LabelValue;
import com.complisutra.dashboard.app.Model.OrganisationInterpretation;
import com.complisutra.dashboard.app.Model.ResidualRisks;
import com.complisutra.incident.app.domain.repository.IncidentRepository;
import com.complisutra.breachreporting.app.domain.repository.BreachRepository;
import com.complisutra.organisation.app.domain.entity.Organisation;
import com.complisutra.organisation.app.domain.repository.OrganisationRepository;
import com.complisutra.process.app.domain.repository.ProcessRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.complisutra.circular.app.domain.repository.ICircularRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DashboardService implements IDashboardService{

    @Autowired
    private RCSAResultRepository rcsaResultRepository;

    @Autowired
    private CRAResultRepository craResultRepository;

    @Autowired
    private SelfCertificationMatrixRepository selfCertificationMatrixRepository;

    @Autowired
    private IncidentRepository incidentRepository;

    @Autowired
    private BreachRepository issueRepository;

    @Autowired
    private ProcessRepository processRepository;

    @Autowired
    private ICircularRepository circularRepository;

    @Autowired
    private OrganisationRepository organisationRepository;
/**
*
   * @param organisationID
   * @param departmentName
   * @param fromDate
   * @param toDate
   * @return
 * @throws ComplisutraException
*/
    @Override
    public DashboardResponse dashboardData(Integer organisationID, String departmentName, String fromDate, String toDate) throws ComplisutraException {

        DashboardResponse dashboardResponse = new DashboardResponse();

        String startDateStr = fromDate + " 00:00:00";
        String endDateStr = toDate+" 23:59:59";



        List<Object[]> rcsaData = rcsaResultRepository.getORDepartmentWiseResiduals(organisationID, startDateStr, endDateStr, "department");


        List<ResidualRisks> rcsaResidualRisks = rcsaData.stream().map(arr -> {
            ResidualRisks obj = new ResidualRisks();
            obj.setDepartmentName(ComplisutraUtil.optString.apply(arr[0]));
            obj.setResidualRisk(ComplisutraUtil.optBigDec.apply(arr[1]));
            obj.setInterpretation(ComplisutraUtil.optString.apply(arr[2]));
            return obj;
        }).collect(Collectors.toList());

        List<Object[]> craData = craResultRepository.getCRDepartmentWiseResiduals(organisationID, startDateStr, endDateStr, "department");

        List<ResidualRisks> craResidualRisks = craData.stream().map(arr -> {
            ResidualRisks obj = new ResidualRisks();
            obj.setDepartmentName(ComplisutraUtil.optString.apply(arr[0]));
            obj.setResidualRisk(ComplisutraUtil.optBigDec.apply(arr[1]));
            obj.setInterpretation(ComplisutraUtil.optString.apply(arr[2]));
            return obj;
        }).collect(Collectors.toList());

        List<Object[]> selfCertificates = selfCertificationMatrixRepository.getSelfCertificationRatingWiseCount(organisationID, startDateStr, endDateStr);
        List<LabelValue> selfCertificatesData = selfCertificates.stream().map(arr -> {
            LabelValue labelValue = new LabelValue();
            labelValue.setLabel(ComplisutraUtil.optString.apply(arr[0]));
            labelValue.setValue(ComplisutraUtil.optString.apply(arr[1]));
            return labelValue;
        }).collect(Collectors.toList());


        List<Object[]> processes = processRepository.getProcessStatusWiseCount(organisationID);
        List<LabelValue> processData = processes.stream().map(arr -> {
            LabelValue labelValue = new LabelValue();
            labelValue.setLabel(ComplisutraUtil.optString.apply(arr[0]));
            labelValue.setValue(ComplisutraUtil.optString.apply(arr[1]));
            return labelValue;
        }).collect(Collectors.toList());

        List<Object[]> circulars = circularRepository.getCircularStatusWiseCount(organisationID);
        List<LabelValue> circularData = circulars.stream().map(arr -> {
            LabelValue labelValue = new LabelValue();
            labelValue.setLabel(ComplisutraUtil.optString.apply(arr[0]));
            labelValue.setValue(ComplisutraUtil.optString.apply(arr[1]));
            return labelValue;
        }).collect(Collectors.toList());

        List<Object[]> incidents = incidentRepository.getIncidentStatusWiseCount(organisationID);
        List<LabelValue> incidentData = incidents.stream().map(arr -> {
            LabelValue labelValue = new LabelValue();
            labelValue.setLabel(ComplisutraUtil.optString.apply(arr[0]));
            labelValue.setValue(ComplisutraUtil.optString.apply(arr[1]));
            return labelValue;
        }).collect(Collectors.toList());

        Organisation organisation = organisationRepository.findById(organisationID).orElseThrow(()->{
            return new ComplisutraException("organisation not found");
        });

        List<Organisation> allOrg = organisationRepository.findByParentOrganisationIDAndIsActive(organisation.getParentOrganisationID(),true);
        List<Integer> allOrgID = allOrg.stream().map(Organisation::getOrganisationID).collect(Collectors.toList());

        List<Object[]> issues = issueRepository.getIssueStatusWiseCount(allOrgID);
        List<LabelValue> issueData = issues.stream().map(arr -> {
            LabelValue labelValue = new LabelValue();
            labelValue.setLabel(ComplisutraUtil.optString.apply(arr[0]));
            labelValue.setValue(ComplisutraUtil.optString.apply(arr[1]));
            return labelValue;
        }).collect(Collectors.toList());



        OrganisationInterpretation organisationInterpretation = new OrganisationInterpretation();
        organisationInterpretation.setInterpretation(organisation.getInterpretation());
        organisationInterpretation.setTotalEnterpriseImpact(ComplisutraUtil.optString.apply(organisation.getTotalEnterpriseImpact()));
        organisationInterpretation.setTotalEnterpriseRisk(ComplisutraUtil.optString.apply(organisation.getTotalEnterpriseRisk()));

       dashboardResponse.setRcsaResidualRisks(rcsaResidualRisks);
       dashboardResponse.setCraResidualRisks(craResidualRisks);
       dashboardResponse.setSelfCertifications(selfCertificatesData);
       dashboardResponse.setProcesses(processData);
       dashboardResponse.setCirculars(circularData);
       dashboardResponse.setIncidents(incidentData);
       dashboardResponse.setBreachReportings(issueData);
       dashboardResponse.setOrganisationInterpretation(organisationInterpretation);


       List<BigDecimal> orResiduals = rcsaResultRepository.getOROrganisationResiduals(organisationID, startDateStr, endDateStr);
       List<BigDecimal> crResiduals = craResultRepository.getCROrganisationResiduals(organisationID, startDateStr, endDateStr);
       System.out.println("rcsaHealthIndex : "+orResiduals);

       BigDecimal rcsaHealthIndex = orResiduals.size() > 0 ? ComplisutraUtil.optBigDec.apply(orResiduals.get(0)) : BigDecimal.ZERO;
       BigDecimal craHealthIndex = crResiduals.size() > 0 ? ComplisutraUtil.optBigDec.apply(crResiduals.get(0)) : BigDecimal.ZERO;
      System.out.println("rcsaHealthIndex"+rcsaHealthIndex);
       dashboardResponse.setRcsaHealthIndex(new BigDecimal("100").subtract(rcsaHealthIndex));
       dashboardResponse.setCraHealthIndex(new BigDecimal("100").subtract(craHealthIndex));

       return dashboardResponse;
    }


}
