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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.openmrs.User;
import org.openmrs.Visit;
import org.openmrs.annotation.Handler;
import org.openmrs.api.handler.SaveHandler;
import org.openmrs.module.bedmanagement.BedDetails;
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
		// unAssignBedsInEndedVisit requires "Assign Beds" and "Edit Admission
		// Locations", and this handler runs on every save of an ended visit. Only
		// call it when there is a bed to free, so ending a visit of a patient who
		// has no bed needs no bed write privilege.
		if (visit.getVisitId() != null && visit.getStopDatetime() != null
		        && !bedManagementService.getBedPatientAssignmentByVisit(visit.getUuid(), false).isEmpty()) {
			log.debug("Unassigning bed from patient due to stopped visit on " + visit.getStopDatetime());
			bedManagementService.unAssignBedsInEndedVisit(visit);
		}
	}
}
