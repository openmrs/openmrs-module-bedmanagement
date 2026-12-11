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

import org.aopalliance.aop.Advice;
import org.springframework.aop.support.StaticMethodMatcherPointcutAdvisor;

/**
 * Applies {@link VisitSaveBedReleaseAdvice} to {@code VisitService.saveVisit} only.
 * {@code endVisit} saves through {@code saveVisit}, so it needs no match of its own.
 */
public class VisitSaveBedReleaseAdvisor extends StaticMethodMatcherPointcutAdvisor {
	
	private final Advice advice = new VisitSaveBedReleaseAdvice();
	
	@Override
	public boolean matches(Method method, Class<?> targetClass) {
		return "saveVisit".equals(method.getName());
	}
	
	@Override
	public Advice getAdvice() {
		return advice;
	}
}
