package com.complisutra.groupcircular.app.service;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.groupcircular.app.domain.entity.GroupCircular;
import com.complisutra.groupcircular.app.domain.repository.IGroupCircularRepository;
import com.complisutra.groupcircular.app.service.model.GroupCircularDto;
import com.complisutra.groupcircular.app.service.model.GroupCircularResponseDto;
import com.complisutra.parentorganisation.app.services.ParentOrganisationService;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class GroupCircularService implements IGroupCircularService {


    private static Logger LOGGER = LoggerFactory.getLogger(ParentOrganisationService.class);

    @Autowired
    private IGroupCircularRepository groupCircularRepository;

    /**
     * @param groupCircularDto - groupCircularDto Object
     * @return
     * @throws ComplisutraException
     */
    @CacheEvict(value= {"GroupCircular","findAllGroupCircular"}, allEntries = true)
    @Override
    public GroupCircularResponseDto createGroupCircular(GroupCircularDto groupCircularDto) throws ComplisutraException {
        Optional<GroupCircular> optionalGroupCircular = groupCircularRepository.findByGroupCircularNameAndIsActiveAndOrganisationID(groupCircularDto.getGroupCircularName(),true, groupCircularDto.getOrganisationID());
        if (optionalGroupCircular.isPresent()) {
            throw new ComplisutraException("Group Circular already registered with given name "
                    + groupCircularDto.getGroupCircularName());
        }
        GroupCircularResponseDto groupCircularResponseDto = new GroupCircularResponseDto();
        GroupCircular groupCircular = new GroupCircular();

        ClazzAssembler.dtoToEntityMapping(groupCircularDto, groupCircular);
        groupCircular.setActive(Boolean.TRUE);
        groupCircular = groupCircularRepository.save(groupCircular);
        ClazzAssembler.persistenceObjToDto(groupCircular, groupCircularResponseDto);
        return groupCircularResponseDto;
    }

    /**
     * @param groupCircularDto
     * @return
     * @throws ComplisutraException
     */
    @CacheEvict(value = {"GroupCircular","findAllGroupCircular"}, allEntries = true)
    @Override
    public GroupCircularResponseDto updateGroupCircular(GroupCircularDto groupCircularDto) throws ComplisutraException {

        GroupCircular  groupCircular = groupCircularRepository.findById(groupCircularDto.getGroupCircularID()).orElseThrow(
                () -> new ResourceNotFoundException("Group Circular", "groupCircularID", groupCircularDto.getGroupCircularID() + ""));

        GroupCircularResponseDto groupCircularResponseDto = new GroupCircularResponseDto();

        ClazzAssembler.dtoToEntityMapping(groupCircularDto, groupCircular);
        groupCircular.setActive(Boolean.TRUE);
        groupCircular = groupCircularRepository.save(groupCircular);
        ClazzAssembler.persistenceObjToDto(groupCircular, groupCircularResponseDto);
        return groupCircularResponseDto;
    }

    /**
     * @param groupCircularID
     * @return GroupCircular details based on given themeID
     * @throws ComplisutraException
     */
    @Cacheable(value="GroupCircular", key = "#groupCircularID")
    @Override
    public GroupCircularDto findGroupCircularById(int groupCircularID) throws ComplisutraException {

        GroupCircular groupCircular = groupCircularRepository.findById(groupCircularID).orElseThrow(
                () -> new ResourceNotFoundException("GroupCircular", "groupCircularID", groupCircularID + "")
        );
        return ClazzAssembler.entityToDtoMapping(groupCircular, new GroupCircularDto());
    }

    /**
     * @param groupCircularName - Input groupCircularName for filter
     * @return groupCircularName Details based on  given parameter
     * @throws ComplisutraException
     */
//    @Cacheable(value = "findAllGroupCircular",key= " #groupCircularName!= null ? #groupCircularName : 'findAllGroupCircular'")
    @Override
    public List<GroupCircularResponseDto> findAllGroupCircular(Integer pageNo, Integer pageSize,String groupCircularName,Integer  organisationID) throws ComplisutraException {
        Pageable pageable = null;
        if(pageSize!= null && pageSize.intValue() > 0){
            pageable = PageRequest.of(pageNo, pageSize);
        }
        List<Object[]> groupCircular = groupCircularRepository.findByIsActiveAndGroupCircularName(Boolean.TRUE, groupCircularName,organisationID,pageable).orElseThrow(
                () -> new ComplisutraException("Group Circular not found!!")
        );
        return groupCircular.stream()
                .map(row -> {
                    GroupCircularResponseDto dto = new GroupCircularResponseDto();
                    dto.setGroupCircularID(ComplisutraUtil.optInt.apply(row[0]));
                    dto.setGroupCircularName(ComplisutraUtil.optString.apply(row[1]));
                    dto.setGroupCircularDescription(ComplisutraUtil.optString.apply(row[2]));
                    dto.setCommentsOnItsApplicabilityToBusiness(ComplisutraUtil.optString.apply(row[3]));
                    dto.setScope(ComplisutraUtil.optString.apply(row[4]));
                    dto.setDepartmentID(ComplisutraUtil.optInt.apply(row[5]));
                    dto.setOrganisationID(ComplisutraUtil.optInt.apply(row[6]));
                    dto.setThemeID(ComplisutraUtil.optInt.apply(row[7]));
                    dto.setThemeName(ComplisutraUtil.optString.apply(row[8]));
                    dto.setOrganisationName(ComplisutraUtil.optString.apply(row[9]));
                    dto.setDepartmentName(ComplisutraUtil.optString.apply(row[10]));
                    dto.setLegalImplicationsInCaseOfNonCompliance(ComplisutraUtil.optString.apply(row[11]));
                    dto.setAmountOfFinancialPenaltiesOnNonCompliance(ComplisutraUtil.optString.apply(row[12]));

                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * @param groupCircularID - Input groupCircularID
     * @throws ComplisutraException
     */
    @CacheEvict(value = {"GroupCircular","findAllGroupCircular"}, allEntries = true)
    @Override
    public boolean inActiveGroupCircular(int groupCircularID) throws ComplisutraException {
        GroupCircular groupCircular = groupCircularRepository.findById(groupCircularID).orElseThrow(
                () -> new ResourceNotFoundException("GroupCircular", "groupCircularID", groupCircularID + "")
        );
        groupCircular.setActive(Boolean.FALSE);
        groupCircularRepository.save(groupCircular);
        return true;
    }
}
