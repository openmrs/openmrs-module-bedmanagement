/**
 * The contents of this file are subject to the OpenMRS Public License
 * Version 1.0 (the "License"); you may not use this file except in
 * compliance with the License. You may obtain a copy of the License at
 * http://license.openmrs.org
 *
 * Software distributed under the License is distributed on an "AS IS"
 * basis, WITHOUT WARRANTY OF ANY KIND, either express or implied. See the
 * License for the specific language governing rights and limitations
 * under the License.
 *
 * Copyright (C) OpenMRS, LLC.  All Rights Reserved.
 */
package org.openmrs.module.bedmanagement.aop;

import java.util.Date;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.openmrs.User;
import org.openmrs.Visit;
import org.openmrs.annotation.Handler;
import org.openmrs.api.APIAuthenticationException;
import org.openmrs.api.context.Context;
import org.openmrs.api.handler.SaveHandler;
import org.openmrs.module.bedmanagement.constants.BedStatus;
import org.openmrs.module.bedmanagement.entity.Bed;
import org.openmrs.module.bedmanagement.entity.BedPatientAssignment;
import org.openmrs.module.bedmanagement.service.BedManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

@Handler(supports = Visit.class)
public class VisitWithBedPatientAssignmentSaveHandler implements SaveHandler<Visit> {
	
	private final Log log = LogFactory.getLog(getClass());
	
	private final BedManagementService bedManagementService;
	
	@Autowired
	public VisitWithBedPatientAssignmentSaveHandler(
	    @Qualifier("bedManagementService") BedManagementService bedManagementService) {
		this.bedManagementService = bedManagementService;
	}
	
	@Override
	public void handle(Visit visit, User user, Date date, String s) {
		if (visit.getVisitId() == null || visit.getStopDatetime() == null) {
			return;
		}
		List<BedPatientAssignment> activeAssignments = bedManagementService.getBedPatientAssignmentByVisit(visit.getUuid(),
		    false);
		// Releasing a bed requires "Assign Beds" and "Edit Admission Locations", and
		// this handler runs on every save of an ended visit. Only check them when
		// there is a bed to free, so ending a visit of a patient who has no bed needs
		// no bed write privilege.
		if (activeAssignments.isEmpty()) {
			return;
		}
		for (String privilege : new String[] { "Assign Beds", "Edit Admission Locations" }) {
			if (!Context.hasPrivilege(privilege)) {
				throw new APIAuthenticationException(Context.getMessageSourceService().getMessage("error.privilegesRequired",
				    new Object[] { privilege }, null));
			}
		}
		// As in EncounterWithBedPatientAssignmentSaveHandler (BED-39), change the
		// loaded objects in place instead of calling unAssignBedsInEndedVisit: its
		// transaction would commit before validation and store a visit edit that
		// validation then rejects. These changes are stored by saveVisit's own
		// transaction, only if validation passes.
		log.debug("Unassigning bed from patient due to stopped visit on " + visit.getStopDatetime());
		for (BedPatientAssignment assignment : activeAssignments) {
			assignment.setEndDatetime(visit.getStopDatetime());
			Bed bed = assignment.getBed();
			BedStatus status = BedStatus.AVAILABLE;
			for (BedPatientAssignment current : bedManagementService.getBedDetailsByUuid(bed.getUuid())
			        .getCurrentAssignments()) {
				if (!current.getPatient().equals(visit.getPatient())) {
					status = BedStatus.OCCUPIED;
				}
			}
			bed.setStatus(status.toString());
		}
	}
}
