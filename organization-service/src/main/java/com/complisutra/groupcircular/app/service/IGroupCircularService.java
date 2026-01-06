package com.complisutra.groupcircular.app.service;

import com.complisutra.groupcircular.app.service.model.GroupCircularDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.groupcircular.app.service.model.GroupCircularResponseDto;

import java.util.List;


public interface IGroupCircularService {
    /**
     * @param groupCircularDto - groupCircularDto Object
     * @return
     * @throws ComplisutraException
     */
    GroupCircularResponseDto createGroupCircular(GroupCircularDto groupCircularDto) throws ComplisutraException;

    /**
     * @param groupCircularDto
     * @return
     * @throws ComplisutraException
     */
    GroupCircularResponseDto updateGroupCircular(GroupCircularDto groupCircularDto) throws ComplisutraException;


    /**
     * @param groupCircularID
     * @return GroupCircular details based on given groupCircularID
     * @throws ComplisutraException
     */
    GroupCircularDto findGroupCircularById(int groupCircularID) throws ComplisutraException;


    /**
     * @param groupCircularName - Input groupCircularName for filter
     * @return GroupCircular Details based on  given parameter
     * @throws ComplisutraException
     */
    List<GroupCircularResponseDto> findAllGroupCircular(Integer pageNo, Integer pageSize,String groupCircularName,Integer organisationID) throws ComplisutraException;


    /**
     * @param groupCircularID - Input groupCircularID
     * @throws ComplisutraException
     */
    boolean inActiveGroupCircular(int groupCircularID) throws ComplisutraException;
}
