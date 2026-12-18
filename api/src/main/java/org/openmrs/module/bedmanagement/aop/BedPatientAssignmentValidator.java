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

import org.openmrs.Encounter;
import org.openmrs.Patient;
import org.openmrs.Visit;
import org.openmrs.annotation.Handler;
import org.openmrs.module.bedmanagement.entity.BedPatientAssignment;
import org.openmrs.module.bedmanagement.service.BedManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Handler(supports = BedPatientAssignment.class)
public class BedPatientAssignmentValidator implements Validator {
	
	private final BedManagementService bedManagementService;
	
	@Autowired
	public BedPatientAssignmentValidator(@Qualifier("bedManagementService") BedManagementService bedManagementService) {
		this.bedManagementService = bedManagementService;
	}
	
	@Override
	public boolean supports(Class<?> clazz) {
		return BedPatientAssignment.class.isAssignableFrom(clazz);
	}
	
	@Override
	public void validate(Object target, Errors errors) {
		if (!(target instanceof BedPatientAssignment)) {
			throw new IllegalArgumentException("the parameter target must be of type " + BedPatientAssignment.class);
		}
		BedPatientAssignment bpa = (BedPatientAssignment) target;
		Date bedAssignmentStartTime = bpa.getStartDatetime();
		Date bedAssignmentEndTime = bpa.getEndDatetime();
		Encounter assigningEncounter = bpa.getEncounter();
		Visit visit = assigningEncounter.getVisit();
		Patient patient = bpa.getPatient();
		
		if (bedAssignmentEndTime != null && bedAssignmentEndTime.before(bedAssignmentStartTime)) {
			errors.rejectValue("endDatetime", "bedPatientAssignment.endDatetime.beforeStartDatetime",
			    "Bed assignment's endDatetime cannot be before startDatetime");
		}
		if (visit != null && visit.getStopDatetime() != null && bedAssignmentEndTime != null
		        && bedAssignmentEndTime.after(visit.getStopDatetime())) {
			
			errors.rejectValue("endDatetime", "bedPatientAssignment.endDatetime.afterVisitStopDatetime",
			    "Bed assignment's endDatetime cannot be after visit stopDatetime");
		}
		
		// prevent multiple active bed assignments for the same patient
		if (bpa.getEndDatetime() == null) {
			List<BedPatientAssignment> currentAssignments = bedManagementService
			        .getBedPatientAssignmentByPatient(patient.getUuid(), false);
			boolean isAttemptingMultipleAssignments = false;
			for (BedPatientAssignment current : currentAssignments) {
				if (!current.getId().equals(bpa.getId())) {
					isAttemptingMultipleAssignments = true;
					break;
				}
			}
			if (isAttemptingMultipleAssignments) {
				errors.rejectValue("patient", "bedPatientAssignment.patient.alreadyAssigned",
				    "Cannot have multiple active bed assignments for the same patient");
			}
		}
	}
	
}
