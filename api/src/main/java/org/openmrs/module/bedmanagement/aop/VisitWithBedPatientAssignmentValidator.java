/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
package org.openmrs.module.bedmanagement.aop;

import java.util.Date;
import java.util.List;

import org.openmrs.Visit;
import org.openmrs.annotation.Handler;
import org.openmrs.module.bedmanagement.entity.BedPatientAssignment;
import org.openmrs.module.bedmanagement.service.BedManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Handler(supports = Visit.class)
public class VisitWithBedPatientAssignmentValidator implements Validator {
	
	private final BedManagementService bedManagementService;
	
	@Autowired
	public VisitWithBedPatientAssignmentValidator(
	    @Qualifier("bedManagementService") BedManagementService bedManagementService) {
		this.bedManagementService = bedManagementService;
	}
	
	@Override
	public boolean supports(Class<?> clazz) {
		return Visit.class.isAssignableFrom(clazz);
	}
	
	@Override
	public void validate(Object target, Errors errors) {
		if (!(target instanceof Visit)) {
			throw new IllegalArgumentException("the parameter target must be of type " + Visit.class);
		}
		
		Visit visit = (Visit) target;
		List<BedPatientAssignment> bpaList = bedManagementService.getBedPatientAssignmentByVisit(visit.getUuid(), true);
		Date visitStopDatetime = visit.getStopDatetime();
		if (visitStopDatetime != null) {
			for (BedPatientAssignment bpa : bpaList) {
				if (bpa.getEndDatetime() != null && visitStopDatetime.before(bpa.getEndDatetime())) {
					errors.rejectValue("stopDatetime", "bedPatientAssignment.visit.visitStoptimeBeforeEndDatetime",
					    "Visit stop time cannot be before bed assignment(s) end time");
					break;
				}
			}
		}
	}
}
