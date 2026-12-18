/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
package org.openmrs.module.bedmanagement.atomfeed;

import org.ict4h.atomfeed.server.repository.AllEventRecordsQueue;
import org.ict4h.atomfeed.server.repository.jdbc.AllEventRecordsQueueJdbcImpl;
import org.ict4h.atomfeed.server.service.Event;
import org.ict4h.atomfeed.server.service.EventService;
import org.ict4h.atomfeed.server.service.EventServiceImpl;
import org.ict4h.atomfeed.transaction.AFTransactionWorkWithoutResult;
import org.openmrs.api.context.Context;
import org.openmrs.module.atomfeed.transaction.support.AtomFeedSpringTransactionManager;
import org.openmrs.module.bedmanagement.BedDetails;
import org.openmrs.module.bedmanagement.entity.BedPatientAssignment;
import org.springframework.aop.AfterReturningAdvice;
import org.springframework.transaction.PlatformTransactionManager;

import java.lang.reflect.Method;
import java.net.URISyntaxException;
import java.util.List;
import java.util.UUID;

public class BedAssignmentAdvice implements AfterReturningAdvice {
	
	private static final String TEMPLATE = "/openmrs/ws/rest/v1/bedPatientAssignment/%s?v=custom:(uuid,startDatetime,endDatetime,bed,patient,encounter:(uuid,encounterDatetime,encounterType:(uuid,name),visit:(uuid,startDatetime,visitType)))";
	
	public static final String CATEGORY = "encounter";
	
	public static final String TITLE = "Bed-Assignment";
	
	private static final String ASSIGN_BED_METHOD = "assignPatientToBed";
	
	private static final String UNASSIGN_BED_METHOD = "unAssignPatientFromBed";
	
	private AtomFeedSpringTransactionManager atomFeedSpringTransactionManager;
	
	private EventService eventService;
	
	public BedAssignmentAdvice() {
		atomFeedSpringTransactionManager = new AtomFeedSpringTransactionManager(getSpringPlatformTransactionManager());
		AllEventRecordsQueue allEventRecordsQueue = new AllEventRecordsQueueJdbcImpl(atomFeedSpringTransactionManager);
		this.eventService = new EventServiceImpl(allEventRecordsQueue);
	}
	
	@Override
	public void afterReturning(Object returnValue, Method method, Object[] args, Object target) throws Throwable {
		String execMethodName = method.getName();
		if (execMethodName.equals(ASSIGN_BED_METHOD)) {
			BedDetails bedDetails = (BedDetails) returnValue;
			final BedPatientAssignment lastAssignment = bedDetails.getLastAssignment();
			if (lastAssignment != null)
				publishEvent(lastAssignment);
			List<BedPatientAssignment> currentAssignments = bedDetails.getCurrentAssignments();
			publishEvent(currentAssignments.get(currentAssignments.size() - 1));
		} else if (execMethodName.equals(UNASSIGN_BED_METHOD)) {
			if (returnValue == null) {
				return;
			}
			BedDetails bedDetails = (BedDetails) returnValue;
			publishEvent(bedDetails.getLastAssignment());
		}
	}
	
	private Object publishEvent(final BedPatientAssignment assignment) {
		return atomFeedSpringTransactionManager.executeWithTransaction(new AFTransactionWorkWithoutResult() {
			
			@Override
			protected void doInTransaction() {
				eventService.notify(getBedAssignmentEvent(assignment));
			}
			
			@Override
			public PropagationDefinition getTxPropagationDefinition() {
				return PropagationDefinition.PROPAGATION_REQUIRED;
			}
		});
	}
	
	private Event getBedAssignmentEvent(BedPatientAssignment assignment) {
		try {
			if (assignment != null) {
				String uri = String.format(TEMPLATE, assignment.getUuid());
				return new Event(UUID.randomUUID().toString(), TITLE, null, uri, uri, CATEGORY);
			}
		}
		catch (URISyntaxException ex) {
			throw new RuntimeException(ex.getMessage());
		}
		
		return null;
	}
	
	private PlatformTransactionManager getSpringPlatformTransactionManager() {
		return Context.getRegisteredComponents(PlatformTransactionManager.class).get(0);
	}
}
