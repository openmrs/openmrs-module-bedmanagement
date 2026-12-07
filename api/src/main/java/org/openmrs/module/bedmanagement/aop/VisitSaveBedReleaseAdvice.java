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

import java.lang.reflect.Method;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.openmrs.Visit;
import org.openmrs.api.context.Context;
import org.openmrs.module.bedmanagement.service.BedManagementService;
import org.springframework.aop.AfterReturningAdvice;

/**
 * Releases a visit's beds when the visit is saved with a stop datetime. The beds are released only
 * after the save succeeds, so a visit change that validation rejects never releases a bed.
 * <p>
 * Beds are only released when the visit has an active bed assignment, because releasing them
 * requires "Assign Beds" and "Edit Admission Locations".
 */
public class VisitSaveBedReleaseAdvice implements AfterReturningAdvice {
	
	private final Log log = LogFactory.getLog(getClass());
	
	private final BedManagementService bedManagementService;
	
	/**
	 * Used by the module loader, which creates the advice from {@code config.xml}. The service is
	 * looked up when the advice runs, because it may not exist yet when the advice is created.
	 */
	public VisitSaveBedReleaseAdvice() {
		this(null);
	}
	
	VisitSaveBedReleaseAdvice(BedManagementService bedManagementService) {
		this.bedManagementService = bedManagementService;
	}
	
	@Override
	public void afterReturning(Object returnValue, Method method, Object[] args, Object target) {
		// endVisit saves through saveVisit, so matching it too would release the beds twice
		if (!"saveVisit".equals(method.getName()) || !(returnValue instanceof Visit)) {
			return;
		}
		Visit visit = (Visit) returnValue;
		if (visit.getVisitId() == null || visit.getStopDatetime() == null) {
			return;
		}
		BedManagementService service = getBedManagementService();
		if (!service.getBedPatientAssignmentByVisit(visit.getUuid(), false).isEmpty()) {
			log.debug("Unassigning bed from patient due to stopped visit on " + visit.getStopDatetime());
			service.unAssignBedsInEndedVisit(visit);
		}
	}
	
	private BedManagementService getBedManagementService() {
		return bedManagementService != null ? bedManagementService : Context.getService(BedManagementService.class);
	}
}
