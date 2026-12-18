/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
/**
 * This package contains SaveHandlers and Validators that enforces the following invariants. For any
 * bed patient assignment bpa created by encounter e in visit v, the following should always hold
 * true: bpa.startDatetime <= bpa.endDatetime; e.encounterTime == bpa.startDatetime; bpa.endDatetime
 * <= v.endDatetime;
 */
package org.openmrs.module.bedmanagement.aop;
