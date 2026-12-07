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

import java.lang.reflect.UndeclaredThrowableException;

import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.openmrs.Visit;
import org.openmrs.api.context.Context;
import org.openmrs.module.bedmanagement.service.BedManagementService;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Releases a visit's beds when the visit is saved with a stop datetime. Applied to
 * {@code VisitService} in {@code config.xml}, it acts on {@code saveVisit} only.
 * <p>
 * Beds are only released when the visit has an active bed assignment. The current user must then be
 * allowed to call {@link BedManagementService#unAssignBedsInEndedVisit(Visit)}. If that call fails,
 * the save is rolled back with it.
 */
public class VisitSaveBedReleaseAdvice implements MethodInterceptor {
	
	private static final String SAVE_VISIT_METHOD = "saveVisit";
	
	private final Log log = LogFactory.getLog(getClass());
	
	private final BedManagementService bedManagementService;
	
	private final PlatformTransactionManager transactionManager;
	
	/**
	 * Used by the module loader, which creates the advice from {@code config.xml}. The service and the
	 * transaction manager are looked up when the advice runs, because they may not exist yet when the
	 * advice is created.
	 */
	public VisitSaveBedReleaseAdvice() {
		this(null, null);
	}
	
	VisitSaveBedReleaseAdvice(BedManagementService bedManagementService, PlatformTransactionManager transactionManager) {
		this.bedManagementService = bedManagementService;
		this.transactionManager = transactionManager;
	}
	
	@Override
	public Object invoke(MethodInvocation invocation) throws Throwable {
		if (!SAVE_VISIT_METHOD.equals(invocation.getMethod().getName())) {
			return invocation.proceed();
		}
		Visit toSave = (Visit) invocation.getArguments()[0];
		if (toSave == null || toSave.getStopDatetime() == null) {
			return invocation.proceed();
		}
		// The save and the bed release run in one transaction, so a refused release also undoes the
		// stop. The template joins the caller's transaction, or starts one if there is none.
		return new TransactionTemplate(getTransactionManager()).execute(status -> {
			try {
				Object saved = invocation.proceed();
				releaseBeds((Visit) saved);
				return saved;
			}
			catch (RuntimeException | Error e) {
				throw e;
			}
			catch (Throwable e) {
				// the callback cannot throw checked exceptions
				throw new UndeclaredThrowableException(e);
			}
		});
	}
	
	private void releaseBeds(Visit visit) {
		if (visit.getStopDatetime() != null && hasActiveBedAssignment(visit)) {
			log.debug("Unassigning bed from patient due to stopped visit on " + visit.getStopDatetime());
			getBedManagementService().unAssignBedsInEndedVisit(visit);
		}
	}
	
	private boolean hasActiveBedAssignment(Visit visit) {
		return !getBedManagementService().getBedPatientAssignmentByVisit(visit.getUuid(), false).isEmpty();
	}
	
	private BedManagementService getBedManagementService() {
		return bedManagementService != null ? bedManagementService : Context.getService(BedManagementService.class);
	}
	
	private PlatformTransactionManager getTransactionManager() {
		return transactionManager != null ? transactionManager
		        : Context.getRegisteredComponent("transactionManager", PlatformTransactionManager.class);
	}
}
