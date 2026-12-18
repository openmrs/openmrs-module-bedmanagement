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
import org.openmrs.Encounter;
import org.openmrs.User;
import org.openmrs.annotation.Handler;
import org.openmrs.api.handler.SaveHandler;
import org.openmrs.module.bedmanagement.entity.BedPatientAssignment;
import org.openmrs.module.bedmanagement.service.BedManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

@Handler(supports = Encounter.class)
public class EncounterWithBedPatientAssignmentSaveHandler implements SaveHandler<Encounter> {
	
	private final Log log = LogFactory.getLog(getClass());
	
	private final BedManagementService bedManagementService;
	
	@Autowired
	public EncounterWithBedPatientAssignmentSaveHandler(
	    @Qualifier("bedManagementService") BedManagementService bedManagementService) {
		this.bedManagementService = bedManagementService;
	}
	
	@Override
	public void handle(Encounter encounter, User user, Date date, String s) {
		
		if (encounter.getEncounterId() != null) {
			
			List<BedPatientAssignment> bpaList = bedManagementService.getBedPatientAssignmentByEncounter(encounter.getUuid(),
			    true);
			
			// The bpa instances below are already persistent and attached to the current
			// Hibernate
			// session, so mutating them is enough: the changes are flushed with the
			// surrounding
			// transaction. We deliberately avoid calling the @Transactional
			// bedManagementService
			// save/delete methods here, because their commit forces an early flush of the
			// whole
			// session and can trip over unrelated, not-yet-populated entities (e.g. a
			// VisitAttribute
			// whose NOT NULL valueReference has not been serialized yet).
			if (encounter.getVoided()) {
				log.debug("Voiding beds due to voided encounter");
				for (BedPatientAssignment bpa : bpaList) {
					bpa.setVoided(true);
					bpa.setDateVoided(date);
					bpa.setVoidReason("encounter voided");
					bpa.setVoidedBy(user);
					log.debug("Voided bedPatientAssignment for bed " + bpa.getBed());
				}
			}
			
			Date encounterDatetime = encounter.getEncounterDatetime();
			for (BedPatientAssignment bpa : bpaList) {
				log.debug("updating bedPatientAssignment starttime for bed " + bpa.getBed());
				bpa.setStartDatetime(encounterDatetime);
			}
		}
		
	}
}
