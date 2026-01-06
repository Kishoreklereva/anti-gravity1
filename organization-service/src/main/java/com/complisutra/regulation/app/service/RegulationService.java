package com.complisutra.regulation.app.service;

import com.complisutra.circular.app.domain.entity.Regulation;
import com.complisutra.circular.app.domain.repository.IRegulationRepository;
import com.complisutra.circular.app.service.model.RegulationDto;
import com.complisutra.common.fileUpload.service.FileUploadService;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.process.app.domain.entity.Attachment;
import com.complisutra.process.app.domain.repository.AttachmentRepository;
import com.complisutra.process.app.services.model.ReferenceType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RegulationService implements IRegulationService {

    @Autowired
    private IRegulationRepository regulationRepository;

    @Autowired
    AttachmentRepository attachmentRepository;

    @Autowired
    FileUploadService dataService;

    /**
     * @param regulationDtos,circularId -List of RegulationDto Object
     * @return
     * @throws ComplisutraException
     */
    @Override
    public List<RegulationDto> createRegulation(List<RegulationDto> regulationDtos, int circularId) throws ComplisutraException {
        List<Regulation> savedRegulationList = new ArrayList<>();
        List<String> attachmentPathList = new ArrayList<>();

        for (RegulationDto regulationDto : regulationDtos) {
            Regulation regulation = new Regulation();
            ClazzAssembler.dtoToEntityMapping(regulationDto, regulation);
            regulation.setCircularID(circularId);
            regulation.setRegulationID(0);
            regulation.setActive(Boolean.TRUE);
            Regulation rg = regulationRepository.save(regulation);
//            if (regulationDto.getAttachmentPath() != null) {
//                for (String attachmentPath : regulationDto.getAttachmentPath()) {
//                    Attachment existingAttachment = attachmentRepository.findByReferenceIDAndReferenceTypeAndAttachmentPath(regulation.getRegulationID(), ReferenceType.Regulation.toString(),attachmentPath);
//                    if (existingAttachment != null) {
//                        existingAttachment.setAttachmentPath(attachmentPath);
//                        attachmentRepository.save(existingAttachment);
//                    } else {
//                        dataService.saveAttachment(regulation.getRegulationID(), ReferenceType.Regulation.toString(), attachmentPath);
//                    }
//                    attachmentPathList.add(attachmentPath);
//                }
//            }
//            regulationDto.setAttachmentPath(attachmentPathList);
            savedRegulationList.add(rg);
        }
        return savedRegulationList.stream().map(regulation -> ClazzAssembler.entityToDtoMapping(regulation, new RegulationDto())).collect(Collectors.toList());
    }

    /**
     * @param circularID - Input circularID for filter
     * @return Regulation Details based on  given parameter
     * @throws ComplisutraException
     */
    @Override
    public List<RegulationDto> findAllRegulationByCircularID(int circularID) throws ComplisutraException {

        List<Regulation> regulationList = regulationRepository.findRegulationsByCircularID(circularID);
        return regulationList.stream().map(regulation -> ClazzAssembler.entityToDtoMapping(regulation, new RegulationDto())).collect(Collectors.toList());

    }

    public int inactiveRegulationByCircularId(int circularID){
    return regulationRepository.inActiveRegulationUsingCircularID(circularID);
    }

}
